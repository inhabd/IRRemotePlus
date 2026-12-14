# IR Remote Plus 1.10.1 validation

- Branch: ir-remote-plus. Version 1.10.1-plus (2001); application ID org.inhabd.irremote.plus unchanged.
- Build: assembleDebug, testDebugUnitTest and lintDebug completed successfully.
- 74 unit/Robolectric tests passed; zero failures/errors. Existing transmission, repeat, carrier, gesture and haptic tests pass.
- Geometry checks cover 15 combinations of widths 320/360/393/432/480dp and density 1/2/3. Native targets are at least 48dp high; satellites are 56dp circles. Checks include bounds, pairwise rectangular clearance, joystick circular touch clearance and the separate volume rail.
- Replacement tests cover decorated circular imports, duplicate removal, manual override/missing target, stable semantic mappings, unchanged source serialization and preferences. Added sparse-import regression verifies removal of a very large vertical gap while preserving source IR codes and row order.
- Main controls fit below the toolbar in the 360×360dp square native render. Full hierarchy render also reviewed for keypad grouping, white labels, color continuity and absence of large blank gaps. Synthetic fixture follows the supplied screenshots; exact source remote was not provided.
- APK signing verified with v1/v2 signatures and existing certificate SHA256 89a5ad8ac826076594ab727caa3ba46b0cad9765472562a6918c0a6ea5385583. zipalign check passed. Existing signing configuration unchanged.
- APK SHA256: 063b0c4cf2e47924678c2dcc2f5b7fd3e583d817fe045f61d20149d166f3593b.
- Target SDK remains 33, minimum 19; Android 17 hardware testing is pending. No new permissions or runtime dependencies; no INTERNET permission or telemetry added. GPLv3 retained.
- The IR engine, carrier correction, Pronto parser, keyboard bindings, Quick Access implementation and repeat behaviour were not changed.
- Lint is NOT clean: 39 Error, 3 Fatal, 336 Warning findings remain. The inherited configuration uses abortOnError=false; counts match the preceding release.
- No physical Titan installation, optical timing measurement, TV response or tactile haptic test was performed for this version. Software renders and signing validation do not establish hardware compatibility.

See [design and use](TITAN-ORBIT.md). Select Navigation controls → Titan Orbit replaces navigation; no reimport required.
