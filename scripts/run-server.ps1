$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
if (-not (Test-Path 'target\connectx-1.0.0-shaded.jar')) { throw 'Build first with: mvn package' }
$port = if ($args.Count -gt 0) { $args[0] } else { '5056' }
$bind = if ($args.Count -gt 1) { $args[1] } else { '127.0.0.1' }
java -jar 'target\connectx-1.0.0-shaded.jar' server $port $bind
