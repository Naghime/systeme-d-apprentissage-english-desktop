set -e
cd "$(dirname "$0")"
: "${KS_PASS:?set KS_PASS to the signing keystore password}"
export KS_PASS
mkdir -p android/assets
python3 build.py && cp English-Darija.html android/assets/index.html
cd android
JAR=$(ls /usr/lib/android-sdk/platforms/*/android.jar | head -1)
rm -rf out && mkdir -p out/classes
javac -nowarn --release 8 -encoding utf-8 -cp $JAR -d out/classes src/ma/english/darija/MainActivity.java
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/classes
aapt package -f -0 arsc -M AndroidManifest.xml -S res -A assets -I $JAR -F out/u.apk
(cd out && aapt add u.apk classes.dex >/dev/null)
zipalign -f -p 4 out/u.apk out/a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -alias k -keyalg RSA -keysize 2048 -validity 10000 -storepass:env KS_PASS -keypass:env KS_PASS -dname CN=EnglishDarija
apksigner sign --ks key.jks --ks-pass env:KS_PASS --out ../English-Darija.apk out/a.apk
