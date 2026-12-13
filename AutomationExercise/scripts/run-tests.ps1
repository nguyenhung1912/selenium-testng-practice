param(
    [ValidateSet('csv', 'xls', 'both')][string]$DataFormat = 'both',
    [ValidateSet('chrome', 'edge')][string]$Browser = 'chrome',
    [string]$Groups = '',
    [switch]$ShowBrowser,
    [switch]$DataOnly
)
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    $mavenArgs = @('test', "-Ddata.format=$DataFormat", "-Dbrowser=$Browser", "-Dheadless=$(!$ShowBrowser.IsPresent)".ToLowerInvariant())
    if ($DataOnly) { $mavenArgs += @('-Dsuite=testng-data.xml', '-Dreport.folder=data-reports') }
    if ($Groups) { $mavenArgs += "-Dgroups=$Groups" }
    & mvn @mavenArgs
    $testExitCode = $LASTEXITCODE
} finally { Pop-Location }
exit $testExitCode
