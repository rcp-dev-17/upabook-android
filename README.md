# UpaBook Android

Native Android app for UpaBook, planned with Kotlin, Jetpack Compose, Material 3, and Supabase.

The Android implementation starts after the web app reaches the Stage 5 checkpoint. It will use the same hosted database and RPCs as the web app; no Excel import or real tenant data is stored in this repository.

## Stage 5a status

The first native Kotlin/Compose build contains sign-in, properties, tenants, refresh, sign-out,
edge-to-edge layout, and Material 3 theming. It connects to the hosted UpaBook Supabase project.

Checks:

- Android Studio installed.
- Java 21 and Android SDK API 36 installed.
- Debug APK builds successfully.
- Medium phone API 37 emulator boots and the app installs and launches without a crash.

## Stage 5b status

The native app now includes meter-round navigation, camera permission and preview, payment entry,
and Android share intents. Meter and payment writes use the shared Supabase RPC/API rather than
recalculating balances on device.

## Stage 5c status

The native app now includes move-in and move-out entry, expense entry, shareable reports,
and a daily Android reminder worker with notification permission handling.

## Stage 7 status

The app reads the shared workspace plan and unit limit from Supabase. Test plan changes are
available on the web until real merchant credentials and payment webhooks are configured.

## Stage 8 status

Android Studio, API 36/37 toolchains, a local upload keystore, and signed release AAB generation
are prepared. Play Console account, closed testers, final screenshots, merchant credentials,
production web domain, backups, and monitoring still require external account setup.
