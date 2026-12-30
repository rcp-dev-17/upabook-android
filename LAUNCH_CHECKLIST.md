# Android Launch Checklist

## Before Play Console

- Create the Google Play developer account and enable Play App Signing.
- Use the existing upload keystore outside Git; back it up securely.
- Test sign-in and every main data screen on the emulator and a real phone.
- Capture phone and tablet screenshots without real tenant data.
- Complete the Data safety form, target Android level, content rating, and privacy declarations.
- Recruit at least 12 opted-in testers for 14 consecutive days for a personal developer account.
- Verify closed-test sign-in, crash-free startup, notifications, camera permission, and payment/tenant flows.

## Release command

```powershell
Set-Location C:\AI\upabook-android
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
.\gradlew.bat bundleRelease
```

The signed AAB is written under `app\build\outputs\bundle\release\`.
