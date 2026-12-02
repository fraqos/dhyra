# Build instructions — DHYRA 2.6.9

## GitHub Actions build

The workflow supports either of these repository layouts:

- **Project at repository root:** commit this source tree, including `.github/workflows/build.yml`. No source ZIP is required.
- **Project ZIP:** commit exactly one DHYRA source ZIP and the workflow. The archive is checked for unsafe paths, symlinks and integrity before extraction.

If both layouts are present, the workflow prefers the ZIP. Keep it synchronized with the root source or remove it to avoid building an older copy by mistake.

The workflow generates and checksum-verifies the Gradle Wrapper, resolves dependencies, compiles Kotlin and test Kotlin, runs unit tests, lint and benchmark compilation, builds the debug APK, and packages the output with hashes. It is manual-only: commit/push does not start a build. Open the **Actions** tab, choose **DHYRA Android CI (manual single run)**, and select **Run workflow**.

Download the generated `dhyra-v2.6.9-build-*` artifact. It contains the APK, a clean source archive and SHA-256 checksums.

## Release build

Set `build_release=true` in the manual workflow inputs. Release signing is optional. To sign, also set `sign_release=true` and provide these repository Actions secrets:

- `DHYRA_RELEASE_KEYSTORE_BASE64`
- `DHYRA_RELEASE_STORE_PASSWORD`
- `DHYRA_RELEASE_KEY_ALIAS`
- `DHYRA_RELEASE_KEY_PASSWORD`

Never put a keystore, password, `local.properties` or signing file into the source ZIP.

The workflow measures every release APK against **11,000,000 bytes (11 MB)**. A file above the limit is still uploaded for diagnosis but is reported as over target; the project does not claim the target until a real release APK passes this check.

## Toolchain and local build

The workflow is pinned to JDK 21, Gradle 9.5.1, Android Gradle Plugin 9.3.1, Kotlin Gradle Plugin 2.4.21, Android SDK Platform 37.1 and Build Tools 36.0.0. The source ZIP intentionally omits `gradle-wrapper.jar`; CI generates and checksum-verifies it before using `./gradlew`.

For local builds, install the same JDK/SDK toolchain and generate the wrapper in the project root before running. The checked-in `gradlew` scripts do not include `gradle-wrapper.jar`:

```bash
./gradlew :app:compileDebugKotlin :app:compileDebugUnitTestKotlin :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

## Optional device benchmark

`run_macrobenchmark=true` invokes the optional connected Macrobenchmark job and requires an authorized physical Android 14+ device on a self-hosted runner labelled `android-physical`. A hosted CI build does not produce physical-device performance claims.
