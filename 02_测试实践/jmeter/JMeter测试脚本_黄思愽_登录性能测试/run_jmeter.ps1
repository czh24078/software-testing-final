param(
    [string]$JmeterHome = 'D:\Apache\apache-jmeter-5.6.3',
    [int]$Port = 8080,
    [string]$RunLabel = ''
)

$ErrorActionPreference = 'Stop'

# Author: Huang Sibo (8002124264)
# Purpose: run the prepared mybank login JMeter plan in non-GUI mode and save raw evidence.
# This helper only checks prerequisites and starts JMeter. It does not decide pass/fail for the report.

$plan = Join-Path $PSScriptRoot 'mybank_login_performance_plan.jmx'
$jmeter = Join-Path $JmeterHome 'bin\jmeter.bat'

if (-not (Test-Path -LiteralPath $plan -PathType Leaf)) {
    throw "JMeter plan not found: $plan"
}
if (-not (Test-Path -LiteralPath $jmeter -PathType Leaf)) {
    throw "JMeter executable not found: $jmeter. Pass -JmeterHome with your JMeter directory."
}

$loginUrl = "http://127.0.0.1:$Port/bank/login"
try {
    $response = Invoke-WebRequest -Uri $loginUrl -UseBasicParsing -TimeoutSec 5
    if ($response.StatusCode -ne 200) {
        throw "HTTP status $($response.StatusCode)"
    }
} catch {
    throw "Cannot open $loginUrl. Start MySQL and mybank (Tomcat) first, confirm the port/context, then rerun. Detail: $($_.Exception.Message)"
}

$resultsRoot = Join-Path (Split-Path $PSScriptRoot -Parent) 'results_huangsibo'
$stamp = Get-Date -Format 'yyyyMMdd_HHmmss'
if ([string]::IsNullOrWhiteSpace($RunLabel)) {
    $RunLabel = $stamp
} else {
    $RunLabel = ($RunLabel -replace '[^A-Za-z0-9_\-]', '_') + '_' + $stamp
}
$runDir = Join-Path $resultsRoot $RunLabel
if (Test-Path -LiteralPath $runDir) {
    throw "Result directory already exists; choose another -RunLabel: $runDir"
}
New-Item -ItemType Directory -Path $runDir -Force | Out-Null

$jtl = Join-Path $runDir 'result.jtl'
$log = Join-Path $runDir 'jmeter.log'
$html = Join-Path $runDir 'html-report'

Write-Host "Plan: $plan"
Write-Host "Target: $loginUrl"
Write-Host "Run directory: $runDir"
Write-Host 'Running JMeter in non-GUI mode. Do not click inside the JMeter window; no GUI will open.'

& $jmeter -n -t $plan -l $jtl -j $log -e -o $html "-Jport=$Port"
$code = $LASTEXITCODE

if (-not (Test-Path -LiteralPath $jtl -PathType Leaf)) {
    throw "JMeter did not generate result.jtl (exit code $code). Inspect $log and console output."
}

Write-Host "JMeter exit code: $code"
Write-Host "Raw result: $jtl"
Write-Host "JMeter log: $log"
Write-Host "Dashboard: $html\index.html"
Write-Host 'Raw results are evidence. Review success/error rates and response times before writing conclusions.'
