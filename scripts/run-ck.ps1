# Download Mauricio Aniche CK JAR and analyze this single-branch demo repo.
# Usage: .\scripts\run-ck.ps1

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $Root

$CkVersion = "0.7.0"
$ToolsDir = Join-Path $Root "tools"
$OutDir = Join-Path $Root "ck-output"
# CK concatenates outputDir + filename. Use forward-slash + trailing '/' so
# (1) Windows path separators exist and (2) PowerShell does not escape a trailing \" quote.
$OutDirArg = (($OutDir -replace '\\', '/') + '/')
$SourceDir = Join-Path $Root "src\main\java"
$RootArg = ($SourceDir -replace '\\', '/')
$JarName = "ck-$CkVersion-jar-with-dependencies.jar"
$JarPath = Join-Path $ToolsDir $JarName
$JarUrl = "https://repo1.maven.org/maven2/com/github/mauricioaniche/ck/$CkVersion/ck-$CkVersion-jar-with-dependencies.jar"

New-Item -ItemType Directory -Force -Path $ToolsDir | Out-Null
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

if (-not (Test-Path $JarPath)) {
    Write-Host "Downloading CK $CkVersion ..."
    Invoke-WebRequest -Uri $JarUrl -OutFile $JarPath
} else {
    Write-Host "Using cached JAR: $JarPath"
}

# Args: <project dir> <use jars> <max files per partition> <variables/fields?> <output dir>
Write-Host "Running CK against: $RootArg (main sources only)"
Write-Host "Writing CSV to:     $OutDirArg"
& java -jar $JarPath $RootArg false 0 false $OutDirArg

Write-Host ""
Write-Host "CK finished. CSV files:"
Get-ChildItem $OutDir -Filter *.csv | ForEach-Object { Write-Host " - $($_.FullName)" }

$methodCsv = Join-Path $OutDir "method.csv"
if (-not (Test-Path $methodCsv)) {
    throw "CK did not produce method.csv under $OutDir"
}

Write-Host ""
Write-Host "Top methods by WMC (QA Resource Allocation):"
Import-Csv $methodCsv |
    Sort-Object { [int]$_.wmc } -Descending |
    Select-Object -First 10 class, method, wmc, maxNestedBlocks, loc |
    Format-Table -AutoSize

Write-Host "Class-level WMC (Technical Debt / Path Integrity):"
Import-Csv (Join-Path $OutDir "class.csv") |
    Sort-Object { [int]$_.wmc } -Descending |
    Select-Object class, wmc, maxNestedBlocks, loc |
    Format-Table -AutoSize
