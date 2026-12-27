$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -encoding UTF-8 -cp lib/algs4.jar -d out src/city/*.java
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -cp 'out;lib/algs4.jar' city.Tests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -cp 'out;lib/algs4.jar' city.Benchmark
