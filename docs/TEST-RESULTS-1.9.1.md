# 1.9.1 navigation refinement validation

Package `org.inhabd.irremote.plus`, version `1.9.1-plus` / 1901. Same development
signing certificate as prior builds. Update in place to retain app data.

Build environment: Windows x64, JDK 17, pinned Gradle 7.6.3 / AGP 7.4.2,
Android SDK 33 / build-tools 33.0.2. minSdk 19 and targetSdk 33 unchanged.

Command: `gradlew.bat --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
Final result: **BUILD SUCCESSFUL; 64 tests pass, zero failures or errors.**

| Suite | Tests |
|---|---:|
| TransmissionTest | 24 |
| JoystickTest (Robolectric API 28) | 12 |
| JoystickLayoutTest (Robolectric API 28) | 10 |
| NavigationClusterTest (Robolectric API 28) | 3 |
| CarrierResolverTest | 8 |
| CarrierBackendTest (Robolectric API 28) | 1 |
| TouchTest (Robolectric API 28) | 5 |
| PlusUiTest (Robolectric API 28) | 1 |

New regression cases cover:

* Conflicting IDs for all five navigation labels; visible labels must win.
* Manual mapping precedence, normalized labels and Back/Home/Settings/Input.
* Unlabelled semantic-ID fallback while preventing labelled Power/app/volume
  controls from being selected through conflicting IDs.
* Direct taps on all four outer edges; release without unintended OK.
* Fast center-to-edge gestures without MOVE, and batched excursions away/back.
* Preserving exactly one pending intro on normal release, without duplicating an
  admitted frame; cancel/new commands still invalidate pending work.
* Auxiliary corner actions sending only their own command, disabled missing
  actions, and corner geometry leaving the center/cardinal targets uncovered.

Existing held-repeat timing, cancellation, watchdog, carrier selection, offline
import/layout data roundtrips and all three navigation layout modes still pass.
The carrier backend test exercises the real app sender against a simulated
ConsumerIrManager, not a physical emitter.

APK checks pass: apksigner v1/v2, zip alignment, aapt package/resource/version
inspection and no INTERNET permission. Signing certificate SHA-256 remains
`89a5ad8ac826076594ab727caa3ba46b0cad9765472562a6918c0a6ea5385583`.
Git whitespace checks pass.

APK: `IRRemotePlus-1.9.1-debug.apk`.
SHA-256: `2314df9e31583b15539c38c4680e7a3f76c1d66de5d5ffe3a0998b4f05138fd8`.

Lint completes with 39 Error, 3 Fatal and 336 Warning findings under inherited
abortOnError=false. This is not a clean lint report; no Error/Fatal issue is in
the new navigation or transmission refinement classes. Full report accompanies
the APK.

The user reported intermittent wrong-direction/OK behavior on 1.9.0. The exact
imported file and a correlated input/optical trace were unavailable. The update
addresses demonstrated software weaknesses but does not establish which one
caused each reported device event. 1.9.1 phone/TV retest remains pending. These
tests do not establish Android 17 hardware compatibility or optical IR timing.
