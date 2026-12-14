# IR Remote Plus 1.10.2 validation

- Version 1.10.2-plus (2002), branch ir-remote-plus, same application ID and signing configuration.
- 76 unit/Robolectric tests; zero failures or errors in the final run. Build tasks: assembleDebug, testDebugUnitTest, lintDebug.
- Geometry regression covers 24 width/density combinations: 320, 360, 393, 432, 480, 574, 600 and 720dp, each at densities 1/2/3. Bounds, circular joystick clearance, rectangular controls and pairwise separation remain checked.
- At 574dp: center shifts from 251dp to 344.4dp (60% of viewport width); diameter grows 25%. A dedicated regression asserts the shift and size. Home/Back move closer while Settings/Input retain upper/lower-right placement. Volume stays in a separate right column.
- Wide layout adds 40dp of panel height to maintain clearance; narrow layout retains the preceding compact geometry. No controls overlap the joystick or media row in final native renders.
- Added 574×574dp native screenshot test alongside the existing 360×360dp case. Square and full-remote renders visually reviewed. These are native Robolectric renders, not physical Titan captures. The fixture is representative, with synthetic test codes.
- Source import/export data, manual mappings, physical keyboard bindings, Quick Access settings and IR/repeat behaviour remain covered by existing tests. Runtime IR engine, parser and keyboard code are unchanged.
- APK signature v1/v2 and alignment verified; same certificate SHA256 89a5ad8ac826076594ab727caa3ba46b0cad9765472562a6918c0a6ea5385583. SHA256SUMS.txt accompanies release artifacts.
- Lint remains non-clean: 39 Error, 3 Fatal, 336 Warning inherited findings; abortOnError=false. The label-fit helper uses the public TextViewCompat API.
- GPLv3, offline operation, no telemetry and existing permissions retained. Physical phone/TV tests, optical timing and tactile reach/haptics are pending for this build.

See [design and use](TITAN-ORBIT.md). Update the app; no reimport needed.
