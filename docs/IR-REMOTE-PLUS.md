# IR Remote Plus implementation and validation

Modified 2026-12-13 from Divested-Mobile/IRRemote commit
`4b39cf7fc39d8e67dff1d95bcd0cf76a3a182c19` (branch `libre`).
The original GPLv3-or-later license and credits remain in LICENSE and README.md.

## Status and installation

Target hardware: Unihertz Titan 2 Elite, Android 17, LG OLED55BXPUA.
**Hardware compatibility is untested.** No authorized ADB device was connected
during initial development; the user requested skipping hardware tests. Unit tests, simulated Android tests, and APK validation
cannot establish emitter behavior or TV reception. See HARDWARE-TESTS.md.

Package: `org.inhabd.irremote.plus`, current version `1.10.0-plus` (2000).
See [1.9.1 navigation refinements](NAVIGATION-1.9.1.md) for label-first mapping,
reliable edge taps, batched-gesture handling and the surrounding navigation cluster.
See [1.9.0 joystick navigation](JOYSTICK-1.9.0.md) for optional joystick modes
alongside or in place of the existing navigation controls.
See [the 1.8.1 carrier fix](CARRIER-FIX-1.8.1.md) for the user-reported
reject-before-transmit failure and nearby supported carrier selection.
The Java namespace stays `org.twinone.irremote` to preserve the existing code and
resources. FileProvider uses the new application ID, allowing side-by-side installation.
The testing APK is signed with a development key; keep the local ignored
`.signing/debug.keystore` if you want future builds to update this installation.
Do not distribute that private key. This is a sideload build, not a Play Store release.

Install with `adb install -r IRRemotePlus-1.10.0-debug.apk` or Android's package installer.
Export remotes from the original app, then import their JSON or TXT files into Plus.
The separate app sandbox cannot automatically read the original app's private files.
The document picker accepts text/plain, application/json and application/octet-stream.
The serialized Remote/Button schema, UIDs, positions, dimensions, colors, corners,
icons, text sizes and imported layout organization behavior are retained. No existing
layout receives extra buttons. A bug loading remote.options from the wrong directory
was fixed so saved dimensions/margins survive reloads.

See [Titan Orbit](TITAN-ORBIT.md) for the current native replacement layout, satellite positions, mapping and screenshot.

## Operation

Remote buttons start on ACTION_DOWN, without the old 250 ms delay. ACTION_UP,
ACTION_CANCEL, active-pointer lift, leaving the button, focus loss, fragment pause
and preview dismissal cancel future transmissions. Cancellation does not synthesize
an extra tap. Lost releases have a 30 second watchdog. Android's synchronous
ConsumerIrManager call has no abort API; the admitted frame must finish. Inferred
NEC data calls last about 67 ms and repeat calls about 11.81 ms, plus HAL overhead.
Arbitrary imported long frames can have longer stop latency, up to the API limit.

One shared transmitter and one scheduled worker serialize every remote, preview,
shortcut, keyboard and diagnostic transmission off the UI thread. A generation
token invalidates stale work after cancellation, replacement or errors. The scheduler
uses a monotonic clock, subtracts time spent in the blocking call and never queues
a burst of catch-up transmissions after an overrun. Android is not a real-time OS;
software timestamps do not prove optical spacing.

Pronto `0000` headers retain separate intro and repeat counts on parse, clone,
export and import. Intro plays once; only the repeat section loops. Repeat-only
Pronto starts with that section. Encoded trailing spaces are scheduled outside HAL
calls and included in frame-start cadence. Carrier-cycle durations are converted to
microseconds once by the existing SignalCorrector; the old Samsung workaround is
still available, and should remain OFF on the Titan unless measurement establishes
otherwise. Invalid pair counts/carriers and >=2 second payloads are rejected with
diagnostics. Existing GlobalCache raw carrier-cycle parsing remains supported.

NEC inference requires a validated 32-bit command with complementary command bytes,
plausible timings and a carrier near 38 kHz. Both a single data frame and upstream
LG's data-plus-short-repeat flattened intro are recognized. A held NEC command sends
one data frame then `[9000,2250,560]` microsecond repeats at 108000 microsecond
start-to-start intervals. The scheduler supplies the remaining silence. Explicit
Pronto sequences for other protocols retain their timing. Unknown intro-only
protocols send once: inventing repeat semantics could corrupt AC or toggle commands.
NEC2 full-frame repeat behavior is not inferred from a generic NEC data frame;
encode full-frame repeats explicitly in a Pronto repeat section if the receiver
requires NEC2. Other toggle protocols require correctly authored repeat sections.
The old generic repeat-delay preference is replaced by an explanation of protocol timing.

## Quick Access and keyboard

Open the overflow menu → IR Remote Plus. Defaults are Plex → 1, Netflix → 2,
Disney+ → 3, YouTube → 4, each with a 1500 ms timed hold. Each shortcut's numeral
(1–8) and duration (200–5000 ms) are configurable and saved locally. First register
those apps in the TV's own Quick Access menu using its original remote; sending
number-key IR cannot configure the TV or guarantee an installed app is available.

Each shortcut uses the selected imported remote's corresponding digit when present;
otherwise it uses the bundled upstream LG digit, explicitly marked unverified.
These are long number-key commands, not undocumented discrete app-launch codes.
Tapping a shortcut runs its timed macro; STOP, another command, leaving the screen,
or losing focus cancels it. A timer ends future frames at the deadline; a frame
started before that deadline may finish slightly later.

Use “Bind a physical key”, press/release the key, then choose any selected remote
button or a Quick Access macro. Bindings are scoped to the remote name and button
UID, stored outside imported layouts, and work in the main remote and Plus screen.
Normal bindings hold on key-down and stop on key-up/cancel; OS auto-repeat is ignored.
Quick Access bindings trigger a timed macro on the first key-down, just like tapping
the on-screen shortcut. Back cancels key capture; Android-reserved system keys may
never be delivered to the app. Modifier chords and background/global bindings are
not implemented. Clearing bindings affects the selected remote only. Renaming a
remote requires rebinding; removing a target button produces a diagnostic error.

## Why a single 1.87 second Pronto burst could fail

The previous exact Pronto payload, optical waveform, device build and logs have not
been provided, so its specific failure is **not established**. Findings from the
upstream source and API contract support these testable hypotheses:

* Upstream discarded the intro/repeat boundary, sent both sections as one pattern,
  and repeated that entire pattern with a further 200 ms end-to-start delay.
  Repeated full commands with gaps can look like separate number presses rather
  than a held key. The supplied LG profiles also flatten one NEC repeat into intro.
* A total length of 1.87 seconds does not itself describe a hold. NEC needs the data
  command followed by valid short repeat frames with the correct start-to-start
  cadence. A prolonged mark, silence, or concatenated data commands is different.
* 1.87 seconds is below the documented Android 2 second limit, so that limit alone
  does not explain the failure. A vendor HAL can still reject or distort a long
  pattern; this remains a hardware hypothesis. Integer/unit conversion, pulse counts,
  carrier support and HAL errors must be checked against the actual payload.
* Upstream direct transmit could block the UI, its worker Handler had an initialization
  race, cancellation could schedule an extra send, and a running callback could
  repost itself after release. These are fixed; none establishes the earlier root cause.
* TV Quick Access slot registration, app availability, aiming/range, emitter support,
  and receiver repeat expectations can independently cause no launch.

The new 1870 ms diagnostic preset uses a short intro plus 17 short repeat calls
at 0,108,...,1836 ms, rather than one 1.87 second HAL call. Compare its TV response
and measured optical timing with the old payload before drawing a hardware conclusion.

## Diagnostics and privacy

“Short NEC burst tests” sends **bundled LG digit 1**, regardless of selected remote,
for 100,324,540,1000 or 1870 ms. Results are operator observations, not automatic
pass/fail. “View / copy diagnostics” stops transmission and shows a bounded 250-entry
in-memory log: device/OS, reported carrier ranges, source counts/duration, selected
protocol, requested carrier, frame start/call time, lateness and failures. Copying
requires an explicit action. `adb logcat -s IRRemotePlus:D` can capture the full run.

The APK has no INTERNET permission, telemetry, analytics SDK, account or online
dependency. Remote control and bundled profiles work offline. OS cloud backup is
disabled. Dependencies are downloaded during development, not by the installed app.
Clipboard content remains under the user's control. Diagnostics are not optical
measurements and do not report whether the TV responded.

## Build and tests

Use JDK 17, Android SDK platform 33/build-tools 33.0.2 and the pinned Gradle 7.6.3
wrapper / Android Gradle Plugin 7.4.2. minSdk is 19, compile/targetSdk remain 33
to avoid conflating a legacy UI migration with IR changes. No Android 17 runtime
claim follows from those settings. GPL source and build files accompany the APK.

Create the `.signing` directory, then `.signing/debug.keystore` with `keytool -genkeypair -keystore
.signing/debug.keystore -storepass android -keypass android -alias androiddebugkey
-dname "CN=IR Remote Plus Development" -keyalg RSA -keysize 2048 -validity 10000`.
Then run `gradlew.bat --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
Set JAVA_HOME, ANDROID_HOME and optionally GRADLE_USER_HOME/ANDROID_USER_HOME to
writable directories. The key and caches are not part of the source distribution.
Robolectric test dependencies require network on their first run.
`tools/Build-Plus.ps1` automates key generation, build, tests, lint, signature and
alignment checks. `tools/Collect-Hardware.ps1` collects an authorized phone's
identity, installation details and existing IR logs without transmitting anything.

Pure JVM tests exercise NEC waveform/cadence/durations, cancellation before/during/
after a send, replacement, HAL failure, overrun serialization, watchdog, repeat-only
and explicit Pronto, malformed payloads, legacy raw format and layout roundtrips.
Robolectric Android API 28 tests exercise immediate touch-down, release, same-position
cancel, drag-out, lifecycle cancellation and missing emitter behavior. These are
simulations, not Titan/Android 17 hardware tests. See TEST-RESULTS.md for actual results.

References:

* [Android ConsumerIrManager](https://developer.android.com/reference/android/hardware/ConsumerIrManager): synchronous transmit, microsecond pattern units and <2 second limit.
* [Arduino-IRremote NEC implementation](https://arduino-irremote.github.io/Arduino-IRremote/ir__NEC_8hpp_source.html): NEC timings and 108 ms repeat raster.
* [LG BX-series guide, Quick Access](https://www.manualshelf.com/manual/lg-electronics/oled65bxpua/installation-guide-english/page-20.html): hold number buttons 1–8 to register. Same-series reference; exact OLED55BXPUA behavior needs testing.
* [Upstream repository](https://github.com/Divested-Mobile/IRRemote): original source, license and bundled LG codes.
