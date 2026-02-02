param (
    [switch]$start
)

Write-Host "Packaging with Maven..." -ForegroundColor Cyan
mvn clean package

$jarName = "SurvivalHard-1.0-SNAPSHOT.jar"
$jarPath = ".\target\$jarName"
$pluginsPath = ".\server\plugins"
$destPath = "$pluginsPath\$jarName"

if (-not (Test-Path $pluginsPath)) {
    Write-Host "Creating plugins folder..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Path $pluginsPath | Out-Null
}

if (Test-Path $destPath) {
    Write-Host "Removing old plugin jar..." -ForegroundColor DarkYellow
    Remove-Item $destPath
}
Write-Host "Copying new jar to plugins folder..." -ForegroundColor Green
Copy-Item $jarPath $pluginsPath

if ($start) {
    Write-Host "Starting the Minecraft server..." -ForegroundColor Magenta
    Push-Location .\server
    Start-Process -NoNewWindow -Wait -FilePath "java" -ArgumentList "-Xms1G", "-Xmx2G", "-jar", "server.jar", "nogui"
    Pop-Location
} else {
    Write-Host "Skipping server start. Build and copy complete" -ForegroundColor Cyan
}
