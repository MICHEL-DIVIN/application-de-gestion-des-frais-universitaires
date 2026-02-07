#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Audit automatisé des fichiers FXML et leurs contrôleurs associés
.DESCRIPTION
    Vérifie que tous les fichiers FXML ont un contrôleur Java valide associé
.EXAMPLE
    .\verify_fxml_controllers.ps1
#>

param(
    [string]$ProjectPath = "D:\ Consultation\GESTION",
    [switch]$GenerateReport
)

$ErrorActionPreference = "Stop"

Write-Host "AUDIT FXML - CONTROLEURS AUTOMATISE" -ForegroundColor Cyan
Write-Host "Verifie que tous les fichiers FXML ont un controleur Java valide associe"
Write-Host ""

# Chemins
$fxmlPath = Join-Path $ProjectPath "src\main\resources"
$controllerPath = Join-Path $ProjectPath "src\main\java\com\unipay\controller"

Write-Host "Chemins:" -ForegroundColor Yellow
Write-Host ("   FXML:        {0}" -f $fxmlPath)
Write-Host ("   Controleurs: {0}" -f $controllerPath)
Write-Host ""

# Récupérer tous les FXML
$fxmlFiles = Get-ChildItem -Path $fxmlPath -Include "*.fxml" -ErrorAction SilentlyContinue

if ($fxmlFiles.Count -eq 0) {
    Write-Host "[ERR] Aucun fichier FXML trouve!" -ForegroundColor Red
    exit 1
}

Write-Host ("FXML trouves: {0}" -f $fxmlFiles.Count) -ForegroundColor Green
Write-Host ""

# Recuperer tous les controleurs
$controllers = @()
Get-ChildItem -Path $controllerPath -Include "*.java" -ErrorAction SilentlyContinue | ForEach-Object {
    $controllers += $_.BaseName
}

$controllers = $controllers | Sort-Object -Unique
Write-Host ("Controleurs trouves: {0}" -f $controllers.Count) -ForegroundColor Green
Write-Host ""

# Analyse
$results = @{
    OK = @()
    NoController = @()
    ControllerNotFound = @()
}

Write-Host "Analyse en cours..." -ForegroundColor Cyan
Write-Host ""

foreach ($fxmlFile in $fxmlFiles) {
    $fxmlName = $fxmlFile.Name
    
    # Chercher fx:controller
    $controllerMatch = Select-String -Path $fxmlFile.FullName -Pattern 'fx:controller="([^"]+)"' -ErrorAction SilentlyContinue
    
    if ($controllerMatch) {
        $controllerFullName = $controllerMatch.Matches[0].Groups[1].Value
        $controllerClass = $controllerFullName.Split('.')[-1]
        
        # Verifier si le controleur existe
        if ($controllerClass -in $controllers) {
            $results.OK += @{
                FXML = $fxmlName
                Controller = $controllerClass
                FullPath = $controllerFullName
            }
            Write-Host ("[OK] {0} -> {1}" -f $fxmlName, $controllerClass) -ForegroundColor Green
        } else {
            $results.ControllerNotFound += @{
                FXML = $fxmlName
                Controller = $controllerClass
                FullPath = $controllerFullName
            }
            Write-Host ("[ERR] {0} -> {1} (INTROUVABLE)" -f $fxmlName, $controllerClass) -ForegroundColor Red
        }
    } else {
        $results.NoController += @{
            FXML = $fxmlName
            Controller = "(aucun)"
        }
        Write-Host ("[WARN] {0} -> (PAS DE CONTROLEUR)" -f $fxmlName) -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "RESULTATS" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host ("[OK] FXML OK:                    {0}" -f $results.OK.Count) -ForegroundColor Green
Write-Host ("[WARN] FXML sans controleur:      {0}" -f $results.NoController.Count) -ForegroundColor Yellow
Write-Host ("[ERR] Controleur introuvable:     {0}" -f $results.ControllerNotFound.Count) -ForegroundColor Red
Write-Host ""

if ($results.ControllerNotFound.Count -gt 0) {
    Write-Host "PROBLEMES A RESOUDRE:" -ForegroundColor Red
    foreach ($problem in $results.ControllerNotFound) {
        Write-Host ("   - {0} utilise {1} (INTROUVABLE)" -f $problem.FXML, $problem.Controller) -ForegroundColor Red
    }
    Write-Host ""
}

if ($results.NoController.Count -gt 0) {
    Write-Host "CONTROLEURS MANQUANTS:" -ForegroundColor Yellow
    foreach ($problem in $results.NoController) {
        Write-Host ("   - {0}" -f $problem.FXML) -ForegroundColor Yellow
    }
    Write-Host ""
}

# Contrôleurs non utilisés
$usedControllers = @()
$results.OK | ForEach-Object { $usedControllers += $_.Controller }
$unusedControllers = $controllers | Where-Object { $_ -notin $usedControllers -and $_ -ne "SessionManager" }

if ($unusedControllers.Count -gt 0) {
    Write-Host "CONTROLEURS NON UTILISES:" -ForegroundColor Blue
    foreach ($unused in $unusedControllers) {
        Write-Host ("   - {0}" -f $unused) -ForegroundColor Blue
    }
    Write-Host ""
}

# Taux de conformité
$total = $fxmlFiles.Count
$ok = $results.OK.Count
$percentage = [Math]::Round(($ok / $total) * 100, 1)

Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ("Taux de conformite: {0}% ({1}/{2})" -f $percentage, $ok, $total) -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan

exit 0
