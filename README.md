# ICTVerse: Admin and Student apps

Open this folder in Android Studio and let Gradle sync. Choose versions in Build > Select Build Variant.

## One-time setup (order matters)
1. Select `adminDebug`, run it on YOUR phone.
2. Tap "Copy public key" and send it to your computer.
3. In gradle.properties set `ADMIN_PUBLIC_KEY=<the key>`, then Sync.
4. Select `studentDebug`, Build > Build APK(s). Share `app/build/outputs/apk/student/debug/app-student-debug.apk`.

## Approving a student
1. Student installs the app and sends you the Device ID.
2. In Admin, enter name, ID and days, then tap Approve.
3. Send the copied code; the student pastes it and taps Activate.

## Important
- Do not uninstall the Admin app or clear its data: the private key is lost, and you must rebuild the student app and re-approve everyone.
- Build updates on the same computer (same signing key), or installs and Device IDs will not carry over.
- Access ends on the expiry date. It cannot be revoked earlier (no server).

## Test
A wrong code, or a code made for another phone, must be rejected. A correct code must still work after restart in airplane mode.
