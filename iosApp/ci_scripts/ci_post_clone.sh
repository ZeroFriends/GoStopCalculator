#!/bin/sh
set -eu

JDK_BUNDLE="$HOME/Library/Java/JavaVirtualMachines/temurin-21.jdk"
JDK_HOME="$JDK_BUNDLE/Contents/Home"

if [ -x "$JDK_HOME/bin/java" ]; then
  echo "JDK 21 already installed at $JDK_HOME"
  "$JDK_HOME/bin/java" -version
  exit 0
fi

ARCH="$(uname -m)"
case "$ARCH" in
  arm64) ADOPTIUM_ARCH="aarch64" ;;
  x86_64) ADOPTIUM_ARCH="x64" ;;
  *)
    echo "Unsupported architecture: $ARCH" >&2
    exit 1
    ;;
esac

TMP_TAR="$(mktemp -t temurin21.XXXXXX.tar.gz)"
trap 'rm -f "$TMP_TAR"' EXIT

JDK_URL="https://api.adoptium.net/v3/binary/latest/21/ga/mac/${ADOPTIUM_ARCH}/jdk/hotspot/normal/eclipse"
echo "Downloading Temurin JDK 21 (${ADOPTIUM_ARCH}) from Adoptium..."
curl -fSL --retry 3 --retry-delay 2 "$JDK_URL" -o "$TMP_TAR"

mkdir -p "$JDK_BUNDLE"
tar -xzf "$TMP_TAR" -C "$JDK_BUNDLE" --strip-components=1

if [ ! -x "$JDK_HOME/bin/java" ]; then
  echo "Expected java binary not found at $JDK_HOME/bin/java" >&2
  exit 1
fi

echo "Installed Temurin JDK 21 at $JDK_HOME"
"$JDK_HOME/bin/java" -version
