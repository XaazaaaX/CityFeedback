#!/usr/bin/env bash
# Startet CityFeedback (API + UI) mit Docker Compose – für Linux und macOS.
#
#   ./start.sh              fragt, ob lokal gebaut oder aus der Registry gezogen wird
#   ./start.sh build        beide Images lokal aus den Dockerfiles bauen und starten
#   ./start.sh pull [TAG]   fertige Images aus der GitHub Container Registry ziehen und starten
#                           (TAG: latest = main [Standard], dev, oder eine Version wie 1.4.0)
#   ./start.sh stop         alles stoppen und die Container entfernen
#   ./start.sh logs         Logs beider Container anzeigen (Strg+C beendet nur die Anzeige)
set -euo pipefail

cd "$(dirname "$0")"

UI_PORT="${UI_PORT:-8080}"
API_PORT="${API_PORT:-8081}"
export UI_PORT API_PORT

fehler() { echo "Fehler: $*" >&2; exit 1; }

command -v docker >/dev/null 2>&1 \
  || fehler "Docker ist nicht installiert (https://docs.docker.com/get-docker/)."
docker compose version >/dev/null 2>&1 \
  || fehler "Docker Compose (v2, 'docker compose') fehlt. Bitte Docker Desktop bzw. das Compose-Plugin installieren."
docker info >/dev/null 2>&1 \
  || fehler "Der Docker-Daemon läuft nicht. Bitte Docker Desktop bzw. den Docker-Dienst starten."

compose_registry() { docker compose -f docker-compose.yml "$@"; }
compose_build()    { docker compose -f docker-compose.yml -f docker-compose.build.yml "$@"; }

urls_anzeigen() {
  echo
  echo "CityFeedback läuft:"
  echo "  Weboberfläche: http://localhost:${UI_PORT}"
  echo "  Swagger UI:    http://localhost:${API_PORT}/swagger-ui.html"
  echo "  H2-Konsole:    http://localhost:${API_PORT}/h2-console  (JDBC-URL jdbc:h2:mem:cityfeedback, Benutzer sa)"
  echo
  echo "Logs ansehen: ./start.sh logs    Stoppen: ./start.sh stop"
}

modus="${1:-}"
if [ -z "$modus" ]; then
  echo "CityFeedback starten:"
  echo "  1) Images aus der GitHub Container Registry ziehen (schnell)"
  echo "  2) Images lokal aus dem Quellcode bauen (dauert beim ersten Mal einige Minuten)"
  echo "  3) Stoppen"
  read -r -p "Auswahl [1]: " auswahl
  case "${auswahl:-1}" in
    1) modus=pull ;;
    2) modus=build ;;
    3) modus=stop ;;
    *) fehler "Unbekannte Auswahl: $auswahl" ;;
  esac
fi

case "$modus" in
  pull|registry)
    export CITYFEEDBACK_TAG="${2:-${CITYFEEDBACK_TAG:-latest}}"
    # Die CI baut nur Images für linux/amd64. Auf Apple Silicon / ARM laufen sie per Emulation.
    case "$(uname -m)" in
      arm64|aarch64) export DOCKER_DEFAULT_PLATFORM="${DOCKER_DEFAULT_PLATFORM:-linux/amd64}" ;;
    esac
    echo "Ziehe Images mit Tag '${CITYFEEDBACK_TAG}' aus ghcr.io ..."
    if ! compose_registry pull; then
      echo >&2
      echo "Die Images konnten nicht gezogen werden. Mögliche Gründe:" >&2
      echo "  - Den Tag '${CITYFEEDBACK_TAG}' gibt es (noch) nicht – z. B. './start.sh pull dev' versuchen." >&2
      echo "  - Die Pakete sind privat: zuerst 'docker login ghcr.io' (Benutzer: GitHub-Name," >&2
      echo "    Passwort: Personal Access Token mit dem Recht read:packages)." >&2
      exit 1
    fi
    compose_registry up -d --remove-orphans
    urls_anzeigen
    ;;
  build|lokal)
    echo "Baue beide Images lokal aus api/Dockerfile und app/Dockerfile ..."
    compose_build up -d --build --remove-orphans
    urls_anzeigen
    ;;
  stop|down)
    compose_registry down --remove-orphans
    ;;
  logs)
    compose_registry logs -f
    ;;
  *)
    fehler "Unbekannter Befehl '$modus'. Erlaubt: build, pull [TAG], stop, logs"
    ;;
esac
