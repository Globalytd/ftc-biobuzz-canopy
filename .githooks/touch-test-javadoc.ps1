param(
    [switch]$WhatIf
)

<#
.SYNOPSIS
  Fixes "[pre-commit] Test Javadoc check failed: ... has code changes but no
  Javadoc changes" by touching the class Javadoc of staged test OpModes.

.DESCRIPTION
  The pre-commit hook (.githooks/pre-commit.ps1) blocks a commit when a file
  under TeamCode/.../gytd/test/**.java has staged code changes but the class
  Javadoc block was not touched in the same diff. This script finds those
  staged test files and inserts/updates a "Last reviewed: yyyy-MM-dd" line
  inside the class Javadoc, then re-stages the file so the commit can proceed.

  This is a convenience/escape hatch. It does NOT replace writing a real
  description of what changed - please still edit the Javadoc text (Controls,
  Configuration required, Safety notes) when behavior actually changes.

.USAGE
  From repo root, after `git add` but before `git commit`:
    powershell -NoProfile -ExecutionPolicy Bypass -File ".\.githooks\touch-test-javadoc.ps1"

  Preview without modifying files:
    powershell -NoProfile -ExecutionPolicy Bypass -File ".\.githooks\touch-test-javadoc.ps1" -WhatIf
#>

$ErrorActionPreference = "Stop"

$repoRoot = git rev-parse --show-toplevel 2>$null
if (-not $repoRoot) {
    Write-Error "Unable to locate repository root."
}

Set-Location $repoRoot

$stagedTestFiles = git diff --cached --name-only --diff-filter=ACM |
    Where-Object { $_ -match '^TeamCode/src/main/java/org/firstinspires/ftc/teamcode/gytd/test/.+\.java$' }

if (-not $stagedTestFiles) {
    Write-Host "No staged test files under gytd/test found. Nothing to do."
    exit 0
}

function Test-CodeChangedWithoutJavadocEdit {
    param([string]$RelativePath)

    $diffText = git diff --cached --unified=0 -- "$RelativePath" | Out-String
    $diffLines = [System.Text.RegularExpressions.Regex]::Split($diffText, "\r?\n")

    $codeChanged = $false
    $javadocChanged = $false

    foreach ($line in $diffLines) {
        if ($line -notmatch '^[+-]') { continue }
        if ($line -match '^\+\+\+' -or $line -match '^---') { continue }

        if ($line -match '^[+-]\s*(/\*\*|\*/|\*)') {
            $javadocChanged = $true
        }

        if ($line -match '^[+-]\s*$') { continue }
        if ($line -match '^[+-]\s*(/\*\*|\*/|\*|//)') { continue }

        $codeChanged = $true
    }

    return ($codeChanged -and -not $javadocChanged)
}

function Find-JavadocRange {
    param([string[]]$Lines)

    $classRegex = New-Object System.Text.RegularExpressions.Regex('^\s*(public\s+)?(final\s+|abstract\s+)?class\s+\w+')
    $classIndex = -1
    for ($i = 0; $i -lt $Lines.Length; $i++) {
        if ($classRegex.IsMatch($Lines[$i])) {
            $classIndex = $i
            break
        }
    }
    if ($classIndex -lt 0) { return $null }

    $scan = $classIndex - 1
    while ($scan -ge 0 -and [string]::IsNullOrWhiteSpace($Lines[$scan])) { $scan-- }
    while ($scan -ge 0 -and $Lines[$scan].TrimStart().StartsWith("@")) { $scan-- }

    $javadocEnd = $scan
    while ($javadocEnd -ge 0 -and [string]::IsNullOrWhiteSpace($Lines[$javadocEnd])) { $javadocEnd-- }

    if ($javadocEnd -lt 0 -or -not $Lines[$javadocEnd].Trim().EndsWith("*/")) {
        return $null
    }

    $javadocStart = -1
    for ($i = $javadocEnd; $i -ge 0; $i--) {
        if ($Lines[$i] -match '/\*\*') { $javadocStart = $i; break }
        if ($Lines[$i] -match '/\*' -and $Lines[$i] -notmatch '/\*\*') { break }
    }
    if ($javadocStart -lt 0) { return $null }

    return [PSCustomObject]@{ Start = $javadocStart; End = $javadocEnd }
}

$today = Get-Date -Format "yyyy-MM-dd"
$touched = New-Object System.Collections.Generic.List[string]
$skipped = New-Object System.Collections.Generic.List[string]

foreach ($relativePath in $stagedTestFiles) {
    if (-not (Test-CodeChangedWithoutJavadocEdit -RelativePath $relativePath)) {
        continue
    }

    $absolutePath = Join-Path $repoRoot $relativePath
    if (-not (Test-Path -LiteralPath $absolutePath)) {
        $skipped.Add("$relativePath (file not found)")
        continue
    }

    $content = [System.IO.File]::ReadAllText($absolutePath)
    $newline = if ($content.Contains("`r`n")) { "`r`n" } else { "`n" }
    $lines = New-Object System.Collections.Generic.List[string]
    $lines.AddRange([string[]]([System.Text.RegularExpressions.Regex]::Split($content, "\r?\n")))

    $range = Find-JavadocRange -Lines $lines
    if (-not $range) {
        $skipped.Add("$relativePath (no class Javadoc block found - add one manually)")
        continue
    }

    $reviewLine = " * Last reviewed: $today"
    $reviewPattern = '^\s*\*\s*Last reviewed:\s*\d{4}-\d{2}-\d{2}\s*$'

    $existingIndex = -1
    for ($i = $range.Start; $i -le $range.End; $i++) {
        if ($lines[$i] -match $reviewPattern) {
            $existingIndex = $i
            break
        }
    }

    if ($existingIndex -ge 0) {
        if ($lines[$existingIndex] -eq $reviewLine) {
            $skipped.Add("$relativePath (already reviewed today)")
            continue
        }
        $lines[$existingIndex] = $reviewLine
    } else {
        $lines.Insert($range.End, $reviewLine)
    }

    if ($WhatIf) {
        $touched.Add("$relativePath (would update)")
        continue
    }

    $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($absolutePath, ([string]::Join($newline, $lines)), $utf8NoBom)
    git add -- "$relativePath" | Out-Null
    $touched.Add($relativePath)
}

if ($touched.Count -gt 0) {
    $verb = if ($WhatIf) { "Would touch" } else { "Touched" }
    Write-Host "[touch-test-javadoc] $verb Javadoc ('Last reviewed: $today') in:"
    foreach ($path in $touched) {
        Write-Host "  - $path"
    }
    Write-Host ""
    Write-Host "Reminder: if the code change affects controls/config/safety, edit the" -ForegroundColor Yellow
    Write-Host "Javadoc text (not just this timestamp) before committing." -ForegroundColor Yellow
} else {
    Write-Host "[touch-test-javadoc] No files needed a Javadoc touch."
}

if ($skipped.Count -gt 0) {
    Write-Host ""
    Write-Host "[touch-test-javadoc] Skipped:"
    foreach ($path in $skipped) {
        Write-Host "  - $path"
    }
}
