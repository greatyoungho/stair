$ErrorActionPreference = 'Stop'

$repo = Split-Path -Parent $MyInvocation.MyCommand.Path
$sdk = @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, (Join-Path $env:USERPROFILE 'AppData\Local\Android\Sdk'), (Join-Path $env:LOCALAPPDATA 'Android\Sdk')) |
    Where-Object { $_ -and (Test-Path (Join-Path $_ 'platforms\android-37.0\android.jar')) } |
    Select-Object -First 1
if (-not $sdk) { throw 'Set ANDROID_HOME or install Android SDK platform android-37.0.' }
$buildTools = Join-Path $sdk 'build-tools\36.0.0'
$platformJar = Join-Path $sdk 'platforms\android-37.0\android.jar'
$studio = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr\bin'
$javac = Join-Path $studio 'javac.exe'
$jar = Join-Path $studio 'jar.exe'
if (-not (Test-Path $javac)) { $javac = 'javac.exe' }
if (-not (Test-Path $jar)) { $jar = 'jar.exe' }

foreach ($path in @($platformJar, (Join-Path $buildTools 'aapt.exe'), (Join-Path $buildTools 'd8.bat'), $javac)) {
    if (-not (Test-Path $path)) { throw "Required Android build tool was not found: $path" }
}

$build = Join-Path $repo 'app\build'
$classes = Join-Path $build 'classes'
$dex = Join-Path $build 'dex'
$apkDir = Join-Path $build 'apk'
New-Item -ItemType Directory -Force $classes, $dex, $apkDir | Out-Null

$source = Join-Path $repo 'app\src\main\java\com\example\stairdash\MainActivity.java'
$manifest = Join-Path $repo 'app\src\main\AndroidManifest.xml'
& $javac -encoding UTF-8 -source 8 -target 8 -bootclasspath $platformJar -d $classes $source
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }

$baseApk = Join-Path $apkDir 'base.apk'
& (Join-Path $buildTools 'aapt.exe') package -f -M $manifest -I $platformJar -F $baseApk
if ($LASTEXITCODE -ne 0) { throw 'Android manifest packaging failed.' }

$classFiles = Get-ChildItem $classes -Recurse -Filter '*.class' | ForEach-Object FullName
$env:PATH = (Split-Path $javac) + ';' + $env:PATH
& (Join-Path $buildTools 'd8.bat') --min-api 23 --lib $platformJar --output $dex $classFiles
if ($LASTEXITCODE -ne 0) { throw 'DEX conversion failed.' }

$unsigned = Join-Path $apkDir 'game-unsigned.apk'
Copy-Item $baseApk $unsigned -Force
Push-Location $dex
try { & $jar uf $unsigned 'classes.dex' } finally { Pop-Location }
if ($LASTEXITCODE -ne 0) { throw 'APK assembly failed.' }

$aligned = Join-Path $apkDir 'game-aligned.apk'
& (Join-Path $buildTools 'zipalign.exe') -f 4 $unsigned $aligned
if ($LASTEXITCODE -ne 0) { throw 'APK alignment failed.' }

$keystore = Join-Path $env:USERPROFILE '.android\debug.keystore'
if (-not (Test-Path $keystore)) {
    $keytool = Join-Path (Split-Path $javac) 'keytool.exe'
    & $keytool -genkeypair -v -keystore $keystore -storepass android -alias androiddebugkey -keypass android -dname 'CN=Android Debug,O=Android,C=US' -keyalg RSA -keysize 2048 -validity 10000
    if ($LASTEXITCODE -ne 0) { throw 'Debug signing key creation failed.' }
}

$output = Join-Path $repo 'artifacts\계단대시.apk'
& (Join-Path $buildTools 'apksigner.bat') sign --ks $keystore --ks-pass pass:android --key-pass pass:android --out $output $aligned
if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }

Write-Output "Built APK: $output"
