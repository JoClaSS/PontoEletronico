param()

function Get-Coverage($path, $label) {
    $rows = Import-Csv $path
    $lineMissed = ($rows | Measure-Object LINE_MISSED -Sum).Sum
    $lineCovered = ($rows | Measure-Object LINE_COVERED -Sum).Sum
    $branchMissed = ($rows | Measure-Object BRANCH_MISSED -Sum).Sum
    $branchCovered = ($rows | Measure-Object BRANCH_COVERED -Sum).Sum
    $instrMissed = ($rows | Measure-Object INSTRUCTION_MISSED -Sum).Sum
    $instrCovered = ($rows | Measure-Object INSTRUCTION_COVERED -Sum).Sum
    $totalLine = $lineMissed + $lineCovered
    $totalBranch = $branchMissed + $branchCovered
    $totalInstr = $instrMissed + $instrCovered

    Write-Host "=== $label ==="
    Write-Host ("Line coverage: {0}/{1} ({2}%)" -f $lineCovered, $totalLine, [math]::Round(100.0 * $lineCovered / $totalLine, 1))
    Write-Host ("Branch coverage: {0}/{1} ({2}%)" -f $branchCovered, $totalBranch, [math]::Round(100.0 * $branchCovered / $totalBranch, 1))
    Write-Host ("Instruction coverage: {0}/{1} ({2}%)" -f $instrCovered, $totalInstr, [math]::Round(100.0 * $instrCovered / $totalInstr, 1))
    Write-Host ""
}

Get-Coverage "mvcpontoeletronico\target\site\jacoco\jacoco.csv" "mvcpontoeletronico"
Get-Coverage "arquiteturalimpa\target\site\jacoco\jacoco.csv" "arquiteturalimpa"