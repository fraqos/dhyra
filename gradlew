#!/bin/sh
# Portable dhyra Gradle bootstrap. GitHub Actions generates the standard Wrapper
# before building; local runs use Gradle 9.5.1 from PATH or fetch the pinned release.
set -eu
VERSION="9.5.1"
EXPECTED_SHA256="bafc141b619ad6350fd975fc903156dd5c151998cc8b058e8c1044ab5f7b031f"

if command -v gradle >/dev/null 2>&1; then
  INSTALLED_VERSION=$(gradle --version 2>/dev/null | sed -n 's/^Gradle //p' | head -n 1 || true)
  if [ "$INSTALLED_VERSION" = "$VERSION" ]; then
    exec gradle "$@"
  fi
  echo "Gradle $VERSION is required; PATH Gradle is '${INSTALLED_VERSION:-unknown}'. Using the pinned distribution." >&2
fi

GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
DIST="$GRADLE_USER_HOME/dhyra-wrapper/gradle-$VERSION"
if [ ! -x "$DIST/bin/gradle" ]; then
  mkdir -p "$GRADLE_USER_HOME/dhyra-wrapper"
  ARCHIVE="$GRADLE_USER_HOME/dhyra-wrapper/gradle-$VERSION-bin.zip"
  if ! command -v curl >/dev/null 2>&1 || ! command -v unzip >/dev/null 2>&1; then
    echo "curl and unzip are required to download Gradle $VERSION." >&2
    exit 1
  fi
  curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ARCHIVE"
  if command -v sha256sum >/dev/null 2>&1; then
    ACTUAL_SHA256=$(sha256sum "$ARCHIVE" | awk '{print $1}')
  elif command -v shasum >/dev/null 2>&1; then
    ACTUAL_SHA256=$(shasum -a 256 "$ARCHIVE" | awk '{print $1}')
  else
    echo "sha256sum or shasum is required to verify Gradle distribution integrity." >&2
    exit 1
  fi
  if [ "$ACTUAL_SHA256" != "$EXPECTED_SHA256" ]; then
    rm -f "$ARCHIVE"
    echo "Gradle distribution checksum mismatch. Expected $EXPECTED_SHA256, got $ACTUAL_SHA256." >&2
    exit 1
  fi
  unzip -q -o "$ARCHIVE" -d "$GRADLE_USER_HOME/dhyra-wrapper"
fi
exec "$DIST/bin/gradle" "$@"
