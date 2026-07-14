$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$required = @(
    "AGENTS.md",
    "harness.config.json",
    "docs/workflow/plan-guide.md",
    "docs/workflow/generate-guide.md",
    "docs/workflow/evaluate-guide.md",
    "docs/templates/ongoing.md",
    "docs/templates/design.md",
    "docs/templates/log.md"
)

$missing = @($required | Where-Object { -not (Test-Path -LiteralPath (Join-Path $root $_)) })
if ($missing.Count -gt 0) {
    throw "Missing required files: $($missing -join ', ')"
}

$placeholders = @(Get-ChildItem -LiteralPath $root -Recurse -File | Where-Object {
    $_.Extension -in @(".md", ".json")
} | Select-String -Pattern "{{[A-Z_]+}}")

if ($placeholders.Count -gt 0) {
    throw "Unresolved initialization placeholders remain. Run init-harness.ps1 first."
}

Get-Content -LiteralPath (Join-Path $root "harness.config.json") -Raw | ConvertFrom-Json | Out-Null
Write-Host "Harness validation passed."

