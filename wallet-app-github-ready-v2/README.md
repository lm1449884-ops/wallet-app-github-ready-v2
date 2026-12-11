# Wallet - Personal Finance & Wallet Manager (Android 11+)
Kotlin, Jetpack Compose, Material 3, MVVM, Room, Hilt, DataStore, Firebase (Phase 7).

## Status
Phase 1 complete: project skeleton, theme, navigation shell, Room entities, balance engine with unit tests.

## Build
1. Open in Android Studio (JDK 17). Let Gradle sync (it will generate the wrapper).
2. Run `./gradlew testDebugUnitTest` then `./gradlew assembleDebug`.

## Secrets (never commit)
`google-services.json`, `keystore.properties`, `*.jks` are git-ignored. Use the `.example` templates.

## Core rules
Amounts are Long minor units. Balances are derived. Transfers are not income/expense. Savings are allocations, not income.

## Docs
architecture, schema, firebase-setup, release, testing: see the `docs/` folder.

## CI/CD
GitHub Actions: `build.yml` (tests + debug APK on every push/PR), `release.yml` (signed release APK on `v*` tags).

## License
MIT
