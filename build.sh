#!/bin/sh
set -e
JH=/Users/xushunyang/Documents/Trae-CN/siyecao-tv-all/build-tv/jdk-17.0.13+11/Contents/Home
export JAVA_HOME=$JH
export PATH=$JH/bin:$PATH
SDK=/Users/xushunyang/Documents/Trae-CN/siyecao-tv-all/build-tv/android-sdk
BT=$SDK/build-tools/37.0.0
AJ=$SDK/platforms/android-37/android.jar
cd "$(dirname "$0")"
rm -rf build
mkdir -p build/classes build/dex
"$JH/bin/javac" -source 8 -target 8 -bootclasspath "$AJ" -d build/classes $(find src -name '*.java')
"$JH/bin/jar" cf build/classes.jar -C build/classes .
"$BT/d8" --lib "$AJ" --min-api 21 --output build/dex build/classes.jar
cp build/dex/classes.dex build/classes.dex
"$BT/aapt" package -f -M AndroidManifest.xml -I "$AJ" -F build/base.apk
(cd build && "$BT/aapt" add base.apk classes.dex)
"$BT/zipalign" -f 4 build/base.apk build/aligned.apk
if [ ! -f tvclock.keystore ]; then
  "$JH/bin/keytool" -genkeypair -keystore tvclock.keystore -alias tvclock \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass tvclock123 -keypass tvclock123 -dname "CN=tvclock,O=trae,C=CN"
fi
"$BT/apksigner" sign --ks tvclock.keystore --ks-pass pass:tvclock123 \
  --key-pass pass:tvclock123 --out tvclock-2.0.apk build/aligned.apk
"$BT/apksigner" verify --print-certs tvclock-2.0.apk | head -3
ls -lh tvclock-2.0.apk
