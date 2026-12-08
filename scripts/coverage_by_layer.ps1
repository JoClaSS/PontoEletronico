param()

function Get-LayerCoverage($path, $label, $layerMap) {
    $rows = Import-Csv $path

    Write-Host "=== $label ==="

    $layerTotals = @{}

    foreach ($row in $rows) {
        $pkg = $row.PACKAGE
        $layer = "Outro"

        foreach ($rule in $layerMap.GetEnumerator()) {
            if ($pkg -like $rule.Name) {
                $layer = $rule.Value
                break
            }
        }

        if (-not $layerTotals.ContainsKey($layer)) {
            $layerTotals[$layer] = [PSCustomObject]@{
                LineMissed    = 0
                LineCovered   = 0
                BranchMissed  = 0
                BranchCovered = 0
            }
        }

        $layerTotals[$layer].LineMissed += [int]$row.LINE_MISSED
        $layerTotals[$layer].LineCovered += [int]$row.LINE_COVERED
        $layerTotals[$layer].BranchMissed += [int]$row.BRANCH_MISSED
        $layerTotals[$layer].BranchCovered += [int]$row.BRANCH_COVERED
    }

    $grandLineMissed = 0
    $grandLineCovered = 0

    foreach ($key in $layerTotals.Keys | Sort-Object) {
        $t = $layerTotals[$key]

        $totalLine = $t.LineMissed + $t.LineCovered

        $pct = if ($totalLine -gt 0) {
            [math]::Round(100.0 * $t.LineCovered / $totalLine, 1)
        }
        else {
            0
        }

        Write-Host (
            "{0,-20} linhas: {1}/{2} ({3}%)" -f
            $key,
            $t.LineCovered,
            $totalLine,
            $pct
        )

        $grandLineMissed += $t.LineMissed
        $grandLineCovered += $t.LineCovered
    }

    $grandTotal = $grandLineMissed + $grandLineCovered

    $grandPct = if ($grandTotal -gt 0) {
        [math]::Round(100.0 * $grandLineCovered / $grandTotal, 1)
    }
    else {
        0
    }

    Write-Host (
        "{0,-20} linhas: {1}/{2} ({3}%)" -f
        "TOTAL",
        $grandLineCovered,
        $grandTotal,
        $grandPct
    )

    Write-Host ""
}


# ============================================================
# ARQUITETURA TRADICIONAL EM CAMADAS
# ============================================================
#
# Apresentação:
#   controllers + dtos
#
# Lógica de Negócio:
#   services + entities + security
#
# Fonte de Dados:
#   repositories
#
# Transversais:
#   config + exception
#

$mvcLayerMap = [ordered]@{
    "*.controllers"  = "Apresentacao"
    "*.dtos"         = "Apresentacao"
    "*.dto"          = "Apresentacao"

    "*.services"     = "Negocio"
    "*.entities"     = "Negocio"
    "*.security"     = "Negocio"

    "*.repositories" = "Fonte de Dados"

    "*.config"       = "Transversais"
    "*.exception"    = "Transversais"
}


# ============================================================
# CLEAN ARCHITECTURE
# ============================================================
#
# Domain
# Application
# Interfaces
# Infrastructure
#

$cleanLayerMap = [ordered]@{
    "*.domain.*"         = "Domain"
    "*.application.*"    = "Application"
    "*.interfaces.*"     = "Interfaces"
    "*.infrastructure.*" = "Infrastructure"
}


# ============================================================
# EXECUÇÃO
# ============================================================

Get-LayerCoverage `
    "mvcpontoeletronico\target\site\jacoco\jacoco.csv" `
    "mvcpontoeletronico (Arquitetura Tradicional)" `
    $mvcLayerMap

Get-LayerCoverage `
    "arquiteturalimpa\target\site\jacoco\jacoco.csv" `
    "arquiteturalimpa (Clean Architecture)" `
    $cleanLayerMap