# 1.9.0 joystick navigation — validation

Package: `org.inhabd.irremote.plus`; version `1.9.0-plus` / 1900. Same development
signing key as 1.8.0 and 1.8.1. Install as an update to keep app data.

Build: Windows x64, JDK 17, pinned Gradle 7.6.3 / Android Gradle Plugin 7.4.2,
Android SDK 33 / build-tools 33.0.2. minSdk 19 and targetSdk 33 remain unchanged.

Command: `gradlew.bat --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
Result: **BUILD SUCCESSFUL. 48 tests pass, zero failures/errors.**

| Suite | Tests |
|---|---:|
| JoystickTest (Robolectric API 28) | 9 |
| JoystickLayoutTest (Robolectric API 28) | 5 |
| CarrierResolverTest | 8 |
| CarrierBackendTest (Robolectric API 28) | 1 |
| TransmissionTest | 19 |
| TouchTest (Robolectric API 28) | 5 |
| PlusUiTest (Robolectric API 28) | 1 |

Joystick touch tests dispatch MotionEvents to the actual custom View. They verify
one center OK, held directional changes without restarting for every move,
neutral stop without accidental OK, cancel/focus loss, outside movement, boundary
hysteresis, missing commands, active-pointer lift and accessibility click.

Layout tests build the real remote fragment in all three modes and check the pad
count and original serialized remote data. They verify automatic label mapping,
per-remote mode/mapping preferences, manual mapping reset, replacement visibility,
unrelated buttons staying visible, original JSON remaining unchanged, and fallback
when another button overlaps the replacement region or a mapping is missing.

Existing protocol, carrier, import/layout and UI tests continue to pass. The
38028-to-38000 carrier correction still reaches a simulated HAL off the main thread.

APK checks pass: v1/v2 signatures, zip alignment, package/resources/launcher/version
inspection and no INTERNET permission. Git whitespace validation passes.

APK: `IRRemotePlus-1.9.0-debug.apk`.
SHA-256: `0cb7ac9472f65b9877041ce423eaffc5c27272c4ac4c38ffe9a3c583584fed44`.
Signing certificate SHA-256:
`89a5ad8ac826076594ab727caa3ba46b0cad9765472562a6918c0a6ea5385583`.

Lint completes under inherited abortOnError=false: 39 Error, 3 Fatal and 336 Warning
findings. This is not a clean lint report. No Error/Fatal findings are in the new
joystick classes. The programmatic-only View constructor requirement is explicitly
documented, draw-time allocations removed, and center accessibility uses performClick.

Tests are simulations, not an Android 17 runtime test or physical IR measurement.
The new joystick has not been tested on the Titan/TV. No hardware compatibility
claim is made. See JOYSTICK-1.9.0.md for use and HARDWARE-TESTS.md for pending checks.
