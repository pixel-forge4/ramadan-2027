#!/bin/bash
set -e
BT=/tmp/sdk/android-14
AJ=/tmp/sdk/android-34/android.jar
cd /tmp/ram/src
rm -rf b && mkdir -p b/gen b/cls b/dex
$BT/aapt2 compile --dir res -o b/res.zip
$BT/aapt2 link -o b/base.apk -I $AJ --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 36 --version-code ${VC:-4} --version-name ${VN:-3.1} b/res.zip -A assets --java b/gen
java -jar /tmp/ecj.jar -source 8 -target 8 -nowarn -encoding UTF-8 -cp $AJ -d b/cls b/gen/com/pixelforge/ramadan/R.java src/com/pixelforge/ramadan/*.java
java -cp $BT/lib/d8.jar com.android.tools.r8.D8 --release --min-api 24 --lib $AJ --output b/dex $(find b/cls -name '*.class')
cp b/base.apk b/unsigned.apk && ( cd b/dex && zip -q -j ../unsigned.apk classes.dex ) && cd /tmp/ram/src
$BT/zipalign -f 4 b/unsigned.apk b/aligned.apk
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias key -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Ramadan Test"
java -jar $BT/lib/apksigner.jar sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --out ramadan.apk b/aligned.apk
java -jar $BT/lib/apksigner.jar verify ramadan.apk | head -3
ls -l ramadan.apk
