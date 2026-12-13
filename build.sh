#!/usr/bin/env bash
# Build Turn On My Server APK manual (aapt2+javac+d8+zipalign+apksigner), tanpa Gradle.
# Adaptasi dari skill android-apk-build, ditambah dukungan jar di libs/.
set -euo pipefail
cd "$(dirname "$0")"
PROJ="$PWD"
OUT="${1:-$PROJ/Turn-On-My-Server-v2.11.apk}"
KEYSTORE="$PROJ/keystore/app-release.keystore"
ALIAS="app"

export JAVA_HOME="${JAVA_HOME:-$HOME/jdk17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/sdk}"
# Catatan: d8 dari build-tools 34.0.0 (R8 8.2) crash NPE saat mendex JSch
# mwiede; build-tools 35.0.0 berhasil, jadi dahulukan 35.0.0 bila ada.
if [ -x "$ANDROID_HOME/build-tools/35.0.0/d8" ]; then
  export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/35.0.0:$ANDROID_HOME/platform-tools:$PATH"
else
  export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/34.0.0:$ANDROID_HOME/platform-tools:$PATH"
fi
ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"

# JSch (mwiede) tidak dibundel di repo: unduh dari Maven Central + verifikasi SHA-256.
if [ ! -f "$PROJ/libs/jsch.jar" ]; then
  mkdir -p "$PROJ/libs"
  echo "Mengunduh JSch 0.2.26 dari Maven Central..."
  curl -fL -o "$PROJ/libs/jsch.jar" \
    https://repo1.maven.org/maven2/com/github/mwiede/jsch/0.2.26/jsch-0.2.26.jar
  echo "5ad82d1a9534404d0a519c525e796c8ef69f4fe47b19bc4d16bbd296686ac9f2  $PROJ/libs/jsch.jar" | sha256sum -c -
fi

BUILD_DIR="$(mktemp -d)"
trap 'rm -rf "$BUILD_DIR"' EXIT

# Keystore: buat bila belum ada, password hanya di keystore/README.txt lokal.
if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  STOREPASS="$(head -c 24 /dev/urandom | base64 | tr -d '/+=' | head -c 20)"
  keytool -genkeypair -v -keystore "$KEYSTORE" -alias "$ALIAS" \
    -keyalg RSA -keysize 2048 -validity 9125 \
    -storepass "$STOREPASS" -keypass "$STOREPASS" \
    -dname "CN=Turn On My Server, O=Local, C=ID" >/dev/null 2>&1
  {
    echo "Keystore APK Turn On My Server (JANGAN dibagikan, JANGAN dimasukkan ke APK atau Drive publik)"
    echo "File: $KEYSTORE"
    echo "Alias: $ALIAS"
    echo "Storepass: $STOREPASS"
    echo "Keypass: $STOREPASS"
  } > "$(dirname "$KEYSTORE")/README.txt"
  chmod 600 "$KEYSTORE" "$(dirname "$KEYSTORE")/README.txt"
  echo "Keystore baru dibuat (password di keystore/README.txt)"
else
  STOREPASS="$(grep -iE '^Storepass[[:space:]]*:' "$(dirname "$KEYSTORE")/README.txt" | head -1 | sed 's/^[^:]*: *//')"
fi

# 1. Resource (proyek ini tanpa res/, UI programatik)
COMPILED="$BUILD_DIR/compiled.zip"
if [ -d "$PROJ/res" ] && [ -n "$(find "$PROJ/res" -type f -print -quit)" ]; then
  aapt2 compile --dir "$PROJ/res" -o "$COMPILED"
fi

# 2. Link APK unsigned
UNSIGNED="$BUILD_DIR/app-unsigned.apk"
mkdir -p "$BUILD_DIR/gen"
LINK_ARGS=(link -o "$UNSIGNED" --manifest "$PROJ/AndroidManifest.xml" -I "$ANDROID_JAR" --auto-add-overlay --java "$BUILD_DIR/gen")
[ -f "$COMPILED" ] && LINK_ARGS+=("$COMPILED")
aapt2 "${LINK_ARGS[@]}"

# 3. Compile Java + jar libs
mkdir -p "$BUILD_DIR/classes"
CP="$ANDROID_JAR"
for j in "$PROJ"/libs/*.jar; do [ -f "$j" ] && CP="$CP:$j"; done
mapfile -t JAVA_FILES < <(find "$PROJ/src" "$BUILD_DIR/gen" -name '*.java')
javac --release 8 -encoding UTF-8 -cp "$CP" -d "$BUILD_DIR/classes" "${JAVA_FILES[@]}"

# 4. Dex (classes + jar libs)
mkdir -p "$BUILD_DIR/dex"
(cd "$BUILD_DIR/classes" && jar cf "$BUILD_DIR/classes.jar" .)
D8_INPUTS=("$BUILD_DIR/classes.jar")
for j in "$PROJ"/libs/*.jar; do [ -f "$j" ] && D8_INPUTS+=("$j"); done
d8 --lib "$ANDROID_JAR" --min-api 24 --output "$BUILD_DIR/dex" "${D8_INPUTS[@]}"

# 5. Masukkan dex ke APK
cp "$UNSIGNED" "$BUILD_DIR/app-dex.apk"
(cd "$BUILD_DIR/dex" && zip -q -r "$BUILD_DIR/app-dex.apk" classes*.dex)

# 6. Align + sign
zipalign -f -p 4 "$BUILD_DIR/app-dex.apk" "$BUILD_DIR/app-aligned.apk"
apksigner sign --ks "$KEYSTORE" --ks-key-alias "$ALIAS" \
  --ks-pass "pass:$STOREPASS" --key-pass "pass:$STOREPASS" \
  --out "$OUT" "$BUILD_DIR/app-aligned.apk"

echo "--- aapt2 dump badging ---"
aapt2 dump badging "$OUT" | head -8
echo "--- apksigner verify ---"
apksigner verify --verbose "$OUT"
echo "--- isi APK ---"
unzip -l "$OUT"
ls -la "$OUT"
echo "APK jadi: $OUT"
