# Create the contractoros database (reads password from .env)
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not (Test-Path ".env")) {
    Write-Host "ERROR: .env file not found. Copy .env.example to .env first." -ForegroundColor Red
    exit 1
}

Get-Content ".env" | ForEach-Object {
    $line = $_.Trim()
    if ($line -eq "" -or $line.StartsWith("#")) { return }
    $eq = $line.IndexOf("=")
    if ($eq -lt 1) { return }
    $key = $line.Substring(0, $eq).Trim()
    $val = $line.Substring($eq + 1).Trim()
    [System.Environment]::SetEnvironmentVariable($key, $val, "Process")
}

$dbName = if ($env:DB_NAME) { $env:DB_NAME } else { "contractoros" }
$dbUser = if ($env:DB_USER) { $env:DB_USER } else { "postgres" }
$dbHost = if ($env:DB_HOST) { $env:DB_HOST } else { "localhost" }
$dbPort = if ($env:DB_PORT) { $env:DB_PORT } else { "5432" }

$psql = "C:\Program Files\PostgreSQL\18\bin\psql.exe"
if (-not (Test-Path $psql)) {
    $psql = (Get-Command psql -ErrorAction SilentlyContinue).Source
}
if (-not $psql) {
    Write-Host "ERROR: psql not found. Create the database manually in pgAdmin:" -ForegroundColor Red
    Write-Host "  CREATE DATABASE $dbName;"
    exit 1
}

$env:PGPASSWORD = $env:DB_PASSWORD
Write-Host "Creating database '$dbName' on $dbHost`:$dbPort ..." -ForegroundColor Cyan

$result = & $psql -U $dbUser -h $dbHost -p $dbPort -c "CREATE DATABASE $dbName;" 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "Database '$dbName' created successfully." -ForegroundColor Green
    Write-Host "Now run: .\run.ps1" -ForegroundColor Green
} elseif ($result -match "already exists") {
    Write-Host "Database '$dbName' already exists. Run: .\run.ps1" -ForegroundColor Yellow
} else {
    Write-Host $result -ForegroundColor Red
    exit 1
}
