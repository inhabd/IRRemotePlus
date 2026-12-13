param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$SdkRoot = $env:ANDROID_HOME
)
$ErrorActionPreference = 'Stop'
if (-not $JavaHome -or -not $SdkRoot) { throw 'Set JAVA_HOME (JDK 17) and ANDROID_HOME (SDK 33), or pass -JavaHome and -SdkRoot.' }
$repoRoot = Split-Path $PSScriptRoot -Parent
$env:JAVA_HOME = (Resolve-Path -LiteralPath $JavaHome).Path
$env:ANDROID_HOME = (Resolve-Path -LiteralPath $SdkRoot).Path
$keyPath = Join-Path $repoRoot '.signing/debug.keystore'
if (-not (Test-Path -LiteralPath $keyPath)) {
    New-Item -ItemType Directory -Force (Join-Path $repoRoot '.signing') | Out-Null
    & "$env:JAVA_HOME/bin/keytool.exe" -genkeypair -keystore $keyPath -storepass android -keypass android -alias androiddebugkey -dname 'CN=IR Remote Plus Development' -keyalg RSA -keysize 2048 -validity 10000
    if ($LASTEXITCODE -ne 0) { throw 'Development key generation failed.' }
}
Push-Location -LiteralPath $repoRoot
try {
    & ./gradlew.bat --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
    if ($LASTEXITCODE -ne 0) { throw 'Build/test/lint failed; see Gradle output.' }
    $apkPath = Join-Path $repoRoot 'app/build/outputs/apk/debug/app-debug.apk'
    & "$env:ANDROID_HOME/build-tools/33.0.2/apksigner.bat" verify --verbose $apkPath
    if ($LASTEXITCODE -ne 0) { throw 'APK signature validation failed.' }
    & "$env:ANDROID_HOME/build-tools/33.0.2/zipalign.exe" -c 4 $apkPath
    if ($LASTEXITCODE -ne 0) { throw 'APK alignment validation failed.' }
    Get-FileHash -LiteralPath $apkPath -Algorithm SHA256
} finally { Pop-Location }
