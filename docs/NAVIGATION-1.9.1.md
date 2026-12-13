# Navigation refinements — 1.9.1

The user reported intermittent wrong-direction and unwanted OK behavior in 1.9.0.
The exact imported file and a correlated gesture/IR trace were not available, so
the individual on-device events have not been assigned a proven root cause. This
update addresses concrete mapping and input-handling weaknesses and adds diagnostics
to distinguish a command-selection problem from an IR/receiver problem.

## Controls

Each cardinal edge now has a visible button surface. Tap north/south/west/east for
one directional command, or press and hold to repeat. You can also drag from the
center to an edge and hold there to keep scrolling. Return to neutral or lift to
stop future repeats. A quick center-to-edge gesture is recognized even if Android
delivers no intermediate MOVE event.

The OK button stays visually in the center. It is activated by a center tap or an
accessibility click. Once a gesture leaves the center, returning through the center
and lifting cannot activate OK. Android's batched historical movement is checked
so an excursion away and back is not mistaken for a center tap. The final release
coordinate is evaluated before selecting the last direction.

Normal directional release preserves a pending first frame when the IR worker has
not started it yet. This makes quick edge taps work as button presses. If a frame
was already admitted, release does not send a duplicate. Cancellation, focus loss,
pointer cancellation, leaving the active radius and a new command still invalidate
pending work. A HAL frame already in flight cannot be aborted. The 30-second
watchdog and protocol-aware repeat timing are unchanged.

Back, Home, Menu (or Settings when that is the mapped button), and Input occupy
native button targets around the joystick. They send single commands from the
selected imported remote. Missing commands are disabled. In **Joystick + buttons**
mode, the cluster stays visible while the original remote scrolls below it. In
replacement mode it fits inside the original navigation region when safe; the
overlap/missing-binding fallback remains available.

## Mapping

Automatic mapping now prefers clear visible labels such as UP, DOWN, LEFT, RIGHT
and OK over numeric button IDs. Custom imports can have IDs that conflict with
their visible labels. For example, a button carrying an inherited UP ID but labeled
LEFT previously won over the actual UP button. A regression test rotates all five
navigation IDs while preserving their labels and verifies label-based selection.
If no matching label exists, semantic IDs are used only for unlabelled/icon
controls. A labelled POWER, volume key or app shortcut cannot become Up or Menu
through a conflicting numeric ID. Unknown labels can be mapped explicitly.

Manual mappings remain authoritative and unchanged. To correct or reset one, open
**overflow menu → IR Remote Plus → Joystick button mapping**, choose the action,
and select the intended imported button or Automatic. The list also includes Back,
Home, Menu and Input. The app does not replace imported IR code strings with guesses.
If the original separate UP/DOWN buttons themselves contain the wrong code, mapping
changes alone cannot repair their code data.

Diagnostics pin `navigationBindings` (visible labels and UIDs) and record each
requested navigation action with its selected imported button label, UID and ID.
If a wrong action remains, reproduce it once and copy diagnostics; this can show
whether UP selected UP, LEFT, OK or a different imported control.

All settings remain local and scoped to the remote. Existing JSON/TXT, layout
coordinates, shortcuts, keyboard bindings, application ID and signing key are
preserved. Install 1.9.1 over the existing app. No network permission or telemetry
is added, and the supported-carrier correction is retained.

Software tests cover conflicting IDs/labels, manual precedence, normalized labels,
auxiliary mappings, all four edge taps, release races, batched gestures, quick
gestures without MOVE events, unintended OK prevention and native corner control
geometry/actions. Actual Titan/TV behavior after this update remains unverified.
See TEST-RESULTS-1.9.1.md for final validation results.
