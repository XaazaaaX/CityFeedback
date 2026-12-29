# CityFeedback

Semesteraufgabe im Modul "Moderne Softwareentwicklung" WS 26/27

## Inhaltsverzeichnis
- [Projektüberblick](#projektüberblick)
  - [Was ist CityFeedback?](#was-ist-cityfeedback)
  - [Aufbau und Technik](#aufbau-und-technik)
  - [Frontend (Angular)](#frontend-angular)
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
  - [Anwendung ohne Docker starten](#anwendung-ohne-docker-starten)
  - [Tests ausführen](#tests-ausführen)
  - [Testuser und Testdaten](#testuser-und-testdaten)
- [Übung 3: UML & OOD (DDD)](#übung-3-uml--ood-ddd)
  - [Event Storming durchführen](#event-storming-durchführen)
  - [Domain-Modell (grobe Gesamtsicht)](#domain-modell-grobe-gesamtsicht)
  - [Bounded Contexts](#bounded-contexts)
  - [Entitäten und Aggregates definieren (Detail pro Context)](#entitäten-und-aggregates-definieren-detail-pro-context)
  - [Domain Services und Repositories](#domain-services-und-repositories)
  - [Implementierungsstrategie](#implementierungsstrategie)
- [Übung 4: TDD und LLM-gestütztes Entwickeln](#übung-4-tdd-und-llm-gestütztes-entwickeln)
  - [Aufgabe 1: Review der Implementierungsstrategie](#aufgabe-1-review-der-implementierungsstrategie)
  - [Aufgabe 2: Testfälle mit LLM generieren (TDD, Schritt 1)](#aufgabe-2-testfälle-mit-llm-generieren-tdd-schritt-1)
  - [Aufgabe 3: Implementierung mit LLM als Pair-Programmer (TDD, Schritt 2)](#aufgabe-3-implementierung-mit-llm-als-pair-programmer-tdd-schritt-2)
  - [Aufgabe 4: Tests erweitern und Refactoring (TDD, Schritt 3)](#aufgabe-4-tests-erweitern-und-refactoring-tdd-schritt-3)
  - [Aufgabe 5: Modularität und Testbarkeit in der CI/CD-Pipeline](#aufgabe-5-modularität-und-testbarkeit-in-der-cicd-pipeline)
  - [Aufgabe 6: Reflexion zu TDD, DDD und LLMs](#aufgabe-6-reflexion-zu-tdd-ddd-und-llms)
- [Übung 5: Software- und Architekturmetriken](#übung-5-software--und-architekturmetriken)
  - [Aufgabe 1: Einfache Metriken](#aufgabe-1-einfache-metriken)
  - [Aufgabe 2: Testabdeckung](#aufgabe-2-testabdeckung)
  - [Aufgabe 3: Technische Schuld](#aufgabe-3-technische-schuld)
  - [Aufgabe 4: Frontend](#aufgabe-4-frontend)
  - [Aufgabe 5: Reflexion zu Metriken und LLM](#aufgabe-5-reflexion-zu-metriken-und-llm)
- [Übung 6: Domain Events, Benachrichtigungen und AOP](#übung-6-domain-events-benachrichtigungen-und-aop)
  - [Domain Events und Benachrichtigungen](#domain-events-und-benachrichtigungen)
  - [Frontend zu den Geschäftsprozessen](#frontend-zu-den-geschäftsprozessen)
  - [AOP-Analyse](#aop-analyse)
  - [AOP-Integration: Logging-Aspekt](#aop-integration-logging-aspekt)
  - [LLM-Einsatz für AOP](#llm-einsatz-für-aop)
- [Übung 7: Funktionale Programmierkonzepte in der Projektentwicklung](#übung-7-funktionale-programmierkonzepte-in-der-projektentwicklung)
  - [Bereich 1: Offene Meldungen filtern](#bereich-1-offene-meldungen-filtern)
  - [Bereich 2: Auswertung der Meldungen pro Stadt und Status](#bereich-2-auswertung-der-meldungen-pro-stadt-und-status)
  - [Bereich 3: Bearbeiter-Zuweisung mit Optional](#bereich-3-bearbeiter-zuweisung-mit-optional)
  - [Transformation: Meldungen für die API umwandeln](#transformation-meldungen-für-die-api-umwandeln)
  - [Endpunkte zum Ausprobieren](#endpunkte-zum-ausprobieren)
  - [Reflexion](#reflexion)


# Projektüberblick

## Was ist CityFeedback?

CityFeedback ist eine Webanwendung, über die Bürger:innen ihrer Stadt Anliegen melden, z. B. ein Schlagloch, eine defekte Straßenlaterne oder wilden Müll. Bearbeiter:innen der Stadt übernehmen die Meldung, kommentieren sie und schließen sie ab. Über jeden Schritt wird die meldende Person in der Anwendung benachrichtigt.

| Rolle | Funktionen |
| :--- | :--- |
| **Bürger** | registrieren, anmelden, Meldung einreichen (Stadt, Kategorie, Betreff, Text), eigene Meldungen mit Status und Kommentaren ansehen, Benachrichtigungen lesen |
| **Bearbeiter** | anmelden, Meldungen der eigenen Stadt ansehen, übernehmen und wieder freigeben, kommentieren, als erledigt oder abgelehnt abschließen, Statistik der eigenen Stadt ansehen |

**Bekannte Einschränkungen:** Die Anmeldung prüft nur die E-Mail-Adresse, es gibt weder Passwörter noch eine Rechteprüfung in der API. Die Daten liegen in einer H2-Datenbank im Arbeitsspeicher und gehen beim Neustart der API verloren. Eine zugewiesene Meldung kann ein anderer Bearbeiter erst übernehmen, wenn sie freigegeben wurde.

## Aufbau und Technik

| Ordner / Datei | Inhalt | Technik |
| :--- | :--- | :--- |
| `api/` | Backend: Fachlogik nach DDD, REST-Schnittstelle, Datenhaltung | Java 25, Spring Boot 4, Spring Data JPA, H2, springdoc (Swagger UI) |
| `app/` | Frontend: Weboberfläche | Angular 22, TypeScript, RxJS; im Docker-Image ausgeliefert von nginx |
| `.github/` | CI/CD-Pipeline | GitHub Actions |
| `docker-compose*.yml`, `start.*` | Start von API und UI mit Docker | Docker Compose, Bash, PowerShell |

**Weiterlesen**

- Starten: [mit Docker](#anwendung-mit-docker-starten) oder [ohne Docker](#anwendung-ohne-docker-starten), danach mit einem der [Testuser](#testuser-und-testdaten) anmelden
- Architektur: [Bounded Contexts](#bounded-contexts) und [Paketstruktur](#paketstruktur-java)
- Der gesamte Code einfach erklärt, mit Glossar und Prüfungsfragen: [doc/projekt-erklaerung.md](doc/projekt-erklaerung.md)
- Branches, Commit-Messages und Code-Stil: [CONTRIBUTING.md](CONTRIBUTING.md)

## Frontend (Angular)

Das Frontend unter `app/` ist eine Single-Page-Anwendung aus Standalone-Komponenten. Es enthält keine eigene Fachlogik: Welche Statuswechsel erlaubt sind, entscheidet das Backend, die Oberfläche blendet nur unpassende Aktionen aus.

| Route | Komponente | Inhalt |
| :--- | :--- | :--- |
| `/` | `HomeComponent` | Startseite mit Erklärung des Ablaufs |
| `/registration` | `RegistrationComponent` | Konto für Bürger anlegen |
| `/login` | `LoginComponent` | Anmeldung mit der E-Mail-Adresse, für beide Rollen |
| `/dashboard` | `DashboardComponent` | je nach Rolle unterschiedliche Ansicht (siehe unten); ohne Anmeldung Weiterleitung zu `/login` |

- **Dashboard für Bürger:** neue Meldung einreichen, eigene Meldungen mit Status und Kommentaren.
- **Dashboard für Bearbeiter:** Statistik der eigenen Stadt, zugewiesene, offene und abgeschlossene Meldungen; in der Detailansicht übernehmen, freigeben, kommentieren, erledigen und ablehnen.
- **Benachrichtigungen:** Die Glocke im Header (`NotificationBellComponent`) zeigt Bürgern die Anzahl ungelesener Benachrichtigungen und fragt sie alle 30 Sekunden ab. Ein Klick auf eine Benachrichtigung öffnet die zugehörige Meldung.
- **API-Zugriff:** Eigene Services kapseln die HTTP-Aufrufe (`MeldungenService`, `NutzerService`, `StaedteService`, `BenachrichtigungenService`). Alle Aufrufe gehen relativ an `/api/...`; in der Entwicklung leitet `proxy.conf.js` sie an die API weiter, im Docker-Betrieb nginx.
- **Sitzung:** `SessionService` hält Id, Rolle und Stadt des angemeldeten Nutzers in einem Signal und im `sessionStorage` des Browsers.
- **Tests:** Vitest, je Komponente und Service eine `*.spec.ts` (Ausnahmen: `home`, `footer`, `session.service.ts`).


# Übung 1: Einführung in Git

## Was ist Git und warum sollte es verwendet werden?

Git ist eine Software zur Versionierung von Dateien, die es Teams ermöglicht, zeitgleich an einem Projekt und sogar an denselben Projektdateien zu arbeiten und diese im Anschluss zusammenzuführen.

Werden die Projektdateien über Git verwaltet, können Teammitglieder auf separaten (Feature-)Branches arbeiten und diese anschließend auf einem Haupt-Branch zusammenführen. Die so entstehenden Unterschiede (gelöschte, geänderte, hinzugefügte Zeilen) sind klar erkennbar. Ggf. entstehende Merge-Konflikte können kontrolliert behoben werden.

Da jeder Commit eine eindeutige Identifizierung hat, ist es möglich, die Historie eines Projekts nachzuvollziehen und notfalls zu einem früheren Projektstand zurückzukehren.

## Grundlegende Git-Befehle – Spickzettel & Referenz

Eine strukturierte Übersicht der wichtigsten Git-Befehle.

### Setup

| Befehl | Beschreibung |
| :--- | :--- |
| `git config --global user.name [name]` | Schreibt den Usernamen in die Git-Konfiguration. |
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
| `git restore --staged <datei>` | Entfernt eine Datei aus der Staging Area (Inhalt bleibt im Arbeitsverzeichnis erhalten). |
| `git reset HEAD <datei>` | Ältere Schreibweise mit derselben Wirkung wie `git restore --staged`. |
| `git rm <datei>` | Löscht eine Datei aus dem Dateisystem und aus dem Index. |
| `git rm --cached <datei>` | Entfernt die Datei nur aus dem Git-Tracking, behält sie aber lokal auf der Festplatte. |
| `git mv <alt> <neu>` | Verschiebt oder benennt eine Datei um und aktualisiert den Index automatisch. |

Quellen:
* [git_cheat_sheet](https://education.github.com/git-cheat-sheet-education.pdf)
* Edlich, Stefan (2026): "Softwaretechnik". VFH-Online-Modul. Version 2026.
---

## Branches und der Umgang mit Merge-Konflikten

Branches erlauben es, an verschiedenen Aufgaben gleichzeitig zu arbeiten. Jeder Branch kann eigene Commits und damit eigene Änderungen tragen.
Typischerweise bestehen Projekte aus einem Haupt-Branch (main oder master), auf dem immer das stabile, funktionierende Programm laufen sollte, sowie Branches für neue Features und Bugfixes.
Sobald ein Bugfix oder ein neues Feature auf einem separaten Branch fertig ist und ausreichend getestet wurde, kann über einen Pull-Request die Anpassung in das Haupt-Projekt übernommen werden.

Wurden in der Zwischenzeit im Haupt- und im Feature-Branch dieselben Stellen einer Datei unterschiedlich geändert, kommt es beim Zusammenführen (Merge) zu einem Merge-Konflikt. Das kann beim Mergen eines Branches, bei einem Pull-Request oder bei einem Pull passieren. Änderungen an verschiedenen Stellen derselben Datei führt Git in der Regel automatisch zusammen. Zum Auflösen von Merge-Konflikten werden die widersprüchlichen Stellen verglichen und es wird jeweils entschieden, welche der Änderungen behalten werden sollen.


## Git mit IntelliJ benutzen:

IntelliJ IDEA bietet eine grafische Benutzeroberfläche, mit der sich Git-Repositories einfach und mit wenigen Klicks verwalten lassen. Dadurch können viele Git-Funktionen genutzt werden, ohne Befehle über das Terminal ausführen zu müssen.


### 1. Git-Repository erstellen und verbinden

Wenn ein neues Projekt angelegt wurde, kann dieses über den oberen Menüpunkt "Git" → "GitHub" → "Share Project on GitHub" direkt auf GitHub veröffentlicht werden. Alternativ lässt sich über "Git" → "GitLab" → "Share Project on GitLab" ein Repository auf GitLab erstellen.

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
| `Gitea` | Eine sehr leichte, quelloffene Git-Hosting-Lösung, die sich hervorragend auf einem eigenen Server (Self-Hosting) betreiben lässt. | [Link](https://about.gitea.com/) |

### Tools

| Bezeichnung | Beschreibung | Link |
| :--- | :--- | :--- | 
| `GitKraken` | Ein sehr eleganter, plattformübergreifender Client mit starker visueller Historie, integriertem Merge-Konflikt-Editor und guter Issue-Anbindung. | [Link](https://gitkraken.com/) |
| `Sourcetree` | Ein kostenloser Client von Atlassian mit guter Bitbucket- und Jira-Integration sowie übersichtlichen Diff-Ansichten. | [Link](https://www.sourcetreeapp.com/) |
| `GitHub Desktop` | Einsteigerfreundlicher, kostenloser offizieller Client von GitHub für einfache Workflows. | [Link](https://github.com/apps/desktop) |

Weiter gibt es für die verschiedenen IDEs Erweiterungen oder bereits bestehende Integrationen, die gut genutzt werden können.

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
- Jeder Pull Request und jeder Push auf `dev` oder `main` löst automatisch Build und Tests aus
- Ein roter Build hat höchste Priorität („Stop the line“)
- Die Pipeline ist als Code im Repository versioniert

## Wie CI/CD unsere Softwareentwicklung unterstützt

**Ergebnisse unserer Diskussion:**
 
- **Schnelles Feedback:** Nach jedem Push auf `dev` oder in einen offenen Pull Request wissen wir innerhalb weniger Minuten, ob der Code baut und die Tests grün sind.
- **Gleichbleibende Qualität:** Linting und Tests laufen für alle gleich, unabhängig davon, wer committet oder welche lokale Umgebung jemand hat („works on my machine“ entfällt).
- **Geschützter Haupt-Branch:** Auf `main` kommt nur Code, der alle Prüfungen bestanden hat.
- **Weniger manuelle Arbeit:** Versionierung, Release Notes und Docker-Images entstehen automatisch.
- **Nachvollziehbarkeit:** Jedes Release ist mit Version, Git-Tag, Changelog und Image eindeutig einem Commit zugeordnet.
- **Mehr Sicherheit beim Refactoring:** Die Tests sichern ab, dass bestehende Funktionen weiterhin funktionieren.

## Wahl der Plattform: GitHub Actions

Wir haben uns aus folgenden Gründen für **GitHub Actions** entschieden:
- Unser Code liegt bereits auf GitHub: Pipeline, Pull Requests, Branch Protection, Releases und Container-Registry (GHCR) befinden sich an einem Ort.
- Kein eigener Server notwendig (anders als bei Jenkins).
- Der Marketplace bietet fertige Actions für Java, Node, Docker und semantic-release, wir müssen somit wenig selbst schreiben.
- Die Ergebnisse der Pipeline erscheinen direkt im Pull Request und können als Pflicht-Checks für den Merge eingestellt werden.

## Repositorystruktur

In unserer Entwicklung sind ein `main`- und ein `dev`-Branch fest vorgesehen. Für einzelne Bereiche können zusätzlich Feature-Branches angelegt werden.

Der `main`-Branch ist geschützt (protected) und nimmt keine direkten Pushes von Entwickler:innen an. Änderungen gelangen ausschließlich über Pull Requests auf den `main`-Branch. Auf den `dev`-Branch und die Feature-Branches dürfen beliebig viele Commits gepusht werden. Im Regelfall werden Änderungen über den `dev`-Branch in den `main`-Branch übernommen.

## Konzept: Aufbau der Pipeline

Die Jobs in `.github/workflows/ci.yml` bilden eine Kette; jede Stufe startet erst, wenn die vorherige erfolgreich war. Was genau läuft, hängt vom Auslöser ab.

**Diagramm 1: Pull Request auf `main`, einschließlich Merge**

```mermaid
flowchart LR
  subgraph PR["1.&nbsp;Main‑Branch:&nbsp;Pull&nbsp;Request"]
    direction LR
    S1(("PR")):::kreis --> C1("<b>Commitlint</b><br/>entfällt bei<br/>dev → main"):::commit --> L1
    L1("<b>Lint</b><br/>Checkstyle<br/>(Backend)"):::qualitaet
    subgraph BE1["Backend"]
      TA1("<b>Test</b><br/>JUnit, ArchUnit,<br/>Coverage, SBOM"):::qualitaet
    end
    subgraph FE1["Frontend"]
      TU1("<b>Test</b><br/>Vitest,<br/>Coverage, SBOM"):::qualitaet
    end
    L1 --> TA1
    L1 --> TU1
    TA1 --> V1("<b>Release-Vorschau</b><br/>Dry-Run"):::release
    TU1 --> V1
    V1 --> D1("<b>Images</b><br/>nur testweise<br/>bauen"):::docker --> M1("<b>Merge</b><br/>PR genehmigt &<br/>in main gemergt"):::merge
  end
  classDef qualitaet fill:#dae8fc,stroke:#6c8ebf,color:#000
  classDef commit fill:#fff2cc,stroke:#d6b656,color:#000
  classDef release fill:#d5e8d4,stroke:#82b366,color:#000
  classDef docker fill:#e1d5e7,stroke:#9673a6,color:#000
  classDef merge fill:#f5f5f5,stroke:#666666,color:#000
  classDef kreis fill:#fff,stroke:#000,stroke-width:2px,color:#000
  style BE1 fill:#f0fdfa,stroke:#2dd4bf,color:#000
  style FE1 fill:#fff7ed,stroke:#fb923c,color:#000
  style PR fill:#ffffff,stroke:#000000,color:#000
```

```mermaid
flowchart LR
  subgraph MG["2.&nbsp;Main‑Branch:&nbsp;nach&nbsp;dem&nbsp;Merge"]
    direction LR
    S2(("Merge")):::kreis --> L2
    L2("<b>Lint</b><br/>Checkstyle<br/>(Backend)"):::qualitaet
    subgraph BE2["Backend"]
      TA2("<b>Test</b><br/>JUnit, ArchUnit,<br/>Coverage, SBOM"):::qualitaet
    end
    subgraph FE2["Frontend"]
      TU2("<b>Test</b><br/>Vitest,<br/>Coverage, SBOM"):::qualitaet
    end
    L2 --> TA2
    L2 --> TU2
    TA2 --> R2("<b>Semantic Release</b><br/>Version · Tag ·<br/>GitHub Release"):::release
    TU2 --> R2
    R2 --> D2("<b>Release-Image</b><br/>bauen & in<br/>Registry pushen<br/><i>z. B. 1.4.2 · 1.4<br/>· latest</i>"):::docker
    D2 --> N2("<b>Release Notes</b><br/>Images verlinken"):::release --> E2(((" "))):::kreis
    D2 -. "keine neue Version" .-> E2
  end
  classDef qualitaet fill:#dae8fc,stroke:#6c8ebf,color:#000
  classDef release fill:#d5e8d4,stroke:#82b366,color:#000
  classDef docker fill:#e1d5e7,stroke:#9673a6,color:#000
  classDef kreis fill:#fff,stroke:#000,stroke-width:2px,color:#000
  style BE2 fill:#f0fdfa,stroke:#2dd4bf,color:#000
  style FE2 fill:#fff7ed,stroke:#fb923c,color:#000
  style MG fill:#ffffff,stroke:#000000,color:#000
```

**Diagramm 2: Push oder Pull Request auf `dev` und weiteren Branches**

```mermaid
flowchart LR
  subgraph DV["Dev‑Branch&nbsp;und&nbsp;weitere&nbsp;Branches"]
    direction LR
    S1(("Push / PR")):::kreis --> C1("<b>Commitlint</b><br/>Conventional<br/>Commits prüfen"):::commit --> L1
    L1("<b>Lint</b><br/>Checkstyle<br/>(Backend)"):::qualitaet
    subgraph BE1["Backend"]
      TA1("<b>Test</b><br/>JUnit, ArchUnit,<br/>Coverage, SBOM"):::qualitaet
    end
    subgraph FE1["Frontend"]
      TU1("<b>Test</b><br/>Vitest,<br/>Coverage, SBOM"):::qualitaet
    end
    L1 --> TA1
    L1 --> TU1
    TA1 --> V1("<b>Release-Vorschau</b><br/>Dry-Run"):::release
    TU1 --> V1
    V1 --> D1("<b>Dev-Image</b> bauen<br/>bei Push auf dev<br/>auch in Registry<br/><i>Tag = dev</i>"):::docker --> E1(((" "))):::kreis
  end
  classDef qualitaet fill:#dae8fc,stroke:#6c8ebf,color:#000
  classDef commit fill:#fff2cc,stroke:#d6b656,color:#000
  classDef release fill:#d5e8d4,stroke:#82b366,color:#000
  classDef docker fill:#e1d5e7,stroke:#9673a6,color:#000
  classDef kreis fill:#fff,stroke:#000,stroke-width:2px,color:#000
  style BE1 fill:#f0fdfa,stroke:#2dd4bf,color:#000
  style FE1 fill:#fff7ed,stroke:#fb923c,color:#000
  style DV fill:#ffffff,stroke:#000000,color:#000
```

**Legende**

```mermaid
flowchart LR
  A("Qualität"):::qualitaet ~~~ B("Release"):::release ~~~ C("Commit-Prüfung"):::commit ~~~ D("Docker-Image & Registry"):::docker ~~~ E("Merge"):::merge
  classDef qualitaet fill:#dae8fc,stroke:#6c8ebf,color:#000
  classDef commit fill:#fff2cc,stroke:#d6b656,color:#000
  classDef release fill:#d5e8d4,stroke:#82b366,color:#000
  classDef docker fill:#e1d5e7,stroke:#9673a6,color:#000
  classDef merge fill:#f5f5f5,stroke:#666666,color:#000
```

_Aufbau der CI/CD-Pipeline (Stand: Dezember 2026)_

- **Weitere Branches:** Für einen Feature-Branch läuft Diagramm 2, sobald ein Pull Request nach `dev` offen ist, und dann bei jedem weiteren Push erneut. Ein Push ohne offenen Pull Request startet die Pipeline nicht.
- **Unterschied zwischen Push und Pull Request auf `dev`:** Die Schritte sind gleich, nur werden die Images bei einem Pull Request gebaut, aber nicht in die Registry hochgeladen.
- Reine Doku-Änderungen (`doc/`, `*.md`) lösen sie nicht aus. Von Hand lässt sie sich in GitHub Actions starten.

**Erklärungen zu den einzelnen Schritten:**

**1. Commitlinting:**
Zuerst wird geprüft, ob die Commit-Nachrichten der Conventional-Commits-Spezifikation entsprechen (z. B. `feat:`, `fix:`, `chore:`). Sie sind die Grundlage für die automatische Versionierung. Bei Pull Requests von `dev` nach `main` und bei Pushes auf `main` entfällt die Prüfung, weil die Commits schon vorher geprüft wurden.

**2. Linting:**
Checkstyle prüft den Java-Code der API statisch auf Stil- und Formatierungsfehler sowie auf typische Fehlerquellen. So wird ein einheitlicher Codestil sichergestellt und einfache Fehler werden erkannt, noch bevor Tests oder Builds laufen. Schlägt das Linting fehl, bricht die Pipeline ab.

**3. Tests:**
Die Tests von API (JUnit, inklusive Integrations- und ArchUnit-Tests) und UI (Vitest) laufen parallel. Sie stellen sicher, dass bestehende Funktionalität durch neue Änderungen nicht beeinträchtigt wird. Dabei wird die Testabdeckung erfasst (JaCoCo bzw. Vitest-Coverage) und je eine SBOM (Stückliste der Abhängigkeiten, CycloneDX) erzeugt. Eine Mindestabdeckung ist nicht festgelegt.

**4. Semantic Release:**
Nur auf `main` ermittelt Semantic Release aus den Commit-Nachrichten die nächste Versionsnummer nach Semantic Versioning (Major, Minor, Patch), erstellt einen Git-Tag und ein GitHub Release mit Release Notes und JAR. So entstehen Releases ausschließlich aus geprüftem und gemergtem Code. In Pull Requests und auf `dev` läuft stattdessen eine Vorschau, die nichts veröffentlicht.

**5. Docker Build & Image Registry:**
Aus API und UI wird je ein Docker-Image gebaut. Einen eigenen Build-Job gibt es nicht mehr: Kompiliert wird in den Dockerfiles (Multi-Stage), nur das JAR für das GitHub Release baut Semantic Release selbst. In Pull Requests werden die Images nur testweise gebaut. Auf `dev` und `main` werden sie in die GitHub Container Registry hochgeladen, nach einem Release zusätzlich mit der Versionsnummer getaggt. Dadurch sind Deployments nachvollziehbar und lassen sich bei Bedarf auf eine frühere Version zurücksetzen.

**6. Release Notes ergänzen:**
Nach einem Release werden beide Images mit Tags und Digest in den Release Notes verlinkt.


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

Für den Anfang würde sich ein VPS anbieten, da er sich mit wenig Aufwand an die bestehende Pipeline anbinden lässt.

## Bonus: Erweiterungen der Pipeline

Wir erweitern den geforderten Rahmen um Linting, Commitlinting, Code Coverage, SBOMs, Semantic Release und die Bereitstellung unserer Anwendung als Docker-Image.

| Erweiterung | Werkzeug | Nutzen |
|---|---|---|
| Linting | Checkstyle | Einheitlicher Code-Stil, frühe Fehlererkennung |
| Commitlinting | commitlint | Einheitliche Commit-Messages nach Conventional Commits |
| Code Coverage | JaCoCo (API), Vitest (UI) | Zeigt, welche Teile des Codes durch Tests abgedeckt sind; die Berichte liegen als Artefakte am Pipeline-Lauf |
| SBOM (Software Bill of Materials) | CycloneDX (Maven-Plugin, `npm sbom`) | Stückliste aller Abhängigkeiten von API und UI, Grundlage für die Prüfung auf bekannte Schwachstellen |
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

## Anwendung ohne Docker starten

Für die Entwicklung lassen sich API und UI direkt starten. Voraussetzungen sind ein **JDK 25** und **Node.js 24** (die Versionen aus der Pipeline). Maven muss nicht installiert sein, der Maven Wrapper liegt im Projekt.

**1. API starten** (erstes Terminal)

```bash
cd api
chmod +x mvnw            # nur Linux / macOS, einmalig
./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
```

**2. UI starten** (zweites Terminal)

```bash
cd app
npm ci                   # beim ersten Mal und nach Änderungen an package-lock.json
npm start
```

| Was | Adresse |
| :--- | :--- |
| Weboberfläche | http://localhost:4200 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2-Konsole | http://localhost:8080/h2-console (JDBC-URL `jdbc:h2:mem:cityfeedback`, Benutzer `sa`, kein Passwort) |

- **Andere Ports als mit Docker:** Ohne Docker läuft die API auf `8080`, mit Docker liegt dort die Weboberfläche. Vorher also die Container stoppen (`./start.sh stop`), sonst ist der Port belegt.
- **Profil:** Ohne Angabe startet die API im Profil `dev` und legt die [Testdaten](#testuser-und-testdaten) an.
- **Beenden:** in beiden Terminals mit `Strg+C`.

## Tests ausführen

| Was | Befehl | Bericht |
| :--- | :--- | :--- |
| Tests der API inkl. Architekturregeln und Coverage | `cd api && ./mvnw test jacoco:report` | `api/target/site/jacoco/index.html` |
| Nur Code-Stil der API | `cd api && ./mvnw checkstyle:check` | Ausgabe im Terminal |
| Tests der UI mit Coverage | `cd app && npx ng test --watch=false` | `app/coverage/` |

Die Tests der API brauchen keine laufende Anwendung und nutzen eine eigene H2-Datenbank im Arbeitsspeicher. Für die Tests der UI muss vorher einmal `npm ci` gelaufen sein.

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

Wir haben das Event Storming direkt zu dritt in einem Miro Board durchgeführt. Dabei haben wir uns in den ersten Minuten mit der Schaffung eines einheitlichen Verständnisses zu dem Vorgehen und der Aufgabenstellung beschäftigt. Dieser Punkt war uns wichtig, denn wir wollten zwar ein umfangreiches, aber dennoch zielgerichtetes Storming durchführen.

In der nachfolgenden Abbildung 1 wird unsere erste grobe Struktur gezeigt.

![Abbildung 1: Event Storming](doc/img/uebung_3_event_storming.png)
_Abb. 1 : Event Storming_ 

Nach weiteren Diskussionen und der Reduzierung der Komplexität sind wir uns bei dem in Abbildung 2 gezeigten Zielbild des Event Storming einig geworden.


![Abbildung 2: Reduziertes Event Storming](doc/img/uebung_3_vereinfacht.png)
_Abb. 2 : Reduziertes Event Storming_ 

| Nr. | Akteur | Command | Event |
| :--- | :--- | :--- | :--- |
| **1** | Bürger | BürgerRegistriert | Bürger hat sich registriert |
| **2** | Bürger | BürgerLogin | Bürger hat sich eingeloggt |
| **3** | Bürger | BürgerLogout | Bürger hat sich ausgeloggt |
| **4** | Bürger | MeldungErstellt | Bürger hat eine Meldung erstellt |
| **5** | Bearbeiter | MeldungInBearbeitung | Bearbeiter nimmt die Meldung in Bearbeitung |
| **6** | Bearbeiter | MeldungKommentiert | Bearbeiter erstellt einen Kommentar |
| **7** | Bearbeiter | MeldungAbgeschlossen | Bearbeiter ändert den Status auf abgeschlossen |
| **8** | System (Policy) | BenachrichtigungVersenden | Das System hat den Bürger über die Statusänderung informiert. |

**Ablauf und Reaktionen:** Die Registrierung und der Login sind Voraussetzung für das Erstellen einer Meldung. Bei der Meldungserstellung, der Übernahme in Bearbeitung, einem neuen Bearbeiterkommentar oder dem Abschluss der Bearbeitung reagiert eine Anwendungs-Policy auf das jeweilige Event und veranlasst eine Benachrichtigung an den meldenden Bürger.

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
    erstellerId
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

  class Stadt {
    <<Entity>>
    id
    name
  }

  class Benachrichtigung {
    <<Entity>>
    id
    art
    nachricht
    erstelltAm
    gelesen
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

  Bearbeiter "0..1" --> "0..*" Meldung : bearbeitet
  Buerger "1" --> "0..*" Meldung : erstellt
  Meldung "0..*" --> "1" Stadt : betrifft
  Bearbeiter "0..*" --> "1" Stadt : arbeitet für
  Meldung "1" --> "1..*" Benachrichtigung : löst aus
  Buerger "1" --> "0..*" Benachrichtigung : erhält

```
_Abb. 3 : Domain-Modell Klassendiagramm_ 

**Beziehungen:** Ein Bürger kann mehrere Meldungen einreichen. Eine Meldung kann von mehreren Bearbeitern, aber immer nur einer zur Zeit, bearbeitet werden. Der Meldungsinhalt sowie die Kommentare sind Value Objects, die in der Entität Meldung zusammengeführt werden. Dazu kommen die Werte aus Kategorie und Status. Jede Meldung betrifft genau eine Stadt, und jeder Bearbeiter arbeitet für genau eine Stadt. Wichtige Änderungen an einer Meldung lösen eine Benachrichtigung an den Bürger aus, der sie erstellt hat (siehe [Ablauf einer Benachrichtigung](#ablauf-einer-benachrichtigung)).

---

## Bounded Contexts

Im Event Storming haben wir drei Bounded Contexts identifiziert. Während der Umsetzung kam die Stadtverwaltung als vierter hinzu, weil Meldungen und Bearbeiter einer Stadt zugeordnet werden.

| Bounded Context | Verantwortung | Wichtige Events |
| :--- | :--- | :--- |
| **Core**<br>Meldungsverwaltung | Die Geschäftsprozesse rund um die Meldung. Erstellung, Statusänderung, Kommentierung, Auswertung | `MeldungEingereicht`, `MeldungStatusGeaendert`, `MeldungKommentiert` |
| **Support**<br>Benachrichtigung | Benachrichtigungssystem für die Bürger über Änderungen | keine eigenen, reagiert auf die Events der Meldungsverwaltung |
| **Generic**<br>Nutzerverwaltung | Registrierung und Login - alles rund um die Verwaltung der Nutzenden | im Event Storming Registrierung/Login, im Code nicht als Domain Events umgesetzt |
| **Generic**<br>Stadtverwaltung | Stellt die Liste der Städte bereit, denen Meldungen und Bearbeiter zugeordnet sind | keine |

**Beziehungen der Kontexte:**

```mermaid
flowchart LR
  MV["<b>Meldungsverwaltung</b><br/>Core"]:::core
  BN["<b>Benachrichtigung</b><br/>Support"]:::support
  NV["<b>Nutzerverwaltung</b><br/>Generic"]:::generic
  SV["<b>Stadtverwaltung</b><br/>Generic"]:::generic
  MV -- "Domain Events" --> BN
  MV -. "melderId, bearbeiterId" .-> NV
  MV -. "stadtId" .-> SV
  NV -. "stadtId" .-> SV
  BN -. "empfaengerId" .-> NV
  classDef core fill:#d5e8d4,stroke:#82b366,color:#000
  classDef support fill:#dae8fc,stroke:#6c8ebf,color:#000
  classDef generic fill:#f5f5f5,stroke:#666666,color:#000
```

- **Durchgezogener Pfeil:** Die Meldungsverwaltung veröffentlicht Domain Events, die Benachrichtigung reagiert darauf. Das ist die einzige direkte Abhängigkeit im Code zwischen zwei Kontexten.
- **Gestrichelte Pfeile:** Ein Kontext merkt sich nur die Id (UUID) aus einem anderen Kontext und verwendet keine seiner Klassen. Die Benachrichtigung speichert neben der `empfaengerId` auch die `meldungId`.

Neben den Kontexten gibt es einen kleinen **Shared Kernel** (`shared`). Er enthält nur die gemeinsame, fachneutrale `Id`, die alle Kontexte nutzen dürfen. Er ist kein eigener Kontext und hat keine Events; die Domain Events gehören der Meldungsverwaltung.

---

## Entitäten und Aggregates definieren (Detail pro Context)

Aus den vorangegangenen Informationen haben wir nachfolgende Entitäten und Aggregate Roots erstellt.


```mermaid
classDiagram
  class Meldung {
    <<AggregateRoot>>
    -id: Id
    -melderId: UUID
    -stadtId: UUID
    -bearbeiterId: UUID
    +erstelleMeldung(melderId: UUID, stadtId: UUID, kategorie: Kategorie, betreff: String, text: String): Meldung
    +bearbeiterZuweisen(bearbeiterId: UUID): void
    +hebeBearbeiterZuordnungAuf(): void
    +kommentieren(erstellerId: UUID, betreff: String, text: String): void
    +erledigen(): void
    +ablehnen(): void
    +istOffen(): boolean
  }

  class MeldungInhalt {
    <<ValueObject>>
    -betreff: String
    -text: String
    -erstellZeitpunkt: LocalDateTime
  }

  class Bürger {
    <<AggregateRoot>>
    -id: Id
    -email: Email
    -vorname: Vorname
    -nachname: Nachname
    +erstelleBuerger(nachname: String, vorname: String, email: String): Bürger
    +aendereName(neuerVorname: Vorname, neuerNachname: Nachname): void
    +aendereEmail(neueEmail: Email): void
  }

  class Bearbeiter {
    <<AggregateRoot>>
    -id: Id
    -email: Email
    -abteilung: Abteilung
    -vorname: Vorname
    -nachname: Nachname
    -stadtId: UUID
    +erstelleBearbeiter(nachname: String, vorname: String, email: String, abteilung: String, stadtId: UUID): Bearbeiter
    +aendereName(neuerVorname: Vorname, neuerNachname: Nachname): void
    +aendereEmail(neueEmail: Email): void
    +wechsleAbteilung(neueAbteilung: Abteilung): void
  }

  class Stadt {
    <<AggregateRoot>>
    -id: Id
    -name: String
  }

  class Benachrichtigung {
    <<AggregateRoot>>
    -id: Id
    -empfaengerId: UUID
    -meldungId: UUID
    -art: BenachrichtigungsArt
    -nachricht: Nachricht
    -erstelltAm: LocalDateTime
    -gelesen: boolean
    +markiereAlsGelesen(): void
  }

  class Kommentar {
    <<ValueObject>>
    -betreff: String
    -text: String
    -erstellZeitpunkt: LocalDateTime
    -erstellerId: UUID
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

  class MeldungEingereicht {
    <<DomainEvent>>
  }

  class MeldungStatusGeaendert {
    <<DomainEvent>>
    -alterStatus: String
    -neuerStatus: String
  }

  class MeldungKommentiert {
    <<DomainEvent>>
    -kommentarBetreff: String
    -bearbeiterId: UUID
  }

  Meldung "1" *-- "1" MeldungInhalt : inhalt
  Meldung "1" *-- "0..*" Kommentar : kommentare

  Bürger "1" --> "0..*" Meldung : erstellt
  Bearbeiter "0..1" --> "0..*" Meldung : bearbeitet
  Stadt "1" --> "0..*" Meldung : stadtId
  Stadt "1" --> "0..*" Bearbeiter : stadtId

  Meldung "1" --> "1" Kategorie : kategorie
  Meldung "1" --> "1" Status : status

  Meldung ..> MeldungEingereicht : erzeugt
  Meldung ..> MeldungStatusGeaendert : erzeugt
  Meldung ..> MeldungKommentiert : erzeugt
  MeldungEingereicht ..> Benachrichtigung : führt zu
  MeldungStatusGeaendert ..> Benachrichtigung : führt zu
  MeldungKommentiert ..> Benachrichtigung : führt zu
```
_Abb. 4 : Darstellung der Entitäten und Aggregate Root_ 

Alle drei Events enthalten außerdem `meldungId`, `melderId`, `betreff` und `zeitpunkt`, `MeldungEingereicht` zusätzlich die `kategorie`.

**Aggregate:** Neben `Meldung` sind auch `Bürger` und `Bearbeiter` eigene Aggregate (jeweils Aggregate Root mit eigenen Value Objects wie Name und E-Mail), da sie unabhängig von einer Meldung angelegt, geändert und über ein eigenes Repository geladen werden. Sie gehören zum Bounded Context *Nutzerverwaltung*. `Stadt` (Stadtverwaltung) und `Benachrichtigung` (Benachrichtigung) sind ebenfalls eigene Aggregate. Die Meldung verweist auf andere Aggregate nur über deren Id als UUID-Wert (`melderId`, `bearbeiterId`, `stadtId`) und nicht über Objektreferenzen. In der Meldungsverwaltung ist ein Bearbeiter fachlich „der Zuständige für eine Meldung“, in der Nutzerverwaltung das Benutzerkonto mit Name, E-Mail und Abteilung.

**Statusregeln:** Als einfacher Workflow gilt `EINGEREICHT -> IN_BEARBEITUNG -> KOMMENTIERT -> ERLEDIGT` oder `ABGELEHNT`. Gibt der Bearbeiter die Meldung vor dem ersten Kommentar wieder frei, geht sie von `IN_BEARBEITUNG` zurück auf `EINGEREICHT`. Nach dem ersten Kommentar bleibt sie auch beim Freigeben `KOMMENTIERT` und kann beliebig oft weiter kommentiert werden. Ein erneuter Statuswechsel aus `ERLEDIGT` oder `ABGELEHNT` ist nicht vorgesehen. Die Regeln stehen an einer Stelle im Code: `Status#kannWechselnNach`. Eine Prüfung der Berechtigung (z. B. ob der angemeldete Bearbeiter zuständig ist) ist noch nicht umgesetzt.

### Ablauf einer Benachrichtigung

Benachrichtigt wird immer der Bürger, der die Meldung erstellt hat. Bearbeiter erhalten keine Benachrichtigungen. Ob eine entsteht, hängt davon ab, was mit der Meldung passiert:

| Was passiert | Domain Event | Benachrichtigung an den Bürger |
| :--- | :--- | :--- |
| Bürger reicht eine Meldung ein | `MeldungEingereicht` | „Ihre Meldung ist eingegangen“ |
| Bearbeiter übernimmt eine eingereichte Meldung | `MeldungStatusGeaendert` | „Neuer Status: in Bearbeitung“ |
| Bearbeiter kommentiert | `MeldungKommentiert` | „Neuer Kommentar zu Ihrer Meldung“ |
| Bearbeiter schließt die Meldung ab | `MeldungStatusGeaendert` | „Neuer Status: erledigt“ oder „Neuer Status: abgelehnt“ |
| Bearbeiter gibt die Meldung wieder frei | – | keine |
| Bearbeiter übernimmt eine bereits kommentierte, freigegebene Meldung | – | keine, der Status bleibt `KOMMENTIERT` |

So läuft es im Code ab:

1. **Event merken:** Die Meldung ändert ihren Zustand und merkt sich das passende Domain Event.
2. **Speichern und veröffentlichen:** Der `MeldungService` speichert die Meldung und veröffentlicht danach die gemerkten Events.
3. **Reagieren:** Erst wenn die Änderung endgültig in der Datenbank steht (nach dem Commit), reagiert die `BenachrichtigungPolicy`. Schlägt das Speichern fehl, entsteht keine Benachrichtigung.
4. **Benachrichtigung anlegen:** Die Policy erzeugt mit den `NachrichtenVorlagen` Betreff und Text und speichert die `Benachrichtigung` als ungelesen in einer eigenen Transaktion.
5. **Anzeigen:** Die Weboberfläche fragt alle 30 Sekunden nach neuen Benachrichtigungen und zeigt die Anzahl der ungelesenen an der Glocke. Eine E-Mail wird nicht verschickt.
6. **Lesen:** Öffnet der Bürger eine Benachrichtigung oder markiert sie als gelesen, wird sie über `markiereAlsGelesen()` auf gelesen gesetzt.

Die technischen Details stehen in [Übung 6](#domain-events-und-benachrichtigungen).

---

## Domain Services und Repositories

### Services

| Service | Art | Aufgabe | Methoden |
| :--- | :--- | :--- | :--- |
| **BuergerService** | Anwendungsservice | Registriert und ändert Bürger und prüft die Eindeutigkeit der E-Mail-Adresse. | `alleBuerger()`<br>`findeBuerger(id)`<br>`legeBuergerAn(command)`<br>`aendereBuerger(command)` |
| **BearbeiterService** | Anwendungsservice | Legt Bearbeiter an, ändert sie und prüft die Eindeutigkeit der E-Mail-Adresse. | `alleBearbeiter()`<br>`findeBearbeiter(id)`<br>`legeBearbeiterAn(command)`<br>`aendereBearbeiter(command)` |
| **NutzerLoginService** | Anwendungsservice | Findet zu einer E-Mail-Adresse den Nutzer mit Rolle und ggf. Stadt. | `findeNutzerMitEmail(email)` |
| **MeldungService** | Anwendungsservice | Steuert den Lebenszyklus einer Meldung und veröffentlicht nach dem Speichern die Domain Events. | `alleMeldungen()`<br>`alleOffenenMeldungen()`<br>`findeMeldung(id)`<br>`findeMeldungenZuBuerger(melderId)`<br>`findeMeldungenZuStadt(stadtId)`<br>`reicheMeldungEin(command)`<br>`weiseBearbeiterZu(command)`<br>`hebeBearbeiterZuordnungAuf(meldungId)`<br>`fuegeKommentarHinzu(command)`<br>`aendereStatus(command)`<br>`erstelleStatistik(...)` |
| **MeldungsAuswertung** | Domain Service | Wertet Meldungen aus (siehe [Übung 7](#bereich-2-auswertung-der-meldungen-pro-stadt-und-status)). | `anzahlProStadtUndStatus(...)`<br>`gesamtAnzahl(...)`<br>`haeufigsteKategorie(...)` |
| **StadtService** | Anwendungsservice | Liefert die verfügbaren Städte. | `alleStaedte()` |
| **BenachrichtigungService** | Anwendungsservice | Liefert die Benachrichtigungen eines Bürgers und markiert sie als gelesen. | `benachrichtigungenFuer(empfaengerId)`<br>`anzahlUngelesen(empfaengerId)`<br>`markiereAlsGelesen(id)` |
| **BenachrichtigungPolicy** | Domain Event Handler | Reagiert auf die Domain Events der Meldungsverwaltung und legt eine Benachrichtigung für den meldenden Bürger an. | `beiMeldungEingereicht(event)`<br>`beiStatusGeaendert(event)`<br>`beiKommentarHinzugefuegt(event)` |

### Repositories

| Repository | Verantwortlichkeit | Methoden |
|---|---|---|
| `MeldungRepository` | Lädt und speichert das vollständige Meldungsaggregat einschließlich Inhalt und Kommentaren. | `save(Meldung)`<br>`findById(Id): Optional<Meldung>`<br>`findAll(): List<Meldung>`<br>`findByMelderId(UUID): List<Meldung>`<br>`findByStadtId(UUID): List<Meldung>` |
| `BuergerRepository` | Lädt und speichert Bürger. | `save(Buerger)`<br>`findById(Id): Optional<Buerger>`<br>`findAll(): List<Buerger>`<br>`findByEmail(Email): Optional<Buerger>`<br>`existsByEmail(Email): boolean` |
| `BearbeiterRepository` | Lädt und speichert Bearbeiter. | `save(Bearbeiter)`<br>`findById(Id): Optional<Bearbeiter>`<br>`findAll(): List<Bearbeiter>`<br>`findByEmail(Email): Optional<Bearbeiter>`<br>`existsByEmail(Email): boolean` |
| `StadtRepository` | Lädt und speichert Städte. | `save(Stadt)`<br>`findAll(): List<Stadt>` |
| `BenachrichtigungRepository` | Lädt und speichert Benachrichtigungen. | `save(Benachrichtigung)`<br>`findById(Id): Optional<Benachrichtigung>`<br>`findByEmpfaengerId(UUID): List<Benachrichtigung>` |


---

## Implementierungsstrategie

### Vorgehen
1. **Fachliche Abläufe zuerst testen:** Registrierung, Einreichen, Statuswechsel und Kommentar als Anwendungsfälle festhalten.
2. **Von innen nach außen:** Value Objects und Aggregate implementieren, anschließend Repository-Schnittstellen, Application Services und Infrastruktur.
3. **Test-first:** Invarianten wie ungültige Statusübergänge und leere Kommentare mit Unit-Tests absichern.
4. **Events nach Änderungen veröffentlichen:** Erst nach erfolgreichem Speichern wird eine Benachrichtigungs-Policy über Status- oder Kommentaränderungen informiert.
5. **Kontextgrenzen erhalten:** Nutzer- und Meldungsverwaltung greifen nur über IDs und definierte Schnittstellen aufeinander zu.
6. **Domäne frameworkfrei halten:** Fachliche Regeln und Value Objects benötigen keine Spring- oder Datenbank-Abhängigkeit.

### Umsetzung
Programmiersprache: Java<br>
Framework: Spring Boot 

### Domain Model in Java

Das Aggregat `Meldung` zeigt, wie wir das Modell in Code umsetzen (gekürzt, `...` steht für Ausgelassenes). Der Zustand ist nur über Fachmethoden änderbar, Setter gibt es nicht. Eine neue Meldung entsteht über eine Factory-Methode. Nicht erlaubte Statuswechsel und ungültige Werte führen zu einem Fehler, und es wird nichts gespeichert.

```java
public class Meldung {

    private final Id id;
    private MeldungInhalt inhalt;
    private Status status;
    private final UUID melderId;
    private UUID bearbeiterId;
    private final List<Kommentar> kommentare;
    private final List<MeldungEvent> domainEvents = new ArrayList<>();
    // ...

    public void kommentieren(UUID erstellerId, String betreff, String text) {
        Kommentar kommentar = Kommentar.of(erstellerId, betreff, text);
        wechsleStatus(Status.KOMMENTIERT);
        this.kommentare.add(kommentar);
        domainEvents.add(new MeldungKommentiert(id.value(), melderId, inhalt.betreff(),
                kommentar.betreff(), erstellerId, kommentar.erstellZeitpunkt()));
    }

    private Status wechsleStatus(Status neuerStatus) {
        if (!this.status.kannWechselnNach(neuerStatus)) {
            throw new IllegalStateException(
                    "Statuswechsel von " + this.status + " nach " + neuerStatus + " ist nicht erlaubt.");
        }
        Status alterStatus = this.status;
        this.status = neuerStatus;
        return alterStatus;
    }
}
```

Welche Statuswechsel erlaubt sind, weiß der Wertebereich `Status` selbst:

```java
public enum Status {

    EINGEREICHT,
    IN_BEARBEITUNG,
    KOMMENTIERT,
    ERLEDIGT,
    ABGELEHNT;

    public boolean kannWechselnNach(Status ziel) {
        return switch (this) {
            case EINGEREICHT -> ziel == IN_BEARBEITUNG;
            case IN_BEARBEITUNG -> ziel == EINGEREICHT || ziel == KOMMENTIERT;
            case KOMMENTIERT -> ziel == ERLEDIGT || ziel == ABGELEHNT || ziel == KOMMENTIERT;
            case ERLEDIGT, ABGELEHNT -> false;
        };
    }
    // ...
}
```

Beide Klassen kommen ohne Spring und Datenbank aus. Die Regeln lassen sich deshalb mit einfachen Unit-Tests prüfen, zum Beispiel, dass eine neue Meldung nicht direkt auf `ERLEDIGT` gesetzt werden kann (`MeldungTest`).

### Paketstruktur (Java)

Die Pakete sind zuerst nach **Bounded Context** und darin nach **Schichten** gegliedert. Die Abhängigkeiten zeigen immer nach innen zur Domain; das wird mit ArchUnit getestet (`ArchitekturTest`).

```text
api/src/main/java/de/vfh/mim/cityfeedback_api/
├── CityfeedbackApiApplication.java
├── config/                          übergreifend: OpenAPI/Swagger, Startmeldung mit den Adressen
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
│   │   │   ├── buerger/             Aggregat Bürger: Buerger
│   │   │   ├── bearbeiter/          Aggregat Bearbeiter: Bearbeiter, Abteilung
│   │   │   └── shared/              Value Objects der Nutzerverwaltung: Vorname, Nachname, Email
│   │   └── repository/              BuergerRepository, BearbeiterRepository (Interfaces)
│   ├── application/                 Anwendungsfälle
│   │   ├── command/                 z. B. LegeBuergerAnCommand, AendereBearbeiterCommand
│   │   ├── exception/               z. B. BuergerNichtGefundenException, EmailBereitsVergebenException
│   │   ├── model/                   NutzerIdentitaet, NutzerRolle (Ergebnis des Logins)
│   │   └── service/                 BuergerService, BearbeiterService, NutzerLoginService
│   ├── infrastructure/              Technik
│   │   ├── persistence/             JPA-Entities, Mapper, Spring-Data-Repositories, Adapter
│   │   └── testdaten/               Testdaten (nur Profil "dev")
│   └── interfaces/
│       └── rest/                    Buerger-, Bearbeiter- und LoginController, NutzerverwaltungExceptionHandler, dto/
│
├── meldungsverwaltung/              Bounded Context (Core)
│   ├── domain/
│   │   ├── model/meldung/           Aggregat Meldung: Meldung, MeldungInhalt, Kommentar, Status, Kategorie,
│   │   │                            MeldungsKriterium, MeldungsStatistik
│   │   ├── event/                   Domain Events (veröffentlichte Sprache für andere Kontexte)
│   │   ├── service/                 MeldungsAuswertung (Domain Service)
│   │   └── repository/              MeldungRepository (Interface)
│   ├── application/                 command/, exception/, service/ (MeldungService)
│   ├── infrastructure/              JPA-Persistenz und Testdaten
│   └── interfaces/rest/             MeldungController, ExceptionHandler, dto/
│
└── benachrichtigung/                Bounded Context (Supporting)
    ├── domain/                      Benachrichtigung, Nachricht, NachrichtenVorlagen, Repository
    ├── application/policy/          BenachrichtigungPolicy (reagiert auf Domain Events)
    ├── application/service/         BenachrichtigungService
    ├── infrastructure/logging/      BenachrichtigungLoggingAspect (AOP)
    ├── infrastructure/persistence/  JPA-Persistenz
    └── interfaces/rest/             BenachrichtigungController, ExceptionHandler, dto/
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


# Übung 4: TDD und LLM-gestütztes Entwickeln

Die verwendeten Prompts, die Antworten des LLM und unsere Rückmeldungen zu den Aufgaben 1 und 2 stehen in [doc/uebung_4_ks_prompt.md](doc/uebung_4_ks_prompt.md).

## Aufgabe 1: Review der Implementierungsstrategie

Zuerst haben wir selbst überlegt, wie wir die Umsetzung angehen, und dabei Erfahrungen aus früheren Projekten genutzt. Danach haben wir uns zu dieser Strategie Feedback von LLMs geben lassen (Claude, ChatGPT und Gemini). Bei der Überarbeitung haben wir uns an Best Practices und an der Vorlage aus dem Modul orientiert.

Ein Beispiel für dieses Feedback ist der dokumentierte Review der Strategie und der Bounded Contexts aus Übung 3. Das LLM fand vor allem uneinheitliche Statuswerte, Meldungen mit vollständigen Bürger- und Bearbeiter-Objekten statt Ids, vermischte Commands und Events sowie ein Transaktionsrisiko: „nach dem Speichern“ heißt nicht „nach dem Commit“.

| Vorschlag des LLM | Ergebnis | Heutiger Stand im Code |
| :--- | :--- | :--- |
| Einheitliches Statusmodell mit festen Übergängen | übernommen | `Status#kannWechselnNach` legt alle erlaubten Übergänge fest. |
| Kommentare unabhängig vom Status behandeln | nicht übernommen | `KOMMENTIERT` ist ein eigener Status und Voraussetzung für das Abschließen. |
| Kontexte als Pakete, Verweise nur über Ids | übernommen | Ein Paket je Bounded Context, geprüft vom `ArchitekturTest`. |
| Commands und Events trennen, Events mit genug Daten | übernommen, Namen angepasst | z. B. `ReicheMeldungEinCommand` und `MeldungEingereicht` |
| Vertikal entwickeln, zuerst Einreichen und Anzeigen | teilweise | Wir haben je Entität alle Schichten gebaut, die Arbeit aber im Team aufgeteilt und parallel entwickelt, statt mit dem Einreichen zu beginnen. |
| Benachrichtigung erst nach dem Commit | übernommen | `BenachrichtigungPolicy` mit `@TransactionalEventListener` |
| Versandadapter für Benachrichtigungen | nicht übernommen | Benachrichtigungen werden gespeichert und in der Anwendung angezeigt, nicht verschickt. |

**Begründung der Abweichungen:** Den Status `KOMMENTIERT` haben wir behalten, weil eine Meldung erst abgeschlossen werden soll, wenn der Bürger mindestens eine Rückmeldung bekommen hat. Der vorgeschlagenen Reihenfolge sind wir nicht streng gefolgt, weil wir die Aufgaben im Team aufgeteilt und parallel gearbeitet haben. Benachrichtigungen zeigen wir in der Angular-Anwendung an; einen Versand per E-Mail haben wir aus Zeitgründen weggelassen.

**Bearbeiterzuordnung:** Auf Rückfrage des LLM hatten wir festgelegt, dass eine Meldung immer nur einem Bearbeiter zugeordnet ist, und eine Übernahme durch andere offengelassen. Umgesetzt ist sie nicht: Ein anderer Bearbeiter kann eine zugewiesene Meldung nicht direkt übernehmen. Der zugewiesene Bearbeiter muss sie zuerst freigeben, danach kann sie sich jemand anderes zuweisen.

**Domain Events:** Umgesetzt haben wir drei Events. Alle enthalten die Ids von Meldung und Melder, den Betreff und den Zeitpunkt.

| Domain Event | Bedeutung | Zusätzliche Daten |
| :--- | :--- | :--- |
| `MeldungEingereicht` | Ein Bürger hat eine Meldung eingereicht. | Kategorie |
| `MeldungStatusGeaendert` | Eine Meldung wurde übernommen, erledigt oder abgelehnt. | alter und neuer Status |
| `MeldungKommentiert` | Ein Bearbeiter hat die Meldung kommentiert. | Betreff des Kommentars, Id des Bearbeiters |

Wie daraus Benachrichtigungen entstehen, steht in [Übung 6](#domain-events-und-benachrichtigungen).

**Angepasste Strategie** (Änderungen gegenüber der [Strategie aus Übung 3](#implementierungsstrategie)):

1. Statuswerte und Übergänge an genau einer Stelle festlegen und testen.
2. Je Entität durch alle Schichten entwickeln, von innen nach außen, statt zuerst die Domain aller Kontexte zu bauen. So lässt sich die Arbeit im Team aufteilen.
3. Bounded Contexts als Pakete einer Anwendung trennen und die Grenzen automatisch testen.
4. Events erst nach dem Commit verarbeiten, nicht schon nach dem Speichern. Ein Message Broker oder automatische Wiederholungen sind nicht nötig.

## Aufgabe 2: Testfälle mit LLM generieren (TDD, Schritt 1)

Für die zentralen Entitäten `Buerger`, `Bearbeiter` und `Meldung` haben wir dem LLM die Fachlogik beschrieben, uns Testfälle und reguläre Ausdrücke vorschlagen lassen, sie kritisch geprüft und daraus unsere JUnit-Tests geschrieben. Abgedeckt sind jeweils gültige Abläufe, Grenzfälle und fehlerhafte Eingaben: bei Personen vor allem Namen, E-Mail-Adressen und Identität, bei Meldungen der Weg vom Einreichen bis zum Abschluss, mehrfaches Kommentieren und verbotene Statuswechsel. Gut waren besonders die Grenz- und Negativfälle, an die man selbst nicht sofort denkt, zum Beispiel Eingaben nur aus Leerzeichen oder unvollständige E-Mail-Adressen. Weniger brauchbar waren Tests, die auf angenommenen Regeln beruhten, etwa einer Höchstlänge von 50 Zeichen für Namen; unnötig doppelte Prüfungen haben wir beim Überarbeiten entfernt. Ergänzt haben wir Tests zur Identität, weil in den Vorschlägen fehlte, dass jedes neue Objekt eine eigene Id bekommt. Den regulären Ausdruck für E-Mail-Adressen haben wir in das Value Object `Email` übernommen und später verschärft, weil er falsch gesetzte Punkte und Bindestriche wie in `max@stadt..de` noch zuließ. Auf einen Ausdruck für Namen haben wir verzichtet, weil unsere Fassung in den Tests gültige Doppelnamen ablehnte und eine zu strenge Regel echte Personen ausschließen würde; geprüft wird nur noch, dass Namen nicht leer sind.

| Testklasse | Geprüft wird |
| :--- | :--- |
| `BuergerTest` | gültige, fehlende und ungültige Werte, Namens- und E-Mail-Änderung, Identität |
| `BearbeiterTest` | zusätzlich leere Namen und Abteilungen sowie ungültige E-Mail-Adressen als parametrisierte Tests, Namen mit Sonderzeichen wie `O'Connor` |
| `EmailTest` | gültige Sonderfälle, falsch gesetzte Punkte und Bindestriche |
| `MeldungTest` | Pflichtfelder, erlaubte und verbotene Statuswechsel, Zuweisung, Kommentare |

## Aufgabe 3: Implementierung mit LLM als Pair-Programmer (TDD, Schritt 2)

Das LLM haben wir bei der gesamten Implementierung als Pair-Programmer eingesetzt: Wir haben Fachregeln und Architektur vorgegeben, das LLM hat Code vorgeschlagen, und wir haben ihn geprüft und angepasst. Umgesetzt haben wir so das Backend mit Entitäten, Value Objects, Repositories, Application Services und eigenen Exceptions wie `MeldungNichtGefundenException`. Dabei haben wir zuerst die Tests geschrieben und danach implementiert.

Besonders hilfreich war das LLM bei den Domain Events und Benachrichtigungen. Der Vorschlag mit `@TransactionalEventListener` löst genau das Problem aus dem Review: Benachrichtigungen entstehen erst nach dem Commit.

Korrigieren mussten wir an mehreren Stellen. Bei einer späteren Prüfung der Tests mit dem LLM fiel auf, dass der vorgeschlagene Ausdruck für E-Mail-Adressen auch `max@stadt..de` zuließ. Dabei zeigte sich auch, dass `kommentieren` den Status wechselte, bevor der Kommentar geprüft war; bei einem leeren Kommentar blieb das Objekt halb geändert zurück, deshalb haben wir die Reihenfolge getauscht. Die Klasse `Id` lag in jedem Bounded Context als eigene Kopie vor, bis wir sie im Shared Kernel zusammengeführt haben.

Bei den Java-Techniken waren Records, `sealed interface` und `switch`-Ausdrücke gut umgesetzt, weil sie den Code kurz halten und der Compiler fehlende Fälle meldet. Weniger gut war der Umgang mit fehlenden Werten: Beim Zuweisen eines Bearbeiters stand zunächst eine Hilfsvariable, die `null` sein konnte, und wir haben sie später durch `Optional` ersetzt.

| Java-Technik | Einsatz im Projekt |
| :--- | :--- |
| Records | Value Objects wie `Email`, außerdem Commands, Events und DTOs; unveränderlich, die Prüfung steht im Konstruktor |
| `sealed interface` | `MeldungEvent` erlaubt nur die drei bekannten Events |
| `switch`-Ausdruck | Statusübergänge in `Status#kannWechselnNach`, der Compiler verlangt alle Fälle |
| `Optional` | gesuchte, eventuell fehlende Datensätze und der zugewiesene Bearbeiter |
| Streams und Lambdas | Filter und Auswertung der Meldungen, siehe [Übung 7](#übung-7-funktionale-programmierkonzepte-in-der-projektentwicklung) |

## Aufgabe 4: Tests erweitern und Refactoring (TDD, Schritt 3)

Nach der ersten Fassung haben wir das LLM regelmäßig nach Verbesserungen am Code gefragt und bei jedem Vorschlag selbst abgeschätzt, ob er zum Projekt passt oder zu aufwendig ist. Umgesetzt haben wir vor allem Änderungen, die doppelten Code entfernen oder Fachregeln an einer Stelle bündeln; die wichtigsten stehen in der Tabelle. Ergänzt haben wir unter anderem Tests für leere Kommentare, E-Mail-Sonderfälle und Namen wie `O'Connor`. Die vorhandenen Tests haben die Umbauten abgesichert: Ungültige Statuswechsel müssen zum Beispiel auch danach noch eine Exception auslösen.

Nicht umgesetzt haben wir Vorschläge, die für die Größe des Projekts übertrieben waren oder nicht zur Architektur und zu den bereits eingesetzten Techniken passten. Ein Beispiel ist der Vorschlag, Kommentare vom Status zu trennen: Er hätte unsere Regel aufgehoben, dass eine Meldung erst nach einer Rückmeldung an den Bürger abgeschlossen werden kann.

| Refactoring | Verbesserung |
| :--- | :--- |
| Mehrfach vorhandene Klasse `Id` in den Shared Kernel `shared` verschoben | kein doppelter Code |
| Regel „Meldung ist offen“ als `Status#istAbgeschlossen` und `Meldung#istOffen` in die Domain gelegt | Regel steht nur an einer Stelle |
| Zuweisung eines Bearbeiters mit `Optional` statt `null`-Prüfungen | fehlender Bearbeiter ist im Typ sichtbar; dazu acht neue Tests in `MeldungTest` |

## Aufgabe 5: Modularität und Testbarkeit in der CI/CD-Pipeline

Das Backend ist nach Bounded Contexts und darin nach den Schichten `domain`, `application`, `infrastructure` und `interfaces` aufgeteilt. Die Kontexte verweisen nur über Ids aufeinander, die Benachrichtigung kennt aus der Meldungsverwaltung allein die Domain Events. Der `ArchitekturTest` lässt den Testlauf fehlschlagen, wenn jemand diese Regeln verletzt.

Die Aufteilung macht den Code gut testbar: Die Domain kommt ohne Spring und Datenbank aus, ihre Regeln prüfen wir mit einfachen Unit-Tests. Dazu kommen Tests der Repositories mit einer H2-Datenbank, Tests der REST-Schnittstelle und ein Integrationstest vom Event bis zur Benachrichtigung.

Die Pipeline prüft Commit-Messages und Code-Stil und führt danach alle Tests aus, bei Pull Requests und Pushes auf `main` und `dev`, sofern nicht nur Dokumentation geändert wurde. Schlägt ein Test fehl, starten die folgenden Stufen nicht, es entsteht also auch kein Release. Welche Elemente sie enthält, haben wir selbst festgelegt. Das LLM hat uns vor allem die Konfigurationsarbeit abgenommen und bei der Job Summary geholfen, die die Ergebnisse eines Laufs zusammenfasst. Das Ergebnis haben wir stark von Hand angepasst, vor allem die Reihenfolge der Stufen, weil uns die vorgeschlagene nicht gefallen hat. Den genauen Ablauf zeigt [Übung 2](#konzept-aufbau-der-pipeline).

## Aufgabe 6: Reflexion zu TDD, DDD und LLMs

**TDD:** Tests vor dem Code zu schreiben hat uns gezwungen, Fachregeln früh genau festzulegen, zum Beispiel welche Namen gültig sind. Wie in der Aufgabe verlangt, haben wir zuerst die Tests geschrieben und danach implementiert. Vor Lücken schützt das allein nicht: Ein Test für leere Kommentare fehlte zunächst, und so fiel der Fehler in `kommentieren` erst bei einer späteren Prüfung auf.

**DDD:** Die Fachregeln stehen an einer Stelle in der Domain und lassen sich ohne Datenbank testen, und durch die getrennten Bounded Contexts konnten wir parallel arbeiten. Dafür ist der Aufwand für ein Projekt dieser Größe hoch, weil Daten zwischen Domain, Datenbank und REST-Schnittstelle mehrfach umgewandelt werden. Schwierig war auch die Grenze zwischen den Kontexten: Die Klasse `Id` gab es zunächst mehrfach, bevor wir sie in den Shared Kernel verschoben haben.

**LLMs:** Mit LLMs haben wir weniger Zeit mit Schreibarbeit und mehr mit Entscheiden und Prüfen verbracht. Gut geeignet waren sie für wiederkehrenden Code, Konfiguration, Testfälle und Feedback zu eigenen Ideen. Weniger geeignet waren sie für Architekturentscheidungen, weil manche Vorschläge übertrieben waren oder nicht zu unserer Architektur passten. Ein Risiko ist, dass Vorschläge überzeugend klingen und trotzdem Lücken haben, wie der Ausdruck für E-Mail-Adressen, der ungültige Adressen zuließ. Deshalb haben wir Vorschläge nicht ungeprüft übernommen, sondern mit den Fachregeln verglichen und durch Tests abgesichert.

**Fazit:** Beim nächsten Projekt würden wir Fehlerfälle noch gründlicher testen, gemeinsame Bausteine früher festlegen und LLMs wieder einsetzen, die Architektur aber weiter selbst bestimmen.


# Übung 5: Software- und Architekturmetriken

Zwei Quellen liefern unsere Werte: Tests, Testabdeckung und Code-Stil prüft jeder Lauf der [Pipeline](#konzept-aufbau-der-pipeline) und zeigt sie in der Job Summary auf GitHub. Komplexität, Parameter, doppelten Code und veraltete Abhängigkeiten haben wir einmalig gemessen (Stand 29.12.2026). Mit der Statistik im Dashboard haben diese Werte nichts zu tun: Sie zählt Meldungen einer Stadt und ist eine Funktion für Bearbeiter.

## Aufgabe 1: Einfache Metriken

Gemessen haben wir das Backend ohne Tests mit PMD, einem Werkzeug zur statischen Codeanalyse:

| Metrik | Wert | Bewertung |
| :--- | :--- | :--- |
| Methoden und Konstruktoren | 359 | – |
| Komplexität pro Methode (Anzahl der Pfade) | im Schnitt 1,2, höchstens 6 | niedrig; der Höchstwert entsteht durch `switch`-Ausdrücke in `Status#kannWechselnNach` und `NachrichtenVorlagen` |
| Größte Klasse | `Meldung` mit 98 Anweisungen | vertretbar, weil sie als Aggregate Root alle Regeln zur Meldung enthält |
| Methoden mit fünf oder mehr Parametern | 13, höchstens 10 Parameter | auffällig |

Lange Parameterlisten gibt es vor allem in `Meldung`, `Benachrichtigung`, `Bearbeiter` und den JPA-Klassen, dort beim Erzeugen oder Wiederherstellen eines Objekts aus der Datenbank. Beim Einreichen einer Meldung bündelt bereits ein Command-Objekt die Werte (`ReicheMeldungEinCommand`). Methoden weiter aufzuteilen ist bei dieser Komplexität nicht nötig.

## Aufgabe 2: Testabdeckung

Die Abdeckung messen JaCoCo (API) und Vitest (UI) in der Pipeline. Das Ziel von 80 % ist in beiden Teilen erreicht:

| Teil | Zeilen | Verzweigungen |
| :--- | :--- | :--- |
| API | 98,4 % | 92,9 % |
| UI | 93,5 % | 89,4 % |

Zusätzliche Tests haben wir gezielt dort geschrieben, wo Fachregeln stehen: leere und fehlende Kommentare, Sonderfälle bei E-Mail-Adressen, Namen mit Sonderzeichen, das Speichern von Benachrichtigungen und der Ablauf bis zur abgelehnten Meldung. Die Ideen dafür kamen aus einer Prüfung der Tests mit dem LLM. Dabei fielen auch zwei Fehler im Code auf, siehe [Übung 4](#aufgabe-3-implementierung-mit-llm-als-pair-programmer-tdd-schritt-2). Die größte Lücke in der UI ist die Startseite, für die es keinen eigenen Test gibt.

## Aufgabe 3: Technische Schuld

Regelverletzungen prüft Checkstyle in der Pipeline; aktuell gibt es keine. Doppelten Code haben wir einmalig mit PMD (CPD) gesucht, veraltete Abhängigkeiten mit dem Versions-Plugin von Maven und `npm outdated`.

| Schweregrad | Befund | Vorschlag des LLM | Stand |
| :--- | :--- | :--- | :--- |
| Mittel | Zwei Exception-Handler der Nutzerverwaltung (Bürger und Bearbeiter) enthielten 30 fast gleiche Zeilen | zusammenführen | umgesetzt: gemeinsamer `NutzerverwaltungExceptionHandler` |
| Mittel | Veraltete Abhängigkeiten, z. B. Spring Boot 4.1.2 statt 4.2.1 und Angular 22.2 statt 22.3; `package.json` lässt bei Angular Vorabversionen zu | aktualisieren und danach alle Tests ausführen | offen |
| Mittel | Das Dashboard ist mit rund 500 Zeilen TypeScript und 447 Zeilen HTML sehr groß | in kleinere Komponenten aufteilen, z. B. Statistik, Meldungsliste und Detailansicht | offen |
| Niedrig | Lange Parameterlisten (siehe Aufgabe 1) und kleinere Wiederholungen in den Controllern | so lassen | bewusst akzeptiert |

Für die ausgelieferten Pakete der UI meldet `npm audit` keine bekannten Sicherheitslücken.

**Abgebaut:** Den doppelten Code in den Exception-Handlern haben wir nach der Messung entfernt; die Antworten der API sind gleich geblieben. Schon vorher lag die Klasse `Id` in mehreren Bounded Contexts als Kopie vor, sie ist jetzt im Shared Kernel zusammengeführt.

## Aufgabe 4: Frontend

Die Oberfläche ist eine Webanwendung mit Angular und TypeScript. Sie besteht aus vier Seiten (Startseite, Registrierung, Anmeldung, Dashboard) sowie Kopfzeile, Fußzeile und Benachrichtigungsglocke, jeweils als eigene Komponente. Das Dashboard ist noch nicht weiter aufgeteilt: Es enthält das Formular für neue Meldungen, die Ansichten für Bürger und Bearbeiter, die Statistik für Bearbeiter und die Detailansicht einer Meldung.

Angebunden sind die wichtigsten Funktionen des Backends: registrieren, anmelden, Meldungen einreichen, zuweisen, kommentieren und abschließen, außerdem Benachrichtigungen und Statistik. Die Komponenten und Services testen wir mit Vitest. Einen Überblick über Seiten und Funktionen gibt [Frontend (Angular)](#frontend-angular).

Das LLM hat uns bei allem geholfen, vom Programmieren bis zum Design. Wir haben die Oberfläche dabei möglichst einfach gehalten.

## Aufgabe 5: Reflexion zu Metriken und LLM

Metriken haben uns geholfen, den Zustand des Codes nicht nur nach Gefühl zu beurteilen. Die Testabdeckung sehen wir nach jedem Lauf der Pipeline direkt in der Job Summary, ebenso Verstöße gegen die Checkstyle-Regeln. Mit über 98 % abgedeckten Zeilen in der API und über 93 % in der Oberfläche liegen wir deutlich über dem Ziel von 80 %.

Die einmalige Messung mit PMD zeigte eine niedrige Komplexität, aber auch Auffälligkeiten, die kein Test findet: lange Parameterlisten und doppelten Code in zwei Exception-Handlern, die wir danach zusammengeführt haben. Gelernt haben wir auch, dass gute Werte nicht alles sagen. Eine Zeile gilt als abgedeckt, sobald ein Test sie ausführt, auch wenn ein wichtiger Fehlerfall noch fehlt. Lange Parameterlisten sind außerdem nicht immer ein Problem, zum Beispiel wenn ein Objekt vollständig aus der Datenbank wiederhergestellt wird. Metriken zeigen also, wo man genauer hinsehen sollte, die Bewertung bleibt unsere Aufgabe.

Beim Frontend hat uns das LLM ähnlich viel geholfen wie beim Backend und bei der Pipeline, hier vom Programmieren bis zum Design. So konnten wir schnell eine funktionierende Oberfläche bauen und an das Backend anbinden. Wir haben sie bewusst einfach gehalten: vier Seiten, eine Benachrichtigungsglocke und keine eigene Fachlogik im Browser. Der Preis dafür ist, dass das Dashboard mit jeder Funktion gewachsen und inzwischen sehr groß ist.

Metriken, LLM und Tests haben sich gut ergänzt: Die Metriken zeigen auffällige Stellen, das LLM schlägt Verbesserungen vor, und die Tests zeigen, ob danach noch alles funktioniert.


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

- **Events nach dem Commit:** Die `BenachrichtigungPolicy` reagiert mit `@TransactionalEventListener` erst nach dem erfolgreichen Commit (siehe Punkt 4 der angepassten Strategie in [Übung 4](#aufgabe-1-review-der-implementierungsstrategie)). Schlägt der Anwendungsfall fehl, entsteht keine Benachrichtigung. Jede Benachrichtigung wird in einer eigenen Transaktion gespeichert.
- **Kontextgrenze:** Die Benachrichtigung darf aus der Meldungsverwaltung nur die Domain Events verwenden (Published Language). Die Events selbst enthalten keine Typen wie `Status` oder `Meldung`. Beides prüft der `ArchitekturTest`.
- **Kein doppeltes Event beim Kommentieren:** Der erste Kommentar ändert auch den Status auf `KOMMENTIERT`. Dafür entsteht nur `MeldungKommentiert`, damit der Bürger nicht zwei Nachrichten für denselben Vorgang erhält.
- **Rekonstruieren erzeugt keine Events:** Beim Laden aus der Datenbank (`Meldung.rekonstruiere`) entsteht kein Event, weil Laden kein fachliches Ereignis ist.

**REST-Schnittstellen:** Städte werden über `GET /api/staedte` geladen. Jede neue Meldung enthält eine `stadtId`; Mitarbeiterkonten sind ebenfalls einer Stadt zugeordnet, deren `stadtId` die Login-Antwort bereitstellt. `GET /api/meldungen` erfordert genau einen Filter: `melderId` für Bürger oder `stadtId` für die Mitarbeiteransicht. Benachrichtigungen: `GET /api/benachrichtigungen?empfaengerId={uuid}`, `GET /api/benachrichtigungen/ungelesen/anzahl?empfaengerId={uuid}` und `PUT /api/benachrichtigungen/{id}/gelesen`.

## Frontend zu den Geschäftsprozessen

Die drei Domain Events sind in der Oberfläche als durchgehende Abläufe umgesetzt: Meldung einreichen, übernehmen und abschließen sowie kommentieren. Nach dem Einreichen zeigt das Dashboard die Eingangsbestätigung aus der API. Über weitere Schritte informiert die Benachrichtigungsglocke, ein Klick auf eine Benachrichtigung öffnet die passende Meldung.

| Anforderung | Umsetzung |
| :--- | :--- |
| Eingabeprüfung | Pflichtfelder, E-Mail-Format und Höchstlängen werden vor dem Absenden geprüft, der Hinweis steht direkt am Feld |
| Prozesssteuerung | Es erscheinen nur Aktionen, die zu Rolle, Status und Zuordnung der Meldung passen; während einer Anfrage ist der Button gesperrt |
| Fehlerbehandlung | Verständliche Meldungen, z. B. bei bereits vergebener E-Mail-Adresse oder nicht erlaubtem Statuswechsel. Ist das Backend nicht erreichbar, melden das Registrierung, Anmeldung und die Aktionen im Dashboard mit demselben Text |
| Responsive Gestaltung (Bonus) | Media Queries passen Seiten, Formulare und Dashboard an kleine Bildschirme an |

## AOP-Analyse

**Grundlagen.** Aspektorientierte Programmierung trennt *übergreifende Aufgaben* (Cross-Cutting Concerns) von der Fachlogik. Dazu gehören Logging, Transaktionen oder Sicherheitsprüfungen, die viele Klassen betreffen, aber zu keiner fachlich gehören. Ein *Aspekt* bündelt eine solche Aufgabe an einer Stelle. *Join Points* sind die Stellen im Programmablauf, an denen ein Aspekt eingreifen kann; in Spring AOP sind das Methodenaufrufe von Spring-Beans. Ein *Pointcut* ist ein Ausdruck, der festlegt, welche Join Points gemeint sind, z. B. „alle Methoden im Paket `benachrichtigung.application`“. Ein *Advice* ist der Code, der dort ausgeführt wird: `@Before` vor dem Aufruf, `@After`/`@AfterReturning`/`@AfterThrowing` danach bzw. bei Erfolg oder Fehler und `@Around` um den Aufruf herum (z. B. für Zeitmessungen). Beim *Weaving* werden Aspekte und Fachcode verbunden. Spring macht das zur Laufzeit, indem es für betroffene Beans Proxys erzeugt; AspectJ kann auch beim Kompilieren oder Laden der Klassen weben.

**Übergreifende Aufgaben in CityFeedback.**

| Aufgabe | Wo im Projekt | Umsetzung |
| :--- | :--- | :--- |
| Logging / Nachvollziehbarkeit | Reaktion auf Domain Events, Anwendungsfälle | **eigener Aspekt** (siehe unten) |
| Transaktionen | alle Anwendungsservices | bereits AOP: `@Transactional` erzeugt einen Proxy |
| Fehler in HTTP-Antworten übersetzen | Controller von Nutzer-, Meldungsverwaltung und Benachrichtigung | `@RestControllerAdvice` je Kontext (aspektähnlich, aber Spring-MVC-Mechanismus); die Stadtverwaltung braucht keinen, weil sie nur eine Liste ohne Eingaben liefert |
| Eingabeprüfung | REST-DTOs | Bean Validation (`@Valid`) |
| Performance-Monitoring | Ereignisverarbeitung | im Logging-Aspekt per `@Around` (Warnung ab 500 ms) |
| Sicherheitsprüfungen | z. B. „nur Bearbeiter dürfen kommentieren“ | noch nicht umgesetzt und ein möglicher weiterer Aspekt: Es gibt zwar eine Anmeldung per E-Mail, die API prüft aber nicht, wer eine Anfrage stellt |

**Wiederholende Funktionalitäten.** Ohne Aspekt stünde in jeder Methode der Policy und des Services dasselbe Muster: Aufruf loggen, Ergebnis loggen, Fehler abfangen und loggen, Zeit messen. Diese Wiederholung verdeckt die eigentliche Fachlogik und wird bei neuen Methoden leicht vergessen. Ähnlich wiederholte sich in der Nutzerverwaltung die Übersetzung von Fehlern in HTTP-Antworten; Bürger, Bearbeiter und Login teilen sich deshalb jetzt einen Exception-Handler.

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

`BenachrichtigungPolicy` und `BenachrichtigungService` enthalten dadurch keine einzige Log-Zeile. Der Text einer Benachrichtigung wird nicht protokolliert (`Benachrichtigung#toString` lässt ihn weg). Ids, Status und die Betreffe von Meldung und Kommentar stehen dagegen im Log, weil sie Teil der Events sind. Getestet wird der Aspekt ohne Spring mit `AspectJProxyFactory` (`BenachrichtigungLoggingAspectTest`) und im laufenden Spring-Kontext (`BenachrichtigungIntegrationTest`).

## LLM-Einsatz für AOP

**Übergreifende Aufgaben finden.** Die Idee für einen Logging-Aspekt kam von uns. Logging passt gut, weil es an vielen Stellen gebraucht wird, aber zu keiner Fachlogik gehört. Das LLM hat uns geholfen, die Übersicht der übergreifenden Aufgaben in der [AOP-Analyse](#aop-analyse) zusammenzustellen. Dort sieht man auch, dass wir AOP mit `@Transactional` schon vorher genutzt haben.

**Aspekt entwickeln.** Bei der Umsetzung hat uns das LLM unterstützt. Der Aspekt nutzt mehrere Advice-Typen, jeden für eine eigene Aufgabe: `@Before` für den Aufruf, `@AfterReturning` für das Ergebnis, `@AfterThrowing` für Fehler und `@Around` für die Dauer. Die Pointcuts sind auf die Anwendungsschicht der Benachrichtigung begrenzt. Die Domain bleibt dadurch frei von Spring und Logging, wie es unsere Architektur verlangt.

**Implementierung verbessern.** Drei Details halten das Log lesbar: Listen erscheinen nur mit ihrer Anzahl, erwartbare fachliche Fehler nur als Warnung ohne Stacktrace, und langsame Verarbeitungen fallen als Warnung auf. Bei einer späteren Prüfung mit dem LLM fielen außerdem zwei fast gleiche Exception-Handler in der Nutzerverwaltung auf. Wir haben sie zu einem gemeinsamen Handler zusammengeführt.

**Reflexion.** Nützlich war das LLM vor allem bei der Schreibweise der Pointcuts und bei der Wahl des passenden Advice-Typs. Eine Herausforderung bei AOP ist, dass man dem Fachcode nicht ansieht, dass ein Aspekt eingreift. Ein falscher Pointcut löst keinen Fehler aus, der Aspekt läuft dann einfach nicht. Deshalb testen wir den Aspekt einzeln und zusätzlich in der laufenden Anwendung. Außerdem greift Spring AOP nur bei Aufrufen, die über den Proxy einer Spring-Bean laufen, nicht bei Aufrufen innerhalb derselben Klasse.

**Learnings.** Für künftige Projekte nehmen wir mit: Aspekte eignen sich für technische Aufgaben, Fachregeln gehören weiter in die Domain. Pointcuts sollten möglichst eng gefasst sein. Vorschläge des LLM für Aspekte prüfen wir mit Tests, weil sich Fehler sonst leicht übersehen lassen.


# Übung 7: Funktionale Programmierkonzepte in der Projektentwicklung

Funktionale Konzepte setzen wir dort ein, wo Daten aus der Meldungsverwaltung gefiltert, gruppiert oder zusammengefasst werden. Jeder Bereich ist nach der Aufgabenstellung gegliedert: aktueller Code, Überarbeitung und Verbesserung. In Bereich 3 haben wir vorhandenen Code umgebaut. Die Funktionen aus Bereich 1 und 2 gab es vorher nicht, dort zeigt eine Schleife zum Vergleich, wie die imperative Lösung aussähe. Die Snippets sind gekürzt; der vollständige Code liegt in `api/src/main/java/.../meldungsverwaltung`.

## Bereich 1: Offene Meldungen filtern

### Aktueller Code

Der `MeldungService` konnte nur alle Meldungen laden (`alleMeldungen()`). Eine Liste der offenen Meldungen hätte jeder Aufrufer selbst bauen müssen, typischerweise mit einer Schleife und einer Statusabfrage, die die Fachregel „offen = weder erledigt noch abgelehnt“ an jeder Stelle wiederholt. Diese Schleife stand nie im Projekt, sie dient nur dem Vergleich:

```java
List<Meldung> offene = new ArrayList<>();
for (Meldung m : repository.findAll()) {
    if (m.getStatus() != Status.ERLEDIGT && m.getStatus() != Status.ABGELEHNT) {
        offene.add(m);
    }
}
```

### Überarbeitung

Die Fachregel liegt jetzt im Domain-Modell (`Status#istAbgeschlossen`, `Meldung#istOffen`), der Service filtert deklarativ mit der Stream API und einer Method Reference:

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
- **Nutzung:** `alleOffenenMeldungen()` wird bisher nur in Tests aufgerufen, einen eigenen Endpunkt gibt es nicht. Die Regel `istOffen` nutzt auch die Statistik aus Bereich 2 (`nurOffene=true`).

## Bereich 2: Auswertung der Meldungen pro Stadt und Status

### Aktueller Code

Meldungen ließen sich nur einzeln nach Stadt oder Bürger laden (`findeMeldungenZuStadt`, `findeMeldungenZuBuerger`). Eine Übersicht, wie viele Meldungen je Stadt in welchem Status sind, gab es nicht. Imperativ bräuchte sie verschachtelte Maps, die von Hand angelegt und hochgezählt werden, und jede weitere Filterbedingung (Kategorie, nur offene) wäre ein zusätzliches `if` in der Schleife. Auch dieser Code dient nur dem Vergleich:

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
- **Kein `null` im Ergebnis:** Fehlt eine häufigste Kategorie, ist das `Optional` leer; das Ergebnis-Record kopiert die äußere Map unveränderlich (`Map.copyOf`). Die inneren Maps je Stadt bleiben technisch veränderbar.
- **DDD-konform:** Die Auswertung ist ein reiner Domain Service ohne Spring; der `ArchitekturTest` prüft das weiterhin.
- **Performance:** Gefiltert wird vor der Gruppierung, und `EnumMap`/`EnumSet` sind für Enum-Schlüssel besonders effizient. Die Statistik lädt alle Meldungen aus der Datenbank und geht sie zweimal durch: für die Gruppierung und für die häufigste Kategorie. Bei großen Datenmengen wäre eine Abfrage besser, die schon in der Datenbank filtert und zählt.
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

## Transformation: Meldungen für die API umwandeln

Neben Gruppierung, Reduktion und Filtern nutzen wir auch die Transformation mit `map`. Der `MeldungController` wandelt die Meldungen aus der Domain in Ausgabe-DTOs um, damit die API nicht direkt vom Domain-Modell abhängt:

```java
return ergebnis.stream()
        .map(MeldungAusgabeDto::von)
        .toList();
```

Jede Meldung wird einzeln umgewandelt, die ursprüngliche Liste bleibt unverändert. `MeldungAusgabeDto.von` wandelt auf dieselbe Weise auch die Kommentare einer Meldung um. Getestet ist das in `MeldungControllerTest`.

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

## Reflexion

**Vorteile und Nachteile.** Der funktionale Code beschreibt, was herauskommen soll, und nicht jeden einzelnen Schritt. Schleifen, Hilfslisten und von Hand gezählte Werte entfallen. Die Methoden in `MeldungsAuswertung` haben keine Seiteneffekte und lassen sich deshalb ohne Spring und ohne Datenbank testen. Nachteile sehen wir bei verschachtelten Ausdrücken: Das doppelte `groupingBy` und die Kombination aus `flatMap` und `reduce` muss man genau lesen. Auch das Debuggen ist schwieriger, weil viele Schritte in einem Ausdruck stehen. Außerdem lädt die Statistik alle Meldungen in den Speicher. Für unser Projekt reicht das, bei großen Datenmengen wäre eine Datenbankabfrage besser.

**LLM-Einsatz.** Das LLM hat uns geholfen, geeignete Stellen im Code zu finden, die Stream-Ausdrücke zu schreiben und Testfälle zu erstellen. Auch komplexe Ausdrücke haben wir uns damit erklären lassen. Die Vorschläge haben wir geprüft und nur übernommen, was zu unserem Projekt passt.

**Codequalität und Lesbarkeit.** Die Regel, wann eine Meldung offen ist, steht im Backend jetzt an einer Stelle und wird über `Meldung::istOffen` wiederverwendet. Neue Filter lassen sich als weiteres `MeldungsKriterium` ergänzen, ohne die Auswertung zu ändern. `Optional` macht in der Methodensignatur sichtbar, dass ein Wert fehlen kann. Kurze Streams sind gut lesbar, längere haben wir mit Kommentaren erklärt.

**Herausforderungen.** Schwierig war vor allem die Statistik, weil Filter, Gruppierung und Zählung zusammenspielen und jeder Filter optional ist. Gelöst haben wir das mit kleinen Kriterien, die einzeln getestet und dann verknüpft werden. Bei der Bearbeiter-Zuweisung musste das Verhalten gleich bleiben, das haben die vorhandenen Tests abgesichert. Das Feld `bearbeiterId` haben wir bewusst nicht in ein `Optional` umgewandelt, damit Datenbank und REST-Ausgabe unverändert bleiben.

**Lessons Learned.** Funktionale Konzepte lohnen sich vor allem beim Filtern, Gruppieren und Zusammenfassen von Daten. Sie passen gut zu DDD, weil Fachregeln als benannte Funktionen in der Domain liegen. Nicht jede Schleife oder `null`-Prüfung muss ersetzt werden, entscheidend ist, dass der Code verständlicher wird. Lange Ausdrücke würden wir früh in benannte Methoden aufteilen.
