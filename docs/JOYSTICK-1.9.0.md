# Joystick navigation — 1.9.0

Open a saved remote, then choose **overflow menu → Navigation controls**:

* **Buttons only**: original imported layout, the default.
* **Joystick + buttons**: joystick above the original layout in the same scroll area.
* **Joystick replaces navigation buttons**: joystick occupies the bounding area of
  the existing Up/Down/Left/Right/OK controls; other controls stay in place.

Modes are remembered separately for each remote. Returning to Buttons only restores
the original view. The remote JSON/TXT, button positions, IDs, colors, code strings
and saved layout are not rewritten. Exporting the remote continues to export its
original button layout. Joystick preferences remain local to Plus.

Drag away from the center, or press a direction on the ring, to begin a directional
hold. Keep holding to repeat through the shared protocol-aware IR transmitter.
Changing direction stops the old command and starts the new one. Returning to the
center dead zone stops transmission. Lifting, cancellation, moving outside the
active radius, active-pointer lift, focus loss, leaving the screen or detaching the
view stops future frames. Android still cannot abort a HAL call already in flight.
The existing 30-second transmitter watchdog remains in effect.

Tap the center for one OK command. Moving into a direction disarms the center tap,
so dragging and returning to the center never accidentally sends OK on release.
Small diagonal-boundary jitter is filtered with directional hysteresis. Navigation
is four-way and uses the selected remote's IR commands. This feature does not
establish support for a TV's free-moving pointer.

The joystick uses standard navigation button IDs first, then text labels such as
UP, DOWN, LEFT, RIGHT, OK, ENTER, SELECT and arrow glyphs. For custom remotes, use
**overflow menu → IR Remote Plus → Joystick button mapping** to choose the actual
button for each direction and OK, or return a direction to Automatic. Missing
directions appear disabled. Manual mappings use that remote's existing button UID.
Renaming the remote requires choosing the mode/mapping again; it does not rewrite
the imported file.

Replacement requires all five distinct controls. If their bounding rectangle
contains another control, Plus shows the joystick above the original layout and
explains the fallback. This avoids obscuring unrelated controls or removing a
button that was not mapped. Buttons only always remains available. The center
supports an accessibility click; the original buttons and physical keyboard
bindings remain alternatives for directional accessibility.

The 1.8.1 supported-carrier fix is retained. All joystick commands use the same
serialized worker, carrier selection, Pronto/NEC handling and local diagnostics as
the regular buttons. No networking, telemetry, permission or package ID is added.
Install 1.9.0 over the existing app to retain remotes, shortcuts and bindings.

Software regression coverage exercises center tap, directional holds and switching,
dead zone, release/cancel/focus loss, outside movement, diagonal hysteresis, missing
commands, pointer lift and accessibility click. Layout tests exercise all three
fragment modes, JSON preservation, overlap fallback, missing bindings and per-remote
preferences. Actual joystick behavior and TV response on the Titan remain untested.
See TEST-RESULTS-1.9.0.md for build results and limitations.
