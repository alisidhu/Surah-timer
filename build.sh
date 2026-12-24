#!/usr/bin/env bash
# Builds surah-timer.apk without Gradle.
#   ./build.sh        build and sign
#   ./build.sh test   run the time and link tests
# Needs a JDK (11 to 21) and the Android SDK (build-tools and one platform).
# Signing: KEYSTORE (default key.jks), KEY_ALIAS (default k), KEYSTORE_PASS.
set -euo pipefail
cd "$(dirname "$0")"
OUT=build; rm -rf "$OUT"; mkdir -p "$OUT/classes"
PKG=src/com/alisidhu/surahtimer

if [ "${1:-}" = test ]; then
  javac -encoding UTF-8 -d "$OUT/classes" $PKG/Clock.java tests/ClockTest.java
  exec java -cp "$OUT/classes" com.alisidhu.surahtimer.ClockTest
fi

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK" ]; then
  for d in "$HOME/Library/Android/sdk" "$HOME/Android/Sdk" /usr/lib/android-sdk; do
    [ -d "$d" ] && SDK="$d" && break
  done
fi
[ -n "$SDK" ] || { echo "Android SDK not found, set ANDROID_HOME"; exit 1; }
BT=$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1 || true)
[ -n "$BT" ] && PATH="$BT:$PATH"
JAR=$(ls -d "$SDK"/platforms/android-*/android.jar | sort -V | tail -1)
KEYSTORE="${KEYSTORE:-key.jks}"
if [ -z "${KEYSTORE_PASS:-}" ]; then
  [ -f "$KEYSTORE" ] || echo "No signing key yet, making one. Choose a password of 6 or more characters."
  read -r -s -p "Keystore password: " KEYSTORE_PASS; echo
fi
export KEYSTORE_PASS
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storepass:env KEYSTORE_PASS -alias "${KEY_ALIAS:-k}" \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Surah Timer"
  echo "Created $KEYSTORE. Keep it: updates must be signed with the same key."
fi

javac -encoding UTF-8 -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d "$OUT/classes" $PKG/*.java
if command -v d8 >/dev/null; then
  d8 --release --min-api 23 --lib "$JAR" --output "$OUT" $(find "$OUT/classes" -name '*.class')
else
  dalvik-exchange --dex --min-sdk-version=23 --output="$OUT/classes.dex" "$OUT/classes"
fi
aapt package -f -M AndroidManifest.xml -S res -I "$JAR" -F "$OUT/unsigned.apk"
(cd "$OUT" && aapt add unsigned.apk classes.dex)
zipalign -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
apksigner sign --ks "$KEYSTORE" --ks-key-alias "${KEY_ALIAS:-k}" --ks-pass env:KEYSTORE_PASS \
  --min-sdk-version 23 --out "$OUT/surah-timer.apk" "$OUT/aligned.apk"
echo "Built $OUT/surah-timer.apk"
