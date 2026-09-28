param()

function Get-LayerCoverage($path, $label, $layerMap) {
    $rows = Import-Csv $path
    Write-Host "=== $label ==="

    $layerTotals = @{}
    foreach ($row in $rows) {
        $pkg = $row.PACKAGE
        $layer = "Outro"
        foreach ($rule in $layerMap.GetEnumerator()) {
            if ($pkg -like $rule.Name) { $layer = $rule.Value; break }
        }
        if (-not $layerTotals.ContainsKey($layer)) {
            $layerTotals[$layer] = [PSCustomObject]@{ LineMissed = 0; LineCovered = 0; BranchMissed = 0; BranchCovered = 0 }
        }
        $layerTotals[$layer].LineMissed += [int]$row.LINE_MISSED
        $layerTotals[$layer].LineCovered += [int]$row.LINE_COVERED
        $layerTotals[$layer].BranchMissed += [int]$row.BRANCH_MISSED
        $layerTotals[$layer].BranchCovered += [int]$row.BRANCH_COVERED
    }

    $grandLineMissed = 0; $grandLineCovered = 0
    foreach ($key in $layerTotals.Keys | Sort-Object) {
        $t = $layerTotals[$key]
        $totalLine = $t.LineMissed + $t.LineCovered
        $pct = if ($totalLine -gt 0) { [math]::Round(100.0 * $t.LineCovered / $totalLine, 1) } else { 0 }
        Write-Host ("{0,-18} linhas: {1}/{2} ({3}%)" -f $key, $t.LineCovered, $totalLine, $pct)
        $grandLineMissed += $t.LineMissed
        $grandLineCovered += $t.LineCovered
    }
    $grandTotal = $grandLineMissed + $grandLineCovered
    Write-Host ("{0,-18} linhas: {1}/{2} ({3}%)" -f "TOTAL", $grandLineCovered, $grandTotal, [math]::Round(100.0 * $grandLineCovered / $grandTotal, 1))
    Write-Host ""
}

$mvcLayerMap = [ordered]@{
    "*.entities"     = "Dominio/Modelo"
    "*.dtos"         = "DTO"
    "*.dto"          = "DTO"
    "*.controllers"  = "Apresentacao"
    "*.services"     = "Negocio"
    "*.repositories" = "Persistencia"
    "*.security"     = "Infra-Seguranca"
    "*.config"       = "Infra-Config"
    "*.exception"    = "Cross-cutting"
}

$cleanLayerMap = [ordered]@{
    "*.domain.model"                     = "Dominio/Modelo"
    "*.domain.enums"                     = "Dominio/Modelo"
    "*.domain.exception"                 = "Cross-cutting"
    "*.domain.security"                  = "Dominio/Modelo"
    "*.domain.repository"                = "Dominio/Modelo"
    "*.application.*.dto"                = "DTO"
    "*.application.*"                    = "Negocio"
    "*.interfaces.web.exception"         = "Cross-cutting"
    "*.interfaces.web"                   = "Apresentacao"
    "*.infrastructure.persistence.*"     = "Persistencia"
    "*.infrastructure.security"          = "Infra-Seguranca"
    "*.infrastructure.config"            = "Infra-Config"
}

Get-LayerCoverage "mvcpontoeletronico\target\site\jacoco\jacoco.csv" "mvcpontoeletronico (por camada)" $mvcLayerMap
Get-LayerCoverage "arquiteturalimpa\target\site\jacoco\jacoco.csv" "arquiteturalimpa (por camada)" $cleanLayerMap
