param([string]$Docs, [string]$Work, [string]$OutBase)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Web

function Convert-Inline([string]$s) {
    $s = [System.Web.HttpUtility]::HtmlEncode($s)
    $codes = New-Object System.Collections.ArrayList
    $s = [regex]::Replace($s, '`(.+?)`', { param($m) [void]$codes.Add($m.Groups[1].Value); "@@CODE$($codes.Count - 1)@@" })
    $s = [regex]::Replace($s, '\*\*(.+?)\*\*', '<b>$1</b>')
    $s = [regex]::Replace($s, '\*(.+?)\*', '<i>$1</i>')
    for ($k = 0; $k -lt $codes.Count; $k++) { $s = $s.Replace("@@CODE$k@@", "<code>$($codes[$k])</code>") }
    return $s
}

function Convert-Table([string[]]$lines) {
    $sb = New-Object System.Text.StringBuilder
    [void]$sb.Append("<table>`n")
    $first = $true
    foreach ($l in $lines) {
        if ($l -match '^\|\s*-') { continue }
        $cells = $l.Trim().Trim('|').Split('|') | ForEach-Object { $_.Trim() }
        $tag = if ($first) { 'th' } else { 'td' }
        $isTotal = (-not $first) -and ($cells[0] -eq '')
        if ($isTotal) { [void]$sb.Append('<tr class="total">') } else { [void]$sb.Append('<tr>') }
        foreach ($c in $cells) {
            $v = if ($isTotal) { $c -replace '\*\*','' } else { $c }
            $cell = Convert-Inline $v
            if ($v -match '^T-[\w.]+$') { $cell = $cell.Replace('-', '&#8209;') }   # keep task IDs on one line
            [void]$sb.Append("<$tag>" + $cell + "</$tag>")
        }
        [void]$sb.Append("</tr>`n")
        $first = $false
    }
    [void]$sb.Append("</table>`n")
    return $sb.ToString()
}

# ---------- Stories ----------
$st = Get-Content -LiteralPath (Join-Path $Docs '04-user-storyler.md') -Encoding UTF8
$start = [array]::IndexOf($st, ($st | Where-Object { $_ -match '^## E1 ' } | Select-Object -First 1))
$end = [array]::IndexOf($st, ($st | Where-Object { $_ -match "^## Won't have" } | Select-Object -First 1))
$sb = New-Object System.Text.StringBuilder
$inList = $false
$sprintName = @{ S1='Sprint 1'; S2='Sprint 2'; S3='Sprint 3'; S4='Sprint 4'; S5='Sprint 5' }
for ($i = $start; $i -lt $end; $i++) {
    $l = $st[$i]
    $isLi = $l -match '^- \*Given\*'
    if ($inList -and -not $isLi) { [void]$sb.Append("</ul>`n"); $inList = $false }
    if ($l -match '^## (E\d+) – (.+) \((T\d)(.*)\)$') {
        $extra = if ($Matches[4]) { $Matches[4] } else { '' }
        [void]$sb.Append("<h3>$($Matches[1]) – $(Convert-Inline $Matches[2]) (Theme $($Matches[3])$extra)</h3>`n")
    } elseif ($l -match '^### (US-\d+) (.+) · (\d+) P · (\w+) · (S\d)$') {
        [void]$sb.Append("<p class=""story"">$($Matches[1]) $(Convert-Inline $Matches[2]) — $($Matches[3]) SP · $($Matches[4]) · $($sprintName[$Matches[5]])</p>`n")
    } elseif ($l -match '^As (an?|the) ') {
        [void]$sb.Append("<p class=""storytext"">$(Convert-Inline $l)</p>`n")
    } elseif ($isLi) {
        if (-not $inList) { [void]$sb.Append("<ul>`n"); $inList = $true }
        [void]$sb.Append("<li>$(Convert-Inline ($l.Substring(2)))</li>`n")
    } elseif ($l -match '^- Classes: (.+)$') {
        [void]$sb.Append("<p class=""classes"">Domain classes: $(Convert-Inline $Matches[1])</p>`n")
    }
}
if ($inList) { [void]$sb.Append("</ul>`n") }
$stories = $sb.ToString()

# ---------- Backlog ----------
$bl = Get-Content -LiteralPath (Join-Path $Docs '06-product-backlog.md') -Encoding UTF8
$bi = [array]::IndexOf($bl, ($bl | Where-Object { $_ -match '^## Backlog' } | Select-Object -First 1))
$rows = @(); for ($i = $bi + 1; $i -lt $bl.Count; $i++) { if ($bl[$i] -match '^\|') { $rows += $bl[$i] } elseif ($rows.Count -gt 0) { break } }
$backlog = Convert-Table $rows

# ---------- Tasks ----------
$tk = Get-Content -LiteralPath (Join-Path $Docs '05-tasklar.md') -Encoding UTF8
$ti = [array]::IndexOf($tk, ($tk | Where-Object { $_ -match '^### Technical setup' } | Select-Object -First 1))
$te = [array]::IndexOf($tk, ($tk | Where-Object { $_ -match '^## Sprint 1 özeti' } | Select-Object -First 1))
$sb = New-Object System.Text.StringBuilder
$buf = @()
for ($i = $ti; $i -lt $te; $i++) {
    $l = $tk[$i]
    if ($l -match '^\|') { $buf += $l; continue }
    if ($buf.Count -gt 0) { [void]$sb.Append((Convert-Table $buf)); $buf = @() }
    if ($l -match '^### (.+)$') {
        $h = $Matches[1] -replace "\(story'ye bağlı değil, puanı yok\)", '(no story points)' -replace '\((\d+) P\)', '($1 SP)'
        [void]$sb.Append("<h3>$(Convert-Inline $h)</h3>`n")
    }
}
if ($buf.Count -gt 0) { [void]$sb.Append((Convert-Table $buf)) }
$tasks = $sb.ToString()

$html = Get-Content -LiteralPath (Join-Path $Work 'template.html') -Raw -Encoding UTF8
$html = $html.Replace('{{STORIES}}', $stories).Replace('{{BACKLOG}}', $backlog).Replace('{{TASKS}}', $tasks)
$outHtml = Join-Path $Work 'report.html'
[System.IO.File]::WriteAllText($outHtml, $html, (New-Object System.Text.UTF8Encoding($true)))
if ($html -match '[ğışçöüĞİŞÇÖÜ]') {
    $m = [regex]::Matches($html, '.{0,30}[ğışçĞİŞÇ].{0,30}') | Select-Object -First 8 | ForEach-Object { $_.Value }
    Write-Output "Turkish chars found (check): `n$($m -join "`n")"
}

# ---------- Word ----------
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
    $doc = $word.Documents.Open($outHtml, $false, $true)
    $doc.ActiveWindow.View.Type = 3   # print layout
    foreach ($tbl in $doc.Tables) {
        $r = $tbl.Range
        $r.ParagraphFormat.SpaceBefore = 0
        $r.ParagraphFormat.SpaceAfter = 0
        $r.ParagraphFormat.LineSpacingRule = 0   # single
        $tbl.TopPadding = 1.5; $tbl.BottomPadding = 1.5
        $tbl.Rows.AllowBreakAcrossPages = $false
        $tbl.Rows.Item(1).HeadingFormat = -1
        $n = $tbl.Rows.Count
        $keepUntil = if ($n -le 8) { $n - 1 } else { 2 }
        for ($k = 1; $k -le $keepUntil; $k++) { $tbl.Rows.Item($k).Range.ParagraphFormat.KeepWithNext = -1 }
        $prev = $tbl.Range.Paragraphs.Item(1).Previous()
        if ($prev -ne $null) { $prev.KeepWithNext = -1 }
    }
    foreach ($s in @($doc.InlineShapes)) {   # embed linked pictures in the .docx
        if ($s.LinkFormat -ne $null) { $s.LinkFormat.SavePictureWithDocument = $true; $s.LinkFormat.BreakLink() }
    }
    foreach ($s in @($doc.InlineShapes)) {   # restore the original aspect ratio, 16 cm wide
        $s.ScaleHeight = 100; $s.ScaleWidth = 100
        $ratio = $s.Height / $s.Width
        $s.LockAspectRatio = -1
        $s.Width = 453.5; $s.Height = 453.5 * $ratio
        Write-Output ("Picture: {0:N0} x {1:N0} pt" -f $s.Width, $s.Height)
    }
    Write-Output "Pictures: $($doc.InlineShapes.Count)"
    $doc.SaveAs2("$OutBase.docx", 16)
    $doc.SaveAs2("$OutBase.pdf", 17)
    Write-Output "Pages: $($doc.ComputeStatistics(2))"
    $doc.Close($false)
} finally {
    $word.Quit()
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($word) | Out-Null
}
Write-Output "Done"
