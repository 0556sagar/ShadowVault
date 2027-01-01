# ShadowVault

A read-only Android device diagnostics and private-workspace starter app.

## Current features
- Device, Android API and ABI overview.
- Informational check for common `su` binary paths (not proof of root access).
- Read-only `/data/local/tmp` listing using ordinary app permissions. Android may deny access.
- Clear explanation of app-private storage boundaries.

## Safety and limitations
ShadowVault does not conceal root, alter security signals, spoof filesystem/package results, hook other apps, or change files in `/data/local/tmp`. The audit is read-only and does not escalate privileges. A denied listing is reported as denied, never presented as an empty directory.

The CI release APK is signed with the Android debug key for testing convenience. Configure a private signing key before public production distribution.

## Build
Requires JDK 17, Android SDK platform 35, and Gradle 8.9.

```bash
gradle assembleDebug assembleRelease
```
