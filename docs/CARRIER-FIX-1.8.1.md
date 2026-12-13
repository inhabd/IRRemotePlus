# 1.8.1 — reject-before-transmit carrier failure

User-supplied phone diagnostics establish that 1.8.0 parses button signals and
starts a transmission session, then rejects each one before ConsumerIrManager.transmit:

```
start NEC32 / 108 ms carrier=38028 ...
ERROR IllegalArgumentException: Carrier unsupported: 38028
```

The same log contains a 1,871,862 us imported pattern with 132 intro entries and
no declared repeat entries. It too is blocked by the carrier check, before any HAL
transmission. That explains the failed attempts recorded in this log; it does not
establish why earlier attempts in a different app failed. The original full code,
optical trace and complete hardware carrier range list were not included.

The rejection is app-side. Pronto divisor 0x006d decodes to 38028 Hz; exact range
matching can reject it when a device advertises only nominal 38000 Hz. The supplied
log establishes rejection of 38028 Hz; the exact range advertised by this particular
phone is not yet confirmed because the initial environment entries rolled out of
the previous bounded log.

Version 1.8.1 selects the nearest supported range boundary only if the requested
carrier is outside every range AND the adjustment is <=0.5% and <=200 Hz. Thus
38028 -> 38000 works for a device advertising only 38000 Hz. An in-range 38028 Hz
stays unchanged. A requested 38028 Hz cannot be changed to 36000 or 40000 Hz.
Missing range information defers to the HAL, as before. The pulse envelope remains
in the original converted microsecond timings; changing the carrier does not
rescale marks/spaces or alter the imported file.

Diagnostics retain app/device, carrier ranges and the most recent requested/actual
carrier outside the rolling event buffer. These remain available after repeated
presses or many stop events. A nearby-carrier adjustment is also recorded as an
event, and unrelated unsupported carriers continue to produce an error.

No change is made to trailing-space handling or NEC/Pronto repeat scheduling in
this fix: the supplied error establishes an earlier blocker, before those patterns
reach the HAL. Their optical behavior remains unverified.

Install `IRRemotePlus-1.8.1-debug.apk` over 1.8.0, using the same package and signing
key. Version code increases from 1800 to 1801. Do not uninstall: imported remotes,
layouts, keyboard bindings and shortcut settings remain in the app's existing data.
Then hold Volume Up once and check TV response. New diagnostics should include,
for a discrete 38000 Hz device:

```
carrierRanges=38000..38000
lastCarrier=requestedHz=38028 actualHz=38000
carrier requestedHz=38028 actualHz=38000 adjusted within rounding tolerance ...
frame=intro ...
```

If it still fails, the new diagnostics will preserve the range information and
show whether the actual Android transmit call completed or raised an exception.
Successful TV control and physical carrier/timing measurements remain pending.

Regression coverage adds eight resolver tests (discrete carrier, exact carrier,
nearest range, unavailable ranges, incompatible bands, tolerance limits, malformed
ranges) and a Robolectric Android backend test. The backend test uses a simulated
ConsumerIrManager that accepts only 38000 Hz, exercises Pronto parsing through the
real app transmitter, verifies the HAL call runs off the main thread with 38000 Hz,
checks envelope timings are unchanged and checks persistent diagnostics survive
300 subsequent log entries. This is a simulation, not a phone hardware test.

See TEST-RESULTS-1.8.1.md for the final build and verification results.
