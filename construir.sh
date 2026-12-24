#!/usr/bin/env bash
# Compila y firma sin Gradle build/orilla.apk y build/orilla-musica.apk, que además ve qué canción suena.
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-$HOME/Android/Sdk}"; BT="$SDK/build-tools/36.1.0"; JAR="$SDK/platforms/android-35/android.jar"
rm -rf build; mkdir -p build/{pc,gen,clases,dex}
javac -d build/pc src/dev/nonit0/orilla/{Escena,Cuadro,Dibujo,Astro,Idioma,Catalan,Tema}.java prueba/*.java
java -Djava.awt.headless=true -cp build/pc Dibujos res/drawable
"$BT/aapt2" compile --dir res -o build/res.zip
sed '/<!-- musica:/,/<!-- fin musica -->/d' AndroidManifest.xml > build/normal.xml
"$BT/aapt2" link -o build/orilla.base.apk -I "$JAR" --manifest build/normal.xml --custom-package dev.nonit0.orilla --java build/gen build/res.zip
"$BT/aapt2" link -o build/orilla-musica.base.apk -I "$JAR" --manifest AndroidManifest.xml --custom-package dev.nonit0.orilla build/res.zip
javac -nowarn --release 11 -cp "$JAR" -d build/clases $(find src build/gen -name '*.java')
"$BT/d8" --release --min-api 26 --lib "$JAR" --output build/dex $(find build/clases -name '*.class')
# La clave se crea una vez y no va al repo. Sin ella no se puede actualizar la app ya instalada.
[ -f clave.pass ] || (umask 077; openssl rand -hex 16 > clave.pass)
[ -f clave.jks ] || keytool -genkeypair -keystore clave.jks -storepass:file clave.pass -alias orilla -keyalg RSA -keysize 2048 -validity 20000 -dname "CN=Orilla" 2>/dev/null
for A in orilla orilla-musica; do
  (cd build/dex && zip -q "../$A.base.apk" classes.dex)
  "$BT/zipalign" -f 4 "build/$A.base.apk" "build/$A.alineado.apk"
  "$BT/apksigner" sign --ks clave.jks --ks-pass file:clave.pass --out "build/$A.apk" "build/$A.alineado.apk"
  "$BT/apksigner" verify "build/$A.apk"
  echo "== $A"; "$BT/aapt2" dump badging "build/$A.apk" | grep -E "^package|permission"
  "$BT/aapt2" dump xmltree --file AndroidManifest.xml "build/$A.apk" | grep -c NOTIFICATION_LISTENER || true
done
ls -l build/orilla.apk build/orilla-musica.apk
