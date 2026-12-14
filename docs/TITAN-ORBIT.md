# Native Titan Orbit — 1.10.0

## Review findings

The 1.9.1 mapper compared whole labels after whitespace/case normalization.
Icon-prefixed HOME/SETTINGS labels could therefore fail to match.
JoystickLayout.replace built a rectangle from five directional controls and
rejected replacement if another imported control intersected it. Circular
auxiliary buttons could trigger rejection. DefaultRemoteFragment then added a
native cluster above the unchanged original controls, creating duplicates.

Inspection covered those mapping, geometry and fallback paths, the rectangular
satellite renderer, and the joystick's touch radius, dead zone, release and haptics.

## Semantic commands and presentation

| Position | Native caption | Stable command key | Existing preference index |
|---|---|---|---:|
| Top left | Home | home | 6 |
| Top right | Settings | menu | 7 |
| Bottom left | Back | back | 5 |
| Bottom right | Input | input | 8 |

Settings deliberately retains the existing Menu/Settings command and preference.
Native captions and vector icons never choose IR commands. NavigationAction has
independent command keys, preference indices, labels and drawable references.
The existing preference indices 0–8 are unchanged; volume/media indices are added
at 9–14. An optional imported Button.action key supplies explicit semantics.
Null keys are omitted by Gson, preserving existing export shape.

Manual UID mappings remain authoritative. Automatic selection considers explicit
semantic keys, normalized text without decorative glyphs/variation selectors,
then semantic IDs for unlabelled/icon controls. Ambiguous icon-only triangles use
semantic IDs or manual mapping, not a guess between Play and Right. Unrecognized
controls remain available below Orbit.

## Native controls and preservation

Satellites are circular AppCompat buttons with monochrome vector icons and small
11sp labels. The joystick arrows and OK check also use native vectors. Volume
Up/Down are stacked vertically on the right. Rewind, Play, Pause and Fast Forward
have native vector controls beneath the orbit. Volume and seek holds use the
existing continuous sender and release/cancel behavior; other satellite and
transport taps send once. Missing actions are disabled.

Replacement mode always creates one Orbit. It no longer depends on imported
navigation rectangles and never falls back to displaying duplicate controls.
All recognized directions, satellites, volume and transport controls (including
duplicate captions) and explicitly mapped UIDs are represented natively. Other
controls remain in a compact display projection below.

The projection is a copy. Original IR strings, UIDs, positions, dimensions, colors,
corner shapes and export data remain unchanged. Buttons only restores the original
view; alongside mode deliberately retains both. A missing manual target stays
disabled until remapped, instead of restoring duplicates.

The transmission engine, carrier correction, physical keyboard implementation
and its preference keys are unchanged. No network permission, telemetry or account
is introduced. GPLv3-or-later and offline operation are retained.

## Geometry and ergonomics

OrbitGeometry derives positions from the available viewport, density and primary
circle. Satellites lie on diagonal rays outside the actual initial-touch circle,
with an 8dp separation budget. Satellite diameters scale from 48 to 56dp; volume
and transport targets are 48dp. The primary circle is biased toward the right side
of its available region, while the separate volume rail stays on the right.

Height determines the circle size; geometry is cached until the viewport changes.
OK has at least a 48dp hit diameter on practical tested viewports. Constrained
screens scroll rather than overlay controls. Native controls have circular hit
testing, not overlapping rectangular corner targets. An ornamental outer guide
was removed after screenshot inspection found clipping and visual interference.

Tests validate bounds, minimum target sizes and pairwise circular separation,
including the joystick touch halo, volume rail and media row, across 320–480dp
widths, compact/square heights and densities 1, 2 and 3. The original remainder
starts below the native panel, with an 8dp gap to its bottom control row.

## Haptics and repeats

OK uses the same VIRTUAL_KEY feedback and enabled setting as directions. Its one
haptic and one confirm callback share a single performClick path. Tests verify
that disabling feedback suppresses the haptic but retains one command request.
Held-direction cadence, cancel/release, neutral stop, batched gestures and
no accidental OK after drag remain covered.

## Square screenshot and build

![Native square Titan Orbit render](images/titan-orbit-square.png)

This image is generated from the actual Android native view hierarchy using
Robolectric native graphics: API 28, 360×360dp, 2× density, 720×720 pixels.
It is a native test render, not a screenshot from the Titan. The representative
customized JSON/TXT fixture includes circular icon-prefixed controls, duplicates
and a vertical volume rail. The exact user import was not supplied.

Robolectric is pinned to 4.12.2 for Windows native graphics support. This changes
test dependencies only, not the installed app's runtime dependencies. See the
[Robolectric 4.12 announcement](https://github.com/robolectric/robolectric/discussions/8954).

Build with the existing JDK 17 / Gradle 7.6.3 / AGP 7.4.2 / SDK 33 toolchain:

    gradlew.bat --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug

The existing .signing/debug.keystore configuration is retained. Install over the
existing app; do not uninstall or re-import. Hardware IR behavior and the Titan's
physical vibration motor were not measured here. Compatibility remains unverified.
See TEST-RESULTS-1.10.0.md for final validation and APK checks.
