# Software validation record — 2026-12-13

Hardware testing was skipped at the user's request. **No compatibility claim is
made for the Titan 2 Elite, Android 17 or OLED55BXPUA.** The original 1.87 second
Pronto payload and optical trace were unavailable; the documented diagnosis is a
set of source-backed hypotheses, not an established hardware root cause.

## Final build

Windows x64; Temurin JDK 17.0.21.1+2; Gradle 7.6.3; Android Gradle Plugin 7.4.2;
Android SDK platform 33 and build-tools 33.0.2. Runtime package is
`org.inhabd.irremote.plus`, version `1.8.0-plus` / 1800, minSdk 19, targetSdk 33.

Command: `gradlew.bat --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
Result: **BUILD SUCCESSFUL**. 25 tests passed, zero failures or errors:

| Suite | Passed | Scope |
|---|---:|---|
| TransmissionTest | 19 | NEC waveform and cadence, durations, cancellation, replacement, HAL failure/overrun, watchdog, Pronto, legacy raw codes, JSON/TXT data and layout roundtrip, bundled LG digits |
| TouchTest (Robolectric API 28) | 5 | Immediate down, up, same-coordinate cancel, moving outside, explicit lifecycle cancellation, missing emitter |
| PlusUiTest (Robolectric API 28) | 1 | Controls screen loads, four shortcuts present, digit/duration validation and preference persistence |

Simulated Android tests use Robolectric 4.11.1. They are not emulator installation
tests, Android 17 runtime tests, IR waveform measurements or TV reception tests.
The APK was not installed on a physical device or emulator in this session.

## Simulated NEC diagnostics

The fake driver advances its clock by each emitted pattern's duration. Actual
optical output and Android/HAL scheduling jitter were not measured.

| Requested hold (ms) | Calls | Data calls | Short repeat calls | Last frame start (ms) |
|---:|---:|---:|---:|---:|
| 100 | 1 | 1 | 0 | 0 |
| 324 | 3 | 1 | 2 | 216 |
| 540 | 5 | 1 | 4 | 432 |
| 1000 | 10 | 1 | 9 | 972 |
| 1500 | 14 | 1 | 13 | 1404 |
| 1870 | 18 | 1 | 17 | 1836 |

The upstream LG digit-1 profile converts to carrier 38028 Hz and a data payload of
68367 us with the existing converter. Every inferred NEC repeat payload is
`9000,2250,560` us (11810 us total), every simulated frame starts 108000 us after
the previous frame, and no trailing silence is held inside ConsumerIrManager.
The generated CSV and sample diagnostic log are included in the delivery directory.
Cancellation before execution produces zero calls; cancellation during an admitted
HAL call produces one call and no repeats. Slow HAL tests show no overlap or
catch-up queue. HAL exceptions stop the sequence and appear in diagnostics.

## APK checks

* `apksigner verify --verbose --print-certs`: passed; v1 and v2 signatures verified.
* `zipalign -c -v 4`: passed.
* `aapt dump badging`: passed; correct package, version, label and launcher activity.
* Manifest permissions inspected: no INTERNET permission; application backup disabled;
  FileProvider authority is `org.inhabd.irremote.plus.fileprovider`.
* `git diff --check`: passed.

APK filename: `IRRemotePlus-1.8.0-debug.apk` (development-signed).

SHA-256:
`a4a69793082c4833bed62d7197248c46beb91b383b0eb963f71089b73a52e93d`

Signing certificate SHA-256:
`89a5ad8ac826076594ab727caa3ba46b0cad9765472562a6918c0a6ea5385583`

## Lint limitations

The lint task completes under upstream's existing `abortOnError false` setting;
**this is not a clean lint result**. The report contains 39 Error, 3 Fatal and
334 Warning findings. Error/Fatal locations are inherited translation resources,
EditIconDialog and the legacy learning code (missing/extra translations and
quantities, custom AppCompat view, animation property, format string). They are
not suppressed or presented as passing checks. No Error/Fatal findings are in the
new Plus controls or transmission classes. The report is included with the APK.

Initial toolchain/setup failures (SDK access/license prompt, default signing/cache
paths, insufficient Gradle heap and a simulation event-loop setup issue) were
resolved before this final run. The final build log and JUnit XML are provided
as evidence. See HARDWARE-TESTS.md for the explicitly unexecuted hardware checklist.
