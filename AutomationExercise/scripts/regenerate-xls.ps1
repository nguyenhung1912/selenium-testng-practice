$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    & mvn test-compile dependency:build-classpath '-Dmdep.outputFile=.classpath-cache.txt' '-DskipTests'
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    $dependencyPath = (Get-Content '.classpath-cache.txt' -Raw).Trim()
    & java -cp "target/test-classes;$dependencyPath" vn.automation.exercise.tools.GenerateWorkbook
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    & mvn test '-Dsuite=testng-data.xml' '-Dreport.folder=data-reports'
    $testExitCode = $LASTEXITCODE
} finally { Pop-Location }
exit $testExitCode
