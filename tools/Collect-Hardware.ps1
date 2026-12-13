param([string]$Adb = 'adb', [string]$Serial, [string]$OutputDirectory)
$ErrorActionPreference = 'Stop'
if (-not $OutputDirectory) {
    $OutputDirectory = Join-Path (Split-Path $PSScriptRoot -Parent) ('artifacts/hardware-' + (Get-Date -Format yyyyMMdd-HHmmss))
}
$deviceList = & $Adb devices -l
if ($LASTEXITCODE -ne 0) { throw 'Cannot run ADB.' }
$deviceList
if (-not $Serial) {
    $connected = @($deviceList | Where-Object { $_ -match '^\S+\s+device\b' })
    if ($connected.Count -ne 1) { throw 'Connect exactly one authorized device or pass -Serial.' }
    $Serial = ($connected[0] -split '\s+')[0]
}
$deviceState = & $Adb -s $Serial get-state
if ($LASTEXITCODE -ne 0 -or $deviceState -ne 'device') { throw 'Selected device is not authorized and ready.' }
New-Item -ItemType Directory -Force $OutputDirectory | Out-Null
$deviceList | Set-Content (Join-Path $OutputDirectory 'adb-devices.txt')
foreach ($property in @('ro.product.manufacturer','ro.product.model','ro.build.fingerprint','ro.build.version.release','ro.build.version.sdk')) {
    $value = & $Adb -s $Serial shell getprop $property
    "$property=$value" | Add-Content (Join-Path $OutputDirectory 'device.txt')
}
& $Adb -s $Serial shell pm list features | Select-String 'consumerir' | Set-Content (Join-Path $OutputDirectory 'ir-feature.txt')
& $Adb -s $Serial shell dumpsys package org.inhabd.irremote.plus | Set-Content (Join-Path $OutputDirectory 'installed-package.txt')
& $Adb -s $Serial logcat -d -v threadtime -s 'IRRemotePlus:D' '*:S' | Set-Content (Join-Path $OutputDirectory 'ir-diagnostics.txt')
Write-Output "Saved metadata and existing IR logs to $OutputDirectory. No IR signals were sent. Record TV observations and optical measurements separately."
