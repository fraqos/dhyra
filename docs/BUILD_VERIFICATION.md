# DHYRA 2.6.9 — local source, tab-memory regression and workflow verification

This report records checks performed on the exact 2.6.9 source tree before packaging. It does **not** claim a completed Android APK build.

## Results

- `scripts/check-compose-contracts.py`: 138/138 source-contract checks passed.
- `scripts/check-crash-safety.py`: 29/29 crash/lifecycle source checks passed.
- `TabMemoryPolicyTest.runChecks()` compiled and executed with `kotlinc` using temporary JUnit/package compatibility stubs; the actual policy and test source passed, including the normal-device 900 MiB case and the 768/767 MiB boundary. This is a focused JVM check, not a substitute for the complete Gradle unit-test task.
- `TabMemoryPolicyTest.normalDevicesKeepTwoLiveWebViews` is corrected by aligning the healthy-headroom threshold with the test fixture (900 MiB available); a new boundary test confirms 768 MiB permits two live renderers and 767 MiB falls back to one.
- `scripts/validate-ci-config.py`: CI preflight passed; version, versionCode, AGP, Kotlin, Gradle, JDK, SDK, Build Tools, task declarations and wrapper checksum metadata are synchronized.
- GitHub Actions workflow YAML parsed successfully.
- All 29 inline workflow `run:` blocks passed `bash -n`.
- All 22 Android and benchmark XML files parsed; default/English/Indonesian string key parity is checked by source contracts.
- `node --check app/src/main/assets/PageTranslation.js`, `node scripts/test-page-translation.cjs` and `node scripts/test-translation-retries.cjs` passed.
- The Shields filter engine plus its JVM test class compiled and ran through `runChecks()` using a temporary local `java.util.regex`-backed compatibility stub for the RE2/J API and a minimal JUnit assertion stub. This validates the new logic and Kotlin syntax but does **not** exercise the actual RE2/J implementation or Gradle test task.
- ZIP integrity and path layout were checked after packaging; no build outputs, caches, `.git`, `.idea` or local signing secrets are included.

## Not verified in this environment

- A full Gradle Android build, Android Lint, APK install, APK size, release signing or Play-ready artifact.
- Runtime behavior on an emulator or physical device.
- WebView-provider-specific multi-profile deletion, renderer crashes, memory pressure and website compatibility.
- Live download/update success for every remote filter subscription.

The current environment has JDK 21 and `kotlinc`, but no installed Android SDK, ADB or Gradle distribution. The source ZIP intentionally omits `gradle-wrapper.jar`; GitHub Actions generates and checksum-verifies it in the actual extracted Android project root before build tasks run.

## Before release

Use the workflow in `.github/workflows/build.yml`. Require success from Kotlin compile, test Kotlin compile, `testDebugUnitTest`, `lintDebug`, debug APK validation and—when requested—release APK validation. Then complete `docs/MANUAL_TEST_CHECKLIST.md` and the privacy-specific checks in `docs/FOCUS_PRIVACY_MODEL.md` and `docs/SPACE_PRIVACY.md` on a real device.
