# ICTVerse: Admin and Student apps

Open this folder in Android Studio and let Gradle sync. Choose versions in Build > Select Build Variant.

## Build
Keys are made once on your computer (EC P-256). Put them in `~/.gradle/gradle.properties` (or env vars):
- `ADMIN_PRIVATE_KEY` (Admin app only, keep secret), `ADMIN_PUBLIC_KEY` (Student app)
- `RELEASE_STORE_FILE`, `RELEASE_PASSWORD` (APK signing)

`./gradlew assembleAdminRelease assembleStudentRelease` builds both. Reinstalling Admin never needs a Student rebuild.

## Approving a student
1. Student installs the app and sends you the Device ID.
2. In Admin, enter name, ID and days, then tap Approve.
3. Send the copied code; the student pastes it and taps Activate.

## Important
- Back up the keys and `release.jks`. If lost, rebuild both apps and re-approve everyone.
- Share the Admin APK only with trusted people: it contains the signing key.
- Access ends on the expiry date. It cannot be revoked earlier (no server).

## Test
A wrong code, or a code made for another phone, must be rejected. A correct code must still work after restart in airplane mode.
