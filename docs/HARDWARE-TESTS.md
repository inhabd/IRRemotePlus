# Hardware test record

Record date: 2026-12-13. Target: Unihertz Titan 2 Elite / Android 17 / LG OLED55BXPUA.
Status: **NOT RUN — user requested skipping hardware tests.** No authorized ADB
phone, TV or optical receiver was available during development.
No entry below is a compatibility claim. Replace “Not run” only with observed results.

Follow-up evidence: the user installed/launched 1.8.0 and imported a previously
working remote. They report no TV response. Copied phone logs establish app-side
rejection of 38028 Hz before ConsumerIrManager.transmit for both NEC and the
1.87-second code. Physical emission and the advertised carrier range were not
measured/reported. Version 1.8.1 addresses nearby supported carrier selection;
successful on-device control after that fix is still pending.

| Test | Required observation / acceptance | Result |
|---|---|---|
| Install alongside original | Both packages install and launch independently; export/share authorities do not conflict | Not run |
| Device identity | Record model, build fingerprint, SDK/release; verify claimed Android 17 on device | Not run |
| IR availability | hasIrEmitter=true; carrier range includes ~38 kHz; no HAL exception | Not run |
| Legacy import/export | Import actual JSON and TXT; compare layout screenshot, dimensions/colors and export; reload app | Not run |
| Basic commands | Digit, navigation, volume, power work at recorded distance/angle | User reports failure on 1.8.0; logs show carrier rejection before HAL call. 1.8.1 retest pending |
| Short bursts | Digit 1 at 100/324/540/1000/1870 ms; note digit vs long-press/Quick Access response, 5 trials each | Not run |
| Optical NEC cadence | Logic analyzer/photodiode: one full data frame, then 9ms mark / 2.25ms space / 560us mark; repeats start ~108ms apart | Not run |
| Release/cancel | Hold volume, release; drag outside, cancel/interruption; no further frames beyond admitted HAL call | Not run |
| Lifecycle | Switch remote, open drawer/dialog, background, lock screen while holding; no repeat resurrection | Not run |
| Serialization | Rapid alternate keys/touches; no overlapping HAL sends; no stale queued command | Not run |
| Physical keyboard | Capture each desired Titan key; bind normal and Quick Access actions; auto-repeat, release, focus loss; no extra tap | Not run |
| Joystick (1.9.0) | Enable alongside/replacement; map imported commands; hold/switch/release, neutral dead zone, center OK, focus loss; verify TV response | Not run |
| Joystick follow-up | User reported intermittent wrong directions and unwanted OK in 1.9.0. Verify 1.9.1 label-first mapping, edge taps, held scrolling, center-only OK and surrounding Back/Home/Menu/Input controls | 1.9.1 retest pending; no measured trace available |
| Plex 1 | Register on TV, launch 5 times with configured duration, note minimum reliable duration | Not run |
| Netflix 2 | Same procedure | Not run |
| Disney+ 3 | Same procedure | Not run |
| YouTube 4 | Same procedure | Not run |
| Pronto sections | Known receiver/profile with distinct intro/repeat; optical trace matches counts and gaps | Not run |
| Long-burst comparison | Save original 1.87s code and trace; compare with 18 short HAL calls over 1870ms | Not run |
| Offline | Airplane mode + Wi-Fi off: all local controls/imports still work | Not run |

Procedure:

1. Connect and authorize USB debugging. `adb devices -l` must show `device`.
2. `adb install -r IRRemotePlus-1.8.0-debug.apk` and launch IR Remote Plus.
3. Export the original layouts before any changes. Import into Plus through its picker.
4. Record device/TV firmware versions, original remote baseline, viewing state,
   emitter orientation, distance, ambient light and app/slot availability.
5. Open Plus controls and run 100 ms first. Capture `adb logcat -v threadtime
   -s IRRemotePlus:D` in another terminal. Test each duration five times with a gap
   between runs. Do not infer optical success from “no exception”.
6. Register each Quick Access slot with the original LG remote, confirm it works,
   then test Plus. Tune durations independently and record reliability.
7. Capture the IR waveform with a suitable receiver/logic analyzer. A demodulating
   receiver can inspect envelope spacing; a photodiode setup is needed to inspect
   carrier frequency/duty. A phone camera cannot verify NEC cadence or carrier.
8. Repeat release/cancel and keyboard cases; save logs and waveform files with a
   shared timestamp. Check actual frame starts and maximum cancellation latency.

Software expected output for 1870 ms is 18 calls (one intro, 17 repeats), at
0,108,...,1836 ms under ideal scheduling; 100 ms produces just the intro. Actual
HAL latency and Android scheduling can add jitter. A failed result must retain the
raw Pronto, converted duration sum, carrier, exception (if any), timing trace and
TV observation so protocol, HAL and TV setup hypotheses can be distinguished.

Native Titan Orbit (1.10.0): 73 software tests and a native square test render pass. Physical Titan/Android 17/LG retest, optical timing and motor haptics remain pending. See TITAN-ORBIT.md and TEST-RESULTS-1.10.0.md.
