param(
    [string]$Version = (Get-Date -Format "yyyy-MM-dd"),
    [string]$Server  = "narvane@192.168.0.252"
)
$ErrorActionPreference = "Stop"

$tag = "weekly-budget:$Version"
$tar = Join-Path $env:TEMP "weekly-budget-$Version.tar"

docker build --platform linux/amd64 -t $tag .
if ($LASTEXITCODE -ne 0) { throw "docker build falhou" }

docker tag $tag weekly-budget:local

docker save -o $tar $tag
if ($LASTEXITCODE -ne 0) { throw "docker save falhou" }

scp $tar "${Server}:/tmp/weekly-budget-$Version.tar"
if ($LASTEXITCODE -ne 0) { throw "scp falhou" }

ssh $Server "gzip -f /tmp/weekly-budget-$Version.tar && ./homeserver/scripts/load-image.sh weekly-budget /tmp/weekly-budget-$Version.tar.gz --restart"
if ($LASTEXITCODE -ne 0) { throw "carga/restart no homeserver falhou" }

Write-Host "OK: $tag publicada. Em http://192.168.0.252:8090"
