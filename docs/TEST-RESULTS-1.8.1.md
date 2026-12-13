# 1.8.1 carrier fix — software validation

Date: 2026-12-13. Package `org.inhabd.irremote.plus`, version `1.8.1-plus`,
version code 1801. Same development signing key and package as 1.8.0; an in-place
upgrade retains the user's imported remotes and preferences.

The supplied phone log establishes app-side rejection of 38028 Hz before any HAL
transmit call. The fix reconciles a nearby advertised supported carrier within
0.5% and 200 Hz; the actual phone range and successful TV response after this
update have not yet been verified. See CARRIER-FIX-1.8.1.md.

Build: JDK 17 / Gradle 7.6.3 / Android Gradle Plugin 7.4.2 / SDK 33 / build-tools
33.0.2, Windows x64. No SDK or application ID change.

Command: `gradlew.bat --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
Result: **BUILD SUCCESSFUL; 34 tests, zero failures/errors.**

| Suite | Tests passed |
|---|---:|
| CarrierResolverTest | 8 |
| CarrierBackendTest (Robolectric API 28) | 1 |
| TransmissionTest | 19 |
| TouchTest (Robolectric API 28) | 5 |
| PlusUiTest (Robolectric API 28) | 1 |

The backend regression test parses Pronto 006d, calls the app's shared transmitter,
and reaches a simulated ConsumerIrManager accepting only 38000 Hz. It verifies the
actual requested HAL frequency is 38000 Hz, the worker is IRRemotePlus-IR (not the
main thread), microsecond envelope timings are unchanged, and carrier/device
metadata remains available after 300 subsequent diagnostic events. The resolver
also preserves supported exact frequencies and rejects incompatible carrier bands.
The simulated service constructor is replaced in the test because no physical
consumer_ir service exists in Robolectric; the app transmitter and scheduler are real.

APK checks:

* v1 and v2 signatures verified by apksigner.
* zipalign verification passed.
* aapt package/resource inspection passed: version 1801 / 1.8.1-plus, correct
  package/launcher/label and no INTERNET permission.
* Signing certificate SHA-256 matches 1.8.0:
  `89a5ad8ac826076594ab727caa3ba46b0cad9765472562a6918c0a6ea5385583`.
* git diff whitespace validation passed.

APK: `IRRemotePlus-1.8.1-debug.apk`.
SHA-256: `2b6a56259798a44ca39d2af58d3a7837920d14a9aa049887593427b1fe6f377e`.

Lint remains at the inherited 39 Error, 3 Fatal and 334 Warning findings, with no
Error/Fatal finding in the carrier fix classes. Upstream abortOnError=false is
retained; a successful lint task is not a claim of a clean lint report.

No physical installation, optical capture or successful TV-control retest of
1.8.1 was performed in this build session. The user's reported 1.8.0 failure is
recorded in HARDWARE-TESTS.md. Hardware compatibility remains unverified.
