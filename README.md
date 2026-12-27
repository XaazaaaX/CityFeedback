# CityFeedback

Semesteraufgabe im Modul "Moderne Softwareentwicklung" WS 26/27

## Inhaltsverzeichnis
- [Übung 1: Einführung in Git](#übung-1-einführung-in-git)
  - [Was ist Git und warum sollte es verwendet werden?](#was-ist-git-und-warum-sollte-es-verwendet-werden)
  - [Grundlegende Git-Befehle – Spickzettel & Referenz](#grundlegende-git-befehle--spickzettel--referenz)
  - [Branches und der Umgang mit Merge-Konflikten](#branches-und-der-umgang-mit-merge-konflikten)
  - [Git mit IntelliJ benutzen](#git-mit-intellij-benutzen)
  - [Nützliche Git-Tools und Plattformen](#nützliche-git-tools-und-plattformen)
- [Übung 2: CI/CD Pipeline](#übung-2-cicd-pipeline)
  - [Grundlegende Konzepte](#grundlegende-konzepte)
  - [Wie CI/CD unsere Softwareentwicklung unterstützt](#wie-cicd-unsere-softwareentwicklung-unterstützt)
  - [Wahl der Plattform: GitHub Actions](#wahl-der-plattform-github-actions)
  - [Repositorystruktur](#repositorystruktur)
  - [Konzept: Aufbau der Pipeline](#konzept-aufbau-der-pipeline)
  - [Konzept: Continuous Deployment](#konzept-continuous-deployment)
  - [Bonus: Erweiterungen der Pipeline](#bonus-erweiterungen-der-pipeline)
  - [Anwendung mit Docker starten](#anwendung-mit-docker-starten)
  - [Testuser und Testdaten](#testuser-und-testdaten)
- [Übung 3: UML & OOD (DDD)](#übung-3-uml--ood-ddd)
  - [Event Storming durchführen](#event-storming-durchführen)
  - [Domain-Modell (grobe Gesamtsicht)](#domain-modell-grobe-gesamtsicht)
  - [Bounded Contexts](#bounded-contexts)
  - [Entitäten und Aggregates definieren (Detail pro Context)](#entitäten-und-aggregates-definieren-detail-pro-context)
  - [Domain Services und Repositories](#domain-services-und-repositories)
  - [Implementierungsstrategie](#implementierungsstrategie)
- [Übung 6: Domain Events, Benachrichtigungen und AOP](#übung-6-domain-events-benachrichtigungen-und-aop)
  - [Domain Events und Benachrichtigungen](#domain-events-und-benachrichtigungen)
  - [AOP-Analyse](#aop-analyse)
  - [AOP-Integration: Logging-Aspekt](#aop-integration-logging-aspekt)
- [Übung 7: Funktionale Programmierkonzepte in der Projektentwicklung](#übung-7-funktionale-programmierkonzepte-in-der-projektentwicklung)
  - [Bereich 1: Offene Meldungen filtern](#bereich-1-offene-meldungen-filtern)
  - [Bereich 2: Auswertung der Meldungen pro Stadt und Status](#bereich-2-auswertung-der-meldungen-pro-stadt-und-status)
  - [Bereich 3: Bearbeiter-Zuweisung mit Optional](#bereich-3-bearbeiter-zuweisung-mit-optional)
  - [Endpunkte zum Ausprobieren](#endpunkte-zum-ausprobieren)


# Übung 1: Einführung in Git

## Was ist Git und warum sollte es verwendet werden?

Git ist eine Software zur Versionierung von Dateien, die es Teams ermöglicht, zeitgleich an einem Projekt und sogar gleichen Projektdateien zu arbeiten und diese im Anschluss zusammenzuführen.

Werden die Projektdateien über Git verwaltet, können Teammitglieder auf separaten (Feature-)Branches arbeiten und diese anschließend auf einem Haupt-Branch zusammenführen. Die so entstehenden Unterschiede (gelöschte, geänderte, hinzugefügte Zeilen) sind klar erkennbar. Ggf. entstehende Merge-Konflikte können kontrolliert behoben werden.

Da jeder commit eine eindeutige Identifizierung hat, ist es möglich, die Historie eines Projekts nachzuvollziehen und notfalls zu einem früheren Projektstand zurückzukehren.

## Grundlegende Git-Befehle – Spickzettel & Referenz

Eine strukturierte Übersicht der wichtigsten Git-Befehle.

### Setup

| Befehl | Beschreibung |
| :--- | :--- |
| `git config --global user.name [name]` | Schreibt den Usernamen in der Git-Konfiguration. |
| `git config --global user.email [email]` | Hiermit wird die Mail-Adresse des Users in der Git-Konfiguration hinterlegt. |


---
### 1. Projektinitialisierung & Hilfe

| Befehl | Beschreibung |
| :--- | :--- |
| `git init` | Initialisiert ein neues Git-Repository im aktuellen Verzeichnis (erstellt `.git`). |
| `git init <ordner>` | Erstellt ein neues Verzeichnis und initialisiert darin ein Repository. |
| `git clone <url>` | Klont ein bestehendes Remote-Repository als lokale Arbeitskopie inklusive Historie. |
| `git help <befehl>` | Öffnet die offizielle Dokumentation des jeweiligen Befehls im Browser. |

---
### 2. Status prüfen & Änderungen analysieren

| Befehl | Beschreibung |
| :--- | :--- |
| `git status` | Zeigt den aktuellen Zustand an (unverfolgte, geänderte und gestagete Dateien). |
| `git diff` | Zeigt ungestagete Änderungen im Arbeitsverzeichnis gegenüber dem Index an. |
| `git diff --cached` | Vergleicht die Staging Area mit dem letzten Commit (`HEAD`). |
| `git diff HEAD` | Zeigt alle lokalen Änderungen (gestaged und ungestaged) gegenüber dem letzten Commit. |

---
### 3. Änderungen stagen & committen

| Befehl | Beschreibung |
| :--- | :--- |
| `git add <datei>` | Fügt eine Datei zur Staging Area hinzu. |
| `git add .` | Nimmt alle geänderten und neuen Dateien des aktuellen Ordners in den Index auf. |
| `git add -i` | Startet den interaktiven Modus zum gezielten Hinzufügen von Änderungen. |
| `git commit -m "<nachricht>"` | Erstellt einen neuen Snapshot aus dem Index mit einer Commit-Nachricht. |
| `git commit -a -m "<nachricht>"` | Überspringt `git add` für bereits versionierte, geänderte Dateien und committet sofort. |
| `git commit --amend` | Ändert den unmittelbar vorherigen Commit (Nachricht oder hinzugefügte Dateien nachträglich korrigieren). |

---
### 4. Branching & Merging

| Befehl | Beschreibung |
| :--- | :--- |
| `git branch` | Listet alle lokalen Zweige auf (der aktive Branch ist markiert). |
| `git branch <name>` | Erstellt einen neuen Branch. |
| `git checkout -b <name>` | Erstellt einen neuen Branch und wechselt sofort dorthin. |
| `git switch <name>` | Wechselt zum angegebenen Branch. |
| `git merge <branch>` | Führt den angegebenen Branch in den aktuell aktiven Zweig zusammen. |
| `git branch -d <name>` | Löscht einen bereits zusammengeführten lokalen Zweig. |

---
### 5. Remote-Synchronisation

| Befehl | Beschreibung |
| :--- | :--- |
| `git remote add <name> <url>` | Verknüpft das lokale Repository mit einem Remote-Server (üblicherweise `origin`). |
| `git push -u origin <branch>` | Überträgt lokale Commits auf den Server und setzt den Upstream-Zweig. |
| `git push` | Sendet neue Commits an das verknüpfte Remote-Repository. |
| `git fetch` | Ruft neue Commits vom Remote-Server ab, ohne sie in den Arbeitszweig zu mergen. |
| `git pull` | Lädt Server-Änderungen herunter und führt sie direkt im aktuellen Branch zusammen (`fetch` + `merge`). |

---
### 6. Verlauf & Historie einsehen

| Befehl | Beschreibung |
| :--- | :--- |
| `git log` | Zeigt die vollständige Commit-Historie (Autor, Datum, Hash, Nachricht). |
| `git log --pretty=oneline` | Kompakte Darstellung: Jeder Commit wird in einer einzigen Zeile ausgegeben. |
| `git log --stat` | Zeigt zusätzlich Statistiken über geänderte Zeilen und Dateien je Commit an. |
| `git log -p -2` | Zeigt die Diffs (Patch) der letzten 2 Commits detailliert an. |

---
### 7. Korrekturen & Dateioperationen

| Befehl | Beschreibung |
| :--- | :--- |
| `git reset HEAD <datei>` | Entfernt eine Datei aus der Staging Area (Inhalt bleibt im Arbeitsverzeichnis erhalten). |
| `git rm <datei>` | Löscht eine Datei aus dem Dateisystem und aus dem Index. |
| `git rm --cached <datei>` | Entfernt die Datei nur aus dem Git-Tracking, behält sie aber lokal auf der Festplatte. |
| `git mv <alt> <neu>` | Verschiebt oder benennt eine Datei um und aktualisiert den Index automatisch. |

Quellen:
* [git_cheat_sheet](https://education.github.com/git-cheat-sheet-education.pdf)
* Edlich, Stefan (2026): "Softwaretechnik". VFH-Online-Modul. Version 2026.
---

## Branches und der Umgang mit Merge-Konflikten

Branches erlauben es, an verschiedenen Aufgaben gleichzeitig zu arbeiten. Jeder Branch kann eigene commits und damit eigene Änderungen tragen.
Typischerweise bestehen Projekte aus einem Haupt-Branch (main oder master), auf dem immer das stabile, funktionierende Programm laufen sollte, sowie Branches für neue Features und Bugfixes.
Sobald ein Bugfix oder ein neues Feature auf einem separaten Branch fertig ist und ausreichend getestet wurde, kann über einen Pull-Request die Anpassung in das Haupt-Projekt übernommen werden.

Sollte in der Zwischenzeit eine Datei sowohl im Haupt- als auch im Feature-Branch geändert worden sein, kommt es bei einem Pull zu einem Merge-Konflikt. Zum Auflösen von Merge-Konflikten werden alle Konflikte verglichen und jeweils entschieden, welche der Änderungen behalten werden soll.


## Git mit IntelliJ benutzen:

IntelliJ IDEA bietet eine grafische Benutzeroberfläche, mit der sich Git-Repositories einfach und mit wenigen Klicks verwalten lassen. Dadurch können viele Git-Funktionen genutzt werden, ohne Befehle über das Terminal ausführen zu müssen.


### 1. Git-Repository erstellen und verbinden

Wenn ein neues Projekt angelegt wurde, kann dieses über den oberen Menüpunkt "Git" → "GitHub" → "Share Project on GitHub" direkt auf GitHub veröffentlicht werden. Alternativ lässt sich über "Git" → "GitLab" → "Share Project" on GitLab ein Repository auf GitLab erstellen.

Über die Option "Create Git Repository..." besteht außerdem die Möglichkeit, zunächst ein lokales Git-Repository anzulegen, ohne dieses direkt auf einer Plattform zu veröffentlichen.

<img width="1482" height="978" alt="Image" src="https://github.com/user-attachments/assets/63049953-928e-4295-973a-fd35dea7e934" />


### 2. Änderungen einsehen

Nachdem das Projekt mit einem Git-Repository verbunden wurde, können über den linken Menüpunkt Commit alle noch nicht committeten Änderungen eingesehen werden.

Hier werden sowohl veränderte als auch neu hinzugefügte Dateien angezeigt.

<img width="1465" height="1003" alt="Image" src="https://github.com/user-attachments/assets/3c0835d5-5ccc-434f-bffa-39733a1ad8f5" />


### 3. Dateiänderungen vergleichen

Möchte man sich die konkreten Änderungen an einer Datei ansehen, genügt ein Klick auf die entsprechende Datei in der Commit-Ansicht.

Daraufhin öffnet sich eine Vergleichsansicht, in der die aktuelle Version der Datei der vorherigen Version gegenübergestellt wird. Hinzugefügte, entfernte und veränderte Codezeilen werden dabei farblich hervorgehoben.

<img width="1625" height="1003" alt="Image" src="https://github.com/user-attachments/assets/63111d47-67a9-4381-91ab-95fca102d912" />


### 4. Änderungen committen und pushen

Sollen die Änderungen gespeichert werden, können zunächst die gewünschten Dateien in der Commit-Ansicht ausgewählt werden.

Anschließend wird im Textfeld eine Commit-Message eingetragen, die die vorgenommenen Änderungen kurz beschreibt.

Danach stehen zwei Möglichkeiten zur Verfügung:

Commit: Die Änderungen werden zunächst nur im lokalen Git-Repository gespeichert.

Commit and Push: Die Änderungen werden lokal committet und anschließend direkt in das Remote-Repository (z. B. GitHub oder GitLab) hochgeladen.

<img width="1625" height="1003" alt="Image" src="https://github.com/user-attachments/assets/1149db02-1877-4770-b499-bb575d64808c" />


### 5. Änderungen nachträglich pushen

Wurde zunächst nur die Option Commit ausgewählt, können die Änderungen auch zu einem späteren Zeitpunkt in das Remote-Repository hochgeladen werden.

Dazu klickt man im oberen Menü auf den aktuellen Branch (in diesem Beispiel be_uebung1) und wählt anschließend die Option Push aus.

IntelliJ zeigt daraufhin die zu übertragenden Commits an. Mit einem weiteren Klick auf Push werden diese in das Remote-Repository übertragen.

Wichtig: Ein Push führt nicht automatisch einen Pull aus. Falls zwischenzeitlich Änderungen von anderen Personen in das Remote-Repository hochgeladen wurden, kann es notwendig sein, diese zunächst über Pull abzurufen und in den eigenen Branch zu integrieren. IntelliJ unterstützt diesen Vorgang ebenfalls über die grafische Benutzeroberfläche.

<img width="1628" height="991" alt="Image" src="https://github.com/user-attachments/assets/1d3af5c3-10db-46d1-a9f9-de45bfba6f35" />

## Nützliche Git-Tools und Plattformen
Dieser Bereich zeigt eine Übersicht verschiedener Tools und Plattformen, die im Kontext von Git betrachtet werden können.

### Plattformen

| Bezeichnung | Beschreibung | Link |
| :--- | :--- | :--- | 
| `GitHub` | Der weltweite Marktführer mit riesiger Community, integriertem Issue-Tracking, Pull Requests und GitHub Actions für CI/CD | [Link](https://github.com/) |
| `GitLab` | Eine umfassende DevSecOps-Plattform mit starkem Fokus auf integriertes CI/CD, Wikis und Projektmanagement (auch als Self-Hosting-Variante beliebt) | [Link](https://about.gitlab.com/de-de/) |
| `Bitbucket` | Die Plattform von Atlassian, die sich nahtlos mit Jira und Confluence verknüpft. | [Link](https://bitbucket.org/) |
| `Gitea` |  Sehr leichte, quelloffene Git-Hosting-Lösungen, die sich hervorragend auf einem eigenen Server (Self-Hosting) betreiben lassen. | [Link](https://about.gitea.com/) |

### Tools

| Bezeichnung | Beschreibung | Link |
| :--- | :--- | :--- | 
| `GitKraken` | Ein sehr eleganter, plattformübergreifender Client mit starker visueller Historie, integriertem Merge-Konflikt-Editor und guter Issue-Anbindung. | [Link](https://gitkraken.com/) |
| `Sourcetree` | Ein kostenloser Client von Atlassian mit guter Bitbucket- und Jira-Integration sowie übersichtlichen Diff-Ansichten. | [Link](https://www.sourcetreeapp.com/) |
| `GitHub Desktop` | Einsteigerfreundlicher, kostenloser offizieller Client von GitHub für einfache Workflows. | [Link](https://github.com/apps/desktop) |

Weiter gibt es für die verschiedenen IDEs Erweiterungen, oder bereits bestehende Integrationen, die gut genutzt werden können.

---

Die Übung 1 wurde zusammen im Discord erarbeitet. Die einzelnen Kapitel wurden untereinander aufgeteilt und anschließend gemeinsam reviewt.

Bearbeitung der Kapitel:

- Was ist Git und warum sollte es verwendet werden? (Aileen Krause)
- Grundlegende Git-Befehle (Kevin Schönau)
- Branches und ihre Nutzung (Aileen Krause)
- Git mit IntelliJ benutzen (Benito Ernst)
- Nützliche Git-Tools und Plattformen (Kevin Schönau)

---

# Übung 2: CI/CD Pipeline


## Grundlegende Konzepte
**Continuous Integration (CI):** Alle Entwickler:innen integrieren ihre Änderungen häufig in einen gemeinsamen Branch. Jede Änderung wird automatisch gebaut und getestet. Ziel: Fehler früh finden, solange sie noch klein und leicht zu beheben sind, statt am Ende eines Sprints beim großen „Zusammenstecken“.

**Continuous Delivery:** Der Code ist nach jedem erfolgreichen CI-Durchlauf jederzeit auslieferbar. Es entsteht automatisch ein fertiges Artefakt. Das eigentliche Deployment in Produktion wird aber noch manuell freigegeben.

**Continuous Deployment:** Jede Änderung, die alle Prüfungen besteht, wird automatisch bis in Produktion ausgerollt, ohne manuellen Eingriff.

**Zentrale Prinzipien**
- Ein gemeinsames Repository als „Single Source of Truth“
- Kleine, häufige Commits statt großer Merges
- Jeder Commit löst automatisch Build und Tests aus
- Ein roter Build hat höchste Priorität („Stop the line“)
- Die Pipeline ist als Code im Repository versioniert

## Wie CI/CD unsere Softwareentwicklung unterstützt

**Ergebnisse unserer Diskussion:**
 
- **Schnelles Feedback:** Nach jedem Push wissen wir innerhalb weniger Minuten, ob der Code baut und die Tests grün sind.
- **Gleichbleibende Qualität:** Linting und Tests laufen für alle gleich, unabhängig davon, wer committet oder welche lokale Umgebung jemand hat („works on my machine“ entfällt).
- **Geschützter Haupt-Branch:** Auf `main` kommt nur Code, der alle Prüfungen bestanden hat.
- **Weniger manuelle Arbeit:** Versionierung, Release Notes und Docker-Images entstehen automatisch.
- **Nachvollziehbarkeit:** Jedes Release ist mit Version, Git-Tag, Changelog und Image eindeutig einem Commit zugeordnet.
- **Mehr Sicherheit beim Refactoring:** Die Tests sichern ab, dass bestehende Funktionen weiterhin funktionieren.

## Wahl der Plattform: GitHub Actions

Wir haben uns aus folgenden Gründen für **GitHub Actions** entschieden:
- Unser Code liegt bereits auf GitHub: Pipeline, Pull Requests, Branch Protection, Releases und Container-Registry (GHCR) befinden sich an einem Ort.
- Kein eigener Server notwendig (anders als bei Jenkins).
- Der Marketplace bietet fertige Actions für Java, Node, Docker und semantic-release und müssen somit wenig selbst schreiben.
- Die Ergebnisse der Pipeline erscheinen direkt im Pull Request und können als Pflicht-Checks für den Merge eingestellt werden.

## Repositorystruktur

In unserer Entwicklung sind ein `main`- und ein `dev`-Branch fest vorgesehen. Für einzelne Bereiche können zusätzlich Feature-Branches angelegt werden.

Der `main`-Branch ist geschützt (protected) und nimmt keine direkten Pushes von Entwickler:innen an. Änderungen gelangen ausschließlich über Pull Requests auf den `main`-Branch. Auf den `dev`-Branch und die Feature-Branches dürfen beliebig viele Commits gepusht werden. Im Regelfall werden Änderungen über den `dev`-Branch in den `main`-Branch übernommen.

## Konzept: Aufbau der Pipeline

<img width="1632" height="1351" alt="Image" src="https://github.com/user-attachments/assets/44931d61-ed45-4173-948f-6f8761c55c7c" />


**Erklärungen zu den einzelnen Schritten:**

**Linting:**
Im ersten Schritt wird der Quellcode statisch auf Stil- und Formatierungsfehler sowie auf typische Fehlerquellen geprüft. So wird ein einheitlicher Codestil im gesamten Team sichergestellt und einfache Fehler werden frühzeitig erkannt, noch bevor Tests oder Builds ausgeführt werden. Schlägt das Linting fehl, bricht die Pipeline ab.

**Tests:**
Anschließend werden die automatisierten Tests ausgeführt, insbesondere Unit- und gegebenenfalls Integrationstests. Sie stellen sicher, dass bestehende Funktionalität durch neue Änderungen nicht beeinträchtigt wird. Nur wenn alle Tests erfolgreich sind, wird die Pipeline fortgesetzt. Optional kann hier zusätzlich die Testabdeckung (Code Coverage) erfasst und ausgewertet werden.

**Build:**
Im Build-Schritt wird die Anwendung kompiliert bzw. gebündelt und in eine auslieferbare Form gebracht. Dabei wird überprüft, ob sich der aktuelle Stand fehlerfrei bauen lässt. Die erzeugten Build-Artefakte können für die folgenden Schritte weiterverwendet werden.

**Commitlinting & Semantic Release:**
Per Commitlinting wird geprüft, ob die Commit-Nachrichten einem festgelegten Format entsprechen, in der Regel der Conventional-Commits-Spezifikation (z. B. `feat:`, `fix:`, `chore:`). Auf dieser Grundlage ermittelt Semantic Release automatisch die nächste Versionsnummer nach Semantic Versioning (Major, Minor, Patch), erstellt einen Git-Tag und generiert ein Changelog. Dieser Schritt wird nur auf dem `main`-Branch ausgeführt, sodass Releases ausschließlich aus geprüftem und gemergtem Code entstehen.

**Docker Build & Image Registry:**
Abschließend wird aus der Anwendung ein Docker-Image gebaut und mit der durch Semantic Release ermittelten Versionsnummer getaggt. Das Image wird anschließend in die GitHub Container Registry hochgeladen. Von dort kann es für das Deployment in die jeweiligen Zielumgebungen bezogen werden. Da jedes Image eindeutig versioniert ist, sind Deployments jederzeit nachvollziehbar und lassen sich bei Bedarf auf eine frühere Version zurücksetzen.


## Konzept: Continuous Deployment

Bei Continuous Deployment wird jede Änderung, die alle Prüfungen der Pipeline besteht, automatisch ausgerollt. Für unser Projekt planen wir:

- **Staging:** Jeder Merge in `dev` wird automatisch auf eine Testumgebung deployt.
- **Produktion:** Ein Release aus `main` wird nach manueller Freigabe deployt (Continuous Delivery).
- **Grundlage:** Die Pipeline erzeugt bereits versionierte Docker-Images in der GitHub Container Registry. Ein Deployment muss diese Images nur noch auf der Zielplattform starten.
- **Rollback:** Durch die versionierten Images kann jederzeit auf eine frühere Version zurückgewechselt werden.

**Mögliche Zielplattformen**

- **VPS (Virtual Private Server) mit Docker:** Ein einzelner Server, auf dem die Container laufen. Günstig und einfach, Wartung und Sicherheit liegen aber bei uns.
- **PaaS (Platform as a Service):** Ein Anbieter übernimmt Server, Betrieb und Skalierung, wir stellen nur die Docker-Images bereit. Sehr schnell eingerichtet und wenig Wartungsaufwand, dafür weniger Kontrolle, mit der Nutzung steigende Kosten und Abhängigkeit vom Anbieter.
- **Kubernetes-Cluster mit Helm Charts (auf eigenen VPS oder als Managed Kubernetes):** Skalierbar und ausfallsicher, aber deutlich komplexer und für ein kleines Projekt eher überdimensioniert.

Für den Anfang würde sich ein VPS, da er sich mit wenig Aufwand an die bestehende Pipeline anbinden lässt.

## Bonus: Erweiterungen der Pipeline

Wir erweitern den geforderten Rahmen um Linting, Commitlinting, Semantic Release und die Bereitstellung unserer Anwendung als Docker-Image.

| Erweiterung | Werkzeug | Nutzen |
|---|---|---|
| Linting | --- | Einheitlicher Code-Stil, frühe Fehlererkennung |
| Commitlinting | --- | Einheitliche Commit-Messages nach Conventional Commits |
| Semantic Release | semantic-release | Automatische Versionierung, Git-Tags und Release Notes |
| Docker-Image | Docker Buildx, GHCR | Versionierte Images als Grundlage für das Deployment |

## Anwendung mit Docker starten

API und UI lassen sich mit Docker Compose gemeinsam starten, entweder mit den fertigen Images aus der GitHub Container Registry oder lokal aus den Dockerfiles gebaut. Voraussetzung ist Docker mit Compose v2 (z. B. Docker Desktop).

| Variante | Linux / macOS | Windows |
| :--- | :--- | :--- |
| Auswahl abfragen | `./start.sh` | `start.bat` (Doppelklick) oder `.\start.ps1` |
| Images aus der Registry ziehen | `./start.sh pull` | `.\start.ps1 pull` |
| Bestimmten Tag ziehen (`latest`, `dev`, `1.4.0` ...) | `./start.sh pull dev` | `.\start.ps1 pull dev` |
| Lokal aus dem Quellcode bauen | `./start.sh build` | `.\start.ps1 build` |
| Logs ansehen | `./start.sh logs` | `.\start.ps1 logs` |
| Stoppen | `./start.sh stop` | `.\start.ps1 stop` |

Danach ist die Weboberfläche unter http://localhost:8080 erreichbar, die Swagger UI unter http://localhost:8081/swagger-ui.html und die H2-Konsole unter http://localhost:8081/h2-console. Die UI leitet `/api/**` im Docker-Netz an den Container `api` weiter. Die Daten liegen in H2 im Arbeitsspeicher und gehen beim Neustart der API verloren; mit dem Profil `dev` werden Testdaten geladen.

Die Skripte rufen nur Docker Compose auf, ohne Skript geht es so:

```bash
# Images aus der Registry
docker compose pull && docker compose up -d
# lokal bauen
docker compose -f docker-compose.yml -f docker-compose.build.yml up -d --build
# stoppen
docker compose down
```

- **`docker-compose.yml`:** API und UI mit den Images `ghcr.io/xaazaaax/cityfeedback-api` und `ghcr.io/xaazaaax/cityfeedback-ui` aus der Pipeline.
- **`docker-compose.build.yml`:** ergänzt `build` für `api/` und `app/`; die Images heißen dann `cityfeedback-api:local` und `cityfeedback-ui:local`.
- **Einstellungen:** `CITYFEEDBACK_TAG` (Standard `latest`), `UI_PORT` (`8080`), `API_PORT` (`8081`) und `SPRING_PROFILES_ACTIVE` (`dev`), als Umgebungsvariable oder in einer Datei `.env` im Projektordner.
- **Private Pakete:** Sind die Images auf GitHub nicht öffentlich, vorher `docker login ghcr.io` mit dem GitHub-Namen und einem Personal Access Token mit `read:packages`.
- **Apple Silicon / ARM:** Die Pipeline baut nur `linux/amd64`. Das Skript startet die Images dann per Emulation; `build` baut sie dagegen nativ.
- **Linux / macOS:** Falls `./start.sh` nicht ausführbar ist, einmal `chmod +x start.sh` oder `bash start.sh` verwenden.

## Testuser und Testdaten

Im Profil `dev` (Standard, auch mit Docker) legt die API bei jedem Start Testuser, Städte, Meldungen und Benachrichtigungen an. Zum Anmelden in der Weboberfläche genügt die E-Mail-Adresse, ein Passwort gibt es nicht. Änderungen gehen beim Neustart der API verloren, danach gelten wieder diese Ausgangsdaten.

**Bürger**

| Name | E-Mail (Login) | Eigene Meldungen | Ungelesene Benachrichtigungen | Id |
| :--- | :--- | :---: | :---: | :--- |
| Max Mustermann | `max.mustermann@example.com` | 3 | 7 | `11111111-1111-1111-1111-111111111111` |
| Erika Musterfrau | `erika.musterfrau@example.com` | 3 | 8 | `11111111-1111-1111-1111-111111111112` |
| Felix Schneider | `felix.schneider@example.com` | 2 | 5 | `11111111-1111-1111-1111-111111111113` |
| Laura Fischer | `laura.fischer@example.com` | 2 | 3 | `11111111-1111-1111-1111-111111111114` |
| Simon Weber | `simon.weber@example.com` | 0 | 0 | `11111111-1111-1111-1111-111111111115` |

Simon Weber hat absichtlich keine Meldungen, damit sich die leere Ansicht zeigen lässt.

**Bearbeiter**

| Name | E-Mail (Login) | Stadt | Abteilung | Laufende Meldungen | Abgeschlossene Meldungen | Id |
| :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| Anna Schmidt | `anna.schmidt@stadt.de` | Brandenburg an der Havel | Tiefbauamt | 1 | 1 | `33333333-3333-3333-3333-333333333333` |
| Jonas Müller | `jonas.mueller@stadt.de` | Potsdam | Umweltamt | 1 | 0 | `33333333-3333-3333-3333-333333333334` |
| Elif Yilmaz | `elif.yilmaz@stadt.de` | Rathenow | Straßenverkehrsamt | 1 | 0 | `33333333-3333-3333-3333-333333333335` |
| Lukas Becker | `lukas.becker@stadt.de` | Brandenburg an der Havel | Grünflächenamt | 1 | 0 | `33333333-3333-3333-3333-333333333336` |
| Sophie Wagner | `sophie.wagner@stadt.de` | Potsdam | Ordnungsamt | 1 | 1 | `33333333-3333-3333-3333-333333333337` |

Bearbeiter sehen im Dashboard zusätzlich die offenen, noch nicht zugewiesenen Meldungen ihrer Stadt, zu Beginn je eine.

**Meldungen**

| Betreff | Stadt | Kategorie | Bürger | Bearbeiter | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Straßenlaterne defekt | Brandenburg an der Havel | `INFRASTRUKTUR` | Max Mustermann | – | `EINGEREICHT` |
| Schlagloch in der Hauptstraße | Brandenburg an der Havel | `VERKEHR` | Max Mustermann | Anna Schmidt | `IN_BEARBEITUNG` |
| Abgebrochener Ast im Park | Brandenburg an der Havel | `UMWELT` | Felix Schneider | Lukas Becker | `KOMMENTIERT` |
| Lose Gehwegplatte | Brandenburg an der Havel | `INFRASTRUKTUR` | Erika Musterfrau | Anna Schmidt | `ERLEDIGT` |
| Zugeparkter Radweg | Potsdam | `VERKEHR` | Erika Musterfrau | – | `EINGEREICHT` |
| Wilder Müll im Stadtpark | Potsdam | `UMWELT` | Erika Musterfrau | Jonas Müller | `KOMMENTIERT` |
| Lärm in der Nacht | Potsdam | `SONSTIGES` | Laura Fischer | Sophie Wagner | `IN_BEARBEITUNG` |
| Zaun des Nachbarn beschädigt | Potsdam | `SONSTIGES` | Max Mustermann | Sophie Wagner | `ABGELEHNT` |
| Schaukel auf dem Spielplatz kaputt | Rathenow | `INFRASTRUKTUR` | Laura Fischer | – | `EINGEREICHT` |
| Ampel ausgefallen | Rathenow | `VERKEHR` | Felix Schneider | Elif Yilmaz | `IN_BEARBEITUNG` |

Die Ids der Testuser sind fest und lassen sich z. B. in der Swagger UI verwenden. Die Ids der Meldungen werden bei jedem Start neu erzeugt. Angelegt werden die Daten in `BuergerTestdaten`, `BearbeiterTestdaten`, `StadtTestdaten` und `MeldungTestdaten`; dass sie zusammenpassen, prüft `TestdatenZuordnungTest`.


# Übung 3: UML & OOD (DDD)

## Event Storming durchführen

Wir haben das Event Storming direkt zu dritt in einem Miro Board durchgefürt. Dabei haben wir uns in den ersten Minuten mit der Schaffung eines einheitlichen Verständnisses zu dem Vorgehen und der Aufgabenstellung beschäftigt. Dieser Punkt war uns wichtig, denn wir wollten zwar ein umfangreiches aber dennoch zielgerichtetes Storming durchführen.

In der nachfolgenden Abbildung 1 wird unser erste grobe Struktur gezeigt.

![Abbildung 1: Event Storming](doc/img/uebung_3_event_storming.png)
_Abb. 1 : Event Storming_ 

Nach weiteren Diskussionen und der Reduzierung der Komplexität sind wir bei der in Abbildung 2 gezeigten Zielbild des Event Storming einig geworden.


![Abbildung 2: Reduziertes Event Storming](doc/img/uebung_3_vereinfacht.png)
_Abb. 2 : Reduziertes Event Storming_ 

| Nr. | Akteur | Command | Event |
| :--- | :--- | :--- | :--- |
| **1** | Bürger | BürgerRegistriert | Bürger hat sich registriert |
| **2** | Bürger | BürgerLogin | Bürger hat sich eingelogt |
| **3** | Bürger | MeldungErstellt | Bürger hat eine Meldung erstellt |
| **4** | Bearbeiter | MeldungInBearbeitung | Bearbeiter nimmt die Meldung in Bearbeitung |
| **5** | Bearbeiter | MeldungKommentiert | Bearbeiter erstellt einen Kommentar |
| **6** | Bearbeiter | MeldungAbgeschlossen | Bearbeiter ändert den Status auf abgeschlossen |
| **7** | System (Policy) | BenachrichtungVersenden | Das System hat den Bürger über die Statusänderung informiert. |

**Ablauf und Reaktionen:** Die Registrierung und der Login ist Voraussetzung für das Erstellen einer Meldung. Bei einer Statusänderung durch einen neuen Bearbeiterkommentar, den Abschluss der Bearbeitung oder der Meldungserstellung reagiert eine Anwendungs-Policy auf das jeweilige Event und veranlasst eine Benachrichtigung an den meldenden Bürger.

---
## Domain-Modell (grobe Gesamtsicht)

Eine **Meldung** hat einen Lebenszyklus und eine ID. Ein **Kommentar** hat keine und wird über seine Werte einzigartig, gehört fachlich zur Meldung und wird über deren Aggregate Root verwaltet. Status und Kategorie sind kontrollierte Wertebereiche.

```mermaid

classDiagram
  class Kommentar {
    <<ValueObject>>
    betreff
    text
    erstellZeitpunkt
    bearbeiterId
  }

  class Buerger["Bürger"] {
    <<Entity>>
    id
    nachname
    vorname
    email
  }

  class Meldung {
    <<Entity>>
    id
  }

  class MeldungInhalt {
    <<ValueObject>>
    betreff
    text
    erstellZeitpunkt
  }

  class Bearbeiter {
    <<Entity>>
    id
    nachname
    vorname
    email
    abteilung
  }

  class Benachrichtigung {
    <<Entity>>
    id
    neuerStatus
  }

  class Kategorie {
    <<ValueObject>>
    wert
  }

  class Status {
    <<ValueObject>>
    wert
  }

  Meldung "1" *-- "1" MeldungInhalt
  Meldung "1" *-- "1" Kategorie
  Meldung "1" *-- "1" Status
  Meldung "1" *-- "0..*" Kommentar : verfügt über

  Bearbeiter "1" --> "0..*" Meldung : bearbeitet
  Buerger "1" --> "0..*" Meldung : erstellt
  Benachrichtigung "1" --> "0..*" Kommentar : löst aus
  Benachrichtigung "1" --> "1" Buerger : erhält

```
_Abb. 3 : Domain-Modell Klassendiagramm_ 

**Beziehungen:** Ein Bürger kann mehrere Meldungen einreichen. Eine Meldung kann von mehreren Bearbeitern, aber immer nur einer zur Zeit, bearbeitet werden. Der Meldungsinhalt, sowie die Kommentare sind Value Objekts, die in der Entität Meldung zusammengeführt werden. Dazu kommen die Werte aus Kategorie und Status. Ein durch den Bearbeiter erstellter Kommentar löst eine Benachrichtigung an den der Meldung zugeordneten Bürger aus.

---

## Bounded Contexts

In unserem Fall haben wir drei Bounded Contextes identifiziert und definiert.

| Bounded Context | Verantwortung | Wichtige Events |
| :--- | :--- | :--- |
| **Core**<br>Meldungsverwaltung | Die Geschäftsprozesse rund um die Meldung. Erstellung, Statusänderung, Kommentierung | Statusänderung |
| **Support**<br>Benachrichtungsverwaltung | Benachrichtigungssystem für die Bürger über Änderungen | Benachrichtigung |
| **Generic**<br>Nutzerverwaltung | Registierung und Login - alles Rund um die Verwaltung der Nutzenden | Registration/Login |

Neben den Kontexten gibt es einen kleinen **Shared Kernel** (`shared`). Er enthält nur die gemeinsame, fachneutrale `Id`, die alle Kontexte nutzen dürfen. Er ist kein eigener Kontext und hat keine Events; die Domain Events gehören der Meldungsverwaltung.

---

## Entitäten und Aggregates definieren (Detail pro Context)

Aus den vorangegangenen Informationen haben wir nachfolgende Entitäten und Aggregate Roots erstellt.


```mermaid
classDiagram
  class Meldung {
    <<AggregateRoot>>
    -MeldungId: UUID
    +erstelleMeldung(melderId: UUID, kategorie: Kategorie, inhalt: MeldungInhalt): Meldung
    +updateStatus(neuerStatus: Status): void
    +kommentieren(erstellerId: UUID, inhalt: Kommentar): void
    +bearbeiterZuweisen(bearbeiterId: UUID): void
  }

  class MeldungInhalt {
    <<ValueObject>>
    -titel: string
    -inhalt: string
    -erstellZeitpunkt: datetime
  }

  class Bürger {
    <<AggregateRoot>>
    -bürgerId: UUID
    -email: string
    -vorname: string
    -nachname: string
  }

  class Bearbeiter {
    <<AggregateRoot>>
    -bearbeiterId: UUID
    -email: string
    -abteilung: string
    -vorname: string
    -nachname: string
  }

  class Kommentar {
    <<ValueObject>>
    -titel: string
    -inhalt: string
    -erstellZeitpunkt: datetime
    -erstellerId: BearbeiterId
  }

  class Kategorie {
    <<enumeration>>
    VERKEHR
    UMWELT
    INFRASTRUKTUR
    SONSTIGES
  }

  class Status {
    <<enumeration>>
    EINGEREICHT
    IN_BEARBEITUNG
    KOMMENTIERT
    ERLEDIGT
    ABGELEHNT
  }

  class MeldungStatusWechsel {
    <<DomainEvent>>
    -erstellZeitpunkt: datetime
  }

  Meldung "1" *-- "1" MeldungInhalt : meldungsInhalt
  Meldung "1" *-- "0..*" Kommentar : kommentarList

  Bürger "1" --> "0..*" Meldung : erstellt
  Bearbeiter "1" --> "0..*" Meldung : bearbeitet

  Meldung "1" --> "1" Kategorie : kategorie
  Meldung "1" --> "1" Status : status

  Meldung "1" --> "1" MeldungStatusWechsel : meldung
  Status "1" --> "1" MeldungStatusWechsel : status
  Kommentar ..> MeldungStatusWechsel : erzeugt
```
_Abb. 4 : Darstellung der Entitäten und Aggregate Root_ 

**Aggregate:** Neben `Meldung` sind auch `Bürger` und `Bearbeiter` eigene Aggregate (jeweils Aggregate Root mit eigenen Value Objects wie Name und E-Mail), da sie unabhängig von einer Meldung angelegt, geändert und über ein eigenes Repository geladen werden. Sie gehören zum Bounded Context *Nutzerverwaltung*. Die Meldung verweist auf sie nur über deren Id als UUID-Wert (`melderId`, `bearbeiterId`) und nicht über Objektreferenzen. In der Meldungsverwaltung ist ein Bearbeiter fachlich „der Zuständige für eine Meldung“, in der Nutzerverwaltung das Benutzerkonto mit Name, E-Mail und Abteilung.

**Statusregeln:** Als einfacher Workflow gilt `EINGEREICHT -> IN_BEARBEITUNG -> KOMMENTIERT -> ERLEDIGT` oder `ABGELEHNT`. Ein erneuter Statuswechsel aus `ERLEDIGT` oder `ABGELEHNT` ist in diesem Entwurf nicht vorgesehen. Eine Prüfung der Berechtigung (z. B. ob der angemeldete Bearbeiter zuständig ist) ist noch nicht umgesetzt.

---

## Domain Services und Repositories

### Services

| Service | Art | Aufgabe | Methoden |
| :--- | :--- | :--- | :--- |
| **BuergerService** | Anwendungsservice | Registriert Bürger und prüft die Eindeutigkeit der E-Mail-Adresse. | `registrieren(name, email): BuergerId` |
| **MeldungService** | Anwendungsservice | Erstellt Meldungen und steuert die Zuordnung eines Bearbeiters. | `einreichen(): MeldungsId`<br>`inBearbeitung(): BearbeiterId` |
| **BenachrichtigungPolicy** | Domain Event Handler | Reagiert auf Status- und Kommentarereignisse und veranlasst eine Nachricht an den meldenden Bürger. | `beiStatusGeaendert(event)`<br>`beiKommentarHinzugefuegt(event)` |

### Repositories

| Repository | Verantwortlichkeit | Beispielmethoden |
|---|---|---|
| `MeldungRepository` | Lädt und speichert das vollständige Meldungsaggregat einschließlich Inhalt und Kommentaren. | `save(Meldung)`<br>`findById(MeldungId): Optional<Meldung>`<br>`findByMelderId(BuergerId): List<Meldung>` | 
| `BuergerRepository` | Lädt und speichert Bürger. | `save(Buerger)`<br>`findById(BuergerId): Optional<Buerger>`<br>`existsByEmail(EMail): boolean`|
| `BearbeiterRepository` | Lädt und speichert Bearbeiter. | `save(Bearbeiter)`<br>`findById(BearbeiterId): Optional<Bearbeiter>`<br>`existsByEmail(EMail): boolean`|


---

## Implementierungsstrategie

### Vorgehen
1. **Fachliche Abläufe zuerst testen:** Registrierung, Einreichen, Statuswechsel und Kommentar als Anwendungsfälle festhalten.
2. **Von innen nach außen:** Value Objects und Aggregate implementieren, anschließend Repository-Schnittstellen, Application Services und Infrastruktur.
3. **Test-first:** Invarianten wie ungültige Statusübergänge und leere Kommentare mit Unit-Tests absichern.
4. **Events nach Änderungen veröffentlichen:** Erst nach erfolgreichem Speichern wird eine Benachrichtigungs-Policy über Status- oder Kommentaränderungen informiert.
5. **Kontextgrenzen erhalten:** Bürger- und Meldungsverwaltung greifen nur über IDs und definierte Schnittstellen aufeinander zu.
6. **Domäne frameworkfrei halten:** Fachliche Regeln und Value Objects benötigen keine Spring- oder Datenbank-Abhängigkeit.

### Umsetzung
Programmiersprache: Java<br>
Framework: Spring Boot 

### Paketstruktur (Java)

Die Pakete sind zuerst nach **Bounded Context** und darin nach **Schichten** gegliedert. Die Abhängigkeiten zeigen immer nach innen zur Domain; das wird mit ArchUnit getestet (`ArchitekturTest`).

```text
api/src/main/java/de/vfh/mim/cityfeedback_api/
├── CityfeedbackApiApplication.java
├── config/                          Querschnitt (z. B. OpenAPI/Swagger)
├── shared/                          Domänenübergreifende Bausteine: Id
│
├── stadtverwaltung/                 Bounded Context (Generic)
│   ├── domain/                      Stadt-Entität und Repository
│   ├── application/                 StadtService
│   ├── infrastructure/              JPA-Persistenz und Testdaten
│   └── interfaces/rest/             StadtController (GET /api/staedte)
│
├── nutzerverwaltung/                Bounded Context (Generic)
│   ├── domain/                      frameworkfrei
│   │   ├── model/
│   │   │   ├── bearbeiter/          Aggregat Bearbeiter: Bearbeiter, Abteilung
│   │   │   └── shared/              Value Objects der Nutzerverwaltung: Vorname, Nachname, Email
│   │   └── repository/              BearbeiterRepository (Interface)
│   ├── application/                 Anwendungsfälle
│   │   ├── command/                 LegeBearbeiterAnCommand, AendereBearbeiterCommand
│   │   ├── exception/               BearbeiterNichtGefundenException, EmailBereitsVergebenException
│   │   └── service/                 BearbeiterService (inkl. Prüfung: E-Mail nur einmal vergeben)
│   ├── infrastructure/              Technik
│   │   ├── persistence/             JPA-Entity, Mapper, Spring-Data-Repository, Adapter
│   │   └── testdaten/               Testdaten (nur Profil "dev")
│   └── interfaces/
│       └── rest/                    BearbeiterController, ExceptionHandler, dto/ (Request/Response)
│
├── meldungsverwaltung/              Bounded Context (Core)
│   └── domain/event/                Domain Events (veröffentlichte Sprache für andere Kontexte)
└── benachrichtigung/                Bounded Context (Supporting)
    ├── domain/                      Benachrichtigung, Nachricht, NachrichtenVorlagen, Repository
    ├── application/policy/          BenachrichtigungPolicy (reagiert auf Domain Events)
    ├── application/service/         BenachrichtigungService
    ├── infrastructure/logging/      BenachrichtigungLoggingAspect (AOP)
    └── interfaces/rest/             BenachrichtigungController
```

**Abhängigkeitsregeln** (geprüft durch `ArchitekturTest`):

| Schicht | darf verwenden | darf nicht verwenden |
| :--- | :--- | :--- |
| `domain` | nur Java | Spring, JPA, Swagger, Bean Validation, andere Schichten |
| `application` | `domain`, Spring (Transaktionen) | `infrastructure`, `interfaces`, Swagger, Bean Validation |
| `infrastructure` | `domain`, `application`, Spring, JPA | `interfaces` |
| `interfaces` | `application`, `domain`, Spring Web, Swagger | – |
| alle Bounded Contexts | `shared` (Shared Kernel, nur `Id`) | – |
| Bounded Contexts | nur die Domain Events der Meldungsverwaltung (`meldungsverwaltung.domain.event`) | alle übrigen Klassen anderer Bounded Contexts (nur Ids als Werte) |

**Id:** Die UUID-Identität ist domänenübergreifend zentralisiert in `de.vfh.mim.cityfeedback_api.shared.Id`. Jeder Kontext verwendet dieselbe generische `Id`-Klasse; sie wird von der Domain beim Anlegen erzeugt (`Id.neu()`), nicht von der Datenbank. Dadurch entfällt duplizierter Code, ohne dass zusätzliche fachliche Bounded-Context-Abhängigkeiten entstehen.

**Profile:** Ohne Angabe startet die Anwendung im Profil `dev` (H2 mit Testdaten, H2-Konsole). Tests laufen im Profil `test` mit einer eigenen, leeren Datenbank.


# Übung 6: Domain Events, Benachrichtigungen und AOP

## Domain Events und Benachrichtigungen

Die Meldung (Aggregate Root) sammelt bei fachlich relevanten Änderungen **Domain Events**. Sie liegen im Paket `meldungsverwaltung.domain.event` und enthalten nur einfache Werte (UUID, Text, Zeitpunkt):

| Domain Event | Auslöser in der Meldung | Benachrichtigung an den Bürger |
| :--- | :--- | :--- |
| `MeldungEingereicht` | `erstelleMeldung(...)` | Eingangsbestätigung |
| `MeldungStatusGeaendert` | `bearbeiterZuweisen(...)`, `erledigen()`, `ablehnen()` | neuer Status |
| `MeldungKommentiert` | `kommentieren(...)` | neuer Kommentar |

Ablauf:

```mermaid
sequenceDiagram
  participant C as MeldungController
  participant S as MeldungService
  participant M as Meldung
  participant P as BenachrichtigungPolicy
  participant R as BenachrichtigungRepository
  C->>S: weiseBearbeiterZu(command)
  S->>M: bearbeiterZuweisen(id)
  M-->>M: Event MeldungStatusGeaendert merken
  S->>S: speichern, dann Events veröffentlichen
  Note over S,P: Commit der Transaktion
  S-)P: beiStatusGeaendert(event) (AFTER_COMMIT)
  P->>R: save(Benachrichtigung)
```

**Entscheidungen:**

- **Events nach dem Commit:** Die `BenachrichtigungPolicy` reagiert mit `@TransactionalEventListener` erst nach dem erfolgreichen Commit (README, Implementierungsstrategie Punkt 4). Schlägt der Anwendungsfall fehl, entsteht keine Benachrichtigung. Jede Benachrichtigung wird in einer eigenen Transaktion gespeichert.
- **Kontextgrenze:** Die Benachrichtigung darf aus der Meldungsverwaltung nur die Domain Events verwenden (Published Language). Die Events selbst enthalten keine Typen wie `Status` oder `Meldung`. Beides prüft der `ArchitekturTest`.
- **Kein doppeltes Event beim Kommentieren:** Der erste Kommentar ändert auch den Status auf `KOMMENTIERT`. Dafür entsteht nur `MeldungKommentiert`, damit der Bürger nicht zwei Nachrichten für denselben Vorgang erhält.
- **Rekonstruieren erzeugt keine Events:** Beim Laden aus der Datenbank (`Meldung.rekonstruiere`) entsteht kein Event, weil Laden kein fachliches Ereignis ist.

**REST-Schnittstellen:** Städte werden über `GET /api/staedte` geladen. Jede neue Meldung enthält eine `stadtId`; Mitarbeiterkonten sind ebenfalls einer Stadt zugeordnet, deren `stadtId` die Login-Antwort bereitstellt. `GET /api/meldungen` erfordert genau einen Filter: `melderId` für Bürger oder `stadtId` für die Mitarbeiteransicht. Benachrichtigungen: `GET /api/benachrichtigungen?empfaengerId={uuid}`, `GET /api/benachrichtigungen/ungelesen/anzahl?empfaengerId={uuid}` und `PUT /api/benachrichtigungen/{id}/gelesen`.

## AOP-Analyse

**Grundlagen.** Aspektorientierte Programmierung trennt *Querschnittsbelange* (Cross-cutting Concerns) von der Fachlogik. Das sind Aufgaben wie Logging, Transaktionen oder Sicherheitsprüfungen, die viele Klassen betreffen, aber zu keiner fachlich gehören. Ein *Aspekt* bündelt einen solchen Belang an einer Stelle. *Join Points* sind die Stellen im Programmablauf, an denen ein Aspekt eingreifen kann; in Spring AOP sind das Methodenaufrufe von Spring-Beans. Ein *Pointcut* ist ein Ausdruck, der festlegt, welche Join Points gemeint sind, z. B. „alle Methoden im Paket `benachrichtigung.application`“. Ein *Advice* ist der Code, der dort ausgeführt wird: `@Before` vor dem Aufruf, `@After`/`@AfterReturning`/`@AfterThrowing` danach bzw. bei Erfolg oder Fehler und `@Around` um den Aufruf herum (z. B. für Zeitmessungen). Beim *Weaving* werden Aspekte und Fachcode verbunden. Spring macht das zur Laufzeit, indem es für betroffene Beans Proxys erzeugt; AspectJ kann auch beim Kompilieren oder Laden der Klassen weben.

**Querschnittsbelange in CityFeedback.**

| Belang | Wo im Projekt | Umsetzung |
| :--- | :--- | :--- |
| Logging / Nachvollziehbarkeit | Reaktion auf Domain Events, Anwendungsfälle | **eigener Aspekt** (siehe unten) |
| Transaktionen | alle Anwendungsservices | bereits AOP: `@Transactional` erzeugt einen Proxy |
| Fehler in HTTP-Antworten übersetzen | alle Controller | `@RestControllerAdvice` je Kontext (aspektähnlich, aber Spring-MVC-Mechanismus) |
| Eingabeprüfung | REST-DTOs | Bean Validation (`@Valid`) |
| Performance-Monitoring | Ereignisverarbeitung | im Logging-Aspekt per `@Around` (Warnung ab 500 ms) |
| Sicherheitsprüfungen | z. B. „nur Bearbeiter dürfen kommentieren“ | potenzieller Anwendungsfall, sobald es eine Anmeldung gibt |

**Wiederholende Funktionalitäten.** Ohne Aspekt stünde in jeder Methode der Policy und des Services dasselbe Muster: Aufruf loggen, Ergebnis loggen, Fehler abfangen und loggen, Zeit messen. Diese Wiederholung verdeckt die eigentliche Fachlogik und wird bei neuen Methoden leicht vergessen. Ähnlich wiederholt sich in den Exception-Handlern die Übersetzung von „nicht gefunden“ in 404; hier wäre ein gemeinsamer Handler ein nächster Schritt.

## AOP-Integration: Logging-Aspekt

Umgesetzt ist der `BenachrichtigungLoggingAspect` (`benachrichtigung/infrastructure/logging`) mit Spring AOP (`spring-boot-starter-aspectj`):

| Pointcut | Ausdruck | Advices |
| :--- | :--- | :--- |
| `anwendungsschicht()` | `within(..benachrichtigung.application..*)` | `@Before`: Aufruf mit Argumenten · `@AfterThrowing`: fachliche Fehler als WARN, technische als ERROR mit Stacktrace |
| `ereignisVerarbeitung()` | `execution(* ..benachrichtigung.application.policy.*.*(..))` | `@Around`: Dauer der Reaktion auf ein Domain Event, WARN ab 500 ms |
| `abfragen()` | `anwendungsschicht() && !ereignisVerarbeitung()` | `@AfterReturning`: Ergebnis (Listen nur mit Anzahl) |

Beispielausgabe beim Zuweisen eines Bearbeiters:

```text
INFO  BenachrichtigungLoggingAspect : Aufruf: BenachrichtigungPolicy.beiStatusGeaendert(MeldungStatusGeaendert[meldungId=…, alterStatus=EINGEREICHT, neuerStatus=IN_BEARBEITUNG, …])
INFO  BenachrichtigungLoggingAspect : Benachrichtigung erstellt: Ereignis MeldungStatusGeaendert verarbeitet in 4 ms
```

`BenachrichtigungPolicy` und `BenachrichtigungService` enthalten dadurch keine einzige Log-Zeile. Nachrichtentexte werden nicht protokolliert (`Benachrichtigung#toString` lässt sie weg). Getestet wird der Aspekt ohne Spring mit `AspectJProxyFactory` (`BenachrichtigungLoggingAspectTest`) und im laufenden Spring-Kontext (`BenachrichtigungIntegrationTest`).

# Übung 7: Funktionale Programmierkonzepte in der Projektentwicklung

Funktionale Konzepte setzen wir dort ein, wo Daten aus der Meldungsverwaltung gefiltert, gruppiert oder zusammengefasst werden. Jeder Bereich ist nach der Aufgabenstellung gegliedert: aktueller Code, Überarbeitung und Verbesserung. Die Snippets sind gekürzt; der vollständige Code liegt in `api/src/main/java/.../meldungsverwaltung`.

## Bereich 1: Offene Meldungen filtern

### Aktueller Code

Der `MeldungService` konnte nur alle Meldungen laden (`alleMeldungen()`). Eine Liste der offenen Meldungen hätte jeder Aufrufer selbst bauen müssen, typischerweise mit einer Schleife und einer Statusabfrage, die die Fachregel „offen = weder erledigt noch abgelehnt“ an jeder Stelle wiederholt:

```java
List<Meldung> offene = new ArrayList<>();
for (Meldung m : repository.findAll()) {
    if (m.getStatus() != Status.ERLEDIGT && m.getStatus() != Status.ABGELEHNT) {
        offene.add(m);
    }
}
```

### Überarbeitung

Die Fachregel liegt jetzt im Domain-Modell (`Status#istAbgeschlossen`, `Meldung#istOffen`), der Service filtert deklarativ mit der Stream API und einer Method Reference (Commit `59f9beb`):

```java
// Status.java
public boolean istAbgeschlossen() {
    return this == ERLEDIGT || this == ABGELEHNT;
}

// Meldung.java
public boolean istOffen() {
    return !this.status.istAbgeschlossen();
}

// MeldungService.java
public List<Meldung> alleOffenenMeldungen() {
    return repository.findAll()
            .stream()
            .filter(Meldung::istOffen)
            .collect(Collectors.toList());
}
```

### Verbesserung

- **Lesbarkeit:** Die Pipeline beschreibt *was* geliefert wird („alle Meldungen, die offen sind“), nicht *wie* die Liste aufgebaut wird.
- **Fachlogik am richtigen Ort:** Die Regel „offen“ steht einmal im Aggregat und wird über `Meldung::istOffen` wiederverwendet, unter anderem in Bereich 2 (`MeldungsKriterium.offen()`).
- **Keine veränderlichen Hilfsvariablen:** Es gibt keine Liste, die in einer Schleife befüllt wird.
- **Tests:** `MeldungServiceTest#alleOffenenMeldungen`.

## Bereich 2: Auswertung der Meldungen pro Stadt und Status

### Aktueller Code

Meldungen ließen sich nur einzeln nach Stadt oder Bürger laden (`findeMeldungenZuStadt`, `findeMeldungenZuBuerger`). Eine Übersicht, wie viele Meldungen je Stadt in welchem Status sind, gab es nicht. Imperativ bräuchte sie verschachtelte Maps, die von Hand angelegt und hochgezählt werden, und jede weitere Filterbedingung (Kategorie, nur offene) wäre ein zusätzliches `if` in der Schleife:

```java
Map<UUID, Map<Status, Long>> ergebnis = new HashMap<>();
for (Meldung m : repository.findAll()) {
    if (stadtId != null && !stadtId.equals(m.getStadtId())) continue;
    if (kategorie != null && m.getKategorie() != kategorie) continue;
    if (nurOffene && !m.istOffen()) continue;
    ergebnis.computeIfAbsent(m.getStadtId(), k -> new EnumMap<>(Status.class))
            .merge(m.getStatus(), 1L, Long::sum);
}
```

### Überarbeitung

Umgesetzt sind Filtern mit mehreren Kriterien, Gruppierung und Aggregation/Reduktion. Die Bausteine halten die DDD-Struktur ein: Kriterium, Auswertung und Ergebnis liegen frameworkfrei in der Domain, der `MeldungService` (Application) setzt sie zusammen.

| Klasse | Schicht | Aufgabe |
| :--- | :--- | :--- |
| `MeldungsKriterium` | `domain.model.meldung` | eigenes `@FunctionalInterface` für Filter, kombinierbar mit `und`/`oder`/`nicht` |
| `MeldungsAuswertung` | `domain.service` | zustandsloser Domain Service mit reinen Stream-Funktionen |
| `MeldungsStatistik` | `domain.model.meldung` | Value Object (Record) für das Ergebnis |
| `MeldungService#erstelleStatistik` | `application.service` | baut das Kriterium aus optionalen Parametern und ruft die Auswertung auf |

**Eigenes funktionales Interface.** Ein Kriterium ist eine Funktion `Meldung -> boolean`. Default-Methoden verknüpfen Kriterien, statische Fabrikmethoden liefern die fachlichen Standardfälle, `offen()` nutzt die Method Reference aus Bereich 1:

```java
@FunctionalInterface
public interface MeldungsKriterium {
    boolean erfuelltVon(Meldung meldung);

    default MeldungsKriterium und(MeldungsKriterium anderes) {
        return meldung -> erfuelltVon(meldung) && anderes.erfuelltVon(meldung);
    }
    // oder(...), nicht()

    static MeldungsKriterium alle()                        { return meldung -> true; }
    static MeldungsKriterium inStadt(UUID stadtId)         { return meldung -> stadtId.equals(meldung.getStadtId()); }
    static MeldungsKriterium mitKategorie(Kategorie k)     { return meldung -> meldung.getKategorie() == k; }
    static MeldungsKriterium mitStatus(Status s, Status... weitere) { /* EnumSet.contains */ }
    static MeldungsKriterium offen()                       { return Meldung::istOffen; }
}
```

**Gruppierung.** Ein verschachteltes `groupingBy` bildet zuerst Gruppen nach Stadt und darin Gruppen nach Status. Die innere Map ist eine `EnumMap`, damit die Status in der Reihenfolge des Workflows stehen; `counting()` zählt je Gruppe:

```java
public static Map<UUID, Map<Status, Long>> anzahlProStadtUndStatus(
        Collection<Meldung> meldungen, MeldungsKriterium kriterium) {
    return meldungen.stream()
            .filter(kriterium::erfuelltVon)                    // zuerst filtern
            .collect(Collectors.groupingBy(
                    Meldung::getStadtId,                       // äußere Gruppe: Stadt
                    Collectors.groupingBy(
                            Meldung::getStatus,                // innere Gruppe: Status
                            () -> new EnumMap<>(Status.class),
                            Collectors.counting())));          // Anzahl je Gruppe
}
```

**Aggregation und Reduktion.** Die Gesamtzahl entsteht per `flatMap` und `reduce`, die häufigste Kategorie per `max` als `Optional`, weil es bei null passenden Meldungen keine gibt:

```java
public static long gesamtAnzahl(Map<UUID, Map<Status, Long>> gruppiert) {
    return gruppiert.values().stream()
            .flatMap(proStatus -> proStatus.values().stream())
            .reduce(0L, Long::sum);
}

public static Optional<Kategorie> haeufigsteKategorie(
        Collection<Meldung> meldungen, MeldungsKriterium kriterium) {
    return meldungen.stream()
            .filter(kriterium::erfuelltVon)
            .collect(Collectors.groupingBy(Meldung::getKategorie,
                    () -> new EnumMap<>(Kategorie.class), Collectors.counting()))
            .entrySet().stream()
            .max(Map.Entry.comparingByValue())                 // bei Gleichstand: erste im Enum
            .map(Map.Entry::getKey);
}
```

**Filter mit mehreren Kriterien.** Im Anwendungsservice sind alle Parameter optional. Jeder gesetzte Parameter wird mit `Optional.map` zu einem Kriterium, nicht gesetzte fallen mit `flatMap(Optional::stream)` weg, und `reduce` verknüpft den Rest mit `und`. `MeldungsKriterium.alle()` ist dabei das neutrale Startelement:

```java
public MeldungsStatistik erstelleStatistik(UUID stadtId, Kategorie kategorie, boolean nurOffene) {
    MeldungsKriterium kriterium = Stream.of(
                    Optional.ofNullable(stadtId).map(MeldungsKriterium::inStadt),
                    Optional.ofNullable(kategorie).map(MeldungsKriterium::mitKategorie),
                    Optional.of(MeldungsKriterium.offen()).filter(k -> nurOffene))
            .flatMap(Optional::stream)
            .reduce(MeldungsKriterium.alle(), MeldungsKriterium::und);

    List<Meldung> meldungen = repository.findAll();
    Map<UUID, Map<Status, Long>> gruppiert =
            MeldungsAuswertung.anzahlProStadtUndStatus(meldungen, kriterium);
    return new MeldungsStatistik(gruppiert,
            MeldungsAuswertung.gesamtAnzahl(gruppiert),
            MeldungsAuswertung.haeufigsteKategorie(meldungen, kriterium));
}
```

Beispiel: Für Stadt A mit zwei eingereichten und einer erledigten Meldung und Stadt B mit einer kommentierten Meldung liefert `erstelleStatistik(null, null, false)` die Gruppierung `{A={EINGEREICHT=2, ERLEDIGT=1}, B={KOMMENTIERT=1}}` und `gesamt = 4`.

### Verbesserung

- **Deklarativ statt Zählschleife:** Gruppierung und Zählung stehen in einem Ausdruck; es gibt keine von Hand gepflegten Zwischen-Maps und kein `computeIfAbsent`/`merge`.
- **Kombinierbare Filter:** Neue Bedingungen werden als weiteres Kriterium ergänzt, ohne die Auswertung zu ändern. Kriterien sind einzeln testbar und auch für andere Abfragen wiederverwendbar.
- **Kein `null` im Ergebnis:** Fehlt eine häufigste Kategorie, ist das `Optional` leer; das Ergebnis-Record kopiert die Map unveränderlich (`Map.copyOf`).
- **DDD-konform:** Die Auswertung ist ein reiner Domain Service ohne Spring; der `ArchitekturTest` prüft das weiterhin.
- **Performance:** Gefiltert wird vor der Gruppierung, die Daten werden in einem Durchlauf gruppiert, und `EnumMap`/`EnumSet` sind für Enum-Schlüssel die schnellsten Maps und Mengen.
- **Tests:** `MeldungsKriteriumTest` (Fabrikmethoden, `und`/`oder`/`nicht`, Lambda als Kriterium), `MeldungsAuswertungTest` (verschachtelte Gruppierung, Enum-Reihenfolge, Filtern vor dem Gruppieren, Summe, häufigste Kategorie inklusive Gleichstand, leere Eingabe) und vier neue Fälle in `MeldungServiceTest` für `erstelleStatistik` (ohne Filter, Stadt und Kategorie, nur offene, kein Treffer).

## Bereich 3: Bearbeiter-Zuweisung mit Optional

### Aktueller Code

In `Meldung.bearbeiterZuweisen` diente `null` als Platzhalter für „kein Statuswechsel“. Die lokale Variable `alterStatus` wurde mit `null` vorbelegt, nur in einem Zweig gesetzt und am Ende mit `!= null` geprüft. Ob ein Bearbeiter zugeordnet ist, wurde technisch über `bearbeiterId != null` bzw. `== null` abgefragt:

```java
public void bearbeiterZuweisen(UUID bearbeiterId) {
    Objects.requireNonNull(bearbeiterId, "BearbeiterId darf nicht null sein.");
    Status alterStatus = null;
    if (status == Status.KOMMENTIERT) {
        if (this.bearbeiterId != null) {
            throw new IllegalStateException("Meldung ist bereits einem Bearbeiter zugeordnet.");
        }
    } else {
        alterStatus = wechsleStatus(Status.IN_BEARBEITUNG);
    }
    this.bearbeiterId = bearbeiterId;
    if (alterStatus != null) {
        registriereStatuswechsel(alterStatus);
    }
}

public void hebeBearbeiterZuordnungAuf() {
    if (bearbeiterId == null) {
        throw new IllegalStateException("Meldung ist keinem Bearbeiter zugeordnet.");
    }
    // ...
}
```

### Überarbeitung

Die Entscheidung über den Statuswechsel steckt jetzt in `statuswechselBeiZuweisung()`, die ein `Optional<Status>` liefert. Das Event wird per Method Reference mit `ifPresent(this::registriereStatuswechsel)` registriert. Neu sind die Abfragen `zugewiesenerBearbeiter()` (liefert `Optional<UUID>`) und `hatBearbeiter()`; `hebeBearbeiterZuordnungAuf` prüft mit `orElseThrow`. Das Feld `bearbeiterId` bleibt eine `UUID`, Optional wird nur an den Methodenschnittstellen verwendet. So funktionieren `getBearbeiterId()`, der Persistenz-Mapper und das REST-DTO unverändert.

```java
public void bearbeiterZuweisen(UUID bearbeiterId) {
    Objects.requireNonNull(bearbeiterId, "BearbeiterId darf nicht null sein.");
    Optional<Status> alterStatus = statuswechselBeiZuweisung();
    this.bearbeiterId = bearbeiterId;
    alterStatus.ifPresent(this::registriereStatuswechsel);   // Event nur bei echtem Statuswechsel
}

private Optional<Status> statuswechselBeiZuweisung() {
    if (status == Status.KOMMENTIERT) {
        if (hatBearbeiter()) {
            throw new IllegalStateException("Meldung ist bereits einem Bearbeiter zugeordnet.");
        }
        return Optional.empty();                              // kommentiert: Status bleibt
    }
    return Optional.of(wechsleStatus(Status.IN_BEARBEITUNG)); // alter Status für das Event
}

public void hebeBearbeiterZuordnungAuf() {
    zugewiesenerBearbeiter()
            .orElseThrow(() -> new IllegalStateException("Meldung ist keinem Bearbeiter zugeordnet."));
    // ...
}

public Optional<UUID> zugewiesenerBearbeiter() {
    return Optional.ofNullable(bearbeiterId);
}

public boolean hatBearbeiter() {
    return zugewiesenerBearbeiter().isPresent();
}
```

### Verbesserung

- **„Vielleicht kein Wert“ im Typ:** Ob ein Statuswechsel stattfindet, steht als `Optional<Status>` in der Signatur statt in einer `null`-Konvention. Eine vergessene Null-Prüfung ist nicht mehr möglich.
- **Keine veränderliche Hilfsvariable:** `alterStatus` wird nicht mehr mit `null` vorbelegt und später überschrieben. Die Methode liest sich als Ablauf: prüfen, zuweisen, Event registrieren.
- **Fachliche Abfragen:** Aufrufer fragen `hatBearbeiter()` bzw. `zugewiesenerBearbeiter()` statt technisch `!= null`.
- **Gleiches Verhalten:** Prüfung und Statuswechsel laufen weiterhin vor der Zuweisung; schlägt der Wechsel fehl (z. B. bei `ERLEDIGT`), bleibt der Bearbeiter unverändert. Persistenz und REST-Ausgabe sind nicht betroffen.
- **Tests:** Die bestehenden Tests zu Zuweisen und Aufheben laufen unverändert. Neu ist in `MeldungTest` der Block `BearbeiterZuweisungOptional` mit acht Fällen: leerer Bearbeiter bei neuer Meldung, Zuweisung bei `EINGEREICHT` mit genau einem Statuswechsel-Event, Zuweisung bei `KOMMENTIERT` ohne Event, Fehler bei bereits zugeordnetem Bearbeiter, bei `ERLEDIGT` und bei `null`, Aufheben ohne Bearbeiter sowie Aufheben, das den Bearbeiter leert.

## Endpunkte zum Ausprobieren

Bereich 2 und 3 sind zusätzlich als REST-Endpunkte im `MeldungController` verfügbar und lassen sich über die Swagger UI ausprobieren. Die Statistik nutzt das Bearbeiter-Dashboard, den Bearbeiter-Endpunkt nutzt das Frontend derzeit nicht:

| Endpunkt | Parameter | Antwort |
| :--- | :--- | :--- |
| `GET /api/meldungen/statistik` | optional `stadtId`, `kategorie`, `nurOffene` (Standard `false`) | `200` mit `anzahlProStadtUndStatus`, `gesamt` und `haeufigsteKategorie` (`null`, wenn keine Meldung passt) |
| `GET /api/meldungen/{id}/bearbeiter` | Id der Meldung | `200` mit `bearbeiterId`, `204` ohne zugewiesenen Bearbeiter, `404` bei unbekannter Meldung |

Der Bearbeiter-Endpunkt setzt das `Optional` aus Bereich 3 direkt in die HTTP-Antwort um:

```java
return service.findeMeldung(id).zugewiesenerBearbeiter()
        .map(BearbeiterAusgabeDto::new)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.noContent().build());
```

Getestet werden beide Endpunkte in `MeldungControllerTest` (Statistik ohne und mit allen Filtern, ohne Treffer, unbekannte Kategorie; Bearbeiter vorhanden, nicht vorhanden, Meldung unbekannt).
