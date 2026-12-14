# Titan Orbit — compact LG remote (1.10.2)

This revision follows the older LG remote's charcoal background, gray utility controls, orange volume controls and blue OK. It changes the native presentation and a display clone, not IR timing or imported source data.

## Layout

Power is isolated at the top left. Home and Settings remain the upper circular satellites; Back and Input remain the lower satellites. The smaller joystick supports edge taps, drag, hold, release/cancel and deliberate center OK. OK retains directional-style haptics and sends once. Volume +, Volume − and Mute form a separate right-side column. Rewind, Play, Pause and Forward use rounded rectangular native vector controls with short labels that fit. Settings still maps to the Menu action.

On widths of at least 432dp, the joystick center sits at 60% of the viewport width, with a larger radius limited by actual satellite and volume-rail clearance. At the 574dp width represented by the supplied screenshot, it moves right by 93.4dp and grows 25% in diameter compared with 1.10.1. Home/Back move closer to the joystick; Settings/Input remain on its upper/lower right. This layout uses a 344dp panel. Narrower viewports retain the compact 304dp layout. Native labels can shrink slightly to avoid truncation at larger system font sizes.

The narrow panel is 304dp high. A 360dp square viewport with its 56dp toolbar shows the full primary panel. A narrower/shorter viewport can scroll. Satellite targets are 56dp; other native controls are at least 48dp high, separated by 8dp. Circle size and positions derive from density, available width and clearance to the satellites and volume rail. Tests check circular joystick clearance and rectangular control separation across 320–480dp widths and densities 1, 2 and 3.

## Why the former version looked broken

The native panel scaled with width, making it too large on wider displays. Small circular media controls truncated their labels. The remainder projection removed native controls but retained the original Power/Mute/keypad coordinates. Those holes became large stretches of empty space.

Replacement now represents Power and Mute natively too, and compacts remaining controls into rows of up to four 48dp-high controls. It preserves source row order/grouping and imported colors, while removing empty vertical gaps. Only the display clone changes: source positions, dimensions, labels, IR strings and exports remain untouched. Buttons-only mode restores the imported layout. Alongside mode deliberately includes both sets of navigation controls.

## Mapping and preservation

Stable preference indices 0–14 are unchanged. Power and Mute append indices 15 and 16. Native captions and vectors do not determine commands. Manual UID mappings remain authoritative; automatic mapping uses explicit action keys, normalized decorated labels, then semantic IDs for unlabeled controls. Duplicate recognized actions are removed from replacement even when a manual mapping is missing. Missing native actions remain disabled.

The transmission engine, carrier correction, repeat cadence, Pronto handling, Quick Access preferences, physical keyboard implementation, signing configuration, application ID and offline/GPLv3 operation are unchanged.

## Visual review

![Titan-width native test render](images/titan-orbit-square-wide.png)

[Narrow square render](images/titan-orbit-square.png)

[Full remote render](images/titan-orbit-full.png) checks the keypad and utility rows as well as the joystick. These are actual Android native hierarchy renders using Robolectric API 28, 360dp and 574dp widths at 2× density. The representative fixture follows the supplied screenshots but uses synthetic test IR codes. It is not the user's exact remote file and is not a physical Titan screenshot.

Enable **Navigation controls → Titan Orbit replaces navigation**. No remote reimport is required.

[Validation and limits](TEST-RESULTS-1.10.2.md). Physical Titan/TV testing remains pending.
