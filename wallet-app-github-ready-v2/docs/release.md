# Release
1. Create keystore: `keytool -genkey -v -keystore wallet-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias wallet`
2. Copy `keystore.properties.example` to `keystore.properties` and fill it in (git-ignored). Back up the .jks safely: losing it means you cannot update the app.
3. Bump versionCode/versionName in app/build.gradle.kts and update CHANGELOG.md.
4. `./gradlew assembleRelease` -> app/build/outputs/apk/release/
5. Tag and push: `git tag v0.1.0 && git push origin v0.1.0` (the Release workflow builds and attaches the APK).
## GitHub secrets for the workflow
GOOGLE_SERVICES_JSON, KEYSTORE_BASE64 (`base64 -w0 wallet-release.jks`), STORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD
