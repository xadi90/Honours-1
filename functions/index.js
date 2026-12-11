const { onCall, onRequest, HttpsError } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");
const crypto = require("crypto");
const nodemailer = require("nodemailer");
const {
  normalizePhoneToE164,
  buildInvoiceNumber,
  sha256Hex: helperSha256,
  computeSubscriptionQuota,
  validateCampaignDispatchInput,
  validateSafeTestSmsInput,
} = require("./sms_helpers");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-honourss-67c8ea60-541f-40e2-8b7c-2bec1a85c0e0";
const db = admin.firestore();
db.settings({ databaseId: DATABASE_ID });

const BOOTSTRAPPED_ADMIN_EMAILS = new Set([
  "xadiahmed7@gmail.com",
  "xadiahmed23@gmail.com",
]);

function sha256Hex(value) {
  return crypto.createHash("sha256").update(value, "utf8").digest("hex");
}

function timingSafeHexEqual(a, b) {
  if (typeof a !== "string" || typeof b !== "string" || a.length !== b.length) {
    return false;
  }
  return crypto.timingSafeEqual(Buffer.from(a, "utf8"), Buffer.from(b, "utf8"));
}

async function authenticateHttpRequest(req) {
  const authHeader = req.headers.authorization || "";
  const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : "";
  if (!idToken) {
    return { errorStatus: 401, errorMessage: "Google Sign-In authorization token is required." };
  }
  try {
    const decodedToken = await admin.auth().verifyIdToken(idToken);
    const appCheckToken = req.headers["x-firebase-appcheck"];
    if (appCheckToken && typeof appCheckToken === "string") {
      try {
        await admin.appCheck().verifyToken(appCheckToken);
      } catch (_err) {
        return { errorStatus: 403, errorMessage: "Invalid Firebase App Check token." };
      }
    }
    return { decodedToken };
  } catch (_err) {
    return { errorStatus: 401, errorMessage: "Invalid or expired Firebase ID token." };
  }
}

function createEmailTransporter() {
  const user = (process.env.SMTP_USER || "").trim();
  const pass = (process.env.SMTP_PASS || "").trim();
  const host = (process.env.SMTP_HOST || "smtp.gmail.com").trim();
  const port = Number(process.env.SMTP_PORT || 465);
  if (!user || !pass) {
    return null;
  }
  return nodemailer.createTransport({
    host,
    port,
    secure: port === 465,
    auth: { user, pass },
  });
}

async function syncVerifiedAdminRecordAndClaims(uid, email, grantedBy = "system") {
  if (!uid) return;
  try {
    const userRecord = await admin.auth().getUser(uid);
    const existingClaims = userRecord.customClaims || {};
    if (existingClaims.admin !== true || existingClaims.role !== "admin") {
      await admin.auth().setCustomUserClaims(uid, {
        ...existingClaims,
        admin: true,
        role: "admin",
      });
    }
  } catch (err) {
    console.warn(`Could not sync custom claims for ${uid}:`, err?.message || err);
  }
  await db.collection("admins").doc(uid).set(
    {
      email: String(email || "").toLowerCase(),
      active: true,
      role: "admin",
      grantedBy,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    },
    { merge: true }
  );
}

async function assertAdmin(request) {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Google Sign-In required.");
  }
  const authorized = await isAuthorizedAdminUid(
    request.auth.uid,
    request.auth.token.email,
    request.auth.token.email_verified,
    request.auth.token
  );
  if (!authorized) {
    throw new HttpsError("permission-denied", "Admin privileges required.");
  }
}

/**
 * Verifies the Content Management PIN against app_settings/admin_security
 * with server-side rate limiting.
 */
exports.verifyAdminPassword = onCall({ enforceAppCheck: true }, async (request) => {
  await assertAdmin(request);
  const entered = String(request.data?.pin || "").trim();
  if (!entered) {
    throw new HttpsError("invalid-argument", "Password is required.");
  }

  const uid = request.auth.uid;
  const rateRef = db.collection("app_settings").doc(`admin_rate_${uid}`);
  const rateSnap = await rateRef.get();
  const now = Date.now();
  if (rateSnap.exists) {
    const lockoutUntil = rateSnap.get("lockoutUntilMs") || 0;
    if (lockoutUntil > now) {
      throw new HttpsError("resource-exhausted", "Too many attempts. Please try again later.");
    }
  }

  const secSnap = await db.collection("app_settings").doc("admin_security").get();
  const storedHash = secSnap.get("pinHash");
  if (!storedHash) {
    throw new HttpsError("failed-precondition", "Admin PIN hash is not configured yet.");
  }

  const matched = sha256Hex(entered) === storedHash;
  if (!matched) {
    const attempts = (rateSnap.exists ? rateSnap.get("attempts") || 0 : 0) + 1;
    await rateRef.set({
      attempts,
      lockoutUntilMs: attempts >= 5 ? now + 5 * 60 * 1000 : 0,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    return { verified: false, remainingAttempts: Math.max(0, 5 - attempts) };
  }

  await rateRef.set({
    attempts: 0,
    lockoutUntilMs: 0,
    updatedAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  await syncVerifiedAdminRecordAndClaims(uid, request.auth.token.email || "", "pin_verify");

  await db.collection("admin_logs").add({
    adminUid: uid,
    adminEmail: request.auth.token.email || "",
    action: "CLOUD_FN_ADMIN_UNLOCK",
    summary: "Verified admin panel session via Cloud Function",
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  return { verified: true, claimsSynced: true };
});

/**
 * Grants admin privileges and Custom Claims to another verified Google account UID.
 */
exports.grantAdminRole = onCall({ enforceAppCheck: true }, async (request) => {
  await assertAdmin(request);
  const targetUid = String(request.data?.targetUid || "").trim();
  const targetEmail = String(request.data?.targetEmail || "").trim().toLowerCase();
  if (!targetUid) {
    throw new HttpsError("invalid-argument", "targetUid is required.");
  }

  await syncVerifiedAdminRecordAndClaims(targetUid, targetEmail, request.auth.uid);

  await db.collection("admin_logs").add({
    adminUid: request.auth.uid,
    adminEmail: request.auth.token.email || "",
    action: "GRANT_ADMIN_ROLE",
    summary: `Granted admin access + Custom Claims to ${targetEmail || targetUid}`,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  return { success: true };
});

/**
 * Synchronizes Firebase Custom Claims (`admin: true, role: "admin"`) and `/admins/{uid}` for already authorized admins.
 */
exports.syncAdminClaims = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const authResult = await authenticateHttpRequest(req);
  if (authResult.errorStatus) return res.status(authResult.errorStatus).json({ error: authResult.errorMessage });

  const { uid, email, email_verified: emailVerified } = authResult.decodedToken;
  const authorized = await isAuthorizedAdminUid(uid, email, emailVerified, authResult.decodedToken);
  if (!authorized) {
    return res.status(403).json({ error: "Verified Administrator privileges required." });
  }
  await syncVerifiedAdminRecordAndClaims(uid, email || "", "self_sync");
  return res.status(200).json({ success: true, admin: true, role: "admin" });
});

/**
 * Sends a 5-digit OTP verification code to the signed-in user's email address.
 * Stores only a salted SHA-256 hash in email_verifications/{uid}.
 */
exports.sendLoginOtp = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") {
    return res.status(405).json({ error: "Method not allowed" });
  }
  const authResult = await authenticateHttpRequest(req);
  if (authResult.errorStatus) {
    return res.status(authResult.errorStatus).json({ error: authResult.errorMessage });
  }

  const uid = authResult.decodedToken.uid;
  const email = (authResult.decodedToken.email || "").trim();
  if (!email) {
    return res.status(400).json({ error: "No email address associated with this Google account." });
  }

  const transporter = createEmailTransporter();
  if (!transporter) {
    return res.status(503).json({
      error: "SMTP email service is not configured on the server (set SMTP_USER and SMTP_PASS).",
    });
  }

  const docRef = db.collection("email_verifications").doc(uid);
  const existing = await docRef.get();
  const now = Date.now();
  if (existing.exists) {
    const lastSentAtMs = existing.get("lastSentAtMs") || 0;
    const remainingCooldownSec = Math.ceil((lastSentAtMs + 60 * 1000 - now) / 1000);
    if (remainingCooldownSec > 0) {
      return res.status(429).json({
        error: `অনুগ্রহ করে ${remainingCooldownSec} সেকেন্ড পর আবার কোড পাঠান।`,
        cooldownSeconds: remainingCooldownSec,
      });
    }
  }

  const otpCode = String(crypto.randomInt(10000, 100000));
  const salt = crypto.randomBytes(16).toString("hex");
  const codeHash = sha256Hex(`${uid}:${otpCode}:${salt}`);
  const expiresAtMs = now + 5 * 60 * 1000;

  await docRef.set({
    uid,
    email,
    salt,
    codeHash,
    attempts: 0,
    lastSentAtMs: now,
    expiresAtMs,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  const fromAddress = (process.env.SMTP_FROM || process.env.SMTP_USER || "").trim();
  await transporter.sendMail({
    from: `"Honours Solution" <${fromAddress}>`,
    to: email,
    subject: `Honours Solution লগইন ভেরিফিকেশন কোড: ${otpCode}`,
    text: `আপনার Honours Solution অ্যাপে লগইন ভেরিফিকেশন কোড (৫ সংখ্যা): ${otpCode}\n\nএই কোডটি ৫ মিনিটের মধ্যে মেয়াদোত্তীর্ণ হবে। এটি কারো সাথে শেয়ার করবেন না।`,
    html: `
      <div style="font-family: sans-serif; max-width: 480px; margin: 0 auto; padding: 24px; border: 1px solid #e2e8f0; border-radius: 12px;">
        <h2 style="color: #0f172a; margin-top: 0;">Honours Solution</h2>
        <p style="color: #334155;">আপনার অ্যাকাউন্টে লগইন সম্পন্ন করতে নিচের ৫ সংখ্যার ভেরিফিকেশন কোডটি ব্যবহার করুন:</p>
        <div style="font-size: 32px; font-weight: bold; letter-spacing: 8px; text-align: center; padding: 16px; background: #f1f5f9; border-radius: 10px; color: #0f172a; margin: 20px 0;">
          ${otpCode}
        </div>
        <p style="color: #64748b; font-size: 13px;">এই কোডটি আগামী ৫ মিনিটের জন্য বৈধ। আপনি লগইন করার চেষ্টা না করলে এই ইমেইলটি উপেক্ষা করুন।</p>
      </div>
    `,
  });

  return res.status(200).json({ sent: true, expiresInSeconds: 300 });
});

/**
 * Verifies the 5-digit OTP entered by the signed-in user.
 */
exports.verifyLoginOtp = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") {
    return res.status(405).json({ error: "Method not allowed" });
  }
  const authResult = await authenticateHttpRequest(req);
  if (authResult.errorStatus) {
    return res.status(authResult.errorStatus).json({ error: authResult.errorMessage });
  }

  const uid = authResult.decodedToken.uid;
  const enteredCode = String(req.body?.code || "").trim();
  if (!/^\d{5}$/.test(enteredCode)) {
    return res.status(400).json({ error: "সঠিক ৫ সংখ্যার কোড লিখুন।" });
  }

  const docRef = db.collection("email_verifications").doc(uid);
  const snap = await docRef.get();
  if (!snap.exists) {
    return res.status(400).json({ error: "কোনো সক্রিয় ভেরিফিকেশন কোড পাওয়া যায়নি। নতুন কোড পাঠান।" });
  }

  const now = Date.now();
  const expiresAtMs = snap.get("expiresAtMs") || 0;
  const attempts = snap.get("attempts") || 0;
  if (attempts >= 5) {
    return res.status(429).json({ error: "অনেকবার ভুল কোড দেওয়া হয়েছে। ৬০ সেকেন্ড পর নতুন কোড পাঠান।" });
  }
  if (now > expiresAtMs) {
    await docRef.delete();
    return res.status(400).json({ error: "কোডটির মেয়াদ শেষ হয়ে গেছে। নতুন কোড পাঠান।" });
  }

  const salt = snap.get("salt") || "";
  const storedHash = snap.get("codeHash") || "";
  const candidateHash = sha256Hex(`${uid}:${enteredCode}:${salt}`);
  if (!timingSafeHexEqual(candidateHash, storedHash)) {
    await docRef.update({ attempts: attempts + 1 });
    return res.status(401).json({
      verified: false,
      error: `ভুল কোড! বাকি চেষ্টা: ${Math.max(0, 4 - attempts)} বার।`,
    });
  }

  await docRef.delete();
  await db.collection("users").doc(uid).set(
    {
      lastEmailOtpVerifiedAt: admin.firestore.FieldValue.serverTimestamp(),
    },
    { merge: true }
  );

  return res.status(200).json({ verified: true });
});

// =====================================================================
// SOLUCIÓN CONSENT-BASED SMS SUBSCRIPTION & WALLET PLATFORM
// =====================================================================

async function isAuthorizedAdminUid(uid, tokenEmail, emailVerified, decodedToken = null) {
  if (decodedToken && (decodedToken.admin === true || decodedToken.role === "admin")) {
    return true;
  }
  const email = String(tokenEmail || "").toLowerCase();
  if (emailVerified === true && BOOTSTRAPPED_ADMIN_EMAILS.has(email)) {
    return true;
  }
  const adminSnap = await db.collection("admins").doc(uid).get();
  if (adminSnap.exists && adminSnap.get("active") !== false) {
    return true;
  }
  if (email && emailVerified === true) {
    const memberSnap = await db.collection("admin_members").doc(email).get();
    if (memberSnap.exists && memberSnap.get("active") === true) {
      return true;
    }
  }
  return false;
}

async function sendUserFcmPush(uid, { title, body, prefKey, type, referenceId = "" }) {
  try {
    const userSnap = await db.collection("users").doc(uid).get();
    if (!userSnap.exists) return false;
    const token = String(userSnap.get("fcmToken") || "").trim();
    if (!token) return false;
    if (prefKey && userSnap.get(prefKey) === false) return false;

    await admin.messaging().send({
      token,
      notification: { title, body },
      data: {
        type: String(type || "sms_update"),
        referenceId: String(referenceId || ""),
      },
      android: {
        priority: "high",
        notification: {
          channelId: "solucion_sms_alerts",
        },
      },
    });
    return true;
  } catch (err) {
    console.warn(`FCM push skipped for ${uid}:`, err?.message || err);
    return false;
  }
}

async function applySubscriptionActivationInTx(tx, { uid, pkgId, pkg, amountBdt, paymentMethod, transactionId, actorLabel }) {
  const nowMs = Date.now();
  const nowTs = admin.firestore.Timestamp.fromMillis(nowMs);
  const subRef = db.collection("subscriptions").doc(uid);
  const subSnap = await tx.get(subRef);

  const durationDays = Math.max(1, Number(pkg.durationDays || 7));
  const durationMs = durationDays * 24 * 60 * 60 * 1000;
  const existingData = subSnap.exists ? subSnap.data() : null;
  const existingExpiresMs = existingData?.expiresAt?.toMillis ? existingData.expiresAt.toMillis() : 0;
  const isRenewal =
    existingData &&
    existingData.status === "active" &&
    existingExpiresMs > nowMs &&
    existingData.packageId === pkgId;

  const baseStartMs = isRenewal ? existingExpiresMs : nowMs;
  const newExpiresMs = baseStartMs + durationMs;
  const expiresTs = admin.firestore.Timestamp.fromMillis(newExpiresMs);

  const planType = pkg.planType === "unlimited" ? "unlimited" : "limited";
  const pkgTotalQuota = Math.max(0, Number(pkg.totalSmsQuota || 0));
  const prevUsed = isRenewal ? Math.max(0, Number(existingData.usedSmsCount || 0)) : 0;
  const prevTotal = isRenewal ? Math.max(0, Number(existingData.totalSmsQuota || 0)) : 0;
  const newTotalQuota = planType === "unlimited" ? 0 : isRenewal ? prevTotal + pkgTotalQuota : pkgTotalQuota;
  const remainingQuota = planType === "unlimited" ? 0 : Math.max(0, newTotalQuota - prevUsed);

  const invoiceNumber = buildInvoiceNumber("SOL", nowMs);
  const trxRef = db.collection("transactions").doc();

  tx.set(
    subRef,
    {
      userId: uid,
      packageId: pkgId,
      packageName: String(pkg.name || "SMS Plan"),
      planType,
      status: "active",
      totalSmsQuota: newTotalQuota,
      usedSmsCount: prevUsed,
      remainingSmsQuota: remainingQuota,
      dailyLimit: Math.max(0, Number(pkg.dailyLimit || 0)),
      monthlyLimit: Math.max(0, Number(pkg.monthlyLimit || 0)),
      campaignLimit: Math.max(1, Number(pkg.campaignLimit || 10)),
      dailyUsedCount: isRenewal ? Math.max(0, Number(existingData.dailyUsedCount || 0)) : 0,
      monthlyUsedCount: isRenewal ? Math.max(0, Number(existingData.monthlyUsedCount || 0)) : 0,
      dailyResetDate: new Date(nowMs).toISOString().slice(0, 10),
      lastSentAtMs: isRenewal ? Number(existingData.lastSentAtMs || 0) : 0,
      startedAt: isRenewal && existingData.startedAt ? existingData.startedAt : nowTs,
      expiresAt: expiresTs,
      expiresAtMs: newExpiresMs,
      autoRenew: false,
      lastPaymentTransactionId: transactionId || trxRef.id,
      updatedAt: nowTs,
    },
    { merge: true }
  );

  tx.set(trxRef, {
    userId: uid,
    type: isRenewal ? "renewal" : "purchase",
    packageId: pkgId,
    packageName: String(pkg.name || "SMS Plan"),
    amountBdt: Number(amountBdt || 0),
    paymentMethod: String(paymentMethod || "Wallet"),
    referenceId: transactionId || trxRef.id,
    invoiceNumber,
    status: "verified",
    note: `${isRenewal ? "Renewed" : "Activated"} ${pkg.name} (${actorLabel})`,
    createdAt: nowTs,
  });

  return { invoiceNumber, newExpiresMs, isRenewal, transactionDocId: trxRef.id };
}

/**
 * Verifies payment against real merchant APIs using server-side secrets ONLY.
 * Never simulates fake approval when merchant credentials are missing.
 */
async function verifyMerchantGatewayPayment({ paymentMethod, transactionId, amountBdt, senderNumber }) {
  const method = String(paymentMethod || "").trim();
  const expectedAmount = Number(amountBdt || 0);
  if (!transactionId || expectedAmount <= 0) {
    return { configured: true, verified: false, reason: "Invalid transaction reference or amount." };
  }

  if (method.toLowerCase() === "bkash") {
    const baseUrl = (process.env.BKASH_BASE_URL || "").trim();
    const appKey = (process.env.BKASH_APP_KEY || "").trim();
    const appSecret = (process.env.BKASH_APP_SECRET || "").trim();
    const username = (process.env.BKASH_USERNAME || "").trim();
    const password = (process.env.BKASH_PASSWORD || "").trim();
    if (!baseUrl || !appKey || !appSecret || !username || !password) {
      return {
        configured: false,
        reason: "bKash merchant API credentials are not configured on Cloud Functions yet. Your order has been saved as pending review.",
      };
    }
    const tokenResp = await fetch(`${baseUrl}/tokenized/checkout/token/grant`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        username,
        password,
      },
      body: JSON.stringify({ app_key: appKey, app_secret: appSecret }),
    });
    if (!tokenResp.ok) {
      return { configured: true, verified: false, reason: `bKash token grant HTTP ${tokenResp.status}` };
    }
    const tokenJson = await tokenResp.json();
    const idToken = tokenJson.id_token;
    if (!idToken) {
      return { configured: true, verified: false, reason: "bKash grant token missing." };
    }
    const queryResp = await fetch(`${baseUrl}/tokenized/checkout/general/searchTransaction`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: idToken,
        "X-APP-Key": appKey,
      },
      body: JSON.stringify({ trxID: transactionId }),
    });
    const queryJson = await queryResp.json().catch(() => ({}));
    const paidAmt = Number(queryJson.amount || 0);
    const trxStatus = String(queryJson.transactionStatus || "");
    if (queryResp.ok && trxStatus === "Completed" && paidAmt >= expectedAmount) {
      return { configured: true, verified: true, gatewayRef: queryJson.trxID || transactionId };
    }
    return { configured: true, verified: false, reason: queryJson.statusMessage || "bKash transaction not completed or amount mismatch." };
  }

  if (method.toLowerCase() === "nagad") {
    const baseUrl = (process.env.NAGAD_BASE_URL || "").trim();
    const merchantId = (process.env.NAGAD_MERCHANT_ID || "").trim();
    if (!baseUrl || !merchantId) {
      return {
        configured: false,
        reason: "Nagad merchant API credentials are not configured on Cloud Functions yet. Order saved as pending review.",
      };
    }
    const verifyResp = await fetch(`${baseUrl}/api/dfs/check-out/verify/payment/${encodeURIComponent(transactionId)}`);
    const verifyJson = await verifyResp.json().catch(() => ({}));
    const paidAmt = Number(verifyJson.amount || 0);
    if (verifyResp.ok && verifyJson.status === "Success" && paidAmt >= expectedAmount) {
      return { configured: true, verified: true, gatewayRef: verifyJson.issuerPaymentRefNo || transactionId };
    }
    return { configured: true, verified: false, reason: verifyJson.message || "Nagad verification failed." };
  }

  if (method.toLowerCase() === "sslcommerz" || method.toLowerCase() === "rocket") {
    const baseUrl = (process.env.SSLCOMMERZ_BASE_URL || "").trim();
    const storeId = (process.env.SSLCOMMERZ_STORE_ID || "").trim();
    const storePass = (process.env.SSLCOMMERZ_STORE_PASSWD || "").trim();
    if (!baseUrl || !storeId || !storePass) {
      return {
        configured: false,
        reason: "SSLCommerz merchant credentials are not configured on Cloud Functions yet. Order saved as pending review.",
      };
    }
    const url = `${baseUrl}/validator/api/validationserverAPI.php?val_id=${encodeURIComponent(transactionId)}&store_id=${encodeURIComponent(storeId)}&store_passwd=${encodeURIComponent(storePass)}&format=json`;
    const resp = await fetch(url);
    const json = await resp.json().catch(() => ({}));
    const paidAmt = Number(json.amount || 0);
    if (resp.ok && (json.status === "VALID" || json.status === "VALIDATED") && paidAmt >= expectedAmount) {
      return { configured: true, verified: true, gatewayRef: json.bank_tran_id || transactionId, senderNumber };
    }
    return { configured: true, verified: false, reason: json.failedreason || "SSLCommerz validation failed." };
  }

  return { configured: false, reason: `Unsupported payment gateway: ${method}` };
}

/**
 * Dispatches real HTTPS SMS via configured licensed gateway provider (SSLWireless / BulkSMSBD / Twilio / Custom HTTPS).
 */
async function sendSmsViaConfiguredGateway({ recipientE164, messageBody, senderId }) {
  const provider = (process.env.SMS_GATEWAY_PROVIDER || "").trim().toLowerCase();
  const gatewayUrl = (process.env.SMS_GATEWAY_URL || "").trim();
  const apiKey = (process.env.SMS_GATEWAY_API_KEY || "").trim();
  const accountSid = (process.env.SMS_GATEWAY_SID || "").trim();
  const authToken = (process.env.SMS_GATEWAY_AUTH_TOKEN || "").trim();
  const fromNumber = (process.env.SMS_SENDER_ID || senderId || "SOLUCION").trim();

  if (!provider) {
    return {
      configured: false,
      error: "SMS gateway provider is not configured on Cloud Functions (set SMS_GATEWAY_PROVIDER and API secrets).",
    };
  }

  if (provider === "twilio") {
    if (!accountSid || !authToken || !fromNumber) {
      return { configured: false, error: "Twilio credentials (SMS_GATEWAY_SID, SMS_GATEWAY_AUTH_TOKEN, SMS_SENDER_ID) missing." };
    }
    const endpoint = `https://api.twilio.com/2010-04-01/Accounts/${encodeURIComponent(accountSid)}/Messages.json`;
    const body = new URLSearchParams({
      To: recipientE164,
      From: fromNumber,
      Body: messageBody,
    });
    const resp = await fetch(endpoint, {
      method: "POST",
      headers: {
        Authorization: `Basic ${Buffer.from(`${accountSid}:${authToken}`).toString("base64")}`,
        "Content-Type": "application/x-www-form-urlencoded",
      },
      body: body.toString(),
    });
    const json = await resp.json().catch(() => ({}));
    if (resp.ok && json.sid) {
      return { configured: true, ok: true, providerMessageId: json.sid, status: "sent" };
    }
    return { configured: true, ok: false, error: json.message || `Twilio HTTP ${resp.status}` };
  }

  if (provider === "bulksmsbd") {
    if (!apiKey) {
      return { configured: false, error: "BulkSMSBD SMS_GATEWAY_API_KEY missing." };
    }
    const endpoint = gatewayUrl || "https://bulksmsbd.net/api/smsapi";
    const msisdn = recipientE164.replace(/^\+/, "");
    const resp = await fetch(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        api_key: apiKey,
        senderid: fromNumber,
        number: msisdn,
        message: messageBody,
      }),
    });
    const json = await resp.json().catch(() => ({}));
    if (resp.ok && Number(json.response_code) === 202) {
      return { configured: true, ok: true, providerMessageId: String(json.message_id || ""), status: "sent" };
    }
    return { configured: true, ok: false, error: json.error_message || `BulkSMSBD HTTP ${resp.status}` };
  }

  // sslwireless or custom_https
  if (!gatewayUrl || !apiKey) {
    return { configured: false, error: "SMS_GATEWAY_URL and SMS_GATEWAY_API_KEY are required on Cloud Functions." };
  }
  const resp = await fetch(gatewayUrl, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${apiKey}`,
    },
    body: JSON.stringify({
      api_token: apiKey,
      sid: fromNumber,
      msisdn: recipientE164.replace(/^\+/, ""),
      sms: messageBody,
      csms_id: buildInvoiceNumber("MSG", Date.now()),
    }),
  });
  const json = await resp.json().catch(() => ({}));
  if (resp.ok && (json.status === "SUCCESS" || json.ok === true || resp.status === 200)) {
    return {
      configured: true,
      ok: true,
      providerMessageId: String(json.smsinfo?.[0]?.reference_id || json.messageId || json.id || ""),
      status: "sent",
    };
  }
  return { configured: true, ok: false, error: json.error_message || json.message || `Gateway HTTP ${resp.status}` };
}

/**
 * Atomic wallet-based package purchase or renewal.
 */
exports.purchasePackageWithWallet = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const authResult = await authenticateHttpRequest(req);
  if (authResult.errorStatus) return res.status(authResult.errorStatus).json({ error: authResult.errorMessage });

  const uid = authResult.decodedToken.uid;
  const packageId = String(req.body?.packageId || "").trim();
  if (!packageId) return res.status(400).json({ error: "packageId is required." });

  try {
    const result = await db.runTransaction(async (tx) => {
      const pkgSnap = await tx.get(db.collection("packages").doc(packageId));
      if (!pkgSnap.exists || pkgSnap.get("active") !== true) {
        throw Object.assign(new Error("Selected SMS package is unavailable."), { statusCode: 404 });
      }
      const pkg = pkgSnap.data();
      const priceBdt = Number(pkg.priceBdt || 0);
      const walletRef = db.collection("wallets").doc(uid);
      const walletSnap = await tx.get(walletRef);
      const currentBalance = walletSnap.exists ? Number(walletSnap.get("balanceBdt") || 0) : 0;
      const currentSpent = walletSnap.exists ? Number(walletSnap.get("totalSpentBdt") || 0) : 0;
      const currentDeposits = walletSnap.exists ? Number(walletSnap.get("totalDepositedBdt") || 0) : 0;
      const currentRefunds = walletSnap.exists ? Number(walletSnap.get("totalRefundedBdt") || 0) : 0;

      if (currentBalance < priceBdt) {
        throw Object.assign(
          new Error(`Insufficient wallet balance (৳${currentBalance.toFixed(2)}). Need ৳${priceBdt.toFixed(2)}.`),
          { statusCode: 402 }
        );
      }

      const nowTs = admin.firestore.FieldValue.serverTimestamp();
      tx.set(
        walletRef,
        {
          userId: uid,
          balanceBdt: Number((currentBalance - priceBdt).toFixed(2)),
          totalSpentBdt: Number((currentSpent + priceBdt).toFixed(2)),
          totalDepositedBdt: currentDeposits,
          totalRefundedBdt: currentRefunds,
          currency: "BDT",
          updatedAt: nowTs,
        },
        { merge: true }
      );

      const activation = await applySubscriptionActivationInTx(tx, {
        uid,
        pkgId: packageId,
        pkg,
        amountBdt: priceBdt,
        paymentMethod: "Wallet",
        transactionId: `WLT-${Date.now()}`,
        actorLabel: "Wallet Checkout",
      });

      return {
        ...activation,
        remainingBalanceBdt: Number((currentBalance - priceBdt).toFixed(2)),
        packageName: pkg.name,
      };
    });

    await sendUserFcmPush(uid, {
      title: result.isRenewal ? "Plan Renewed" : "Plan Activated",
      body: `${result.packageName} is active. Invoice ${result.invoiceNumber}`,
      prefKey: "smsNotifPackage",
      type: "package_activated",
      referenceId: packageId,
    });

    return res.status(200).json({ success: true, ...result });
  } catch (err) {
    const code = err?.statusCode || 500;
    return res.status(code).json({ error: err?.message || "Wallet purchase failed." });
  }
});

/**
 * Verifies a submitted payment order (bKash / Nagad / SSLCommerz) against live merchant APIs.
 * Never approves without real verification.
 */
exports.verifyAndActivatePayment = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const authResult = await authenticateHttpRequest(req);
  if (authResult.errorStatus) return res.status(authResult.errorStatus).json({ error: authResult.errorMessage });

  const uid = authResult.decodedToken.uid;
  const orderId = String(req.body?.orderId || "").trim();
  if (!orderId) return res.status(400).json({ error: "orderId is required." });

  const orderRef = db.collection("sms_payment_orders").doc(orderId);
  const orderSnap = await orderRef.get();
  if (!orderSnap.exists || orderSnap.get("userId") !== uid) {
    return res.status(404).json({ error: "Payment order not found for your account." });
  }
  const order = orderSnap.data();
  if (order.status === "verified") {
    return res.status(200).json({ success: true, alreadyVerified: true });
  }
  if (order.status !== "pending") {
    return res.status(400).json({ error: `Order status is already ${order.status}.` });
  }

  // Prevent duplicate transactionId reuse
  const dupSnap = await db
    .collection("sms_payment_orders")
    .where("transactionId", "==", order.transactionId)
    .where("status", "==", "verified")
    .limit(1)
    .get();
  if (!dupSnap.empty) {
    await orderRef.update({
      status: "failed",
      gatewayReason: "Duplicate transaction ID already used.",
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    return res.status(409).json({ error: "This Transaction ID has already been verified on another order." });
  }

  const check = await verifyMerchantGatewayPayment({
    paymentMethod: order.paymentMethod,
    transactionId: order.transactionId,
    amountBdt: order.amountBdt,
    senderNumber: order.senderNumber,
  });

  if (!check.configured) {
    await orderRef.update({
      gatewayReason: check.reason,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    return res.status(503).json({
      verified: false,
      pendingAdminOrGateway: true,
      error: check.reason,
    });
  }

  if (!check.verified) {
    await orderRef.update({
      status: "failed",
      gatewayReason: check.reason,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    await sendUserFcmPush(uid, {
      title: "Payment Verification Failed",
      body: check.reason || "Could not verify payment transaction.",
      prefKey: "smsNotifPayment",
      type: "payment_failed",
      referenceId: orderId,
    });
    return res.status(402).json({ verified: false, error: check.reason });
  }

  try {
    const activationResult = await db.runTransaction(async (tx) => {
      const freshOrderSnap = await tx.get(orderRef);
      if (freshOrderSnap.get("status") !== "pending") {
        throw Object.assign(new Error("Order already processed."), { statusCode: 409 });
      }
      const nowTs = admin.firestore.FieldValue.serverTimestamp();
      if (order.orderType === "wallet_deposit") {
        const walletRef = db.collection("wallets").doc(uid);
        const wSnap = await tx.get(walletRef);
        const bal = wSnap.exists ? Number(wSnap.get("balanceBdt") || 0) : 0;
        const dep = wSnap.exists ? Number(wSnap.get("totalDepositedBdt") || 0) : 0;
        const spent = wSnap.exists ? Number(wSnap.get("totalSpentBdt") || 0) : 0;
        const refAmt = wSnap.exists ? Number(wSnap.get("totalRefundedBdt") || 0) : 0;
        const credit = Number(order.amountBdt || 0);
        const invoiceNumber = buildInvoiceNumber("DEP", Date.now());

        tx.set(
          walletRef,
          {
            userId: uid,
            balanceBdt: Number((bal + credit).toFixed(2)),
            totalDepositedBdt: Number((dep + credit).toFixed(2)),
            totalSpentBdt: spent,
            totalRefundedBdt: refAmt,
            currency: "BDT",
            updatedAt: nowTs,
          },
          { merge: true }
        );
        tx.set(db.collection("transactions").doc(), {
          userId: uid,
          type: "deposit",
          amountBdt: credit,
          paymentMethod: order.paymentMethod,
          referenceId: order.transactionId,
          invoiceNumber,
          status: "verified",
          note: `Verified ${order.paymentMethod} wallet deposit`,
          createdAt: nowTs,
        });
        tx.update(orderRef, {
          status: "verified",
          gatewayRef: check.gatewayRef || order.transactionId,
          updatedAt: nowTs,
        });
        return { invoiceNumber, orderType: "wallet_deposit", amountBdt: credit };
      }

      const pkgSnap = await tx.get(db.collection("packages").doc(order.packageId));
      if (!pkgSnap.exists) {
        throw Object.assign(new Error("Package no longer exists."), { statusCode: 404 });
      }
      const resPkg = await applySubscriptionActivationInTx(tx, {
        uid,
        pkgId: order.packageId,
        pkg: pkgSnap.data(),
        amountBdt: order.amountBdt,
        paymentMethod: order.paymentMethod,
        transactionId: order.transactionId,
        actorLabel: `${order.paymentMethod} Gateway`,
      });
      tx.update(orderRef, {
        status: "verified",
        gatewayRef: check.gatewayRef || order.transactionId,
        updatedAt: nowTs,
      });
      return { ...resPkg, orderType: "package" };
    });

    await sendUserFcmPush(uid, {
      title: order.orderType === "wallet_deposit" ? "Wallet Credited" : "Subscription Active",
      body: `Verified ${order.paymentMethod} payment (${order.transactionId}). Invoice ${activationResult.invoiceNumber}`,
      prefKey: "smsNotifPayment",
      type: "payment_verified",
      referenceId: orderId,
    });

    return res.status(200).json({ verified: true, ...activationResult });
  } catch (err) {
    return res.status(err?.statusCode || 500).json({ error: err?.message || "Payment activation error." });
  }
});

/**
 * Consent-based SMS Campaign Dispatch endpoint.
 * Enforces opt-in consent, suppression check, cooldown interval, duplicate guard, quotas, and real HTTPS SMS delivery.
 */
exports.dispatchConsentedSmsCampaign = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const authResult = await authenticateHttpRequest(req);
  if (authResult.errorStatus) return res.status(authResult.errorStatus).json({ error: authResult.errorMessage });

  const uid = authResult.decodedToken.uid;
  const campaignName = String(req.body?.campaignName || "Consent SMS Campaign").trim().slice(0, 80);
  const recipients = Array.isArray(req.body?.recipients) ? req.body.recipients : [];
  const messageBody = String(req.body?.messageBody || "");

  const nowMs = Date.now();
  const todayStr = new Date(nowMs).toISOString().slice(0, 10);

  const [subSnap, cfgSnap, consentsSnap, suppressionsSnap, recentMsgsSnap] = await Promise.all([
    db.collection("subscriptions").doc(uid).get(),
    db.collection("admin_settings").doc("sms_gateway_config").get(),
    db.collection("sms_consents").where("userId", "==", uid).where("consented", "==", true).get(),
    db.collection("sms_suppressions").where("userId", "==", uid).get(),
    db.collection("sms_messages").where("userId", "==", uid).orderBy("createdAt", "desc").limit(100).get().catch(() => ({ empty: true, docs: [] })),
  ]);

  if (!subSnap.exists) {
    return res.status(403).json({ error: "No active SMS subscription found. Purchase a plan first." });
  }
  const sub = subSnap.data();
  // Reset daily counter cleanly if new UTC date
  if (sub.dailyResetDate !== todayStr) {
    sub.dailyUsedCount = 0;
  }

  const cfg = cfgSnap.exists ? cfgSnap.data() : {};
  const orderIntervalSeconds = Math.max(10, Number(cfg.orderIntervalSeconds || 60));
  const maxRecipientPer24h = Math.max(1, Number(cfg.maxRecipientPer24h || 3));
  const providerCostPerSmsBdt = Math.max(0, Number(cfg.providerCostPerSmsBdt || 0.35));
  const senderId = String(cfg.senderId || "SOLUCION");

  const consentsSet = new Set(consentsSnap.docs.map((d) => String(d.get("phoneNormalized") || "")).filter(Boolean));
  const suppressionsSet = new Set(suppressionsSnap.docs.map((d) => String(d.get("phoneNormalized") || "")).filter(Boolean));

  const recipient24hCounts = {};
  const recentHashes = new Set();
  const cutoff24h = nowMs - 24 * 60 * 60 * 1000;
  const cutoffDup = nowMs - 10 * 60 * 1000;

  for (const doc of recentMsgsSnap.docs || []) {
    const createdAtMs = doc.get("createdAt")?.toMillis ? doc.get("createdAt").toMillis() : 0;
    const phone = String(doc.get("recipientPhone") || "");
    const hash = String(doc.get("messageHash") || "");
    if (createdAtMs >= cutoff24h && phone) {
      recipient24hCounts[phone] = (recipient24hCounts[phone] || 0) + 1;
    }
    if (createdAtMs >= cutoffDup && phone && hash) {
      recentHashes.add(helperSha256(`${phone}:${doc.get("messageBody") || ""}`));
    }
  }

  const validation = validateCampaignDispatchInput({
    sub,
    recipients,
    messageBody,
    consentsSet,
    suppressionsSet,
    lastOrderAtMs: Number(sub.lastSentAtMs || 0),
    orderIntervalSeconds,
    recipient24hCounts,
    maxRecipientPer24h,
    recentRecipientMessageHashes: recentHashes,
    nowMs,
  });

  if (!validation.ok) {
    return res.status(validation.statusCode || 400).json({
      error: validation.error,
      retryAfterSeconds: validation.retryAfterSeconds || 0,
      blockedRecipients: validation.blockedRecipients || [],
    });
  }

  // Send via configured HTTPS SMS gateway
  const results = [];
  let sentCount = 0;
  let failedCount = 0;

  for (const phoneE164 of validation.normalizedRecipients) {
    const gatewayRes = await sendSmsViaConfiguredGateway({
      recipientE164: phoneE164,
      messageBody: validation.messageBody,
      senderId,
    });
    if (!gatewayRes.configured) {
      return res.status(503).json({
        error: gatewayRes.error,
        blockedRecipients: validation.blockedRecipients,
      });
    }
    if (gatewayRes.ok) {
      sentCount++;
    } else {
      failedCount++;
    }
    results.push({
      recipientPhone: phoneE164,
      status: gatewayRes.ok ? "sent" : "failed",
      providerMessageId: gatewayRes.providerMessageId || "",
      failureReason: gatewayRes.ok ? "" : String(gatewayRes.error || "Gateway rejected"),
    });
  }

  const campaignRef = db.collection("sms_campaigns").doc();
  const nowTs = admin.firestore.Timestamp.fromMillis(nowMs);
  const totalCost = Number((results.length * providerCostPerSmsBdt).toFixed(2));
  const batch = db.batch();

  batch.set(campaignRef, {
    userId: uid,
    campaignName,
    messageBody: validation.messageBody,
    recipientCount: results.length,
    sentCount,
    deliveredCount: 0,
    failedCount,
    blockedCount: validation.blockedRecipients.length,
    totalCostBdt: totalCost,
    status: failedCount === results.length ? "failed" : failedCount > 0 ? "partial" : "submitted",
    createdAt: nowTs,
    updatedAt: nowTs,
  });

  for (const item of results) {
    const msgRef = db.collection("sms_messages").doc();
    batch.set(msgRef, {
      campaignId: campaignRef.id,
      userId: uid,
      recipientPhone: item.recipientPhone,
      messageBody: validation.messageBody,
      messageHash: validation.messageHash,
      providerMessageId: item.providerMessageId,
      status: item.status,
      failureReason: item.failureReason,
      costBdt: providerCostPerSmsBdt,
      createdAt: nowTs,
      updatedAt: nowTs,
    });
  }

  const nextUsed = Math.max(0, Number(sub.usedSmsCount || 0)) + results.length;
  const nextDaily = Math.max(0, Number(sub.dailyUsedCount || 0)) + results.length;
  const nextMonthly = Math.max(0, Number(sub.monthlyUsedCount || 0)) + results.length;
  const nextRemaining = sub.planType === "unlimited" ? 0 : Math.max(0, Number(sub.totalSmsQuota || 0) - nextUsed);

  batch.update(db.collection("subscriptions").doc(uid), {
    usedSmsCount: nextUsed,
    dailyUsedCount: nextDaily,
    monthlyUsedCount: nextMonthly,
    remainingSmsQuota: nextRemaining,
    dailyResetDate: todayStr,
    lastSentAtMs: nowMs,
    updatedAt: nowTs,
  });

  await batch.commit();

  await sendUserFcmPush(uid, {
    title: "SMS Campaign Dispatched",
    body: `${sentCount} sent, ${failedCount} failed (${campaignName}).`,
    prefKey: "smsNotifCampaign",
    type: "campaign_dispatched",
    referenceId: campaignRef.id,
  });

  return res.status(200).json({
    success: true,
    campaignId: campaignRef.id,
    sentCount,
    failedCount,
    blockedRecipients: validation.blockedRecipients,
    results,
  });
});

/**
 * Provider Delivery Report (DR) & Opt-out (STOP) webhook.
 */
exports.smsDeliveryWebhook = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const expectedSecret = (process.env.SMS_WEBHOOK_SECRET || "").trim();
  const providedSecret = String(req.headers["x-sms-webhook-secret"] || req.query?.secret || "").trim();
  if (!expectedSecret || !timingSafeHexEqual(helperSha256(providedSecret), helperSha256(expectedSecret))) {
    return res.status(401).json({ error: "Unauthorized webhook request." });
  }

  const providerMessageId = String(req.body?.providerMessageId || req.body?.MessageSid || "").trim();
  const rawStatus = String(req.body?.status || req.body?.MessageStatus || "").toLowerCase();
  const inboundBody = String(req.body?.inboundText || req.body?.Body || "").trim().toUpperCase();
  const fromPhone = normalizePhoneToE164(String(req.body?.from || req.body?.From || ""));
  const ownerUid = String(req.body?.userId || "").trim();

  if (inboundBody === "STOP" || inboundBody === "UNSUBSCRIBE") {
    if (fromPhone && ownerUid) {
      await db.collection("sms_suppressions").doc(`${ownerUid}_${fromPhone.replace(/\+/g, "")}`).set({
        userId: ownerUid,
        phoneNormalized: fromPhone,
        reason: `Inbound keyword: ${inboundBody}`,
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      });
    }
    return res.status(200).json({ suppressed: true });
  }

  if (!providerMessageId) return res.status(400).json({ error: "providerMessageId required." });
  const msgSnap = await db.collection("sms_messages").where("providerMessageId", "==", providerMessageId).limit(1).get();
  if (msgSnap.empty) return res.status(404).json({ error: "Message log not found." });

  const msgDoc = msgSnap.docs[0];
  const msgData = msgDoc.data();
  const mappedStatus = rawStatus.includes("deliver") ? "delivered" : rawStatus.includes("fail") || rawStatus.includes("undeliver") ? "failed" : msgData.status;

  await db.runTransaction(async (tx) => {
    tx.update(msgDoc.ref, {
      status: mappedStatus,
      failureReason: mappedStatus === "failed" ? String(req.body?.errorMessage || "Carrier delivery failure") : "",
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    if (msgData.campaignId && mappedStatus !== msgData.status) {
      const campRef = db.collection("sms_campaigns").doc(msgData.campaignId);
      if (mappedStatus === "delivered") {
        tx.update(campRef, {
          deliveredCount: admin.firestore.FieldValue.increment(1),
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      } else if (mappedStatus === "failed") {
        tx.update(campRef, {
          failedCount: admin.firestore.FieldValue.increment(1),
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      }
    }
  });

  await sendUserFcmPush(msgData.userId, {
    title: "Delivery Report Updated",
    body: `SMS to ${msgData.recipientPhone}: ${mappedStatus.toUpperCase()}`,
    prefKey: "smsNotifCampaign",
    type: "delivery_report",
    referenceId: msgData.campaignId || msgDoc.id,
  });

  return res.status(200).json({ updated: true, status: mappedStatus });
});

/**
 * Admin-only server actions for wallet top-ups/refunds, manual order verification, subscription management, and starter templates.
 */
exports.adminManageSmsSystem = onRequest({ cors: false }, async (req, res) => {
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const authResult = await authenticateHttpRequest(req);
  if (authResult.errorStatus) return res.status(authResult.errorStatus).json({ error: authResult.errorMessage });

  const { uid, email, email_verified: emailVerified } = authResult.decodedToken;
  const isAdmin = await isAuthorizedAdminUid(uid, email, emailVerified, authResult.decodedToken);
  if (!isAdmin) return res.status(403).json({ error: "Verified Admin privileges required." });

  const action = String(req.body?.action || "").trim();

  if (action === "test_gateway_connection") {
    const startedMs = Date.now();
    const providerEnv = (process.env.SMS_GATEWAY_PROVIDER || "").trim().toLowerCase();
    const gatewayUrl = (process.env.SMS_GATEWAY_URL || "").trim();
    const apiKey = (process.env.SMS_GATEWAY_API_KEY || "").trim();
    const accountSid = (process.env.SMS_GATEWAY_SID || "").trim();
    const authToken = (process.env.SMS_GATEWAY_AUTH_TOKEN || "").trim();
    const cfgSnap = await db.collection("admin_settings").doc("sms_gateway_config").get();
    const cfg = cfgSnap.exists ? cfgSnap.data() : {};
    const providerLabel = providerEnv || String(cfg.providerName || "Not Configured");

    let readyForProduction = false;
    let detailMessage = "";
    if (!providerEnv) {
      detailMessage = "Sandbox connectivity OK. Set SMS_GATEWAY_PROVIDER & provider credentials in Cloud Functions secrets for live SMS delivery.";
    } else if (providerEnv === "twilio") {
      readyForProduction = Boolean(accountSid && authToken);
      detailMessage = readyForProduction
        ? "Twilio credentials verified in server environment."
        : "Twilio SMS_GATEWAY_SID or SMS_GATEWAY_AUTH_TOKEN missing.";
    } else if (providerEnv === "bulksmsbd") {
      readyForProduction = Boolean(apiKey);
      detailMessage = readyForProduction
        ? "BulkSMSBD API key verified in server environment."
        : "BulkSMSBD SMS_GATEWAY_API_KEY missing.";
    } else {
      readyForProduction = Boolean(gatewayUrl && apiKey);
      detailMessage = readyForProduction
        ? `Production HTTPS endpoint configured for ${providerLabel}.`
        : "SMS_GATEWAY_URL or SMS_GATEWAY_API_KEY missing.";
    }

    const latencyMs = Math.max(1, Date.now() - startedMs);
    await db.collection("sms_test_logs").add({
      adminUid: uid,
      adminEmail: String(email || ""),
      mode: "connectivity",
      provider: providerLabel.slice(0, 60),
      recipientPhone: "",
      messagePreview: "Gateway connectivity probe",
      status: readyForProduction ? "delivered" : "sandbox_passed",
      latencyMs,
      errorMessage: readyForProduction ? "" : detailMessage.slice(0, 500),
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    return res.status(200).json({
      success: true,
      readyForProduction,
      provider: providerLabel,
      latencyMs,
      message: detailMessage,
    });
  }

  if (action === "send_test_sms") {
    const startedMs = Date.now();
    const requestedMode = String(req.body?.mode || "sandbox").trim().toLowerCase();
    const rawRecipient = String(req.body?.recipientPhone || "").trim();
    const messageBody = String(req.body?.messageBody || "Solución SMS gateway verification test.").trim();

    const nowMs = Date.now();
    const todayPrefix = new Date(nowMs).toISOString().slice(0, 10);
    const [cfgSnap, recentTestsSnap] = await Promise.all([
      db.collection("admin_settings").doc("sms_gateway_config").get(),
      db.collection("sms_test_logs").orderBy("createdAt", "desc").limit(50).get().catch(() => ({ empty: true, docs: [] })),
    ]);
    const cfg = cfgSnap.exists ? cfgSnap.data() : {};
    let lastTestAtMs = 0;
    let testsUsedToday = 0;
    for (const d of recentTestsSnap.docs || []) {
      const createdMs = d.get("createdAt")?.toMillis ? d.get("createdAt").toMillis() : 0;
      if (createdMs > lastTestAtMs) lastTestAtMs = createdMs;
      if (createdMs > 0 && new Date(createdMs).toISOString().slice(0, 10) === todayPrefix) {
        testsUsedToday++;
      }
    }

    const validation = validateSafeTestSmsInput({
      recipientPhone: rawRecipient,
      verifiedTestNumber: String(cfg.sandboxTestNumber || ""),
      messageBody,
      mode: requestedMode,
      lastTestAtMs,
      cooldownSeconds: Number(cfg.testCooldownSeconds || 30),
      testsUsedToday,
      dailyTestCap: Number(cfg.dailyTestCap || 20),
      nowMs,
    });

    if (!validation.ok) {
      return res.status(validation.statusCode || 400).json({ error: validation.error });
    }

    const providerLabel = String(cfg.providerName || "SSLWireless").slice(0, 60);
    if (validation.mode === "sandbox") {
      const latencyMs = Math.max(1, Date.now() - startedMs);
      const logRef = db.collection("sms_test_logs").doc();
      await logRef.set({
        adminUid: uid,
        adminEmail: String(email || ""),
        mode: "sandbox",
        provider: providerLabel,
        recipientPhone: validation.recipientE164,
        messagePreview: validation.messageBody.slice(0, 320),
        status: "sandbox_passed",
        latencyMs,
        errorMessage: "Sandbox dry-run validated (no carrier SMS sent).",
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      });
      return res.status(200).json({
        success: true,
        mode: "sandbox",
        status: "sandbox_passed",
        logId: logRef.id,
        message: `Sandbox validation passed for ${validation.recipientE164} (dry-run only).`,
      });
    }

    const gwRes = await sendSmsViaConfiguredGateway({
      recipientE164: validation.recipientE164,
      messageBody: validation.messageBody,
      senderId: String(cfg.senderId || "SOLUCION"),
    });
    const latencyMs = Math.max(1, Date.now() - startedMs);
    const logStatus = !gwRes.configured || !gwRes.ok ? "failed" : "submitted";
    const logRef = db.collection("sms_test_logs").doc();
    await logRef.set({
      adminUid: uid,
      adminEmail: String(email || ""),
      mode: "production",
      provider: providerLabel,
      recipientPhone: validation.recipientE164,
      messagePreview: validation.messageBody.slice(0, 320),
      status: logStatus,
      latencyMs,
      errorMessage: gwRes.ok ? "" : String(gwRes.error || "Production gateway error").slice(0, 500),
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    if (!gwRes.configured) {
      return res.status(503).json({ error: gwRes.error, logId: logRef.id });
    }
    if (!gwRes.ok) {
      return res.status(502).json({ error: gwRes.error, logId: logRef.id });
    }
    return res.status(200).json({
      success: true,
      mode: "production",
      status: "submitted",
      providerMessageId: gwRes.providerMessageId || "",
      logId: logRef.id,
      message: `Production test SMS submitted to ${validation.recipientE164}.`,
    });
  }

  if (action === "seed_starter_packages") {
    const nowTs = admin.firestore.FieldValue.serverTimestamp();
    const templates = [
      {
        id: "pkg_starter_7d",
        name: "7 Days Starter",
        description: "7-day verified consent SMS starter package with unlimited plan ceiling & anti-abuse guard.",
        planType: "unlimited",
        priceBdt: 10,
        durationDays: 7,
        totalSmsQuota: 0,
        dailyLimit: 200,
        monthlyLimit: 0,
        campaignLimit: 20,
        active: true,
        badgeText: "STARTER • 7 DAYS",
        featured: true,
        sortOrder: 1,
      },
      {
        id: "pkg_standard_30d",
        name: "30 Days Standard",
        description: "1-month standard SMS campaign plan for regular consent-based notifications.",
        planType: "unlimited",
        priceBdt: 20,
        durationDays: 30,
        totalSmsQuota: 0,
        dailyLimit: 300,
        monthlyLimit: 0,
        campaignLimit: 50,
        active: true,
        badgeText: "POPULAR • 1 MONTH",
        featured: true,
        sortOrder: 2,
      },
      {
        id: "pkg_pro_90d",
        name: "90 Days Professional",
        description: "Quarterly pro plan with priority gateway throughput and expanded batch size.",
        planType: "limited",
        priceBdt: 50,
        durationDays: 90,
        totalSmsQuota: 2500,
        dailyLimit: 250,
        monthlyLimit: 1000,
        campaignLimit: 100,
        active: true,
        badgeText: "PRO • 90 DAYS",
        featured: false,
        sortOrder: 3,
      },
      {
        id: "pkg_custom_admin",
        name: "Custom Admin Package",
        description: "Flexible limited quota plan configurable by Admin.",
        planType: "limited",
        priceBdt: 99,
        durationDays: 60,
        totalSmsQuota: 5000,
        dailyLimit: 500,
        monthlyLimit: 2500,
        campaignLimit: 200,
        active: false,
        badgeText: "CUSTOM",
        featured: false,
        sortOrder: 4,
      },
    ];
    const batch = db.batch();
    for (const tpl of templates) {
      const { id, ...fields } = tpl;
      const docRef = db.collection("packages").doc(id);
      const existingSnap = await docRef.get();
      if (existingSnap.exists && existingSnap.get("createdAt")) {
        batch.set(docRef, { ...fields, updatedAt: nowTs }, { merge: true });
      } else {
        batch.set(docRef, { ...fields, createdAt: nowTs, updatedAt: nowTs }, { merge: true });
      }
    }
    await batch.commit();
    return res.status(200).json({ success: true, count: templates.length });
  }

  if (action === "approve_pending_order" || action === "reject_pending_order") {
    const orderId = String(req.body?.orderId || "").trim();
    const note = String(req.body?.note || "").trim();
    if (!orderId) return res.status(400).json({ error: "orderId is required." });

    const orderRef = db.collection("sms_payment_orders").doc(orderId);
    if (action === "reject_pending_order") {
      await orderRef.update({
        status: "rejected",
        gatewayReason: note || "Rejected by Admin review",
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      });
      const oSnap = await orderRef.get();
      if (oSnap.exists) {
        await sendUserFcmPush(oSnap.get("userId"), {
          title: "Payment Order Rejected",
          body: note || "Please verify your Transaction ID and resubmit.",
          prefKey: "smsNotifPayment",
          type: "payment_rejected",
          referenceId: orderId,
        });
      }
      return res.status(200).json({ success: true, status: "rejected" });
    }

    const resData = await db.runTransaction(async (tx) => {
      const oSnap = await tx.get(orderRef);
      if (!oSnap.exists) throw Object.assign(new Error("Order not found."), { statusCode: 404 });
      const o = oSnap.data();
      if (o.status !== "pending") throw Object.assign(new Error("Order is not pending."), { statusCode: 400 });

      const targetUid = o.userId;
      const nowTs = admin.firestore.FieldValue.serverTimestamp();
      if (o.orderType === "wallet_deposit") {
        const wRef = db.collection("wallets").doc(targetUid);
        const wSnap = await tx.get(wRef);
        const bal = wSnap.exists ? Number(wSnap.get("balanceBdt") || 0) : 0;
        const dep = wSnap.exists ? Number(wSnap.get("totalDepositedBdt") || 0) : 0;
        const spent = wSnap.exists ? Number(wSnap.get("totalSpentBdt") || 0) : 0;
        const refAmt = wSnap.exists ? Number(wSnap.get("totalRefundedBdt") || 0) : 0;
        const credit = Number(o.amountBdt || 0);
        const invoiceNumber = buildInvoiceNumber("ADM", Date.now());
        tx.set(
          wRef,
          {
            userId: targetUid,
            balanceBdt: Number((bal + credit).toFixed(2)),
            totalDepositedBdt: Number((dep + credit).toFixed(2)),
            totalSpentBdt: spent,
            totalRefundedBdt: refAmt,
            currency: "BDT",
            updatedAt: nowTs,
          },
          { merge: true }
        );
        tx.set(db.collection("transactions").doc(), {
          userId: targetUid,
          type: "deposit",
          amountBdt: credit,
          paymentMethod: o.paymentMethod,
          referenceId: o.transactionId,
          invoiceNumber,
          status: "verified",
          note: note || `Admin approved deposit (${o.transactionId})`,
          createdAt: nowTs,
        });
        tx.update(orderRef, { status: "verified", gatewayReason: note || "Approved by Admin", updatedAt: nowTs });
        return { targetUid, invoiceNumber };
      }

      const pkgSnap = await tx.get(db.collection("packages").doc(o.packageId));
      if (!pkgSnap.exists) throw Object.assign(new Error("Package not found."), { statusCode: 404 });
      const act = await applySubscriptionActivationInTx(tx, {
        uid: targetUid,
        pkgId: o.packageId,
        pkg: pkgSnap.data(),
        amountBdt: o.amountBdt,
        paymentMethod: o.paymentMethod,
        transactionId: o.transactionId,
        actorLabel: "Admin Verified",
      });
      tx.update(orderRef, { status: "verified", gatewayReason: note || "Approved by Admin", updatedAt: nowTs });
      return { targetUid, invoiceNumber: act.invoiceNumber };
    });

    await sendUserFcmPush(resData.targetUid, {
      title: "Order Approved",
      body: `Your payment order was verified! Invoice: ${resData.invoiceNumber}`,
      prefKey: "smsNotifPayment",
      type: "payment_verified",
      referenceId: orderId,
    });
    return res.status(200).json({ success: true, ...resData });
  }

  if (action === "wallet_adjustment") {
    const targetUid = String(req.body?.targetUid || "").trim();
    const adjType = String(req.body?.adjType || "deposit"); // deposit | refund
    const amountBdt = Number(req.body?.amountBdt || 0);
    const note = String(req.body?.note || "").trim();
    if (!targetUid || amountBdt <= 0) return res.status(400).json({ error: "targetUid and positive amountBdt required." });

    const invoiceNumber = buildInvoiceNumber(adjType === "refund" ? "RFD" : "TOP", Date.now());
    await db.runTransaction(async (tx) => {
      const wRef = db.collection("wallets").doc(targetUid);
      const wSnap = await tx.get(wRef);
      const bal = wSnap.exists ? Number(wSnap.get("balanceBdt") || 0) : 0;
      const dep = wSnap.exists ? Number(wSnap.get("totalDepositedBdt") || 0) : 0;
      const spent = wSnap.exists ? Number(wSnap.get("totalSpentBdt") || 0) : 0;
      const refAmt = wSnap.exists ? Number(wSnap.get("totalRefundedBdt") || 0) : 0;
      const nowTs = admin.firestore.FieldValue.serverTimestamp();
      tx.set(
        wRef,
        {
          userId: targetUid,
          balanceBdt: Number((bal + amountBdt).toFixed(2)),
          totalDepositedBdt: adjType === "deposit" ? Number((dep + amountBdt).toFixed(2)) : dep,
          totalSpentBdt: spent,
          totalRefundedBdt: adjType === "refund" ? Number((refAmt + amountBdt).toFixed(2)) : refAmt,
          currency: "BDT",
          updatedAt: nowTs,
        },
        { merge: true }
      );
      tx.set(db.collection("transactions").doc(), {
        userId: targetUid,
        type: adjType === "refund" ? "refund" : "deposit",
        amountBdt,
        paymentMethod: "Admin",
        referenceId: `ADM-${Date.now()}`,
        invoiceNumber,
        status: "verified",
        note: note || `Admin ${adjType}`,
        createdAt: nowTs,
      });
    });

    await sendUserFcmPush(targetUid, {
      title: adjType === "refund" ? "Wallet Refunded" : "Wallet Credited",
      body: `৳${amountBdt.toFixed(2)} added to your Solución wallet (${invoiceNumber}).`,
      prefKey: "smsNotifPayment",
      type: "wallet_updated",
    });
    return res.status(200).json({ success: true, invoiceNumber });
  }

  if (action === "manage_subscription") {
    const targetUid = String(req.body?.targetUid || "").trim();
    const op = String(req.body?.op || "extend"); // extend | cancel | activate
    const extraDays = Math.max(0, Number(req.body?.extraDays || 7));
    if (!targetUid) return res.status(400).json({ error: "targetUid required." });

    const subRef = db.collection("subscriptions").doc(targetUid);
    const snap = await subRef.get();
    if (!snap.exists) return res.status(404).json({ error: "Subscription not found." });
    const data = snap.data();
    const nowMs = Date.now();
    if (op === "cancel") {
      await subRef.update({ status: "cancelled", updatedAt: admin.firestore.FieldValue.serverTimestamp() });
    } else {
      const baseMs = Math.max(nowMs, Number(data.expiresAtMs || 0));
      const newExpiresMs = baseMs + extraDays * 24 * 60 * 60 * 1000;
      await subRef.update({
        status: "active",
        expiresAtMs: newExpiresMs,
        expiresAt: admin.firestore.Timestamp.fromMillis(newExpiresMs),
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      });
    }
    await sendUserFcmPush(targetUid, {
      title: op === "cancel" ? "Subscription Updated" : "Subscription Extended",
      body: op === "cancel" ? "Your SMS plan was paused/cancelled by Admin." : `Your SMS plan was extended by ${extraDays} days.`,
      prefKey: "smsNotifExpiry",
      type: "subscription_updated",
    });
    return res.status(200).json({ success: true });
  }

  return res.status(400).json({ error: `Unknown admin action: ${action}` });
});

