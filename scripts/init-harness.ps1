param(
    [Parameter(Mandatory = $true)][string]$ProjectName,
    [string]$DefaultBranch = "dev",
    [Parameter(Mandatory = $true)][string]$BuildCommand,
    [Parameter(Mandatory = $true)][string]$TestCommand,
    [Parameter(Mandatory = $true)][string]$CompileCommand
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$configPath = Join-Path $root "harness.config.json"

if (-not (Select-String -LiteralPath $configPath -Pattern "{{PROJECT_NAME}}" -Quiet)) {
    throw "Harness is already initialized."
}

$replacements = [ordered]@{
    "{{PROJECT_NAME}}" = $ProjectName
    "{{DEFAULT_BRANCH}}" = $DefaultBranch
    "{{BUILD_COMMAND}}" = $BuildCommand
    "{{TEST_COMMAND}}" = $TestCommand
    "{{COMPILE_COMMAND}}" = $CompileCommand
}

$files = Get-ChildItem -LiteralPath $root -Recurse -File | Where-Object {
    $_.Extension -in @(".md", ".json")
}

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
foreach ($file in $files) {
    $content = [System.IO.File]::ReadAllText($file.FullName)
    foreach ($entry in $replacements.GetEnumerator()) {
        $content = $content.Replace($entry.Key, $entry.Value)
    }
    [System.IO.File]::WriteAllText($file.FullName, $content, $utf8NoBom)
}

Write-Host "Harness initialized for $ProjectName."

