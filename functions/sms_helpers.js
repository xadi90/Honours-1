const crypto = require("node:crypto");

const E164_REGEX = /^\+[1-9]\d{7,14}$/;

/**
 * Normalizes Bangladeshi or international mobile numbers to strict E.164 format.
 * Examples:
 * - "01711223344" -> "+8801711223344"
 * - "8801711223344" -> "+8801711223344"
 * - "+8801711223344" -> "+8801711223344"
 * - "+14155552671" -> "+14155552671"
 */
function normalizePhoneToE164(raw) {
  if (typeof raw !== "string") return null;
  const cleaned = raw.replace(/[\s\-().]/g, "").trim();
  if (!cleaned) return null;

  let candidate = cleaned;
  if (/^01[3-9]\d{8}$/.test(cleaned)) {
    candidate = `+880${cleaned.slice(1)}`;
  } else if (/^8801[3-9]\d{8}$/.test(cleaned)) {
    candidate = `+${cleaned}`;
  } else if (/^1[3-9]\d{8}$/.test(cleaned)) {
    candidate = `+880${cleaned}`;
  } else if (cleaned.startsWith("00") && cleaned.length > 8) {
    candidate = `+${cleaned.slice(2)}`;
  }

  return E164_REGEX.test(candidate) ? candidate : null;
}

function isValidE164(phone) {
  return typeof phone === "string" && E164_REGEX.test(phone);
}

function buildInvoiceNumber(prefix = "SOL", nowMs = Date.now()) {
  const date = new Date(nowMs);
  const y = date.getUTCFullYear();
  const m = String(date.getUTCMonth() + 1).padStart(2, "0");
  const d = String(date.getUTCDate()).padStart(2, "0");
  const rand = crypto.randomBytes(3).toString("hex").toUpperCase();
  return `${prefix}-${y}${m}${d}-${rand}`;
}

function sha256Hex(value) {
  return crypto.createHash("sha256").update(String(value), "utf8").digest("hex");
}

/**
 * Computes remaining quota safely for both limited and unlimited plans.
 * Unlimited plans still enforce daily/campaign anti-abuse safety controls.
 */
function computeSubscriptionQuota(sub, nowMs = Date.now()) {
  if (!sub || sub.status !== "active") {
    return {
      isActive: false,
      isExpired: true,
      isUnlimited: false,
      remainingTotal: 0,
      remainingDaily: null,
      remainingMonthly: null,
    };
  }

  const expiresAtMs = Number(sub.expiresAtMs || 0);
  if (expiresAtMs <= nowMs) {
    return {
      isActive: false,
      isExpired: true,
      isUnlimited: sub.planType === "unlimited",
      remainingTotal: 0,
      remainingDaily: 0,
      remainingMonthly: 0,
    };
  }

  const isUnlimited = sub.planType === "unlimited";
  const totalQuota = Math.max(0, Number(sub.totalSmsQuota || 0));
  const usedSms = Math.max(0, Number(sub.usedSmsCount || 0));
  const dailyLimit = Math.max(0, Number(sub.dailyLimit || 0));
  const dailyUsed = Math.max(0, Number(sub.dailyUsedCount || 0));
  const monthlyLimit = Math.max(0, Number(sub.monthlyLimit || 0));
  const monthlyUsed = Math.max(0, Number(sub.monthlyUsedCount || 0));

  const remainingTotal = isUnlimited ? Number.MAX_SAFE_INTEGER : Math.max(0, totalQuota - usedSms);
  const remainingDaily = dailyLimit > 0 ? Math.max(0, dailyLimit - dailyUsed) : null;
  const remainingMonthly = !isUnlimited && monthlyLimit > 0 ? Math.max(0, monthlyLimit - monthlyUsed) : null;

  return {
    isActive: true,
    isExpired: false,
    isUnlimited,
    remainingTotal,
    remainingDaily,
    remainingMonthly,
  };
}

/**
 * Validates consent-based SMS campaign dispatch rules:
 * - Active & non-expired subscription
 * - Cooldown interval enforcement (`orderIntervalSeconds`)
 * - Valid E.164 normalization & deduplication (never sends multiples in one batch)
 * - Opt-in consent verification (`consentsSet`)
 * - Suppression list check (`suppressionsSet`)
 * - Per-recipient 24h anti-abuse frequency limit (`maxRecipientPer24h`)
 * - Duplicate payload guard (`recentRecipientMessageHashes`)
 * - Campaign, daily, monthly, and total package quotas
 */
function validateCampaignDispatchInput({
  sub,
  recipients,
  messageBody,
  consentsSet,
  suppressionsSet,
  lastOrderAtMs = 0,
  orderIntervalSeconds = 60,
  recipient24hCounts = {},
  maxRecipientPer24h = 3,
  recentRecipientMessageHashes = new Set(),
  nowMs = Date.now(),
}) {
  const quota = computeSubscriptionQuota(sub, nowMs);
  if (!quota.isActive) {
    return {
      ok: false,
      statusCode: 403,
      error: "Active SMS subscription is required. Please activate or renew a plan first.",
    };
  }

  const trimmedMessage = typeof messageBody === "string" ? messageBody.trim() : "";
  if (!trimmedMessage || trimmedMessage.length > 480) {
    return {
      ok: false,
      statusCode: 400,
      error: "Message body must be between 1 and 480 characters.",
    };
  }

  const intervalSec = Math.max(10, Number(orderIntervalSeconds || 60));
  if (lastOrderAtMs > 0 && nowMs - lastOrderAtMs < intervalSec * 1000) {
    const waitSec = Math.ceil((lastOrderAtMs + intervalSec * 1000 - nowMs) / 1000);
    return {
      ok: false,
      statusCode: 429,
      error: `Please wait ${waitSec}s before starting the next campaign (Admin interval: ${intervalSec}s).`,
      retryAfterSeconds: waitSec,
    };
  }

  if (!Array.isArray(recipients) || recipients.length === 0) {
    return {
      ok: false,
      statusCode: 400,
      error: "At least one consented recipient mobile number is required.",
    };
  }

  const uniqueValid = [];
  const seen = new Set();
  const blocked = [];

  for (const raw of recipients) {
    const e164 = normalizePhoneToE164(String(raw || ""));
    if (!e164) {
      blocked.push({ phone: String(raw || ""), reason: "Invalid mobile number format" });
      continue;
    }
    if (seen.has(e164)) {
      blocked.push({ phone: e164, reason: "Duplicate recipient skipped in same campaign" });
      continue;
    }
    seen.add(e164);

    if (suppressionsSet && suppressionsSet.has(e164)) {
      blocked.push({ phone: e164, reason: "Recipient opted out / suppressed" });
      continue;
    }
    if (!consentsSet || !consentsSet.has(e164)) {
      blocked.push({ phone: e164, reason: "No verified recipient opt-in consent on file" });
      continue;
    }

    const perRecCount = Number(recipient24hCounts[e164] || 0);
    if (maxRecipientPer24h > 0 && perRecCount >= maxRecipientPer24h) {
      blocked.push({
        phone: e164,
        reason: `24h recipient safety cap reached (${maxRecipientPer24h}/day)`,
      });
      continue;
    }

    const pairHash = sha256Hex(`${e164}:${trimmedMessage}`);
    if (recentRecipientMessageHashes.has(pairHash)) {
      blocked.push({
        phone: e164,
        reason: "Duplicate message to same recipient blocked within cooldown window",
      });
      continue;
    }

    uniqueValid.push(e164);
  }

  if (uniqueValid.length === 0) {
    return {
      ok: false,
      statusCode: 400,
      error: blocked[0]?.reason || "No eligible consented recipients found.",
      blockedRecipients: blocked,
    };
  }

  const campaignLimit = Math.max(0, Number(sub.campaignLimit || 0));
  if (campaignLimit > 0 && uniqueValid.length > campaignLimit) {
    return {
      ok: false,
      statusCode: 400,
      error: `Recipient count (${uniqueValid.length}) exceeds per-campaign limit of ${campaignLimit}.`,
      blockedRecipients: blocked,
    };
  }

  if (!quota.isUnlimited && uniqueValid.length > quota.remainingTotal) {
    return {
      ok: false,
      statusCode: 403,
      error: `Insufficient plan SMS quota. Remaining: ${quota.remainingTotal}, requested: ${uniqueValid.length}.`,
      blockedRecipients: blocked,
    };
  }

  if (quota.remainingDaily !== null && uniqueValid.length > quota.remainingDaily) {
    return {
      ok: false,
      statusCode: 429,
      error: `Daily safety quota exceeded. Remaining today: ${quota.remainingDaily}.`,
      blockedRecipients: blocked,
    };
  }

  if (quota.remainingMonthly !== null && uniqueValid.length > quota.remainingMonthly) {
    return {
      ok: false,
      statusCode: 403,
      error: `Monthly quota exceeded. Remaining this month: ${quota.remainingMonthly}.`,
      blockedRecipients: blocked,
    };
  }

  return {
    ok: true,
    normalizedRecipients: uniqueValid,
    blockedRecipients: blocked,
    messageBody: trimmedMessage,
    messageHash: sha256Hex(trimmedMessage),
  };
}

/**
 * Validates Admin Safe SMS Test dispatch:
 * - Enforces sandbox vs production mode
 * - Normalizes E.164 number and checks verified/consented test number match if locked
 * - Enforces anti-abuse cooldown & daily test cap
 */
function validateSafeTestSmsInput({
  recipientPhone,
  verifiedTestNumber = "",
  messageBody = "",
  mode = "sandbox",
  lastTestAtMs = 0,
  cooldownSeconds = 30,
  testsUsedToday = 0,
  dailyTestCap = 20,
  nowMs = Date.now(),
}) {
  const cleanMode = String(mode || "sandbox").toLowerCase();
  if (!["sandbox", "production", "connectivity"].includes(cleanMode)) {
    return { ok: false, statusCode: 400, error: "Invalid gateway test mode." };
  }

  const minCooldown = Math.max(10, Number(cooldownSeconds || 30));
  if (lastTestAtMs > 0 && nowMs - lastTestAtMs < minCooldown * 1000) {
    const waitSec = Math.ceil((lastTestAtMs + minCooldown * 1000 - nowMs) / 1000);
    return {
      ok: false,
      statusCode: 429,
      error: `Test cooldown active. Wait ${waitSec}s before running another test.`,
      retryAfterSeconds: waitSec,
    };
  }

  const maxDaily = Math.max(1, Number(dailyTestCap || 20));
  if (Number(testsUsedToday || 0) >= maxDaily) {
    return {
      ok: false,
      statusCode: 429,
      error: `Daily admin test cap (${maxDaily}) reached for safety.`,
    };
  }

  if (cleanMode === "connectivity") {
    return { ok: true, mode: cleanMode, recipientE164: "", messageBody: "" };
  }

  const e164 = normalizePhoneToE164(String(recipientPhone || ""));
  if (!e164) {
    return { ok: false, statusCode: 400, error: "Enter a valid E.164 or BD mobile test number." };
  }

  const verifiedE164 = verifiedTestNumber ? normalizePhoneToE164(String(verifiedTestNumber)) : null;
  if (verifiedE164 && verifiedE164 !== e164) {
    return {
      ok: false,
      statusCode: 403,
      error: `Only the verified admin test number (${verifiedE164}) may receive test SMS.`,
    };
  }

  const cleanMsg = String(messageBody || "").trim();
  if (!cleanMsg || cleanMsg.length > 320) {
    return { ok: false, statusCode: 400, error: "Test message must be between 1 and 320 characters." };
  }

  return {
    ok: true,
    mode: cleanMode,
    recipientE164: e164,
    messageBody: cleanMsg,
  };
}

module.exports = {
  normalizePhoneToE164,
  isValidE164,
  buildInvoiceNumber,
  sha256Hex,
  computeSubscriptionQuota,
  validateCampaignDispatchInput,
  validateSafeTestSmsInput,
};
