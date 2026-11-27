# =============================================================================
# Script One-Click Setup XAMPP untuk SisaRasa (Backend PHP & Database MySQL)
# Jalankan di PowerShell dari dalam folder "Project UAS"
# =============================================================================

$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$apiSource = Join-Path $scriptDir "sisarasa_api"
$sqlFile   = Join-Path $scriptDir "sisarasa_db.sql"

$xamppRoot = $null
$runningHttpd = Get-Process httpd -ErrorAction SilentlyContinue | Select-Object -First 1
if ($runningHttpd -and $runningHttpd.Path) {
    $candidate = Split-Path -Parent (Split-Path -Parent (Split-Path -Parent $runningHttpd.Path))
    if (Test-Path (Join-Path $candidate "htdocs")) {
        $xamppRoot = $candidate
    }
}
if (-not $xamppRoot) {
    foreach ($dir in @("C:\xampp", "D:\xampp", "E:\xampp")) {
        if (Test-Path (Join-Path $dir "htdocs")) {
            $xamppRoot = $dir
            break
        }
    }
}

Write-Host "=== Setup SisaRasa Backend ke XAMPP ===" -ForegroundColor Cyan

if (-not $xamppRoot) {
    Write-Host "ERROR: Folder htdocs XAMPP tidak ditemukan di C:\xampp, D:\xampp, atau E:\xampp." -ForegroundColor Red
    exit 1
}

$htdocsDst = Join-Path $xamppRoot "htdocs\sisarasa_api"
$mysqlExe  = Join-Path $xamppRoot "mysql\bin\mysql.exe"

if (Test-Path $htdocsDst) {
    Remove-Item -Path $htdocsDst -Recurse -Force
}
Copy-Item -Path $apiSource -Destination $htdocsDst -Recurse -Force
Write-Host "[1/2] Berhasil menyalin folder PHP API ke: $htdocsDst" -ForegroundColor Green

if (Test-Path $mysqlExe) {
    try {
        Get-Content -Path $sqlFile -Raw -Encoding UTF8 | & $mysqlExe -u root
        Write-Host "[2/2] Berhasil mengimport database sisarasa_db ke MySQL XAMPP!" -ForegroundColor Green
    } catch {
        Write-Host "[2/2] Gagal import otomatis ke MySQL. Pastikan service MySQL di XAMPP Control Panel sudah START, lalu import manual file sisarasa_db.sql via http://localhost/phpmyadmin" -ForegroundColor Yellow
    }
} else {
    Write-Host "[2/2] mysql.exe tidak ditemukan. Import manual file sisarasa_db.sql lewat http://localhost/phpmyadmin" -ForegroundColor Yellow
}

Write-Host "`nTes API di browser: http://localhost/sisarasa_api/get_merchants.php" -ForegroundColor Cyan
Write-Host "Default URL di Emulator Android: http://10.0.2.2/sisarasa_api/" -ForegroundColor Cyan
