param($sdk,$xp,$ks="$HOME/.android/debug.keystore")
$ErrorActionPreference='Stop'
$bt="$sdk/build-tools/37.0.0"
$android="$sdk/platforms/android-35/android.jar"
function Check-BuildResult {if($LASTEXITCODE){throw "build failed $LASTEXITCODE"}}
& javac --release 8 -encoding UTF-8 -cp "$android;$xp" -d bin (Get-ChildItem src/*.java).FullName
Check-BuildResult
jar cf lib.jar -C bin .
& "$bt/d8.bat" --min-api 33 --lib $android --classpath $xp --output . lib.jar
Check-BuildResult
& "$bt/aapt.exe" package -f -M src/AndroidManifest.xml -A src/assets -I $android -F base.apk
Check-BuildResult
& "$bt/aapt.exe" add base.apk classes.dex
Check-BuildResult
& "$bt/zipalign.exe" -f 4 base.apk aligned.apk
Check-BuildResult
& "$bt/apksigner.bat" sign --ks $ks --ks-pass pass:android --out ../../outputs/DefaultAppPlus-0.5.15.apk aligned.apk
Check-BuildResult
& "$bt/apksigner.bat" verify ../../outputs/DefaultAppPlus-0.5.15.apk
Check-BuildResult










