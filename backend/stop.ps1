# Stop any Contractor OS backend running on port 8080
$port = 8080
$connections = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
if (-not $connections) {
    Write-Host "No process listening on port $port." -ForegroundColor Yellow
    exit 0
}

$pids = $connections | Select-Object -ExpandProperty OwningProcess -Unique
foreach ($procId in $pids) {
    $proc = Get-Process -Id $procId -ErrorAction SilentlyContinue
    if ($proc) {
        Write-Host "Stopping $($proc.ProcessName) (PID $procId) on port $port..." -ForegroundColor Cyan
        Stop-Process -Id $procId -Force
    }
}
Write-Host "Port $port is free. Run .\run.ps1 to start the backend." -ForegroundColor Green
