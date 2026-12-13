# Rebuilds the Assignment #2 report (Word + PDF) from the Obsidian notes in docs/.
# Usage: powershell -ExecutionPolicy Bypass -File "tools\report-a2\build-a2.ps1"
$root = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
& (Join-Path $PSScriptRoot 'build.ps1') `
    -Docs (Join-Path $root 'docs') `
    -Work $PSScriptRoot `
    -OutBase (Join-Path $root 'assignment2\OrtakRaf_A2_Agile_Planning_v1.0')
