const { test } = require("node:test");
const assert = require("node:assert/strict");
const {
  normalizePhoneToE164,
  computeSubscriptionQuota,
  validateCampaignDispatchInput,
  validateSafeTestSmsInput,
  sha256Hex,
} = require("../sms_helpers");

test("normalizePhoneToE164 normalizes Bangladesh and international mobile numbers", () => {
  assert.equal(normalizePhoneToE164("01711223344"), "+8801711223344");
  assert.equal(normalizePhoneToE164("8801812345678"), "+8801812345678");
  assert.equal(normalizePhoneToE164("+8801912-345-678"), "+8801912345678");
  assert.equal(normalizePhoneToE164("+1 (415) 555-2671"), "+14155552671");
  assert.equal(normalizePhoneToE164("12345"), null);
  assert.equal(normalizePhoneToE164("invalid-phone"), null);
});

test("computeSubscriptionQuota enforces expiry, limited quotas, and unlimited daily safety caps", () => {
  const now = 1_700_000_000_000;
  const limited = computeSubscriptionQuota(
    {
      status: "active",
      planType: "limited",
      totalSmsQuota: 100,
      usedSmsCount: 40,
      dailyLimit: 25,
      dailyUsedCount: 5,
      monthlyLimit: 100,
      monthlyUsedCount: 40,
      expiresAtMs: now + 60_000,
    },
    now
  );
  assert.equal(limited.isActive, true);
  assert.equal(limited.remainingTotal, 60);
  assert.equal(limited.remainingDaily, 20);

  const unlimited = computeSubscriptionQuota(
    {
      status: "active",
      planType: "unlimited",
      totalSmsQuota: 0,
      usedSmsCount: 500,
      dailyLimit: 200,
      dailyUsedCount: 10,
      expiresAtMs: now + 60_000,
    },
    now
  );
  assert.equal(unlimited.isActive, true);
  assert.equal(unlimited.isUnlimited, true);
  assert.equal(unlimited.remainingDaily, 190);

  const expired = computeSubscriptionQuota(
    {
      status: "active",
      planType: "unlimited",
      expiresAtMs: now - 1000,
    },
    now
  );
  assert.equal(expired.isActive, false);
  assert.equal(expired.isExpired, true);
});

test("validateCampaignDispatchInput blocks non-consented, suppressed, duplicate, and cooldown violations", () => {
  const now = 1_700_000_000_000;
  const sub = {
    status: "active",
    planType: "limited",
    totalSmsQuota: 50,
    usedSmsCount: 0,
    dailyLimit: 20,
    dailyUsedCount: 0,
    monthlyLimit: 50,
    monthlyUsedCount: 0,
    campaignLimit: 10,
    expiresAtMs: now + 86_400_000,
  };
  const consents = new Set(["+8801711000001", "+8801711000002"]);
  const suppressions = new Set(["+8801711000003"]);

  // Cooldown violation
  const cooldownRes = validateCampaignDispatchInput({
    sub,
    recipients: ["01711000001"],
    messageBody: "Reminder from Solucion",
    consentsSet: consents,
    suppressionsSet: suppressions,
    lastOrderAtMs: now - 15_000,
    orderIntervalSeconds: 60,
    nowMs: now,
  });
  assert.equal(cooldownRes.ok, false);
  assert.equal(cooldownRes.statusCode, 429);

  // Suppressed + unconsented blocked, consented allowed and deduplicated
  const mixedRes = validateCampaignDispatchInput({
    sub,
    recipients: ["01711000001", "+8801711000001", "01711000003", "01711000004", "01711000002"],
    messageBody: "Class schedule updated for tomorrow at 10 AM.",
    consentsSet: consents,
    suppressionsSet: suppressions,
    lastOrderAtMs: now - 120_000,
    orderIntervalSeconds: 60,
    nowMs: now,
  });
  assert.equal(mixedRes.ok, true);
  assert.deepEqual(mixedRes.normalizedRecipients, ["+8801711000001", "+8801711000002"]);
  assert.equal(mixedRes.blockedRecipients.length, 3);

  // Duplicate message to same recipient within cooldown window blocked
  const dupHashes = new Set([sha256Hex("+8801711000001:Duplicate alert test")]);
  const dupRes = validateCampaignDispatchInput({
    sub,
    recipients: ["01711000001"],
    messageBody: "Duplicate alert test",
    consentsSet: consents,
    suppressionsSet: suppressions,
    lastOrderAtMs: 0,
    orderIntervalSeconds: 60,
    recentRecipientMessageHashes: dupHashes,
    nowMs: now,
  });
  assert.equal(dupRes.ok, false);
  assert.equal(dupRes.statusCode, 400);
});

test("validateSafeTestSmsInput enforces verified number, cooldown, and daily test cap", () => {
  const now = 1_700_000_000_000;

  // Rejects mismatched number when verifiedTestNumber is configured
  const mismatch = validateSafeTestSmsInput({
    recipientPhone: "01811223344",
    verifiedTestNumber: "01711223344",
    messageBody: "Test ping",
    mode: "sandbox",
    nowMs: now,
  });
  assert.equal(mismatch.ok, false);
  assert.equal(mismatch.statusCode, 403);

  // Enforces cooldown
  const cooldown = validateSafeTestSmsInput({
    recipientPhone: "01711223344",
    verifiedTestNumber: "01711223344",
    messageBody: "Test ping",
    mode: "sandbox",
    lastTestAtMs: now - 5_000,
    cooldownSeconds: 30,
    nowMs: now,
  });
  assert.equal(cooldown.ok, false);
  assert.equal(cooldown.statusCode, 429);

  // Enforces daily cap
  const capped = validateSafeTestSmsInput({
    recipientPhone: "01711223344",
    verifiedTestNumber: "01711223344",
    messageBody: "Test ping",
    mode: "production",
    testsUsedToday: 20,
    dailyTestCap: 20,
    nowMs: now,
  });
  assert.equal(capped.ok, false);
  assert.equal(capped.statusCode, 429);

  // Passes valid sandbox test
  const valid = validateSafeTestSmsInput({
    recipientPhone: "01711223344",
    verifiedTestNumber: "+8801711223344",
    messageBody: "Gateway check OK",
    mode: "sandbox",
    lastTestAtMs: now - 60_000,
    cooldownSeconds: 30,
    testsUsedToday: 2,
    dailyTestCap: 20,
    nowMs: now,
  });
  assert.equal(valid.ok, true);
  assert.equal(valid.recipientE164, "+8801711223344");
});
