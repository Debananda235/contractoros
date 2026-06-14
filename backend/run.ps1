# Auto-detect JAVA_HOME and start backend (PowerShell)
param(
    [switch]$Dev   # Use H2 file DB (no PostgreSQL needed)
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

function Find-JavaHome {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
        return $env:JAVA_HOME
    }
    try {
        $version = (Get-ItemProperty "HKLM:\SOFTWARE\JavaSoft\JDK").CurrentVersion
        $jdkHome = (Get-ItemProperty "HKLM:\SOFTWARE\JavaSoft\JDK\$version").JavaHome
        if ($jdkHome -and (Test-Path "$jdkHome\bin\java.exe")) { return $jdkHome }
    } catch {}
    $candidates = Get-ChildItem "C:\Program Files\Java" -Directory -Filter "jdk-*" -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending
    foreach ($dir in $candidates) {
        if (Test-Path "$($dir.FullName)\bin\java.exe") { return $dir.FullName }
    }
    return $null
}

function Load-DotEnv {
    param([string]$Path)
    if (-not (Test-Path $Path)) { return }
    Get-Content $Path | ForEach-Object {
        $line = $_.Trim()
        if ($line -eq "" -or $line.StartsWith("#")) { return }
        $eq = $line.IndexOf("=")
        if ($eq -lt 1) { return }
        $key = $line.Substring(0, $eq).Trim()
        $val = $line.Substring($eq + 1).Trim()
        if ($val.StartsWith('"') -and $val.EndsWith('"')) { $val = $val.Substring(1, $val.Length - 2) }
        [System.Environment]::SetEnvironmentVariable($key, $val, "Process")
    }
}

$javaHome = Find-JavaHome
if (-not $javaHome) {
    Write-Host ""
    Write-Host "ERROR: Could not find JDK 21+." -ForegroundColor Red
    Write-Host "Install from https://adoptium.net/"
    Write-Host ""
    exit 1
}

$env:JAVA_HOME = $javaHome
Load-DotEnv "$PSScriptRoot\.env"

$hasDbConfig = (Test-Path "$PSScriptRoot\.env") -or (Test-Path "$PSScriptRoot\application-local.yml") -or $env:DB_PASSWORD
if (-not $Dev -and -not $hasDbConfig) {
    Write-Host "No .env found - starting with H2 dev database (no PostgreSQL needed)." -ForegroundColor Yellow
    Write-Host "To use PostgreSQL: copy .env.example to .env and set DB_PASSWORD" -ForegroundColor Yellow
    Write-Host ""
    $Dev = $true
}

Write-Host "Using JAVA_HOME: $env:JAVA_HOME" -ForegroundColor Green

if ($Dev) {
    Write-Host "Profile: dev (H2 file database - no PostgreSQL required)" -ForegroundColor Yellow
    Write-Host ""
    & "$PSScriptRoot\mvnw.cmd" spring-boot:run "-Dspring-boot.run.profiles=dev"
} else {
    Write-Host "Profile: postgres (localhost:5432)" -ForegroundColor Cyan
    Write-Host "DB_USER: $env:DB_USER  DB_NAME: $env:DB_NAME" -ForegroundColor Cyan
    Write-Host "Starting Contractor OS backend..." -ForegroundColor Cyan
    Write-Host ""
    & "$PSScriptRoot\mvnw.cmd" spring-boot:run
}
