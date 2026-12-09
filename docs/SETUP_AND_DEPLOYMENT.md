# Solución — Setup, Security & Release Deployment Guide

**App Name:** Solución (Tagline: *One App. Unlimited Intelligence.*)  
**Official Website:** `https://honourssolution.com`  
**GitHub Releases:** `https://github.com/xadi90/Honours-1/releases`  
**Developer:** Xadi Ahmed (`01878864913` | `xadiahmed23@gmail.com`)  
**Firebase Project:** `gen-lang-client-0015527715`  
**Firestore Named Database:** `ai-studio-android-honourss-67c8ea60-541f-40e2-8b7c-2bec1a85c0e0`  
**Application ID:** `com.aistudio.honourssolution.kqxmzn`

---

## 1. Firebase Console & Firestore Setup

1. **Authentication:** Enable Google Sign-In in Firebase Console (`Authentication -> Sign-in method -> Google`).
2. **Firestore Security Rules:** Deploy `/firestore.rules` (enforcing zero-trust owner isolation on `/users/{uid}/**`, `/users/{uid}/learning_progress/**`, and strict admin checks on `app_settings/**`):
   ```bash
   firebase deploy --only firestore:rules
   ```
3. **Firebase App Check:**
   - Enable App Check in Firebase Console for Android package `com.aistudio.honourssolution.kqxmzn` using **Play Integrity** (for production Play Store / signed APKs) or **reCAPTCHA Enterprise**.
   - For local/debug testing, register your debug token printed in Logcat under **App Check -> Apps -> Manage debug tokens** (or configure `FIREBASE_APPCHECK_DEBUG_TOKEN` via the AI Studio Secrets panel — never commit debug tokens to Git).
4. **Mother Admins & PIN Initialization:**
   - Sign in with an authorized Mother Admin account (`xadiahmed7@gmail.com` or `xadiahmed23@gmail.com`).
   - Open **Admin Panel**, initialize the backend PIN (`app_settings/admin_security` PBKDF2-salted hash — never hardcoded in APK).
5. **AI & Model Catalog:**
   - Remote defaults and optional Admin HTTPS AI Gateway settings are stored in `app_settings/ai_config`.
   - Note: Without a configured Admin HTTPS gateway URL, only real Firebase AI Logic (`Gemini`) models are active.

---

## 2. Cloud Functions Deployment (`/functions`)

To enable server-side Admin verification, optional 5-digit Email Login OTP (`sendLoginOtp`, `verifyLoginOtp`), verified SMS Package payments (`verifyAndActivatePayment`, `purchasePackageWithWallet`), consented SMS dispatch (`dispatchConsentedSmsCampaign`, `smsDeliveryWebhook`), and FCM alerts (`sendUserFcmPush`):

```bash
cd functions
npm install
# Configure secrets in functions/.env or Firebase Secrets (never commit real keys):
# SMTP_HOST, SMTP_PORT, SMTP_USER, SMTP_PASS, SMTP_FROM
# SMS_GATEWAY_PROVIDER (twilio | bulksmsbd | sslwireless | custom)
# SMS_GATEWAY_URL, SMS_GATEWAY_API_KEY, SMS_GATEWAY_SID, SMS_GATEWAY_AUTH_TOKEN, SMS_SENDER_ID, SMS_WEBHOOK_SECRET
# BKASH_APP_KEY, BKASH_APP_SECRET, BKASH_USERNAME, BKASH_PASSWORD, BKASH_TOKEN_URL, BKASH_SEARCH_TRX_URL
# NAGAD_BASE_URL, NAGAD_MERCHANT_ID, NAGAD_VERIFY_URL, NAGAD_API_KEY
# SSLCOMMERZ_STORE_ID, SSLCOMMERZ_STORE_PASSWD, SSLCOMMERZ_VALIDATION_URL
firebase deploy --only functions
```

### In-App Admin SMS & Gateway Configuration
1. Sign in as an authorized Admin and open **Admin Panel -> SMS ও প্যাকেজ প্ল্যাটফর্ম ম্যানেজার** (`ADMIN_SMS_MANAGEMENT`).
2. Tap **Seed Templates** (if no plans exist) or create/edit **Limited** & **Unlimited** plans (`priceBdt`, `durationDays`, `totalSmsQuota`, `dailyLimit`, `monthlyLimit`, `campaignLimit`). Note: Unlimited plans still enforce recipient opt-in consent, `STOP` suppressions, cooldown interval (`orderIntervalSeconds`), and daily/batch safety limits.
3. Under **Gateway & Cooldown Config**, set:
   - `functionsBaseUrl` (e.g. `https://<region>-gen-lang-client-0015527715.cloudfunctions.net`)
   - `orderIntervalSeconds` (default `60`s cooldown between orders)
   - Display merchant numbers (`bKashMerchantNumber`, `nagadMerchantNumber`) for checkout prompts.
4. Configure your SMS provider's delivery report (DLR) webhook to call `smsDeliveryWebhook` with `x-webhook-secret: <SMS_WEBHOOK_SECRET>` header so delivery statuses update live.
5. **Firebase Cloud Messaging (FCM):** Enable Firebase Cloud Messaging in Firebase Console; the client registers tokens automatically to `/users/{uid}/fcm_tokens/{token}` and handles `POST_NOTIFICATIONS` on Android 13+.

---

## 3. Release Signing, APK + Play Store AAB & SHA-256 Verification

### Generating Your Upload Keystore (Outside Git)
```bash
keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
Add its **SHA-1** and **SHA-256** fingerprints to **Firebase Console -> Project Settings -> Your Android App** so Google Sign-In and App Check succeed on release APKs and Play Store AABs.

### GitHub Actions Automated Release (`/.github/workflows/build-apk.yml`)
Configure these repository secrets in GitHub (**Settings -> Secrets and variables -> Actions**):
- `RELEASE_KEYSTORE_BASE64`: `base64 -w 0 my-upload-key.jks`
- `STORE_PASSWORD`: keystore store password
- `KEY_PASSWORD`: key password for alias `upload`
- `GOOGLE_SERVICES_JSON`: full JSON contents of `app/google-services.json`

Every push to `main`/`master` or manual workflow run produces:
- `Solucion.apk` (v1/v2/v3 signed, 16KB page-aligned via `zipalign`)
- `Solucion.aab` (Google Play Store Android App Bundle)
- `checksums-sha256.txt`

### Local Release Build & Checksum Verification
```bash
export KEYSTORE_PATH=/path/to/my-upload-key.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password

gradle assembleRelease bundleRelease -PversionCode=101 -PversionName="1.0.101"
sha256sum app/build/outputs/apk/release/app-release.apk app/build/outputs/bundle/release/app-release.aab
```

### Publishing App Updates via Admin Panel
1. Upload `Solucion.apk` (and `checksums-sha256.txt`) to GitHub Releases or `https://honourssolution.com`.
2. In-app **Admin Panel -> App Update Publisher**, set:
   - `Version Code` & `Version Name`
   - `Min Supported Code` (automatically forces older clients to update)
   - `Direct .apk Download URL`, `Official Website APK URL` (`https://honourssolution.com/...`), optional `Google Play Store URL`, and `SHA-256 Checksum`.
   - Tap **Verify Link** and **Publish Update**.

---

## 4. Google Play Store Submission & Play Protect Compliance Checklist

- **Data Safety Form:** Declare Google Auth (Name, Email, User ID), optional user-submitted content (study notes, chat messages, bookmarks, typing/skills sync under `users/{uid}`), and Firebase AI Logic prompt processing (only on explicit user request).
- **Permissions:** Only normal install-time permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`) and zero-permission Android Photo Picker (`PickVisualMedia`); runtime permissions (`CAMERA`, `RECORD_AUDIO`, `POST_NOTIFICATIONS`) are requested only at point-of-use with clear fallback handling.
- **Privacy & Terms:** Accessible directly from **Privacy & Data Center** in the app and on `https://honourssolution.com`.
- **Google Play Protect Appeals (Direct APK Distribution):** Sign every release consistently with the exact same production `RELEASE_KEYSTORE_BASE64` key, keep `checksums-sha256.txt` published alongside `Solucion.apk`, and submit clean builds through the official Google Play Protect Appeal portal if an unlisted sideload warning appears.

---

## 5. Official Website Portal (`/web` on `https://honourssolution.com`)

1. Host `/web` as a static site (e.g. Cloudflare Pages: Build command empty, Output directory `web`) bound to custom domain `honourssolution.com`.
2. The page automatically fetches the latest release tag, changelog, APK size, download URL, and SHA-256 checksum from `https://api.github.com/repos/xadi90/Honours-1/releases/latest`.
