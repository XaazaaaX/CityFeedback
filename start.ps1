<#
  Startet CityFeedback (API + UI) mit Docker Compose - fuer Windows.

    .\start.ps1                 fragt, ob lokal gebaut oder aus der Registry gezogen wird
    .\start.ps1 build           beide Images lokal aus den Dockerfiles bauen und starten
    .\start.ps1 pull [TAG]      fertige Images aus der GitHub Container Registry ziehen und starten
                                (TAG: latest = main [Standard], dev, oder eine Version wie 1.4.0)
    .\start.ps1 stop            alles stoppen und die Container entfernen
    .\start.ps1 logs            Logs beider Container anzeigen (Strg+C beendet nur die Anzeige)

  Falls PowerShell das Skript wegen der Ausfuehrungsrichtlinie blockiert: start.bat verwenden
  (gleiche Parameter) oder einmalig "Set-ExecutionPolicy -Scope CurrentUser RemoteSigned".
#>
param(
    [Parameter(Position = 0)] [string] $Modus = "",
    [Parameter(Position = 1)] [string] $Tag = ""
)

$ErrorActionPreference = "Stop"
Set-Location -Path $PSScriptRoot

if (-not $env:UI_PORT)  { $env:UI_PORT  = "8080" }
if (-not $env:API_PORT) { $env:API_PORT = "8081" }

function Fehler([string] $Text) {
    Write-Host "Fehler: $Text" -ForegroundColor Red
    exit 1
}

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Fehler "Docker ist nicht installiert (https://docs.docker.com/desktop/setup/install/windows-install/)."
}
# Windows PowerShell 5.1 macht bei "Stop" aus jeder umgeleiteten stderr-Zeile (auch aus blossen
# Warnungen) einen Abbruch. Deshalb gilt hier, nur innerhalb der Funktion, "Continue";
# entschieden wird allein ueber den Exitcode.
function Docker-Erfolgreich {
    $ErrorActionPreference = "Continue"
    docker @args *> $null
    return ($LASTEXITCODE -eq 0)
}

if (-not (Docker-Erfolgreich compose version)) { Fehler "Docker Compose (v2, 'docker compose') fehlt. Bitte Docker Desktop aktualisieren." }
if (-not (Docker-Erfolgreich info)) { Fehler "Der Docker-Daemon laeuft nicht. Bitte Docker Desktop starten." }

function Compose-Registry { docker compose -f docker-compose.yml @args }
function Compose-Build    { docker compose -f docker-compose.yml -f docker-compose.build.yml @args }

function Urls-Anzeigen {
    Write-Host ""
    Write-Host "CityFeedback laeuft:" -ForegroundColor Green
    Write-Host "  Weboberflaeche: http://localhost:$($env:UI_PORT)"
    Write-Host "  Swagger UI:     http://localhost:$($env:API_PORT)/swagger-ui.html"
    Write-Host "  H2-Konsole:     http://localhost:$($env:API_PORT)/h2-console  (JDBC-URL jdbc:h2:mem:cityfeedback, Benutzer sa)"
    Write-Host ""
    Write-Host "Logs ansehen: .\start.ps1 logs    Stoppen: .\start.ps1 stop"
}

if (-not $Modus) {
    Write-Host "CityFeedback starten:"
    Write-Host "  1) Images aus der GitHub Container Registry ziehen (schnell)"
    Write-Host "  2) Images lokal aus dem Quellcode bauen (dauert beim ersten Mal einige Minuten)"
    Write-Host "  3) Stoppen"
    $Auswahl = Read-Host "Auswahl [1]"
    if (-not $Auswahl) { $Auswahl = "1" }
    switch ($Auswahl) {
        "1" { $Modus = "pull" }
        "2" { $Modus = "build" }
        "3" { $Modus = "stop" }
        default { Fehler "Unbekannte Auswahl: $Auswahl" }
    }
}

switch ($Modus.ToLower()) {
    { $_ -in "pull", "registry" } {
        if ($Tag) { $env:CITYFEEDBACK_TAG = $Tag }
        elseif (-not $env:CITYFEEDBACK_TAG) { $env:CITYFEEDBACK_TAG = "latest" }
        # Die CI baut nur Images fuer linux/amd64. Auf Windows on ARM laufen sie per Emulation.
        if ($env:PROCESSOR_ARCHITECTURE -eq "ARM64" -and -not $env:DOCKER_DEFAULT_PLATFORM) {
            $env:DOCKER_DEFAULT_PLATFORM = "linux/amd64"
        }
        Write-Host "Ziehe Images mit Tag '$($env:CITYFEEDBACK_TAG)' aus ghcr.io ..."
        Compose-Registry pull
        if ($LASTEXITCODE -ne 0) {
            Write-Host ""
            Write-Host "Die Images konnten nicht gezogen werden. Moegliche Gruende:" -ForegroundColor Yellow
            Write-Host "  - Den Tag '$($env:CITYFEEDBACK_TAG)' gibt es (noch) nicht - z. B. '.\start.ps1 pull dev' versuchen."
            Write-Host "  - Die Pakete sind privat: zuerst 'docker login ghcr.io' (Benutzer: GitHub-Name,"
            Write-Host "    Passwort: Personal Access Token mit dem Recht read:packages)."
            exit 1
        }
        Compose-Registry up -d --remove-orphans
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        Urls-Anzeigen
    }
    { $_ -in "build", "lokal" } {
        Write-Host "Baue beide Images lokal aus api\Dockerfile und app\Dockerfile ..."
        Compose-Build up -d --build --remove-orphans
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        Urls-Anzeigen
    }
    { $_ -in "stop", "down" } {
        Compose-Registry down --remove-orphans
    }
    "logs" {
        Compose-Registry logs -f
    }
    default {
        Fehler "Unbekannter Befehl '$Modus'. Erlaubt: build, pull [TAG], stop, logs"
    }
}
