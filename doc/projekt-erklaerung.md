# CityFeedback – Das Projekt verständlich erklärt

> Vorbereitung auf die Semester-Präsentation im Modul „Moderne Softwareentwicklung“.
> Ziel: Jedes Teammitglied kann jeden Teil des Codes erklären – auch mit wenig Programmiererfahrung.
>
> Alle Code-Ausschnitte stammen wörtlich aus dem Repository (Branch `dev`). Manchmal sind sie gekürzt; ausgelassene Stellen sind mit `// ...` markiert. Über jedem Ausschnitt steht der Dateipfad.
> Abkürzung für lange Pfade: `api/.../` steht für `api/src/main/java/de/vfh/mim/cityfeedback_api/`.

## Inhaltsverzeichnis

1. [Einleitung](#1-einleitung)
2. [Gesamtarchitektur und Ablauf eines Requests](#2-gesamtarchitektur-und-ablauf-eines-requests)
3. [Domain-Driven Design (DDD)](#3-domain-driven-design-ddd)
4. [Aspektorientierte Programmierung (AOP)](#4-aspektorientierte-programmierung-aop)
5. [Funktionale Programmierung](#5-funktionale-programmierung)
6. [Frontend (Angular)](#6-frontend-angular)
7. [Tests](#7-tests)
8. [CI-Pipeline, Docker und Projektstart](#8-ci-pipeline-docker-und-projektstart)
9. [Glossar](#9-glossar)
10. [Mögliche Prüfungsfragen](#10-mögliche-prüfungsfragen)

---

## 1. Einleitung

### Was ist CityFeedback?

CityFeedback ist ein **Meldesystem für Städte**. Stell dir vor, du siehst ein Schlagloch, eine kaputte Straßenlaterne oder wilden Müll. Statt im Rathaus anzurufen, schreibst du eine **Meldung** in einer Web-App. Eine Mitarbeiterin oder ein Mitarbeiter der Stadt (im Code: **Bearbeiter**) sieht die Meldung, übernimmt sie, schreibt einen **Kommentar** und schließt sie am Ende ab (erledigt oder abgelehnt). Du als **Bürger** bekommst bei jeder Änderung eine **Benachrichtigung** (die Glocke oben rechts).

Es gibt also zwei Rollen:

| Rolle | Was sie tun kann |
| :--- | :--- |
| **Bürger** | sich registrieren, einloggen, Meldungen einreichen, eigene Meldungen ansehen, Benachrichtigungen lesen |
| **Bearbeiter** | einloggen, Meldungen seiner Stadt sehen, Meldungen übernehmen oder freigeben, kommentieren, erledigen oder ablehnen, Statistik seiner Stadt ansehen |

### Woraus besteht das Projekt?

| Ordner / Datei | Inhalt | Technik |
| :--- | :--- | :--- |
| `app/` | **Frontend**: die Weboberfläche im Browser | Angular (TypeScript), Tests mit Vitest |
| `api/` | **Backend**: die Fachlogik und die Datenhaltung | Java 25, Spring Boot, JPA, H2-Datenbank, ArchUnit |
| `.github/workflows/ci.yml` | **CI/CD-Pipeline**: prüft, testet und baut automatisch | GitHub Actions |
| `docker-compose.yml`, `docker-compose.build.yml`, `api/Dockerfile`, `app/Dockerfile` | Container zum Starten der ganzen Anwendung | Docker, nginx |
| `start.sh`, `start.ps1`, `start.bat` | Startskripte für Linux/macOS und Windows | Bash, PowerShell |
| `README.md` | Projektüberblick, Startanleitungen, Testdaten und Ausarbeitungen der Übungen 1–3, 6 und 7 | Markdown |
| `CONTRIBUTING.md` | Regeln für Branches und Commit-Messages | Markdown |

### Wie liest man dieses Dokument?

- Wer **gar keine Vorkenntnisse** hat: zuerst Kapitel 1, 2 und das [Glossar](#9-glossar) lesen. Danach Kapitel 3.
- Wer sich auf einen **Präsentationsteil** vorbereitet: direkt ins passende Kapitel springen. Jedes Kapitel beginnt mit einer Alltags-Analogie und geht dann in den Code.
- Code-Ausschnitte werden **Zeile für Zeile** erklärt (nummerierte Liste oder Tabelle direkt darunter).
- Am Ende stehen **Prüfungsfragen** mit kurzen Antworten zum Selbsttest.

### Mini-Grundwissen für Einsteiger

Ein paar Begriffe tauchen ständig auf. Hier die Kurzfassung (mehr im Glossar):

| Begriff | Einfache Erklärung |
| :--- | :--- |
| **Klasse** | Bauplan für Objekte. `Meldung` ist der Bauplan, eine konkrete Meldung „Schlagloch Hauptstraße“ ist ein Objekt. |
| **Methode** | Eine Fähigkeit eines Objekts, z. B. `meldung.erledigen()`. |
| **Interface** | Ein Vertrag: „Wer mich umsetzt, muss diese Methoden haben.“ Wie eine Stellenbeschreibung ohne konkrete Person. |
| **record** (Java) | Kurzschreibweise für eine Klasse, die nur Werte trägt und nicht verändert wird. |
| **enum** | Eine feste Liste erlaubter Werte, z. B. die fünf Status einer Meldung. |
| **Annotation** | Ein „Aufkleber“ mit `@`, z. B. `@Service`. Er sagt dem Framework, wie es die Klasse behandeln soll. |
| **UUID** | Eine sehr lange, zufällige Kennung wie `3f2504e0-4f89-11d3-9a0c-0305e82c3301`. Praktisch nie doppelt. |
| **HTTP / REST** | Die „Sprache“, in der Browser und Server reden. `GET` = lesen, `POST` = anlegen, `PUT` = ändern, `DELETE` = entfernen. |
| **JSON** | Textformat für Daten, z. B. `{"betreff": "Schlagloch"}`. |

---

## 2. Gesamtarchitektur und Ablauf eines Requests

### Analogie: Das Restaurant

Stell dir ein Restaurant vor:

| Restaurant | CityFeedback |
| :--- | :--- |
| Gast am Tisch | Nutzer im Browser |
| Speisekarte und Bestellblock | Angular-Komponente (Formular) |
| Kellner, der die Bestellung zur Küche bringt | Angular-Service mit `HttpClient` |
| Durchreiche zur Küche | HTTP über `/api/...` (Proxy bzw. nginx) |
| Küchenchef nimmt den Bon an | Spring-**Controller** (`interfaces/rest`) |
| Küchenchef verteilt die Arbeit | **Application-Service** (`application/service`) |
| Rezept und Kochregeln | **Domain** (`domain/model`): z. B. „Eine Meldung braucht einen Betreff“ |
| Vorratskammer | **Repository** und **Datenbank** (H2) |
| Kellner bringt das fertige Essen zurück | HTTP-Antwort als JSON |

Wichtig: Der Kellner kocht nicht, und der Koch bedient keine Gäste. Jede Schicht hat **genau eine Aufgabe**. Das macht das System verständlich und testbar.

### Die großen Bausteine

```mermaid
flowchart LR
  Browser["Browser des Nutzers"]
  subgraph UI["Frontend: app/ (Angular)"]
    Komp["Komponenten: Login, Dashboard, Glocke ..."]
    Serv["Services: MeldungenService, NutzerService ..."]
  end
  Proxy["Weiterleitung /api: proxy.conf.js oder nginx"]
  subgraph API["Backend: api/ (Spring Boot)"]
    Ctrl["interfaces/rest: Controller"]
    App["application: Services, Policy"]
    Dom["domain: Aggregate, Value Objects, Events"]
    Infra["infrastructure: JPA-Repositories"]
  end
  DB[("H2-Datenbank im Arbeitsspeicher")]
  Browser --> Komp --> Serv --> Proxy --> Ctrl --> App --> Dom
  App --> Infra --> DB
```

- Das **Frontend** läuft im Browser. In der Entwicklung (`ng serve`) leitet `app/proxy.conf.js` alle Aufrufe auf `/api` an `http://localhost:8080` weiter. Im Docker-Betrieb übernimmt das **nginx** (`app/nginx/default.conf.template`).
- Das **Backend** ist eine Spring-Boot-Anwendung. Es ist zuerst nach **Bounded Contexts** (fachlichen Bereichen) und darin nach **Schichten** gegliedert (mehr in Kapitel 3).
- Die **Datenbank** ist H2 im Arbeitsspeicher (`api/src/main/resources/application.properties`: `spring.datasource.url=jdbc:h2:mem:cityfeedback;DB_CLOSE_DELAY=-1`). Beim Neustart sind die Daten weg. Im Profil `dev` werden Testdaten geladen.

### Die vier Schichten im Backend

Jeder Bounded Context im Backend hat dieselben vier Ordner:

| Schicht (Paket) | Aufgabe | Beispiel aus `meldungsverwaltung` |
| :--- | :--- | :--- |
| `interfaces/rest` | HTTP annehmen, JSON in Java umwandeln und zurück | `MeldungController`, `MeldungExceptionHandler`, `dto/MeldungEinreichenDto` |
| `application` | Anwendungsfälle steuern: laden, Fachmethode aufrufen, speichern, Events veröffentlichen | `MeldungService`, `command/ReicheMeldungEinCommand` |
| `domain` | Fachregeln, ohne Spring und ohne Datenbank | `Meldung`, `Status`, `Kommentar`, `MeldungRepository` (nur Interface!) |
| `infrastructure` | Technik: Datenbankzugriff, Testdaten, Logging-Aspekt | `JpaMeldungRepository`, `MeldungJpaEntity`, `MeldungMapper` |

Die Abhängigkeiten zeigen immer **nach innen zur Domain**. Die Domain kennt niemanden. Das prüft ein automatischer Test (`ArchitekturTest`, siehe Kapitel 7).

```mermaid
flowchart TB
  I["interfaces/rest"] --> A["application"]
  I --> D["domain"]
  A --> D
  Inf["infrastructure"] --> D
  Inf --> A
```

### Ein Request Schritt für Schritt: „Bürger reicht eine Meldung ein“

```mermaid
sequenceDiagram
  actor B as Bürger
  participant K as DashboardComponent
  participant MS as MeldungenService (Angular)
  participant C as MeldungController
  participant S as MeldungService
  participant M as Meldung
  participant R as JpaMeldungRepository
  participant DB as H2
  participant P as BenachrichtigungPolicy
  B->>K: Formular abschicken
  K->>MS: erstelleMeldung(melderId, meldung)
  MS->>C: POST /api/meldungen (JSON)
  C->>C: @Valid prüft MeldungEinreichenDto
  C->>S: reicheMeldungEin(command)
  S->>M: Meldung.erstelleMeldung(...)
  M-->>M: Event MeldungEingereicht merken
  S->>R: save(meldung)
  R->>DB: INSERT über MeldungJpaEntity
  S->>S: Events veröffentlichen
  Note over S,P: Transaktion wird committet
  S-)P: beiMeldungEingereicht(event)
  P->>DB: Benachrichtigung speichern
  C-->>MS: 201 Created + MeldungAusgabeDto (JSON)
  MS-->>K: Observable liefert Meldung
  K-->>B: Liste aktualisiert, Bestätigung angezeigt
```

**Schritt 1 – Angular-Service schickt den HTTP-Request**

`app/src/app/meldungen.service.ts`
```typescript
erstelleMeldung(melderId: string, meldung: NeueMeldung): Observable<Meldung> {
  return this.http.post<Meldung>(this.apiUrl, { melderId, ...meldung });
}
```
1. Die Methode bekommt die Id des Bürgers und die Formulardaten (`NeueMeldung`: Stadt, Kategorie, Betreff, Text).
2. `this.http.post<Meldung>(...)` schickt einen `POST` an `this.apiUrl`, also `/api/meldungen`. `<Meldung>` sagt TypeScript, welche Form die Antwort hat.
3. `{ melderId, ...meldung }` baut das JSON: die Id plus alle Felder aus `meldung` (der `...`-„Spread“-Operator kopiert die Felder hinein).
4. Rückgabe ist ein `Observable` – ein „Versprechen auf eine spätere Antwort“. Erst wenn jemand `.subscribe(...)` aufruft, wird der Request wirklich gesendet.

**Schritt 2 – Controller nimmt den Request an**

`api/.../meldungsverwaltung/interfaces/rest/MeldungController.java`
```java
@PostMapping
@Operation(summary = "Neue Meldung einreichen")
// ... (@ApiResponse-Angaben für Swagger)
public ResponseEntity<MeldungAusgabeDto> reicheMeldungEin(
        @Valid @RequestBody MeldungEinreichenDto eingabe) {
    MeldungAusgabeDto angelegt = MeldungAusgabeDto.von(service.reicheMeldungEin(eingabe.alsCommand()));
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(angelegt.id())
            .toUri();
    return ResponseEntity.created(location).body(angelegt);
}
```
| Zeile | Bedeutung |
| :--- | :--- |
| `@PostMapping` | Diese Methode reagiert auf `POST /api/meldungen` (der Pfad `/api/meldungen` steht oben an der Klasse in `@RequestMapping`). |
| `@Operation(...)` | Beschreibung für die Swagger-Oberfläche (API-Dokumentation). |
| `@Valid @RequestBody MeldungEinreichenDto eingabe` | Spring wandelt das JSON in ein `MeldungEinreichenDto` um. `@Valid` prüft dabei die Regeln im DTO (`@NotNull`, `@NotBlank`, `@Size(max = 100)`). Fehler führen automatisch zu HTTP 400. |
| `eingabe.alsCommand()` | Das DTO wird in ein **Command** (`ReicheMeldungEinCommand`) übersetzt – die Sprache der Application-Schicht. |
| `service.reicheMeldungEin(...)` | Der Application-Service erledigt den eigentlichen Anwendungsfall und gibt die neue `Meldung` zurück. |
| `MeldungAusgabeDto.von(...)` | Die Domain-Meldung wird in ein Antwort-DTO übersetzt (nur einfache Felder, gut als JSON). |
| `ServletUriComponentsBuilder ... toUri()` | Baut die Adresse der neuen Meldung, z. B. `/api/meldungen/<id>`. |
| `ResponseEntity.created(location).body(angelegt)` | Antwort mit HTTP **201 Created**, der Adresse im `Location`-Header und der Meldung als JSON. |

**Schritt 3 – Application-Service steuert den Anwendungsfall**

`api/.../meldungsverwaltung/application/service/MeldungService.java`
```java
public Meldung reicheMeldungEin(ReicheMeldungEinCommand command) {
    Meldung meldung = Meldung.erstelleMeldung(
            command.melderId(),
            command.stadtId(),
            command.kategorie(),
            command.betreff(),
            command.text());
    speichereUndVeroeffentliche(meldung);
    return meldung;
}
// ...
private void speichereUndVeroeffentliche(Meldung meldung) {
    repository.save(meldung);
    meldung.entnehmeDomainEvents().forEach(eventPublisher::publishEvent);
}
```
1. `Meldung.erstelleMeldung(...)` ruft die **Factory-Methode** der Domain auf. Dort werden alle Regeln geprüft (siehe Schritt 4).
2. `speichereUndVeroeffentliche(meldung)` speichert und gibt danach die gesammelten Domain Events an Spring weiter.
3. `repository.save(meldung)` – der Service kennt nur das **Interface** `MeldungRepository`, nicht die Datenbank-Technik.
4. `meldung.entnehmeDomainEvents()` holt die Events aus der Meldung (und leert dort die Liste).
5. `.forEach(eventPublisher::publishEvent)` veröffentlicht jedes Event über Springs `ApplicationEventPublisher`. Das `::` ist eine **Methodenreferenz** (Kapitel 5).
6. Die Klasse ist mit `@Transactional` markiert: Alles läuft in **einer Datenbank-Transaktion** – entweder alles klappt, oder nichts wird gespeichert.

**Schritt 4 – Die Domain prüft die Regeln**

`api/.../meldungsverwaltung/domain/model/meldung/Meldung.java`
```java
public static Meldung erstelleMeldung(UUID melderId, UUID stadtId, Kategorie kategorie,
        String betreff, String text) {
    Objects.requireNonNull(melderId, "MelderId darf nicht null sein.");
    Objects.requireNonNull(stadtId, "StadtId darf nicht null sein.");
    Objects.requireNonNull(kategorie, "Kategorie darf nicht null sein.");
    MeldungInhalt inhalt = MeldungInhalt.of(betreff, text);
    Meldung meldung = new Meldung(Id.neu(), inhalt, kategorie, Status.EINGEREICHT,
            melderId, stadtId, null, new ArrayList<>());
    meldung.domainEvents.add(new MeldungEingereicht(meldung.id.value(), melderId,
            inhalt.betreff(), kategorie.name(), LocalDateTime.now()));
    return meldung;
}
```
1. `static` heißt: Man ruft die Methode an der Klasse auf (`Meldung.erstelleMeldung(...)`), nicht an einem Objekt.
2. `Objects.requireNonNull(...)` wirft sofort einen Fehler, wenn ein Pflichtwert fehlt.
3. `MeldungInhalt.of(betreff, text)` erzeugt das **Value Object** für Betreff und Text. Es prüft selbst, dass beides nicht leer ist, und setzt den Zeitpunkt.
4. `new Meldung(Id.neu(), ...)` – die Id wird **von der Domain** erzeugt (`Id.neu()` = neue zufällige UUID), nicht von der Datenbank. Der Startstatus ist immer `EINGEREICHT`, ein Bearbeiter ist noch nicht gesetzt (`null`), die Kommentarliste ist leer.
5. `meldung.domainEvents.add(new MeldungEingereicht(...))` merkt sich das Ereignis „Meldung wurde eingereicht“. Veröffentlicht wird es erst später vom Service.

**Schritt 5 – Das Repository speichert in der Datenbank**

`api/.../meldungsverwaltung/infrastructure/persistence/JpaMeldungRepository.java`
```java
@Repository
public class JpaMeldungRepository implements MeldungRepository {

    private final SpringDataMeldungRepository jpaRepository;
    // ...
    @Override
    public void save(Meldung meldung) {
        jpaRepository.save(MeldungMapper.toJpaEntity(meldung));
    }
```
1. `implements MeldungRepository` – diese Klasse **erfüllt den Vertrag** aus der Domain. Spring setzt sie automatisch dort ein, wo jemand ein `MeldungRepository` braucht (**Dependency Injection**).
2. `SpringDataMeldungRepository` ist ein Spring-Data-Interface (`extends JpaRepository<MeldungJpaEntity, UUID>`). Spring erzeugt die SQL-Befehle dafür selbst.
3. `MeldungMapper.toJpaEntity(meldung)` übersetzt das Domain-Objekt in ein **Datenbank-Objekt** (`MeldungJpaEntity` mit `@Entity`, `@Table(name = "meldung")`). So bleibt die Domain frei von Datenbank-Annotationen.
4. Die Tabellen selbst stehen in `api/src/main/resources/schema.sql` (`CREATE TABLE IF NOT EXISTS meldung (...)`).

**Schritt 6 – Nach dem Commit: Benachrichtigung entsteht**

Erst wenn die Transaktion erfolgreich abgeschlossen ist, reagiert die `BenachrichtigungPolicy` aus einem anderen Bounded Context auf das Event und speichert eine Benachrichtigung „Ihre Meldung ist eingegangen“. Details in Kapitel 3.

**Schritt 7 – Antwort zurück ins Frontend**

Das JSON kommt im Angular-`subscribe` an (`DashboardComponent.reicheMeldungEin`, Kapitel 6). Die Komponente fügt die Meldung in die Liste ein und zeigt die Eingangsbestätigung an.

### Was passiert bei Fehlern?

Fehler werden pro Kontext in einem `@RestControllerAdvice` in HTTP-Antworten übersetzt (nur die Stadtverwaltung braucht keinen, sie liefert bloß eine Liste):

`api/.../meldungsverwaltung/interfaces/rest/MeldungExceptionHandler.java`
```java
@ExceptionHandler(MeldungNichtGefundenException.class)
public ProblemDetail nichtGefunden(MeldungNichtGefundenException ex) {
    return problem(HttpStatus.NOT_FOUND, "Meldung nicht gefunden", ex.getMessage());
}

@ExceptionHandler(IllegalStateException.class)
public ProblemDetail unzulaessigerStatuswechsel(IllegalStateException ex) {
    return problem(HttpStatus.CONFLICT, "Unzulässiger Statuswechsel", ex.getMessage());
}

@ExceptionHandler(IllegalArgumentException.class)
public ProblemDetail ungueltigeEingabe(IllegalArgumentException ex) {
    return problem(HttpStatus.BAD_REQUEST, "Ungültige Eingabe", ex.getMessage());
}
```
| Fehler im Code | HTTP-Status | Bedeutung |
| :--- | :--- | :--- |
| `MeldungNichtGefundenException` | 404 Not Found | Die Id gibt es nicht. |
| `IllegalStateException` (z. B. aus `wechsleStatus`) | 409 Conflict | Der Status erlaubt die Aktion nicht. |
| `IllegalArgumentException` (z. B. leerer Betreff) | 400 Bad Request | Eingabe ist ungültig. |
| `DataIntegrityViolationException` | 409 Conflict | Widerspruch zu gespeicherten Daten. |

Das Antwortformat ist **Problem Details** (RFC 9457), eingeschaltet in `application.properties` mit `spring.mvc.problemdetails.enabled=true`.

### Alle REST-Endpunkte im Überblick

| Methode und Pfad | Controller | Zweck |
| :--- | :--- | :--- |
| `POST /api/login` | `LoginController` | Prüft eine E-Mail, liefert Id, Rolle und ggf. `stadtId` (404, wenn unbekannt) |
| `GET/POST /api/buerger`, `GET/PUT /api/buerger/{id}` | `BuergerController` | Bürger auflisten, anlegen (Registrierung), lesen, ändern |
| `GET/POST /api/bearbeiter`, `GET/PUT /api/bearbeiter/{id}` | `BearbeiterController` | Bearbeiter verwalten |
| `GET /api/staedte` | `StadtController` | Alle Städte |
| `GET /api/meldungen?melderId=` oder `?stadtId=` | `MeldungController` | Meldungen eines Bürgers oder einer Stadt (genau ein Filter ist Pflicht) |
| `GET /api/meldungen/statistik` | `MeldungController` | Statistik pro Stadt und Status (Übung 7) |
| `GET /api/meldungen/{id}` | `MeldungController` | Eine Meldung |
| `POST /api/meldungen` | `MeldungController` | Meldung einreichen |
| `GET /api/meldungen/{id}/bearbeiter` | `MeldungController` | Zugewiesenen Bearbeiter abfragen (200 oder 204, Übung 7) |
| `PUT /api/meldungen/{id}/bearbeiter` | `MeldungController` | Bearbeiter zuweisen |
| `DELETE /api/meldungen/{id}/bearbeiter` | `MeldungController` | Zuordnung aufheben |
| `POST /api/meldungen/{id}/kommentare` | `MeldungController` | Kommentar hinzufügen |
| `PUT /api/meldungen/{id}/status` | `MeldungController` | Status auf `ERLEDIGT` oder `ABGELEHNT` setzen |
| `GET /api/benachrichtigungen?empfaengerId=` | `BenachrichtigungController` | Benachrichtigungen eines Bürgers, neueste zuerst |
| `GET /api/benachrichtigungen/ungelesen/anzahl?empfaengerId=` | `BenachrichtigungController` | Anzahl ungelesener (für das Badge an der Glocke) |
| `PUT /api/benachrichtigungen/{id}/gelesen` | `BenachrichtigungController` | Als gelesen markieren |

Ausprobieren lassen sich alle Endpunkte in der **Swagger UI** (lokal `http://localhost:8080/swagger-ui.html`, im Docker-Betrieb `http://localhost:8081/swagger-ui.html`). Die Beschreibungen kommen aus den `@Operation`- und `@ApiResponse`-Annotationen und aus `config/OpenApiConfig.java`.

---

## 3. Domain-Driven Design (DDD)

### Die Idee in einem Satz

**Domain-Driven Design** heißt: Der Code wird so gebaut, wie die Fachleute über ihr Fachgebiet (die **Domäne**) sprechen. Nicht die Datenbank oder das Framework stehen im Mittelpunkt, sondern die Fachsprache: *Meldung*, *Bürger*, *Bearbeiter*, *einreichen*, *kommentieren*, *erledigen*.

### Analogie: Die Stadtverwaltung

Eine echte Stadtverwaltung ist in **Ämter** aufgeteilt: Bürgeramt, Tiefbauamt, Poststelle. Jedes Amt hat eigene Formulare, eigene Akten und eigene Regeln. Das Wort „Antrag“ bedeutet im Bürgeramt etwas anderes als im Bauamt. Die Ämter reden miteinander über **klar definierte Formulare** (z. B. eine Hausmitteilung), nicht indem einer in den Akten des anderen herumwühlt.

Genau so ist CityFeedback gebaut:

| Stadtverwaltung | DDD-Begriff | Im Code |
| :--- | :--- | :--- |
| Ein Amt | **Bounded Context** | ein Paket wie `meldungsverwaltung` |
| Die Fachsprache im Amt | **Ubiquitous Language** (allgegenwärtige Sprache) | deutsche Klassennamen: `Meldung`, `kommentieren()`, `erledigen()` |
| Eine Akte mit Deckblatt | **Aggregat** mit **Aggregate Root** | `Meldung` mit ihren `Kommentar`en |
| Aktenzeichen | **Identität** | `Id` (UUID) |
| Ein ausgefülltes Feld (z. B. „E-Mail“) | **Value Object** | `Email`, `MeldungInhalt` |
| Aktenschrank | **Repository** | `MeldungRepository` |
| Hausmitteilung an ein anderes Amt | **Domain Event** | `MeldungStatusGeaendert` |
| Dienstanweisung „wenn X, dann tue Y“ | **Policy** | `BenachrichtigungPolicy` |
| Gemeinsamer Stempel aller Ämter | **Shared Kernel** | `shared/Id` |

### Strategisches Design: Die Bounded Contexts

Im Code gibt es unter `api/src/main/java/de/vfh/mim/cityfeedback_api/` **vier Bounded Contexts** plus zwei Hilfspakete:

| Paket | Art | Verantwortung | Aggregate / Entitäten |
| :--- | :--- | :--- | :--- |
| `meldungsverwaltung` | **Core Domain** (Kerngeschäft) | Meldungen einreichen, zuweisen, kommentieren, abschließen, auswerten | `Meldung` (mit `Kommentar`) |
| `benachrichtigung` | **Supporting Subdomain** (unterstützend) | Bürger über Änderungen an ihren Meldungen informieren | `Benachrichtigung` |
| `nutzerverwaltung` | **Generic Subdomain** (allgemein) | Bürger und Bearbeiter anlegen, ändern, Login per E-Mail | `Buerger`, `Bearbeiter` |
| `stadtverwaltung` | **Generic Subdomain** | Liste der Städte | `Stadt` |
| `shared` | **Shared Kernel** | gemeinsame, fachneutrale `Id` | – |
| `config` | übergreifend (kein Kontext) | Swagger-Konfiguration, Start-Log | – |

- **Core** = darin steckt der eigentliche Wert der Anwendung. Hier lohnt sich der meiste Aufwand.
- **Supporting** = wichtig, aber kein Alleinstellungsmerkmal.
- **Generic** = gibt es in fast jeder Software (Nutzer, Login), könnte man auch „von der Stange“ nehmen.

> Hinweis: Im Event Storming (README, Übung 3) wurden drei Kontexte gefunden; die `stadtverwaltung` kam erst während der Umsetzung als vierter dazu.

### Context Map: Wie die Kontexte zusammenhängen

```mermaid
flowchart LR
  subgraph SK["Shared Kernel: shared"]
    Id["Id (UUID)"]
  end
  MV["meldungsverwaltung (Core)"]
  BN["benachrichtigung (Supporting)"]
  NV["nutzerverwaltung (Generic)"]
  SV["stadtverwaltung (Generic)"]
  MV -- "Domain Events: Published Language" --> BN
  MV -. "kennt nur melderId, bearbeiterId als UUID" .-> NV
  MV -. "kennt nur stadtId als UUID" .-> SV
  NV -. "Bearbeiter kennt nur stadtId als UUID" .-> SV
  BN -. "kennt nur empfaengerId, meldungId als UUID" .-> NV
  MV --> Id
  BN --> Id
  NV --> Id
  SV --> Id
```

So liest man das Bild:

- **Durchgezogener Pfeil** = echte Code-Abhängigkeit. Die einzige zwischen Kontexten: `benachrichtigung` importiert die **Domain Events** aus `meldungsverwaltung.domain.event`. Diese Events sind die **Published Language** (veröffentlichte Sprache) der Meldungsverwaltung.
- **Gestrichelter Pfeil** = nur ein **Verweis über eine UUID**. Die Meldung speichert z. B. `melderId` als `UUID`, importiert aber keine Klasse `Buerger`.
- Alle nutzen den Shared Kernel `Id`.

Warum so streng? Wenn die Meldungsverwaltung die Klasse `Bearbeiter` importieren würde, müsste man bei jeder Änderung an `Bearbeiter` auch die Meldungsverwaltung anfassen. Mit einer UUID sind die Kontexte **lose gekoppelt**. In der Meldungsverwaltung ist ein Bearbeiter nur „der Zuständige für eine Meldung“; in der Nutzerverwaltung ist er ein Benutzerkonto mit Name, E-Mail und Abteilung (so steht es auch in `meldungsverwaltung/domain/package-info.java`).

Diese Regeln werden automatisch durch den `ArchitekturTest` geprüft (Regel `kontexteSindUnabhaengig`, Kapitel 7).

> Detail für Rückfragen: Im **Code** sind die Kontexte getrennt. In der **Datenbank** (`schema.sql`) gibt es aber Fremdschlüssel von `meldung.stadt_id` und `bearbeiter.stadt_id` auf die Tabelle `stadt`. Für die Benachrichtigung wurde dagegen bewusst kein Fremdschlüssel angelegt (Kommentar in `schema.sql`: „kein Fremdschlüssel über Kontextgrenzen“).

### Der Shared Kernel: `Id`

`api/.../shared/Id.java`
```java
public record Id(UUID value) {

    public Id {
        Objects.requireNonNull(value, "Id darf nicht null sein.");
    }

    /** Erzeugt eine neue, zufällige Id. */
    public static Id neu() {
        return new Id(UUID.randomUUID());
    }

    public static Id of(UUID value) {
        return new Id(value);
    }

    public static Id of(String value) {
        Objects.requireNonNull(value, "Id darf nicht null sein.");
        try {
            return new Id(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ungültige Id: " + value, e);
        }
    }
    // ... toString() liefert die UUID als Text
}
```
1. `public record Id(UUID value)` – ein **record** mit genau einem Feld `value`. Records sind unveränderlich; Java erzeugt `equals`, `hashCode` und den Getter `value()` automatisch. Zwei `Id`s mit derselben UUID sind also gleich.
2. `public Id { ... }` – ein **kompakter Konstruktor**. Er läuft bei jedem `new Id(...)` und verbietet `null`.
3. `neu()` – erzeugt eine neue zufällige Id. Wird beim **Anlegen** eines Aggregats benutzt (`Meldung.erstelleMeldung`, `Buerger.erstelleBuerger` ...).
4. `of(UUID)` – verpackt eine vorhandene UUID, z. B. beim Laden aus der Datenbank.
5. `of(String)` – liest eine Id aus Text. Ist der Text keine UUID, gibt es eine verständliche Fehlermeldung „Ungültige Id: ...“.

Warum ein **Shared Kernel**? Jeder Kontext braucht Ids. Statt vier gleiche Klassen zu schreiben, gibt es eine gemeinsame. Sie ist **fachneutral** (kein Bezug zu Meldung, Bürger ...) und darf laut `ArchitekturTest` (`sharedKernelHaengtVonKeinemKontextAb`) nur von Java selbst abhängen.

### Taktisches Design: Die Bausteine

#### Entity (Entität)

Eine **Entity** hat eine **Identität**, die über die Zeit gleich bleibt – auch wenn sich ihre Daten ändern. Wie ein Mensch mit Personalausweisnummer: Er kann umziehen und den Namen ändern, bleibt aber dieselbe Person.

Im Code: `Meldung`, `Buerger`, `Bearbeiter`, `Stadt`, `Benachrichtigung`. Man erkennt sie an `equals`, das **nur die Id vergleicht**:

`api/.../meldungsverwaltung/domain/model/meldung/Meldung.java`
```java
@Override
public boolean equals(Object o) {
    if (this == o) {
        return true;
    }
    if (!(o instanceof Meldung other)) {
        return false;
    }
    return id.equals(other.id);
}
```
1. Ist es dasselbe Objekt im Speicher? Dann gleich.
2. Ist das andere Objekt gar keine `Meldung`? Dann ungleich. (`instanceof Meldung other` prüft den Typ und gibt dem Objekt gleich den Namen `other`.)
3. Sonst entscheidet **nur die Id**. Betreff, Status usw. spielen keine Rolle.

#### Value Object (Wertobjekt)

Ein **Value Object** hat **keine Identität**. Es wird nur durch seine Werte bestimmt und ist **unveränderlich**. Wie ein 10-Euro-Schein: Welcher Schein es genau ist, ist egal – nur der Wert zählt. Will man einen anderen Wert, nimmt man einen neuen Schein.

Im Code sind Value Objects fast immer `record`s, die sich im Konstruktor **selbst prüfen**:

| Value Object | Paket | Was es prüft |
| :--- | :--- | :--- |
| `MeldungInhalt(betreff, text, erstellZeitpunkt)` | `meldungsverwaltung.domain.model.meldung` | Betreff und Text nicht leer |
| `Kommentar(betreff, text, erstellZeitpunkt, erstellerId)` | `meldungsverwaltung.domain.model.meldung` | alles gesetzt, Betreff und Text nicht leer |
| `MeldungsStatistik(...)` | `meldungsverwaltung.domain.model.meldung` | Gesamtzahl nicht negativ, Map wird unveränderlich kopiert |
| `Email(value)` | `nutzerverwaltung.domain.model.shared` | gültiges Format, wird kleingeschrieben |
| `Vorname`, `Nachname` | `nutzerverwaltung.domain.model.shared` | nicht leer, Leerzeichen am Rand entfernt |
| `Abteilung(name)` | `nutzerverwaltung.domain.model.bearbeiter` | nicht leer |
| `Nachricht(betreff, text)` | `benachrichtigung.domain.model.benachrichtigung` | nicht leer, Betreff max. 255, Text max. 2000 Zeichen |
| `Status`, `Kategorie`, `BenachrichtigungsArt` | jeweilige Domain | `enum`: feste, kontrollierte Wertebereiche |

Beispiel:

`api/.../nutzerverwaltung/domain/model/shared/Email.java`
```java
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9_%+-]+(?:\\.[A-Za-z0-9_%+-]+)*"
                    + "@(?:(?!-)[A-Za-z0-9-]+(?<!-)\\.)+[A-Za-z]{2,}$");

    public Email {
        Objects.requireNonNull(value, "E-Mail darf nicht null sein.");
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Ungültige E-Mail-Adresse: " + value);
        }
    }

    public static Email of(String value) {
        return new Email(value);
    }
}
```
1. `record Email(String value)` – eine E-Mail ist nur ein Text, aber ein **geprüfter** Text.
2. `EMAIL_PATTERN` – ein regulärer Ausdruck (Muster): Zeichen, dann `@`, dann Domain, dann Punkt und mindestens zwei Buchstaben. Punkte am Rand oder doppelt (`max@stadt..de`) und Bindestriche am Rand eines Domain-Teils sind nicht erlaubt.
3. `value = value.trim().toLowerCase(Locale.ROOT)` – Leerzeichen weg, alles klein. So sind `Max@Example.com` und `max@example.com` dieselbe E-Mail.
4. Passt das Muster nicht, wird eine `IllegalArgumentException` geworfen. **Es kann also nie ein ungültiges `Email`-Objekt existieren.**
5. `of(...)` ist eine kurze Fabrikmethode zum Erzeugen.

Vorteil: Wer eine `Email` in der Hand hat, muss nie wieder prüfen, ob sie gültig ist.

#### Aggregat und Aggregate Root

Ein **Aggregat** ist eine Gruppe von Objekten, die **zusammen** geändert und gespeichert werden. Die **Aggregate Root** ist das „Deckblatt“ der Akte: Von außen darf man **nur über die Root** etwas ändern. So kann die Root alle Regeln (Invarianten) durchsetzen.

Im Projekt:

| Aggregate Root | Gehört dazu |
| :--- | :--- |
| `Meldung` | `MeldungInhalt`, Liste von `Kommentar`, `Status`, `Kategorie`, die gesammelten Domain Events |
| `Buerger` | `Vorname`, `Nachname`, `Email` |
| `Bearbeiter` | `Vorname`, `Nachname`, `Email`, `Abteilung`, `stadtId` |
| `Benachrichtigung` | `Nachricht`, `BenachrichtigungsArt` |
| `Stadt` | `name` |

Beispiel, wie die `Meldung` ihre Kommentare schützt:

`api/.../meldungsverwaltung/domain/model/meldung/Meldung.java`
```java
public List<Kommentar> getKommentare() {
    return Collections.unmodifiableList(kommentare);
}
```
Man bekommt nur eine **schreibgeschützte Sicht** auf die Liste. Ein Kommentar kann nur über `meldung.kommentieren(...)` hinzukommen – und dort wird zuerst der Statuswechsel geprüft.

```mermaid
classDiagram
  class Meldung {
    <<AggregateRoot>>
    -Id id
    -MeldungInhalt inhalt
    -Kategorie kategorie
    -Status status
    -UUID melderId
    -UUID stadtId
    -UUID bearbeiterId
    -List~Kommentar~ kommentare
    -List~MeldungEvent~ domainEvents
    +erstelleMeldung(melderId, stadtId, kategorie, betreff, text)$ Meldung
    +rekonstruiere(...)$ Meldung
    +istOffen() boolean
    +bearbeiterZuweisen(bearbeiterId) void
    +hebeBearbeiterZuordnungAuf() void
    +kommentieren(erstellerId, betreff, text) void
    +erledigen() void
    +ablehnen() void
    +entnehmeDomainEvents() List~MeldungEvent~
    +zugewiesenerBearbeiter() Optional~UUID~
    +hatBearbeiter() boolean
  }
  class MeldungInhalt {
    <<ValueObject>>
    betreff
    text
    erstellZeitpunkt
  }
  class Kommentar {
    <<ValueObject>>
    betreff
    text
    erstellZeitpunkt
    erstellerId
  }
  class Status {
    <<enumeration>>
    EINGEREICHT
    IN_BEARBEITUNG
    KOMMENTIERT
    ERLEDIGT
    ABGELEHNT
    +kannWechselnNach(ziel) boolean
    +istAbgeschlossen() boolean
  }
  class Kategorie {
    <<enumeration>>
    VERKEHR
    UMWELT
    INFRASTRUKTUR
    SONSTIGES
  }
  class Id {
    <<ValueObject>>
    UUID value
  }
  class MeldungEvent {
    <<interface>>
  }
  Meldung "1" *-- "1" MeldungInhalt
  Meldung "1" *-- "0..*" Kommentar
  Meldung --> Status
  Meldung --> Kategorie
  Meldung --> Id
  Meldung ..> MeldungEvent : sammelt
```

#### Der Lebenszyklus einer Meldung (Invarianten)

Die wichtigste Fachregel: Welcher Status darf auf welchen folgen? Diese Regel steht **an genau einer Stelle**, im `enum Status`:

`api/.../meldungsverwaltung/domain/model/meldung/Status.java`
```java
public boolean kannWechselnNach(Status ziel) {
    return switch (this) {
        case EINGEREICHT -> ziel == IN_BEARBEITUNG;
        case IN_BEARBEITUNG -> ziel == EINGEREICHT || ziel == KOMMENTIERT;
        case KOMMENTIERT -> ziel == ERLEDIGT || ziel == ABGELEHNT || ziel == KOMMENTIERT;
        case ERLEDIGT, ABGELEHNT -> false;
    };
}
```
1. `switch (this)` – je nachdem, welcher Status das aktuelle Objekt ist ...
2. Aus `EINGEREICHT` geht es nur nach `IN_BEARBEITUNG` (ein Bearbeiter übernimmt).
3. Aus `IN_BEARBEITUNG` geht es zurück nach `EINGEREICHT` (Zuordnung aufheben) oder weiter nach `KOMMENTIERT`.
4. Aus `KOMMENTIERT` geht es nach `ERLEDIGT`, `ABGELEHNT` oder erneut `KOMMENTIERT` (weiterer Kommentar).
5. `ERLEDIGT` und `ABGELEHNT` sind **Endzustände**: kein Wechsel mehr.

```mermaid
stateDiagram-v2
  [*] --> EINGEREICHT : erstelleMeldung
  EINGEREICHT --> IN_BEARBEITUNG : bearbeiterZuweisen
  IN_BEARBEITUNG --> EINGEREICHT : hebeBearbeiterZuordnungAuf
  IN_BEARBEITUNG --> KOMMENTIERT : kommentieren
  KOMMENTIERT --> KOMMENTIERT : kommentieren
  KOMMENTIERT --> ERLEDIGT : erledigen
  KOMMENTIERT --> ABGELEHNT : ablehnen
  ERLEDIGT --> [*]
  ABGELEHNT --> [*]
```

Benutzt wird die Regel in der privaten Methode `wechsleStatus`:

`api/.../meldungsverwaltung/domain/model/meldung/Meldung.java`
```java
private Status wechsleStatus(Status neuerStatus) {
    if (!this.status.kannWechselnNach(neuerStatus)) {
        throw new IllegalStateException(
                "Statuswechsel von " + this.status + " nach " + neuerStatus + " ist nicht erlaubt.");
    }
    Status alterStatus = this.status;
    this.status = neuerStatus;
    return alterStatus;
}
```
1. Erlaubt der aktuelle Status den Wechsel nicht, wird eine `IllegalStateException` geworfen. Der Controller macht daraus später HTTP 409.
2. Sonst wird der alte Status gemerkt, der neue gesetzt und der **alte zurückgegeben** – den braucht man für das Event `MeldungStatusGeaendert(alterStatus, neuerStatus)`.

Alle öffentlichen Fachmethoden laufen über `wechsleStatus`. Beispiel:

```java
public void erledigen() {
    registriereStatuswechsel(wechsleStatus(Status.ERLEDIGT));
}
```
Erst Status wechseln (und dabei prüfen), dann mit dem alten Status ein Event registrieren.

> Besonderheit `hebeBearbeiterZuordnungAuf()`: Vor der ersten Kommentierung geht der Status zurück auf `EINGEREICHT`. Ist die Meldung schon `KOMMENTIERT`, bleibt der Status, nur `bearbeiterId` wird `null`. Für das Aufheben wird **kein** Domain Event erzeugt (im Service wird hier auch nur `repository.save(meldung)` aufgerufen, nicht `speichereUndVeroeffentliche`).

#### Factory: `erstelle...` und `rekonstruiere`

Alle Aggregate haben einen **privaten** Konstruktor und zwei statische Fabrikmethoden:

| Methode | Wann | Besonderheit |
| :--- | :--- | :--- |
| `Meldung.erstelleMeldung(...)`, `Buerger.erstelleBuerger(...)`, `Bearbeiter.erstelleBearbeiter(...)`, `Stadt.erstelle(...)`, `Benachrichtigung.erstelle(...)` | fachlich **neu anlegen** | neue Id per `Id.neu()`, Startzustand, bei der Meldung das Event `MeldungEingereicht` |
| `...rekonstruiere(...)` | aus der Datenbank **wiederherstellen** | übernimmt Id und Zustand, erzeugt **keine** Events („Laden ist kein fachliches Ereignis“) |

Die `rekonstruiere`-Methoden werden von den Mappern in `infrastructure/persistence` benutzt, z. B. `MeldungMapper.toDomain(...)`.

#### Repository

Ein **Repository** ist wie ein **Aktenschrank**: Man legt ein ganzes Aggregat hinein (`save`) und holt es wieder heraus (`findById`). Wie der Schrank innen organisiert ist (SQL, Tabellen), interessiert die Domain nicht.

Deshalb gibt es zwei Teile:

| Teil | Wo | Beispiel |
| :--- | :--- | :--- |
| **Interface** (der Vertrag) | `domain/repository` | `MeldungRepository` mit `save`, `findById`, `findAll`, `findByMelderId`, `findByStadtId` |
| **Implementierung** (die Technik) | `infrastructure/persistence` | `JpaMeldungRepository` (nutzt intern `SpringDataMeldungRepository`, `MeldungJpaEntity`, `MeldungMapper`) |

`api/.../meldungsverwaltung/domain/repository/MeldungRepository.java`
```java
public interface MeldungRepository {

    void save(Meldung meldung);

    Optional<Meldung> findById(Id id);

    List<Meldung> findAll();

    List<Meldung> findByMelderId(UUID melderId);

    List<Meldung> findByStadtId(UUID stadtId);
}
```
- `findById` liefert ein `Optional<Meldung>`: „vielleicht gibt es die Meldung, vielleicht nicht“ (mehr zu `Optional` in Kapitel 5).
- Das ist ein Beispiel für das **Dependency-Inversion-Prinzip**: Die Domain definiert, *was* sie braucht; die Infrastruktur liefert, *wie* es geht. Darum zeigt der Pfeil von `infrastructure` zur `domain` und nicht umgekehrt. Man nennt das auch **Ports and Adapters**: Das Interface ist der „Port“, die JPA-Klasse der „Adapter“.

Ein Nebeneffekt: In den Unit-Tests kann man statt der Datenbank ein einfaches **Repository im Speicher** einsetzen (`MeldungServiceTest.RepositoryImSpeicher`, siehe Kapitel 7).

#### Domain Service

Ein **Domain Service** enthält Fachlogik, die zu **keinem einzelnen Objekt** gehört. Beispiel: „Zähle alle Meldungen pro Stadt und Status“ betrifft viele Meldungen, nicht eine.

Im Code: `meldungsverwaltung/domain/service/MeldungsAuswertung` – eine `final` Klasse mit nur `static`-Methoden und ohne Zustand. Details in Kapitel 5.

#### Application Service und Commands

Der **Application Service** ist der „Regisseur“ eines Anwendungsfalls. Er enthält selbst **keine Fachregeln**, sondern ruft sie in der richtigen Reihenfolge auf: laden → Fachmethode → speichern → Events veröffentlichen.

Ein **Command** ist ein einfacher Datenbehälter, der einen Anwendungsfall beschreibt („Weise Bearbeiter X der Meldung Y zu“). Die Commands sind `record`s in `application/command`:

| Command | Felder |
| :--- | :--- |
| `ReicheMeldungEinCommand` | `melderId`, `stadtId`, `kategorie`, `betreff`, `text` |
| `WeiseBearbeiterZuCommand` | `meldungId`, `bearbeiterId` |
| `FuegeKommentarHinzuCommand` | `meldungId`, `bearbeiterId`, `betreff`, `text` |
| `AendereMeldungStatusCommand` | `meldungId`, `neuerStatus` |
| `LegeBuergerAnCommand`, `AendereBuergerCommand`, `LegeBearbeiterAnCommand`, `AendereBearbeiterCommand` | Name, E-Mail (und ggf. Abteilung, Stadt) |

Ein typischer Anwendungsfall im Service:

`api/.../meldungsverwaltung/application/service/MeldungService.java`
```java
public Meldung weiseBearbeiterZu(WeiseBearbeiterZuCommand command) {
    Meldung meldung = ladeMeldungBeiId(command.meldungId());
    meldung.bearbeiterZuweisen(command.bearbeiterId());
    speichereUndVeroeffentliche(meldung);
    return meldung;
}
// ...
private Meldung ladeMeldungBeiId(UUID id) {
    return repository.findById(Id.of(id))
            .orElseThrow(() -> new MeldungNichtGefundenException(id));
}
```
1. Meldung laden. Gibt es sie nicht, wirft `orElseThrow` eine `MeldungNichtGefundenException` (→ HTTP 404).
2. Die **Fachmethode** an der Aggregate Root aufrufen. Die Regeln (Status!) prüft die Meldung selbst.
3. Speichern und Events veröffentlichen.
4. Die geänderte Meldung zurückgeben (der Controller macht daraus JSON).

Die Unterscheidung **DTO ↔ Command ↔ Domain-Objekt** ist bewusst: DTOs gehören zur REST-Schicht (mit Swagger- und Validierungs-Annotationen), Commands zur Application-Schicht, Domain-Objekte zur Domain. So hängt keine innere Schicht von einer äußeren ab.

#### Domain Events und Policy

Ein **Domain Event** beschreibt etwas, das **fachlich passiert ist** – deshalb in der Vergangenheitsform: `MeldungEingereicht`, `MeldungStatusGeaendert`, `MeldungKommentiert`. Analogie: eine **Hausmitteilung**, die ein Amt verschickt, ohne zu wissen, wer sie liest.

`api/.../meldungsverwaltung/domain/event/MeldungEvent.java`
```java
public sealed interface MeldungEvent permits MeldungEingereicht, MeldungStatusGeaendert, MeldungKommentiert {

    UUID meldungId();

    UUID melderId();

    String betreff();

    LocalDateTime zeitpunkt();
}
```
1. `sealed interface ... permits ...` – ein „versiegeltes“ Interface: **Nur** diese drei Klassen dürfen es umsetzen. Der Compiler kennt damit alle möglichen Events.
2. Jedes Event hat mindestens: welche Meldung, welcher Bürger, welcher Betreff, wann.

Die Events sind `record`s mit **nur einfachen Werten** (`UUID`, `String`, `LocalDateTime`), z. B.:

`api/.../meldungsverwaltung/domain/event/MeldungStatusGeaendert.java`
```java
public record MeldungStatusGeaendert(UUID meldungId, UUID melderId, String betreff, String alterStatus,
                                     String neuerStatus, LocalDateTime zeitpunkt) implements MeldungEvent {
```
Der Status ist hier ein **String** und nicht das `enum Status`. Warum? Sonst müsste die Benachrichtigung die Klasse `Status` aus der Meldungsverwaltung importieren – die Kontextgrenze wäre verletzt. Der `ArchitekturTest` prüft das (Regel `domainEventsSindEinfacheWerte`).

| Domain Event | Ausgelöst in | Benachrichtigung an den Bürger |
| :--- | :--- | :--- |
| `MeldungEingereicht` | `Meldung.erstelleMeldung(...)` | „Ihre Meldung ist eingegangen“ |
| `MeldungStatusGeaendert` | `bearbeiterZuweisen(...)` (nur bei echtem Statuswechsel), `erledigen()`, `ablehnen()` | „Neuer Status: ...“ |
| `MeldungKommentiert` | `kommentieren(...)` | „Neuer Kommentar zu Ihrer Meldung“ |

Beim Kommentieren wechselt der Status zwar auf `KOMMENTIERT`, es entsteht aber **bewusst nur** `MeldungKommentiert` (kein zusätzliches `MeldungStatusGeaendert`). So bekommt der Bürger für einen Vorgang nicht zwei Nachrichten.

Die **Policy** (Regel „wenn Event X, dann tue Y“) liegt im anderen Kontext:

`api/.../benachrichtigung/application/policy/BenachrichtigungPolicy.java`
```java
@Component
public class BenachrichtigungPolicy {

    private final BenachrichtigungRepository repository;
    // ... Konstruktor

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void beiStatusGeaendert(MeldungStatusGeaendert event) {
        speichere(Benachrichtigung.erstelle(event.melderId(), event.meldungId(),
                BenachrichtigungsArt.STATUS_GEAENDERT,
                NachrichtenVorlagen.statusGeaendert(event.betreff(), event.neuerStatus()),
                event.zeitpunkt()));
    }
```
| Zeile | Bedeutung |
| :--- | :--- |
| `@Component` | Spring erzeugt automatisch ein Objekt dieser Klasse (eine „Bean“). |
| `@TransactionalEventListener` | Spring ruft die Methode auf, wenn ein passendes Event (hier: `MeldungStatusGeaendert`, erkannt am Parametertyp) veröffentlicht wurde – **aber erst nach dem erfolgreichen Commit** der Transaktion (Standardphase `AFTER_COMMIT`). Schlägt das Speichern der Meldung fehl, entsteht keine Benachrichtigung. |
| `@Transactional(propagation = Propagation.REQUIRES_NEW)` | Für das Speichern der Benachrichtigung wird eine **neue, eigene Transaktion** geöffnet (die alte ist ja schon abgeschlossen). |
| `Benachrichtigung.erstelle(...)` | Factory der Benachrichtigung: Empfänger = Bürger, Bezug = Meldung, Art, Nachricht, Zeitpunkt. |
| `NachrichtenVorlagen.statusGeaendert(...)` | Baut Betreff und Text, z. B. „Neuer Status: in Bearbeitung“. |
| `speichere(...)` | Ruft `repository.save(...)` auf. |

Die Methoden sind `void`: Laut Kommentar in der Klasse würde Spring einen Rückgabewert sonst als neues Event veröffentlichen. Und: In der Policy steht **keine einzige Log-Zeile** – das macht der AOP-Aspekt (Kapitel 4).

Ganzer Ablauf am Beispiel „Bearbeiter übernimmt eine Meldung“:

```mermaid
sequenceDiagram
  participant C as MeldungController
  participant S as MeldungService
  participant M as Meldung
  participant SP as Spring Events
  participant P as BenachrichtigungPolicy
  participant R as BenachrichtigungRepository
  C->>S: weiseBearbeiterZu(command)
  S->>M: bearbeiterZuweisen(bearbeiterId)
  M-->>M: Status EINGEREICHT nach IN_BEARBEITUNG
  M-->>M: Event MeldungStatusGeaendert merken
  S->>S: repository.save(meldung)
  S->>SP: publishEvent(event)
  Note over S,SP: Commit der Transaktion
  SP-)P: beiStatusGeaendert(event)
  P->>R: save(Benachrichtigung)
```

#### Die Benachrichtigung als eigenes Aggregat

```mermaid
classDiagram
  class Benachrichtigung {
    <<AggregateRoot>>
    -Id id
    -UUID empfaengerId
    -UUID meldungId
    -BenachrichtigungsArt art
    -Nachricht nachricht
    -LocalDateTime erstelltAm
    -boolean gelesen
    +erstelle(...)$ Benachrichtigung
    +rekonstruiere(...)$ Benachrichtigung
    +markiereAlsGelesen() void
    +istGelesen() boolean
  }
  class Nachricht {
    <<ValueObject>>
    betreff
    text
  }
  class BenachrichtigungsArt {
    <<enumeration>>
    MELDUNG_EINGEREICHT
    STATUS_GEAENDERT
    KOMMENTAR_HINZUGEFUEGT
  }
  class NachrichtenVorlagen {
    +eingereicht(meldungBetreff)$ Nachricht
    +statusGeaendert(meldungBetreff, neuerStatus)$ Nachricht
    +kommentiert(meldungBetreff, kommentarBetreff)$ Nachricht
  }
  class BenachrichtigungPolicy {
    +beiMeldungEingereicht(event) void
    +beiStatusGeaendert(event) void
    +beiKommentarHinzugefuegt(event) void
  }
  Benachrichtigung *-- Nachricht
  Benachrichtigung --> BenachrichtigungsArt
  NachrichtenVorlagen ..> Nachricht : erzeugt
  BenachrichtigungPolicy ..> Benachrichtigung : erstellt
  BenachrichtigungPolicy ..> NachrichtenVorlagen : nutzt
```

- Neue Benachrichtigungen sind **ungelesen** (`gelesen = false` in `erstelle`). `markiereAlsGelesen()` setzt `gelesen = true`; mehrfaches Markieren ändert nichts.
- `toString()` lässt den Nachrichtentext absichtlich weg, damit beim Logging keine Inhalte in Logdateien landen.
- `NachrichtenVorlagen.statusText(...)` übersetzt technische Statusnamen wie `"IN_BEARBEITUNG"` in lesbaren Text („in Bearbeitung“).
- Der `BenachrichtigungService` bietet nur Abfragen (`benachrichtigungenFuer`, `anzahlUngelesen`) und `markiereAlsGelesen`. **Angelegt** werden Benachrichtigungen ausschließlich von der Policy.

#### Nutzerverwaltung: Bürger, Bearbeiter, Login

```mermaid
classDiagram
  class Buerger {
    <<AggregateRoot>>
    -Id id
    -Vorname vorname
    -Nachname nachname
    -Email email
    +erstelleBuerger(nachname, vorname, email)$ Buerger
    +aendereName(vorname, nachname) void
    +aendereEmail(email) void
  }
  class Bearbeiter {
    <<AggregateRoot>>
    -Id id
    -Vorname vorname
    -Nachname nachname
    -Email email
    -Abteilung abteilung
    -UUID stadtId
    +erstelleBearbeiter(nachname, vorname, email, abteilung, stadtId)$ Bearbeiter
    +aendereName(vorname, nachname) void
    +aendereEmail(email) void
    +wechsleAbteilung(abteilung) void
  }
  class Email {
    <<ValueObject>>
    value
  }
  class Vorname {
    <<ValueObject>>
    value
  }
  class Nachname {
    <<ValueObject>>
    value
  }
  class Abteilung {
    <<ValueObject>>
    name
  }
  Buerger *-- Vorname
  Buerger *-- Nachname
  Buerger *-- Email
  Bearbeiter *-- Vorname
  Bearbeiter *-- Nachname
  Bearbeiter *-- Email
  Bearbeiter *-- Abteilung
```

Eine Regel betrifft **mehrere** Bürger: „Eine E-Mail darf nur einmal vergeben sein.“ Das kann ein einzelner `Buerger` nicht prüfen – er kennt die anderen nicht. Deshalb prüft das der **Application Service** mit Hilfe des Repositorys:

`api/.../nutzerverwaltung/application/service/BuergerService.java`
```java
public Buerger legeBuergerAn(LegeBuergerAnCommand command) {
    Email email = Email.of(command.email());
    if (repository.existsByEmail(email)) {
        throw new EmailBereitsVergebenException(email);
    }
    Buerger buerger = Buerger.erstelleBuerger(
            command.nachname(),
            command.vorname(),
            email.value());
    repository.save(buerger);
    return buerger;
}
```
1. Aus dem Text wird ein `Email`-Value-Object (prüft das Format).
2. Gibt es die E-Mail schon, wird `EmailBereitsVergebenException` geworfen (das Frontend zeigt dann „Diese E-Mail-Adresse ist bereits vergeben.“ bei HTTP 409).
3. Sonst wird der Bürger über die Factory erzeugt und gespeichert.

Der **Login** ist bewusst einfach (es gibt **kein Passwort**, nur die E-Mail wird geprüft):

`api/.../nutzerverwaltung/application/service/NutzerLoginService.java`
```java
public Optional<NutzerIdentitaet> findeNutzerMitEmail(String email) {
    Email nutzerEmail = Email.of(email);
    Optional<NutzerIdentitaet> buerger = buergerRepository.findByEmail(nutzerEmail)
            .map(nutzer -> new NutzerIdentitaet(nutzer.getId().value(), NutzerRolle.BUERGER, null));
    return buerger.or(() -> bearbeiterRepository.findByEmail(nutzerEmail)
            .map(nutzer -> new NutzerIdentitaet(nutzer.getId().value(), NutzerRolle.BEARBEITER,
                    nutzer.getStadtId())));
}
```
1. E-Mail als Value Object bilden.
2. Zuerst bei den Bürgern suchen. Wird einer gefunden, macht `.map(...)` daraus eine `NutzerIdentitaet` mit Rolle `BUERGER` und ohne Stadt.
3. `.or(() -> ...)` – **nur wenn** kein Bürger gefunden wurde, wird bei den Bearbeitern gesucht. Ein Bearbeiter bekommt Rolle `BEARBEITER` und seine `stadtId`.
4. Ergebnis: ein `Optional` – leer, wenn niemand die E-Mail hat. Der `LoginController` macht daraus 200 oder 404.

#### Stadtverwaltung

Der kleinste Kontext. `Stadt` ist eine Entity mit `Id` und `name`. Der `StadtService` hat nur `alleStaedte()`, der `StadtController` bietet `GET /api/staedte`. Im Profil `dev` legt `StadtTestdaten` drei Städte mit festen Ids an: Brandenburg an der Havel (`...0001`), Potsdam (`...0002`) und Rathenow (`...0003`).

### Die Paketstruktur im Überblick

```text
api/src/main/java/de/vfh/mim/cityfeedback_api/
├── CityfeedbackApiApplication.java     Startklasse (@SpringBootApplication)
├── config/                             OpenApiConfig, StartInfoLogger
├── shared/                             Id (Shared Kernel)
├── meldungsverwaltung/                 Core Domain
│   ├── domain/
│   │   ├── model/meldung/              Meldung, MeldungInhalt, Kommentar, Status, Kategorie,
│   │   │                               MeldungsKriterium, MeldungsStatistik
│   │   ├── event/                      MeldungEvent, MeldungEingereicht, MeldungStatusGeaendert, MeldungKommentiert
│   │   ├── service/                    MeldungsAuswertung (Domain Service)
│   │   └── repository/                 MeldungRepository (Interface)
│   ├── application/                    command/, exception/, service/MeldungService
│   ├── infrastructure/                 persistence/ (JPA), testdaten/
│   └── interfaces/rest/                MeldungController, MeldungExceptionHandler, dto/
├── benachrichtigung/                   Supporting Subdomain
│   ├── domain/                         Benachrichtigung, Nachricht, NachrichtenVorlagen, BenachrichtigungsArt, Repository
│   ├── application/                    policy/BenachrichtigungPolicy, service/BenachrichtigungService, exception/
│   ├── infrastructure/                 logging/BenachrichtigungLoggingAspect (AOP), persistence/
│   └── interfaces/rest/                BenachrichtigungController, ExceptionHandler, dto/
├── nutzerverwaltung/                   Generic Subdomain
│   ├── domain/                         model/buerger, model/bearbeiter, model/shared (Email, Vorname, Nachname), repository/
│   ├── application/                    command/, exception/, model/ (NutzerIdentitaet, NutzerRolle), service/
│   ├── infrastructure/                 persistence/, testdaten/
│   └── interfaces/rest/                BuergerController, BearbeiterController, LoginController, NutzerverwaltungExceptionHandler, dto/
└── stadtverwaltung/                    Generic Subdomain
    ├── domain/                         model/stadt/Stadt, repository/StadtRepository
    ├── application/service/            StadtService
    ├── infrastructure/                 persistence/, testdaten/
    └── interfaces/rest/                StadtController, dto/
```

### Warum das alles? (Vorteile von DDD hier im Projekt)

- **Verständlich:** Der Code spricht die Sprache der Fachleute. `meldung.erledigen()` versteht auch jemand ohne Java-Kenntnis.
- **Regeln an einer Stelle:** Statusübergänge stehen nur in `Status.kannWechselnNach`, E-Mail-Regeln nur in `Email`.
- **Testbar:** Die Domain braucht weder Spring noch Datenbank. Domain-Tests laufen in Millisekunden.
- **Änderbar:** Kontexte sind lose gekoppelt. Die Datenbank könnte man austauschen, ohne die Domain anzufassen.
- **Abgesichert:** Der `ArchitekturTest` schlägt fehl, wenn jemand die Regeln verletzt.

---

## 4. Aspektorientierte Programmierung (AOP)

### Das Problem: übergreifende Aufgaben

Manche Aufgaben braucht man **überall**, sie gehören aber fachlich **nirgendwo** hin. Beispiele: Protokollieren (Logging), Zeitmessung, Transaktionen, Sicherheitsprüfungen. Man nennt sie **übergreifende Aufgaben** (englisch *Cross-Cutting Concerns*).

Ohne AOP sähe jede Methode der `BenachrichtigungPolicy` ungefähr so aus (gedachtes Beispiel, **nicht** im Code):

```java
// So würde es OHNE Aspekt aussehen - nur zur Veranschaulichung
public void beiStatusGeaendert(MeldungStatusGeaendert event) {
    LOG.info("Aufruf: ...");
    long start = System.nanoTime();
    try {
        // ... eigentliche Fachlogik (2 Zeilen) ...
    } catch (Exception e) {
        LOG.error("Fehler ...", e);
        throw e;
    }
    LOG.info("Dauer: ...");
}
```
Die zwei Zeilen Fachlogik gehen im Logging-Code unter. Und bei jeder neuen Methode muss man daran denken, alles zu kopieren.

### Analogie: Die Pförtnerloge

Stell dir ein Amtsgebäude vor. Jeder Besucher muss an der **Pförtnerloge** vorbei. Der Pförtner schreibt ins Besucherbuch, wer wann kommt und wann geht. Die Sachbearbeiter in den Büros müssen sich darum nicht kümmern – sie machen nur ihre Facharbeit.

| Pförtnerloge | AOP-Begriff | Im Projekt |
| :--- | :--- | :--- |
| Der Pförtner mit seinem Besucherbuch | **Aspekt** | `BenachrichtigungLoggingAspect` |
| Jede Tür, an der man vorbeikommen kann | **Join Point** | jeder Methodenaufruf an einer Spring-Bean |
| Die Anweisung „Kontrolliere alle Besucher für Etage 2“ | **Pointcut** | `within(...benachrichtigung.application..*)` |
| Was der Pförtner tut (eintragen, Zeit notieren) | **Advice** | `@Before`, `@AfterReturning`, `@AfterThrowing`, `@Around` |
| Die Loge wird beim Eingang „eingebaut“ | **Weaving** | Spring erzeugt zur Laufzeit einen **Proxy** um die Bean |

### So funktioniert Spring AOP technisch: der Proxy

```mermaid
flowchart LR
  Aufrufer["Aufrufer, z. B. Spring Events oder BenachrichtigungController"]
  subgraph Proxy["Proxy (von Spring erzeugt)"]
    Vor["Advices davor: @Before, Start von @Around"]
    Nach["Advices danach: @AfterReturning, @AfterThrowing, Ende von @Around"]
  end
  Ziel["Echte Bean: BenachrichtigungPolicy oder BenachrichtigungService"]
  Aufrufer --> Vor --> Ziel --> Nach --> Aufrufer
```

Wenn Spring beim Start sieht, dass ein Pointcut auf eine Bean passt, legt es **eine Hülle (Proxy)** um diese Bean. Alle anderen bekommen statt der echten Bean den Proxy. Ruft jemand eine Methode auf, läuft der Aufruf **zuerst durch den Proxy**, der die Advices ausführt, und dann zur echten Methode.

> Übrigens: `@Transactional` funktioniert **genauso** über einen Proxy. Transaktionen sind also bereits AOP – nur von Spring fertig mitgeliefert.

Eingebunden ist AOP über die Abhängigkeit `spring-boot-starter-aspectj` in `api/pom.xml`.

### Der Logging-Aspekt Zeile für Zeile

Datei: `api/.../benachrichtigung/infrastructure/logging/BenachrichtigungLoggingAspect.java`

Er liegt in der **Infrastruktur**-Schicht, weil Logging Technik ist und keine Fachlogik.

**Teil 1: Klassenkopf**

```java
@Aspect
@Component
public class BenachrichtigungLoggingAspect {

    /** Ab dieser Dauer wird die Verarbeitung eines Ereignisses als Warnung protokolliert. */
    static final long LANGSAM_AB_MILLIS = 500;

    private static final Logger LOG = LoggerFactory.getLogger(BenachrichtigungLoggingAspect.class);
```
1. `@Aspect` – „Diese Klasse ist ein Aspekt.“ Sie enthält Pointcuts und Advices.
2. `@Component` – Spring soll ein Objekt davon erzeugen und verwalten. Ohne das würde der Aspekt nie aktiv.
3. `LANGSAM_AB_MILLIS = 500` – Grenzwert: Dauert die Verarbeitung eines Events 500 ms oder länger, gibt es eine Warnung.
4. `LOG` – der Logger (SLF4J), mit dem Meldungen ins Log geschrieben werden.

**Teil 2: Die Pointcuts („WO soll eingegriffen werden?“)**

```java
@Pointcut("within(de.vfh.mim.cityfeedback_api.benachrichtigung.application..*)")
public void anwendungsschicht() {
    // Pointcut-Signatur, kein Code
}

@Pointcut("execution(* de.vfh.mim.cityfeedback_api.benachrichtigung.application.policy.*.*(..))")
public void ereignisVerarbeitung() {
    // Pointcut-Signatur, kein Code
}

@Pointcut("anwendungsschicht() && !ereignisVerarbeitung()")
public void abfragen() {
    // Pointcut-Signatur, kein Code
}
```
| Pointcut | Ausdruck erklärt | Trifft |
| :--- | :--- | :--- |
| `anwendungsschicht()` | `within(paket..*)` = alle Methoden aller Klassen **in** diesem Paket und seinen Unterpaketen (`..`) | `BenachrichtigungPolicy` und `BenachrichtigungService` |
| `ereignisVerarbeitung()` | `execution(* paket.policy.*.*(..))`: `*` = beliebiger Rückgabetyp, `policy.*` = jede Klasse im Paket `policy`, `.*` = jede Methode, `(..)` = beliebige Parameter | nur die Methoden der `BenachrichtigungPolicy` |
| `abfragen()` | Kombination: Anwendungsschicht **und nicht** Ereignisverarbeitung | nur der `BenachrichtigungService` |

Die Methoden selbst sind leer. Sie sind nur **Namen**, damit man die Ausdrücke wiederverwenden kann.

**Teil 3: `@Before` – vor dem Aufruf**

```java
@Before("anwendungsschicht()")
public void protokolliereAufruf(JoinPoint joinPoint) {
    LOG.info("Aufruf: {}({})", methode(joinPoint), argumente(joinPoint));
}
```
1. `@Before("anwendungsschicht()")` – läuft **vor** jeder Methode, die der Pointcut trifft.
2. `JoinPoint joinPoint` – Infos über den aktuellen Aufruf: welche Methode, welche Argumente.
3. `LOG.info("Aufruf: {}({})", ...)` – schreibt z. B. `Aufruf: BenachrichtigungPolicy.beiStatusGeaendert(MeldungStatusGeaendert[...])`. Die `{}` werden durch die folgenden Werte ersetzt.

**Teil 4: `@AfterReturning` – nach erfolgreichem Aufruf**

```java
@AfterReturning(pointcut = "abfragen()", returning = "ergebnis")
public void protokolliereErgebnis(JoinPoint joinPoint, Object ergebnis) {
    LOG.info("Erfolgreich: {} -> {}", methode(joinPoint), beschreibe(ergebnis));
}
```
1. Läuft nur, wenn die Methode **ohne Fehler** zurückkehrt, und nur für `abfragen()` (also den Service).
2. `returning = "ergebnis"` – der Rückgabewert der Methode landet im Parameter `ergebnis`.
3. `beschreibe(ergebnis)` – Listen werden nur mit ihrer Größe geloggt („3 Einträge“), damit das Log lesbar bleibt.

**Teil 5: `@AfterThrowing` – wenn ein Fehler fliegt**

```java
@AfterThrowing(pointcut = "anwendungsschicht()", throwing = "fehler")
public void protokolliereFehler(JoinPoint joinPoint, Throwable fehler) {
    if (fehler instanceof BenachrichtigungNichtGefundenException || fehler instanceof IllegalArgumentException) {
        LOG.warn("Abgelehnt: {} -> {}", methode(joinPoint), fehler.getMessage());
    } else {
        LOG.error("Fehler in {}: {}", methode(joinPoint), fehler.getMessage(), fehler);
    }
}
```
1. Läuft, wenn die Methode eine Exception wirft. `throwing = "fehler"` übergibt sie.
2. **Erwartbare fachliche Fehler** („nicht gefunden“, ungültige Eingabe) → nur `WARN` mit Text.
3. **Alles andere** (unerwartete technische Fehler) → `ERROR` **mit Stacktrace** (das letzte Argument `fehler`).
4. Wichtig: Der Advice **verschluckt** den Fehler nicht. Die Exception fliegt danach weiter zum Aufrufer.

**Teil 6: `@Around` – um den Aufruf herum (Zeitmessung)**

```java
@Around("ereignisVerarbeitung()")
public Object messeEreignisVerarbeitung(ProceedingJoinPoint joinPoint) throws Throwable {
    long start = System.nanoTime();
    Object ergebnis = joinPoint.proceed();
    long dauerMillis = (System.nanoTime() - start) / 1_000_000;

    String ereignis = joinPoint.getArgs().length > 0 ? joinPoint.getArgs()[0].getClass().getSimpleName() : "-";
    if (dauerMillis >= LANGSAM_AB_MILLIS) {
        LOG.warn("Langsam: Ereignis {} in {} verarbeitet in {} ms", ereignis, methode(joinPoint), dauerMillis);
    } else {
        LOG.info("Benachrichtigung erstellt: Ereignis {} verarbeitet in {} ms", ereignis, dauerMillis);
    }
    return ergebnis;
}
```
| Zeile | Bedeutung |
| :--- | :--- |
| `@Around("ereignisVerarbeitung()")` | Umschließt jede Methode der Policy. |
| `ProceedingJoinPoint joinPoint` | Wie `JoinPoint`, aber mit `proceed()`, um die echte Methode aufzurufen. |
| `long start = System.nanoTime();` | Startzeit merken (in Nanosekunden). |
| `Object ergebnis = joinPoint.proceed();` | **Jetzt** wird die echte Methode ausgeführt. Ohne diese Zeile würde die Policy nie laufen! |
| `dauerMillis = (... - start) / 1_000_000` | Dauer in Millisekunden umrechnen. `1_000_000` ist eine Million (Unterstriche nur zur Lesbarkeit). |
| `String ereignis = ...` | Klassenname des ersten Arguments, also des Events, z. B. `MeldungStatusGeaendert`. Gibt es keins: `"-"`. Das `? :` ist ein Kurz-If (ternärer Operator). |
| `if (dauerMillis >= LANGSAM_AB_MILLIS)` | Langsam → `WARN`, sonst → `INFO` „Benachrichtigung erstellt ...“. |
| `return ergebnis;` | Ergebnis an den Aufrufer weitergeben. |

**Teil 7: Hilfsmethoden**

```java
private static String methode(JoinPoint joinPoint) {
    return joinPoint.getSignature().getDeclaringType().getSimpleName() + "." + joinPoint.getSignature().getName();
}

private static String argumente(JoinPoint joinPoint) {
    return Arrays.stream(joinPoint.getArgs())
            .map(String::valueOf)
            .collect(Collectors.joining(", "));
}

static String beschreibe(Object ergebnis) {
    if (ergebnis instanceof Collection<?> liste) {
        return liste.size() + " Einträge";
    }
    return String.valueOf(ergebnis);
}
```
1. `methode(...)` baut „Klassenname.Methodenname“, z. B. `BenachrichtigungService.markiereAlsGelesen`.
2. `argumente(...)` wandelt alle Argumente mit einem **Stream** in Text um und verbindet sie mit Komma (funktionaler Stil, Kapitel 5).
3. `beschreibe(...)` – ist das Ergebnis eine Sammlung (Liste), wird nur die Anzahl ausgegeben; sonst der Text des Objekts. Da `Benachrichtigung.toString()` den Nachrichtentext weglässt, landen keine Inhalte im Log.

### Beispiel-Log beim Zuweisen eines Bearbeiters

(aus der README, Übung 6)
```text
INFO  BenachrichtigungLoggingAspect : Aufruf: BenachrichtigungPolicy.beiStatusGeaendert(MeldungStatusGeaendert[meldungId=…, alterStatus=EINGEREICHT, neuerStatus=IN_BEARBEITUNG, …])
INFO  BenachrichtigungLoggingAspect : Benachrichtigung erstellt: Ereignis MeldungStatusGeaendert verarbeitet in 4 ms
```

### Welcher Advice greift wo?

| Advice | Pointcut | Policy-Methoden | Service-Methoden |
| :--- | :--- | :--- | :--- |
| `@Before` | `anwendungsschicht()` | ja | ja |
| `@AfterReturning` | `abfragen()` | nein | ja |
| `@AfterThrowing` | `anwendungsschicht()` | ja | ja |
| `@Around` | `ereignisVerarbeitung()` | ja | nein |

### Warum AOP hier sinnvoll ist

- **Trennung der Belange:** Policy und Service enthalten keine einzige Log-Zeile. Man sieht nur Fachlogik.
- **Keine Wiederholung:** Das Muster steht einmal im Aspekt statt in jeder Methode.
- **Nicht vergessbar:** Eine neue Methode im Paket `benachrichtigung.application` wird automatisch mitgeloggt.
- **Leicht abschaltbar oder änderbar:** Will man anders loggen, ändert man nur eine Klasse.

Grenzen von Spring AOP (gut für Rückfragen): Es greift nur bei **Methodenaufrufen an Spring-Beans** und nur, wenn der Aufruf **von außen durch den Proxy** kommt. Ruft eine Methode eine andere Methode **derselben** Klasse auf (z. B. `speichere(...)` in der Policy), läuft das nicht durch den Proxy und wird nicht extra geloggt.

### Weitere übergreifende Aufgaben im Projekt (aus der AOP-Analyse in der README)

| Belang | Umsetzung |
| :--- | :--- |
| Logging, Zeitmessung | eigener Aspekt `BenachrichtigungLoggingAspect` |
| Transaktionen | `@Transactional` (Spring-AOP-Proxy) |
| Fehler in HTTP-Antworten übersetzen | `@RestControllerAdvice` je Kontext (aspektähnlich, aber ein Spring-MVC-Mechanismus) |
| Eingabeprüfung | Bean Validation mit `@Valid` an den DTOs |
| Sicherheitsprüfungen | noch nicht umgesetzt (es gibt keine echte Anmeldung) – möglicher späterer Aspekt |

---

## 5. Funktionale Programmierung

### Die Idee

**Imperativ** (klassisch) sagt man dem Computer Schritt für Schritt, **wie** er etwas tun soll: „Nimm eine leere Liste. Geh jede Meldung durch. Wenn sie offen ist, leg sie in die Liste.“

**Funktional/deklarativ** beschreibt man, **was** man haben will: „Gib mir alle Meldungen, die offen sind.“

### Analogie: Das Fließband

Ein **Stream** ist wie ein **Fließband in einer Sortieranlage**. Die Pakete (Daten) laufen nacheinander durch Stationen:

1. **Quelle**: Pakete kommen aufs Band (`liste.stream()`).
2. **Filter**: Ein Arbeiter wirft alle Pakete raus, die nicht passen (`filter`).
3. **Umpacken**: Ein Arbeiter packt jedes Paket um (`map`).
4. **Am Ende**: Alles wird eingesammelt, gezählt oder sortiert (`collect`, `count`, `reduce`).

Jeder Arbeiter bekommt eine **kleine Anweisung** (eine Funktion), z. B. „nur offene Meldungen“. Diese Anweisung ist ein **Lambda**.

### Grundbegriffe mit Beispielen aus dem Code

| Begriff | Erklärung | Beispiel im Projekt |
| :--- | :--- | :--- |
| **Lambda** | Eine namenlose Mini-Funktion: `parameter -> ergebnis` | `meldung -> true` in `MeldungsKriterium.alle()` |
| **Methodenreferenz** | Kurzform für ein Lambda, das nur eine vorhandene Methode aufruft: `Klasse::methode` | `Meldung::istOffen` statt `m -> m.istOffen()` |
| **Funktionales Interface** | Interface mit genau **einer** abstrakten Methode; jedes Lambda passt hinein | `@FunctionalInterface MeldungsKriterium` |
| **Stream** | Fließband für Daten | `repository.findAll().stream()` |
| **`filter`** | Behält nur Elemente, für die die Funktion `true` liefert | `.filter(Meldung::istOffen)` |
| **`map`** | Wandelt jedes Element in etwas anderes um | `.map(MeldungAusgabeDto::von)` |
| **`flatMap`** | Wie `map`, aber jedes Element wird zu **mehreren** (oder keinem); das Ergebnis wird „flachgeklopft“ | `.flatMap(proStatus -> proStatus.values().stream())` |
| **`collect`** | Sammelt das Ergebnis ein (Liste, Map ...) | `.collect(Collectors.toList())` |
| **`groupingBy`** | Sortiert in Gruppen (wie Fächer im Postamt) | `Collectors.groupingBy(Meldung::getStadtId, ...)` |
| **`reduce`** | Faltet alle Elemente zu **einem** Wert zusammen | `.reduce(0L, Long::sum)` |
| **`Optional`** | Eine Schachtel, die **einen oder keinen** Wert enthält – statt `null` | `Optional<Kategorie> haeufigsteKategorie` |
| **Reine Funktion** | Gleiche Eingabe → gleiche Ausgabe, keine Nebenwirkungen | die Methoden in `MeldungsAuswertung` |
| **Unveränderlichkeit** | Objekte werden nicht verändert, sondern neu erzeugt | `record`s, `Map.copyOf(...)`, `List.copyOf(...)` |

### `Optional` – die Schachtel, die leer sein kann

`null` ist gefährlich: Vergisst man die Prüfung, stürzt das Programm mit einer `NullPointerException` ab. `Optional` macht „vielleicht kein Wert“ **im Typ sichtbar**.

| Methode | Bedeutung |
| :--- | :--- |
| `Optional.of(x)` | Schachtel mit `x` (x darf nicht `null` sein) |
| `Optional.ofNullable(x)` | Schachtel mit `x`, oder leere Schachtel, wenn `x` `null` ist |
| `Optional.empty()` | leere Schachtel |
| `.map(f)` | Wenn etwas drin ist: `f` darauf anwenden; sonst leer bleiben |
| `.filter(bedingung)` | Inhalt behalten, wenn die Bedingung stimmt; sonst leer |
| `.or(() -> anderes)` | Wenn leer: ein anderes `Optional` probieren |
| `.orElse(wert)` / `.orElseGet(() -> wert)` | Inhalt oder Ersatzwert |
| `.orElseThrow(() -> fehler)` | Inhalt oder Fehler werfen |
| `.ifPresent(aktion)` | Aktion nur ausführen, wenn etwas drin ist |
| `.isPresent()` | Ist etwas drin? |
| `.stream()` | Stream mit 0 oder 1 Element |

### Übung 7 – Bereich 1: Offene Meldungen filtern

**Vorher (imperativ, aus der README):**
```java
List<Meldung> offene = new ArrayList<>();
for (Meldung m : repository.findAll()) {
    if (m.getStatus() != Status.ERLEDIGT && m.getStatus() != Status.ABGELEHNT) {
        offene.add(m);
    }
}
```

**Nachher (funktional, echter Code):**

`api/.../meldungsverwaltung/domain/model/meldung/Status.java`
```java
public boolean istAbgeschlossen() {
    return this == ERLEDIGT || this == ABGELEHNT;
}
```

`api/.../meldungsverwaltung/domain/model/meldung/Meldung.java`
```java
public boolean istOffen() {
    return !this.status.istAbgeschlossen();
}
```

`api/.../meldungsverwaltung/application/service/MeldungService.java`
```java
@Transactional(readOnly = true)
public List<Meldung> alleOffenenMeldungen() {
    return repository.findAll()
            .stream()
            .filter(Meldung::istOffen)
            .collect(Collectors.toList());
}
```
1. `istAbgeschlossen()` – die Fachregel „abgeschlossen = erledigt oder abgelehnt“ steht **einmal** im `enum`.
2. `istOffen()` – die Meldung fragt ihren Status: offen = **nicht** abgeschlossen.
3. `repository.findAll()` – alle Meldungen laden.
4. `.stream()` – aufs Fließband legen.
5. `.filter(Meldung::istOffen)` – nur offene durchlassen. `Meldung::istOffen` ist die Methodenreferenz für `m -> m.istOffen()`.
6. `.collect(Collectors.toList())` – in eine neue Liste einsammeln.

**Verbesserung:** liest sich wie ein Satz, keine veränderliche Hilfsliste, die Regel ist wiederverwendbar (z. B. in `MeldungsKriterium.offen()`). Getestet in `MeldungServiceTest`.

> Hinweis: `alleOffenenMeldungen()` wird aktuell nur in Tests aufgerufen; kein Controller bietet dafür einen eigenen Endpunkt an. Die Regel `istOffen` wird aber über `MeldungsKriterium.offen()` im Statistik-Endpunkt (`nurOffene=true`) genutzt.

### Übung 7 – Bereich 2: Auswertung pro Stadt und Status

Hier kommen drei Bausteine zusammen:

| Klasse | Schicht | Aufgabe |
| :--- | :--- | :--- |
| `MeldungsKriterium` | `domain.model.meldung` | eigenes funktionales Interface: ein Filter `Meldung -> boolean`, kombinierbar |
| `MeldungsAuswertung` | `domain.service` | Domain Service mit reinen Stream-Funktionen |
| `MeldungsStatistik` | `domain.model.meldung` | Value Object (record) für das Ergebnis |
| `MeldungService.erstelleStatistik` | `application.service` | baut das Kriterium aus optionalen Parametern und ruft die Auswertung auf |

#### Baustein 1: `MeldungsKriterium` – ein eigenes funktionales Interface

`api/.../meldungsverwaltung/domain/model/meldung/MeldungsKriterium.java`
```java
@FunctionalInterface
public interface MeldungsKriterium {

    boolean erfuelltVon(Meldung meldung);

    default MeldungsKriterium und(MeldungsKriterium anderes) {
        Objects.requireNonNull(anderes, "Kriterium darf nicht null sein.");
        return meldung -> erfuelltVon(meldung) && anderes.erfuelltVon(meldung);
    }

    default MeldungsKriterium oder(MeldungsKriterium anderes) {
        Objects.requireNonNull(anderes, "Kriterium darf nicht null sein.");
        return meldung -> erfuelltVon(meldung) || anderes.erfuelltVon(meldung);
    }

    default MeldungsKriterium nicht() {
        return meldung -> !erfuelltVon(meldung);
    }

    static MeldungsKriterium alle() {
        return meldung -> true;
    }

    static MeldungsKriterium inStadt(UUID stadtId) {
        Objects.requireNonNull(stadtId, "StadtId darf nicht null sein.");
        return meldung -> stadtId.equals(meldung.getStadtId());
    }

    static MeldungsKriterium mitKategorie(Kategorie kategorie) {
        Objects.requireNonNull(kategorie, "Kategorie darf nicht null sein.");
        return meldung -> meldung.getKategorie() == kategorie;
    }

    static MeldungsKriterium mitStatus(Status erster, Status... weitere) {
        EnumSet<Status> erlaubt = EnumSet.of(erster, weitere);
        return meldung -> erlaubt.contains(meldung.getStatus());
    }

    static MeldungsKriterium offen() {
        return Meldung::istOffen;
    }
}
```
| Teil | Erklärung |
| :--- | :--- |
| `@FunctionalInterface` | Der Compiler prüft: Es gibt genau **eine** abstrakte Methode. Damit kann jedes passende Lambda ein `MeldungsKriterium` sein. |
| `boolean erfuelltVon(Meldung meldung);` | Die eine Methode: „Erfüllt diese Meldung das Kriterium?“ |
| `default ... und(...)` | Eine **Default-Methode** hat schon eine Umsetzung. Sie gibt ein **neues** Kriterium zurück (ein Lambda), das beide Kriterien prüft. Das ist eine **Funktion, die Funktionen kombiniert** (höhere Ordnung). |
| `oder(...)`, `nicht()` | Genauso: mindestens eins erfüllt bzw. umgekehrt. |
| `static ... alle()` | Kriterium, das **immer** `true` liefert. Das **neutrale Element** für `und` (wie die 0 beim Addieren: `x und alle()` = `x`). |
| `inStadt(stadtId)` | Lambda, das die Stadt der Meldung vergleicht. `stadtId` wird im Lambda „eingefangen“ (Closure). |
| `mitKategorie(kategorie)` | Lambda, das die Kategorie vergleicht. |
| `mitStatus(erster, weitere...)` | `Status...` = beliebig viele weitere. `EnumSet` ist eine sehr schnelle Menge für Enum-Werte. |
| `offen()` | Methodenreferenz auf `Meldung::istOffen` aus Bereich 1. |

Warum ein eigenes Interface statt `java.util.function.Predicate<Meldung>`? Laut Javadoc: Es trägt einen **fachlichen Namen** und bündelt die gängigen Kriterien als Fabrikmethoden. Benutzung liest sich wie Fachsprache:

```java
MeldungsKriterium.inStadt(STADT_A).und(MeldungsKriterium.mitKategorie(Kategorie.VERKEHR))
```
(aus `MeldungsKriteriumTest`)

#### Baustein 2: `MeldungsAuswertung` – der Domain Service

`api/.../meldungsverwaltung/domain/service/MeldungsAuswertung.java`

**Gruppierung:**
```java
public static Map<UUID, Map<Status, Long>> anzahlProStadtUndStatus(
        Collection<Meldung> meldungen, MeldungsKriterium kriterium) {
    return meldungen.stream()
            .filter(kriterium::erfuelltVon)
            .collect(Collectors.groupingBy(
                    Meldung::getStadtId,
                    Collectors.groupingBy(
                            Meldung::getStatus,
                            () -> new EnumMap<>(Status.class),
                            Collectors.counting())));
}
```
1. Rückgabetyp `Map<UUID, Map<Status, Long>>`: Stadt-Id → (Status → Anzahl). Eine **Map in einer Map**.
2. `meldungen.stream()` – aufs Fließband.
3. `.filter(kriterium::erfuelltVon)` – **zuerst** filtern (spart Arbeit). `kriterium::erfuelltVon` ist eine Methodenreferenz auf ein Objekt.
4. Äußeres `groupingBy(Meldung::getStadtId, ...)` – sortiert die Meldungen in „Fächer“ pro Stadt.
5. Inneres `groupingBy(Meldung::getStatus, ...)` – innerhalb jeder Stadt nochmal Fächer pro Status.
6. `() -> new EnumMap<>(Status.class)` – die innere Map ist eine `EnumMap`. Damit stehen die Status in der Reihenfolge des Enums (EINGEREICHT, IN_BEARBEITUNG, ...). Das Lambda ohne Parameter `() -> ...` ist ein „Lieferant“ (Supplier), der bei Bedarf eine neue Map erzeugt.
7. `Collectors.counting()` – in jedem Fach wird gezählt.

Beispiel (aus der README): Stadt A hat zwei eingereichte und eine erledigte Meldung, Stadt B eine kommentierte → `{A={EINGEREICHT=2, ERLEDIGT=1}, B={KOMMENTIERT=1}}`.

**Reduktion (Summe):**
```java
public static long gesamtAnzahl(Map<UUID, Map<Status, Long>> gruppiert) {
    return gruppiert.values().stream()
            .flatMap(proStatus -> proStatus.values().stream())
            .reduce(0L, Long::sum);
}
```
1. `gruppiert.values().stream()` – Fließband mit den inneren Maps (eine pro Stadt).
2. `.flatMap(proStatus -> proStatus.values().stream())` – jede innere Map wird zu ihren Zahlen; alle Zahlen landen auf **einem** Band: z. B. `2, 1, 1`.
3. `.reduce(0L, Long::sum)` – beginnend bei `0` wird alles aufaddiert: `0+2+1+1 = 4`. `Long::sum` ist die Methodenreferenz für `(a, b) -> a + b`.

**Aggregation (häufigste Kategorie):**
```java
public static Optional<Kategorie> haeufigsteKategorie(
        Collection<Meldung> meldungen, MeldungsKriterium kriterium) {
    return meldungen.stream()
            .filter(kriterium::erfuelltVon)
            .collect(Collectors.groupingBy(
                    Meldung::getKategorie,
                    () -> new EnumMap<>(Kategorie.class),
                    Collectors.counting()))
            .entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey);
}
```
1. Filtern wie oben.
2. Nach Kategorie gruppieren und zählen → z. B. `{VERKEHR=3, UMWELT=1}`.
3. `.entrySet().stream()` – die Einträge (Kategorie, Anzahl) aufs Band.
4. `.max(Map.Entry.comparingByValue())` – den Eintrag mit der größten Anzahl suchen. Ergebnis ist ein `Optional`, denn bei **null** Meldungen gibt es kein Maximum.
5. `.map(Map.Entry::getKey)` – aus dem Eintrag nur die Kategorie nehmen.
6. Bei Gleichstand gewinnt laut Javadoc die Kategorie, die im Enum zuerst steht (die `EnumMap` liefert in Enum-Reihenfolge, `max` behält bei Gleichheit das erste Element).

Alle drei Methoden sind **reine Funktionen**: keine Seiteneffekte, kein Spring, kein Zustand (`final class` mit privatem Konstruktor).

#### Baustein 3: `MeldungsStatistik` – das Ergebnis

`api/.../meldungsverwaltung/domain/model/meldung/MeldungsStatistik.java`
```java
public record MeldungsStatistik(
        Map<UUID, Map<Status, Long>> anzahlProStadtUndStatus,
        long gesamt,
        Optional<Kategorie> haeufigsteKategorie) {

    public MeldungsStatistik {
        anzahlProStadtUndStatus = Map.copyOf(
                Objects.requireNonNull(anzahlProStadtUndStatus, "Gruppierung darf nicht null sein."));
        Objects.requireNonNull(haeufigsteKategorie, "Optional darf nicht null sein.");
        if (gesamt < 0) {
            throw new IllegalArgumentException("Gesamtzahl darf nicht negativ sein.");
        }
    }
}
```
1. Ein Value Object mit drei Werten.
2. `Map.copyOf(...)` – macht eine **unveränderliche Kopie**. Niemand kann das Ergebnis nachträglich verändern.
3. `haeufigsteKategorie` ist ein `Optional` – „gibt es vielleicht nicht“.
4. Eine negative Gesamtzahl ist verboten.

Im REST-DTO wird aus dem leeren `Optional` dann `null` im JSON: `statistik.haeufigsteKategorie().orElse(null)` (`MeldungsStatistikDto.von`).

#### Alles zusammen: `MeldungService.erstelleStatistik`

`api/.../meldungsverwaltung/application/service/MeldungService.java`
```java
@Transactional(readOnly = true)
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
    return new MeldungsStatistik(
            gruppiert,
            MeldungsAuswertung.gesamtAnzahl(gruppiert),
            MeldungsAuswertung.haeufigsteKategorie(meldungen, kriterium));
}
```
Das ist das anspruchsvollste Stück Code im Projekt. Langsam:

| Zeile | Was passiert | Beispiel: `stadtId = A`, `kategorie = null`, `nurOffene = true` |
| :--- | :--- | :--- |
| `Optional.ofNullable(stadtId).map(MeldungsKriterium::inStadt)` | Ist eine Stadt gesetzt, wird daraus das Kriterium „in Stadt A“; sonst leere Schachtel. | `Optional[inStadt(A)]` |
| `Optional.ofNullable(kategorie).map(MeldungsKriterium::mitKategorie)` | Dasselbe für die Kategorie. | `Optional.empty` |
| `Optional.of(MeldungsKriterium.offen()).filter(k -> nurOffene)` | Schachtel mit „offen“, die **nur behalten** wird, wenn `nurOffene` wahr ist. | `Optional[offen()]` |
| `Stream.of(...)` | Die drei Schachteln aufs Fließband. | 3 Schachteln |
| `.flatMap(Optional::stream)` | Jede Schachtel wird ausgepackt: volle zu 1 Element, leere zu 0. Leere fallen also weg. | `inStadt(A)`, `offen()` |
| `.reduce(MeldungsKriterium.alle(), MeldungsKriterium::und)` | Beginnend mit „alle“ werden alle Kriterien mit `und` verknüpft. | `alle().und(inStadt(A)).und(offen())` |
| `repository.findAll()` | Alle Meldungen laden. | |
| `anzahlProStadtUndStatus(...)` | Gruppieren und zählen. | |
| `new MeldungsStatistik(...)` | Ergebnis mit Gruppierung, Summe und häufigster Kategorie. | |

Sind **alle** Parameter leer, bleibt nur `MeldungsKriterium.alle()` übrig – dann wird nichts gefiltert. Genau dafür braucht `reduce` das neutrale Startelement.

```mermaid
flowchart LR
  P1["stadtId optional"] --> O1["Optional inStadt"]
  P2["kategorie optional"] --> O2["Optional mitKategorie"]
  P3["nurOffene"] --> O3["Optional offen"]
  O1 --> FM["flatMap: leere fallen weg"]
  O2 --> FM
  O3 --> FM
  FM --> RD["reduce mit und, Start: alle"]
  RD --> K["ein MeldungsKriterium"]
  K --> G["anzahlProStadtUndStatus"]
  K --> HK["haeufigsteKategorie"]
  G --> GA["gesamtAnzahl"]
  G --> ST["MeldungsStatistik"]
  GA --> ST
  HK --> ST
```

Erreichbar über `GET /api/meldungen/statistik?stadtId=...&kategorie=...&nurOffene=...`. Das Bearbeiter-Dashboard ruft ihn mit der eigenen `stadtId` auf (Kapitel 6).

**Verbesserungen gegenüber der Schleife:** keine von Hand gepflegten Zwischen-Maps, neue Filter = neues Kriterium (die Auswertung bleibt unverändert), kein `null` im Ergebnis, Domain bleibt frameworkfrei, gefiltert wird vor dem Gruppieren.

### Übung 7 – Bereich 3: Bearbeiter-Zuweisung mit `Optional`

**Vorher (aus der README):** Die Variable `alterStatus` wurde mit `null` vorbelegt und am Ende mit `!= null` geprüft:
```java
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
```

**Nachher (echter Code):**

`api/.../meldungsverwaltung/domain/model/meldung/Meldung.java`
```java
public void bearbeiterZuweisen(UUID bearbeiterId) {
    Objects.requireNonNull(bearbeiterId, "BearbeiterId darf nicht null sein.");
    Optional<Status> alterStatus = statuswechselBeiZuweisung();
    this.bearbeiterId = bearbeiterId;
    // Event nur bei echtem Statuswechsel (nicht beim erneuten Zuweisen einer kommentierten Meldung)
    alterStatus.ifPresent(this::registriereStatuswechsel);
}

private Optional<Status> statuswechselBeiZuweisung() {
    if (status == Status.KOMMENTIERT) {
        if (hatBearbeiter()) {
            throw new IllegalStateException("Meldung ist bereits einem Bearbeiter zugeordnet.");
        }
        return Optional.empty();
    }
    return Optional.of(wechsleStatus(Status.IN_BEARBEITUNG));
}
```
1. Ohne Bearbeiter-Id geht nichts (`requireNonNull`).
2. `statuswechselBeiZuweisung()` entscheidet, ob sich der Status ändert. Das Ergebnis ist ein `Optional<Status>`:
   - Meldung ist `KOMMENTIERT` (Bearbeiter hat sie vorher freigegeben): Status bleibt → **leere Schachtel**. Ist aber schon ein Bearbeiter da → Fehler.
   - Sonst: Status wechselt nach `IN_BEARBEITUNG` → Schachtel mit dem **alten** Status. Ist der Wechsel nicht erlaubt (z. B. `ERLEDIGT`), wirft `wechsleStatus` einen Fehler – **bevor** der Bearbeiter gesetzt wird.
3. `this.bearbeiterId = bearbeiterId;` – Bearbeiter setzen.
4. `alterStatus.ifPresent(this::registriereStatuswechsel)` – **nur wenn** ein alter Status in der Schachtel ist, wird das Event `MeldungStatusGeaendert` registriert. `this::registriereStatuswechsel` ist eine Methodenreferenz auf eine Methode dieses Objekts.

Neue fachliche Abfragen:
```java
public Optional<UUID> zugewiesenerBearbeiter() {
    return Optional.ofNullable(bearbeiterId);
}

public boolean hatBearbeiter() {
    return zugewiesenerBearbeiter().isPresent();
}
```
und beim Aufheben:
```java
public void hebeBearbeiterZuordnungAuf() {
    zugewiesenerBearbeiter()
            .orElseThrow(() -> new IllegalStateException("Meldung ist keinem Bearbeiter zugeordnet."));
    if (status != Status.KOMMENTIERT) {
        wechsleStatus(Status.EINGEREICHT);
    }
    bearbeiterId = null;
}
```
- Das **Feld** `bearbeiterId` bleibt eine normale `UUID` (darf `null` sein). `Optional` wird nur an den **Methodenschnittstellen** verwendet. So funktionieren `getBearbeiterId()`, der Mapper und das DTO unverändert.
- `orElseThrow(...)` – ist niemand zugewiesen, gibt es einen Fehler (→ HTTP 409).

**Durchgereicht bis zur HTTP-Antwort:**

`api/.../meldungsverwaltung/interfaces/rest/MeldungController.java`
```java
public ResponseEntity<BearbeiterAusgabeDto> zugewiesenerBearbeiter(@PathVariable UUID id) {
    return service.findeMeldung(id).zugewiesenerBearbeiter()
            .map(BearbeiterAusgabeDto::new)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
}
```
1. Meldung laden (unbekannt → 404 über den ExceptionHandler).
2. `zugewiesenerBearbeiter()` – `Optional<UUID>`.
3. `.map(BearbeiterAusgabeDto::new)` – UUID in ein DTO verpacken. `Klasse::new` ist eine **Konstruktorreferenz**.
4. `.map(ResponseEntity::ok)` – DTO in eine Antwort mit **200 OK** verpacken.
5. `.orElseGet(() -> ResponseEntity.noContent().build())` – war die Schachtel leer: **204 No Content**.

**Verbesserung:** „vielleicht kein Wert“ steht im Typ, keine `null`-Hilfsvariable, fachliche Abfragen statt `!= null`, Verhalten unverändert. Getestet im Block `BearbeiterZuweisungOptional` in `MeldungTest` (acht Fälle).

### Funktionaler Stil an weiteren Stellen

| Wo | Code | Was passiert |
| :--- | :--- | :--- |
| `MeldungController.alleMeldungen` | `ergebnis.stream().map(MeldungAusgabeDto::von).toList()` | Domain-Objekte in DTOs umwandeln |
| `MeldungMapper.toDomain` | `entity.getKommentare().stream().map(k -> Kommentar.rekonstruiere(...)).toList()` | DB-Objekte in Value Objects |
| `JpaMeldungRepository.findById` | `jpaRepository.findById(id.value()).map(MeldungMapper::toDomain)` | `Optional` umwandeln |
| `MeldungService.speichereUndVeroeffentliche` | `meldung.entnehmeDomainEvents().forEach(eventPublisher::publishEvent)` | jedes Event veröffentlichen |
| `BenachrichtigungService.anzahlUngelesen` | `.stream().filter(b -> !b.istGelesen()).count()` | ungelesene zählen |
| `NutzerLoginService.findeNutzerMitEmail` | `.map(...)` und `.or(() -> ...)` | erst Bürger, sonst Bearbeiter |
| `LoginController.pruefeEmail` | `.map(NutzerLoginAusgabeDto::von).map(ResponseEntity::ok).orElseGet(...)` | 200 oder 404 |
| `StartInfoLogger.zeigeAdressen` | `basisUrl(environment).ifPresent(basis -> { ... })` | nur loggen, wenn ein Webserver läuft |
| Frontend `dashboard.component.ts` | `sortierteMeldungen.filter((meldung) => meldung.bearbeiterId === nutzer.id)` | Listen für das Dashboard |
| Frontend `benachrichtigungen.service.ts` | `[...benachrichtigungen].sort(...)`, `.filter((b) => !b.gelesen).length` | sortieren ohne das Original zu verändern, zählen |

---

## 6. Frontend (Angular)

### Analogie: Das Bürgerbüro mit Schaltern

Das Frontend ist wie der **Empfangsbereich** eines Bürgerbüros:

| Bürgerbüro | Angular |
| :--- | :--- |
| Die verschiedenen Schalter (Anmeldung, Antragsannahme ...) | **Komponenten** (`LoginComponent`, `DashboardComponent` ...) |
| Wegweiser im Flur | **Router** (`/login`, `/dashboard` ...) |
| Boten, die Akten aus dem Hinterhaus holen | **Services** mit `HttpClient` |
| Vordrucke, wie eine Akte aussieht | **Interfaces/Typen** (`Meldung`, `Stadt` ...) |
| Besucherausweis am Revers | **SessionService** (wer ist eingeloggt?) |
| Die Klingel, wenn Post da ist | **NotificationBellComponent** (Glocke) |

### Aufbau: Standalone-Komponenten, keine NgModules

Das Projekt nutzt **Standalone-Komponenten** (`standalone: true`). Es gibt keine `NgModule`-Dateien. Jede Komponente sagt selbst in `imports: [...]`, was sie braucht.

**Start der App**

`app/src/main.ts`
```typescript
bootstrapApplication(App, appConfig).catch((err) => console.error(err));
```
Startet die Wurzelkomponente `App` mit der Konfiguration `appConfig`. Fehler beim Start landen in der Browser-Konsole.

**Konfiguration und Routing**

`app/src/app/app.config.ts`
```typescript
export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideHttpClient(),
    provideRouter([
      { path: '', component: HomeComponent },
      { path: 'dashboard', component: DashboardComponent },
      { path: 'login', component: LoginComponent },
      { path: 'registration', component: RegistrationComponent },
      { path: '**', redirectTo: '' }
    ])
  ],
};
```
1. `provideZoneChangeDetection(...)` – schaltet Angulars automatische Aktualisierung der Oberfläche ein (über `zone.js`).
2. `provideHttpClient()` – stellt den `HttpClient` bereit, mit dem die Services HTTP-Requests senden.
3. `provideRouter([...])` – die „Wegweiser“: Welche Adresse zeigt welche Komponente?
4. `{ path: '**', redirectTo: '' }` – unbekannte Adressen führen zur Startseite.

**Wurzelkomponente**

`app/src/app/app.ts` und `app/src/app/app.html`
```typescript
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [HeaderComponent, RouterOutlet, FooterComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {}
```
```html
<app-header></app-header>
<router-outlet></router-outlet>
<app-footer></app-footer>
```
Oben immer der Header, unten immer der Footer. Dazwischen ist das `<router-outlet>` – ein **Platzhalter**, in den der Router je nach Adresse die passende Seite einsetzt.

```mermaid
flowchart TB
  App["App: app-root"]
  App --> Header["HeaderComponent"]
  App --> Outlet["router-outlet"]
  App --> Footer["FooterComponent"]
  Header --> Bell["NotificationBellComponent, nur für Bürger"]
  Outlet --> Home["HomeComponent: Pfad leer"]
  Outlet --> Login["LoginComponent: /login"]
  Outlet --> Reg["RegistrationComponent: /registration"]
  Outlet --> Dash["DashboardComponent: /dashboard"]
  Login --> NS["NutzerService"]
  Reg --> NS
  Dash --> MS["MeldungenService"]
  Dash --> StS["StaedteService"]
  Dash --> BS["BenachrichtigungenService"]
  Bell --> BS
  Login --> SS["SessionService"]
  Dash --> SS
  Header --> SS
  BS --> SS
```

### Die Dateien im Überblick

| Datei | Art | Aufgabe |
| :--- | :--- | :--- |
| `home/home.component.ts` | Komponente | Startseite mit Links (nur Template, keine Logik) |
| `header/header.component.ts` | Komponente | Navigation; zeigt Login/Registrieren oder Dashboard/Logout; Glocke für Bürger |
| `footer/footer.component.ts` | Komponente | Fußzeile |
| `login/login.component.ts` | Komponente | Login per E-Mail |
| `registration/registration.component.ts` | Komponente | Bürger registrieren |
| `dashboard/dashboard.component.ts` | Komponente | Hauptseite für Bürger **und** Bearbeiter (ca. 500 Zeilen) |
| `notification-bell/notification-bell.component.ts` | Komponente | Glocke mit Badge und Liste |
| `session.service.ts` | Service | eingeloggter Nutzer (Signal + `sessionStorage`) |
| `nutzer.service.ts` | Service | `/api/buerger`, `/api/login` (und `/api/bearbeiter` als Rückfall) |
| `meldungen.service.ts` | Service + Typen | alle Aufrufe an `/api/meldungen` |
| `staedte.service.ts` | Service + Typ | `/api/staedte` |
| `benachrichtigungen.service.ts` | Service + Zustand | `/api/benachrichtigungen` |
| `backend-fehler.ts` | Hilfsfunktion | erkennt, ob das Backend nicht erreichbar ist (Status 0, 502, 503, 504), und liefert den gemeinsamen Text |

Es gibt **keine** HTTP-Interceptors und **keine** Route Guards. Die Prüfung „ist jemand eingeloggt?“ macht das Dashboard selbst in `ngOnInit` (siehe unten). Die „Models“ (Datentypen) stehen als TypeScript-`interface`s direkt in den Service-Dateien, z. B. `Meldung`, `NeueMeldung`, `MeldungsStatistik` in `meldungen.service.ts`.

### Wie das Frontend mit der API spricht

1. Alle Services benutzen **relative Adressen** wie `/api/meldungen`. Der Browser schickt sie also an denselben Server, von dem die Seite kam.
2. **Entwicklung** (`npm start` = `ng serve`): `angular.json` verweist auf `proxy.conf.js`. Dieser leitet `/api` an `http://localhost:8080` (Spring Boot) weiter und entfernt dabei den `Origin`-Header.
3. **Docker**: nginx liefert die fertigen Dateien aus und leitet `location /api/` an `${API_URL}` weiter (in Compose: `http://api:8080`).
4. Die Antworten sind JSON. Der `HttpClient` liefert sie als **Observable** (RxJS). Komponenten rufen `.subscribe({ next: ..., error: ... })` auf: `next` bei Erfolg, `error` bei HTTP-Fehlern.

Ein typischer Service:

`app/src/app/staedte.service.ts`
```typescript
@Injectable({ providedIn: 'root' })
export class StaedteService {
  private readonly http = inject(HttpClient);

  ladeStaedte(): Observable<Stadt[]> {
    return this.http.get<Stadt[]>('/api/staedte');
  }
}
```
1. `@Injectable({ providedIn: 'root' })` – Angular erzeugt **eine einzige Instanz** für die ganze App (Singleton) und gibt sie jedem, der sie anfordert.
2. `inject(HttpClient)` – holt sich den HTTP-Client (moderne Form der **Dependency Injection**, statt Konstruktor-Parameter).
3. `this.http.get<Stadt[]>(...)` – `GET`-Request; die Antwort wird als Liste von `Stadt` erwartet.

### Der SessionService: Wer ist eingeloggt?

`app/src/app/session.service.ts`
```typescript
export type NutzerRolle = 'BUERGER' | 'BEARBEITER';

export interface NutzerSitzung {
  id: string;
  rolle: NutzerRolle;
  stadtId?: string | null;
}
// ...
const SESSION_KEY = 'cityfeedback.nutzer';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly currentUserState = signal<NutzerSitzung | null>(this.readStoredUser());
  readonly currentUser = this.currentUserState.asReadonly();

  getCurrentUser(): NutzerSitzung | null {
    return this.currentUserState();
  }

  setCurrentUser(user: NutzerSitzung): void {
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(user));
    this.currentUserState.set(user);
  }

  logout(): void {
    sessionStorage.removeItem(SESSION_KEY);
    this.currentUserState.set(null);
  }
  // ... readStoredUser() liest und prüft den gespeicherten Wert
}
```
| Teil | Erklärung |
| :--- | :--- |
| `type NutzerRolle = 'BUERGER' \| 'BEARBEITER'` | Nur diese zwei Texte sind erlaubt (Union Type). Entspricht dem Java-`enum NutzerRolle`. |
| `interface NutzerSitzung` | Was über den eingeloggten Nutzer gespeichert wird: Id, Rolle, optional Stadt. |
| `signal<...>(...)` | Ein **Signal** ist ein Wert, bei dessen Änderung Angular die Oberfläche automatisch aktualisiert. Startwert: was im `sessionStorage` steht. |
| `asReadonly()` | Nach außen nur lesbar. Ändern geht nur über `setCurrentUser`/`logout`. |
| `sessionStorage.setItem(...)` | Speichert den Nutzer im Browser für die Dauer des Tabs. Nach einem Neuladen der Seite ist man noch eingeloggt. |
| `logout()` | Speicher löschen, Signal auf `null`. |

`readStoredUser()` nutzt die Funktion `isNutzerSitzung(...)`, einen **Type Guard**: Er prüft, ob die gespeicherten Daten wirklich die richtige Form haben (z. B. ein Bearbeiter muss eine `stadtId` haben). Ist etwas kaputt, wird der Eintrag gelöscht.

Der Header liest das Signal direkt im Template:

`app/src/app/header/header.component.html`
```html
@if (currentUser(); as user) {
  @if (user.rolle === 'BUERGER') {
    <app-notification-bell></app-notification-bell>
  }
  <button class="button button-primary" routerLink="/dashboard">Dashboard</button>
  <button class="button button-secondary" type="button" (click)="logout()">Logout</button>
} @else {
  <button class="button button-secondary" routerLink="/login">Login</button>
  <button class="button button-primary" routerLink="/registration">Registrieren</button>
}
```
- `@if (...)` / `@else` – Angulars Kontrollfluss im Template: Eingeloggt? Dann Dashboard und Logout, sonst Login und Registrieren.
- Die Glocke erscheint **nur für Bürger**.
- `routerLink="/dashboard"` – Klick navigiert ohne Neuladen der Seite.
- `(click)="logout()"` – **Event Binding**: Bei Klick wird die Methode `logout()` der Komponente aufgerufen.

### Login Schritt für Schritt

```mermaid
sequenceDiagram
  actor N as Nutzer
  participant L as LoginComponent
  participant NS as NutzerService
  participant API as LoginController
  participant SS as SessionService
  participant R as Router
  N->>L: E-Mail eingeben, Login klicken
  L->>L: Formular gültig?
  L->>NS: pruefeEmail(email)
  NS->>API: POST /api/login mit email
  API-->>NS: 200 id, rolle, stadtId oder 404
  NS-->>L: NutzerSitzung oder Fehler
  L->>SS: setCurrentUser(user)
  L->>R: navigate nach /dashboard
```

`app/src/app/login/login.component.ts`
```typescript
login(form: Pick<NgForm, 'invalid'>): void {
  this.submitted = true;
  this.errorMessage = '';

  if (form.invalid) {
    return;
  }

  this.isSubmitting = true;
  this.nutzerService.pruefeEmail(this.email).subscribe({
    next: (user) => {
      this.isSubmitting = false;
      this.sessionService.setCurrentUser(user);
      this.changeDetectorRef.detectChanges();
      void this.router.navigate(['/dashboard']);
    },
    error: (error: HttpErrorResponse) => {
      this.isSubmitting = false;
      if (error.status === 404) {
        this.errorMessage = 'Die E-Mail-Adresse existiert nicht.';
      } else if (istBackendNichtErreichbar(error)) {
        this.errorMessage = BACKEND_NICHT_ERREICHBAR;
      } else {
        this.errorMessage = error.status === 400
          ? 'Bitte geben Sie eine gültige E-Mail-Adresse ein.'
          : 'Die Anmeldung ist fehlgeschlagen. Bitte versuchen Sie es erneut.';
      }
      this.changeDetectorRef.detectChanges();
    }
  });
}
```
1. `submitted = true` – ab jetzt zeigt das Template Feldfehler an (z. B. „Bitte geben Sie Ihre E-Mail-Adresse ein.“).
2. Ist das Formular ungültig (leer oder kein E-Mail-Format), passiert nichts weiter.
3. `isSubmitting = true` – der Button wird deaktiviert (`[disabled]="isSubmitting"`), solange der Request läuft.
4. `pruefeEmail(...).subscribe(...)` – Request senden.
5. **Erfolg** (`next`): Nutzer im `SessionService` speichern, Oberfläche aktualisieren, zum Dashboard navigieren.
6. **Fehler** (`error`): 404 → „existiert nicht“, API nicht erreichbar → „Das Backend ist derzeit nicht erreichbar.“, 400 → „ungültige E-Mail“, sonst allgemeine Meldung.

Im Template wird das Eingabefeld mit `[(ngModel)]="email"` verbunden – **Two-Way-Binding**: Tippt der Nutzer, ändert sich `email` in der Komponente, und umgekehrt.

Der `NutzerService.pruefeEmail` schickt `POST /api/login` mit `{ email }`. Er enthält zusätzlich einen **Rückfall** (`findeLegacyNutzer`): Falls ein älteres Backend nur `true`/`false` liefert, sucht er den Nutzer selbst in `GET /api/buerger` und dann `GET /api/bearbeiter`. Das aktuelle Backend liefert direkt Id, Rolle und `stadtId`.

### Das Dashboard

`DashboardComponent` ist die größte Komponente. Sie zeigt je nach Rolle unterschiedliche Bereiche:

| Bürger sieht | Bearbeiter sieht |
| :--- | :--- |
| Formular „Neue Meldung“ (Stadt, Kategorie, Betreff max. 100 Zeichen, Text) | „Statistik meiner Stadt“ (Gesamt, Anzahl je Status, häufigste Kategorie) |
| Liste „Meine Meldungen“ | „Mir zugewiesene Meldungen“ |
| Eingangsbestätigung nach dem Einreichen | „Offene Meldungen“ (ohne Bearbeiter, nicht abgeschlossen) |
| Detailansicht einer Meldung (auch über die Glocke) | „Abgeschlossene Meldungen“ |
| | Detailansicht mit Aktionen: mir zuweisen, freigeben, kommentieren, erledigen, ablehnen |

**Start der Seite**

`app/src/app/dashboard/dashboard.component.ts`
```typescript
ngOnInit(): void {
  this.nutzer = this.sessionService.getCurrentUser();
  if (this.nutzer === null) {
    void this.router.navigate(['/login']);
    return;
  }

  this.ladeMeldungen(this.nutzer);
  if (this.istBearbeiter) {
    this.ladeStatistik();
  }
  if (this.istBuerger) {
    this.ladeStaedte();
    this.beobachteMeldungAusBenachrichtigung();
  }
}
```
1. `ngOnInit` ist ein **Lifecycle-Hook**: Angular ruft ihn einmal auf, wenn die Komponente erscheint.
2. Niemand eingeloggt → weiter zum Login (das ersetzt einen Route Guard).
3. Meldungen laden – für Bürger die eigenen (`?melderId=`), für Bearbeiter die seiner Stadt (`?stadtId=`).
4. Bearbeiter: Statistik laden. Bürger: Städte für das Formular laden und auf `?meldung=<id>` in der Adresse achten (Klick auf eine Benachrichtigung).

**Meldungen für den Bearbeiter aufteilen**

```typescript
const mirZugeordneteMeldungen = sortierteMeldungen
  .filter((meldung) => meldung.bearbeiterId === nutzer.id);
this.zugeordneteMeldungen = mirZugeordneteMeldungen
  .filter((meldung) => !this.istEndstatus(meldung.status));
this.abgeschlosseneMeldungen = mirZugeordneteMeldungen
  .filter((meldung) => this.istEndstatus(meldung.status));
this.offeneMeldungen = sortierteMeldungen
  .filter((meldung) => meldung.bearbeiterId === null && !this.istEndstatus(meldung.status));
```
Mit `filter` (wie Java-Streams) werden aus einer Liste drei: mir zugeordnet und noch aktiv, mir zugeordnet und abgeschlossen, niemandem zugeordnet und offen. `istEndstatus` prüft `ERLEDIGT` oder `ABGELEHNT`.

**Welche Buttons darf der Bearbeiter sehen?** – über **Getter**:

```typescript
get kannStatusAendern(): boolean {
  const meldung = this.ausgewaehlteMeldung;
  return this.istBearbeiter
    && this.nutzer !== null
    && meldung !== null
    && meldung.bearbeiterId === this.nutzer.id
    && meldung.status === 'KOMMENTIERT';
}
```
Erledigen/Ablehnen nur, wenn: Bearbeiter, Meldung gewählt, **mir** zugewiesen und Status `KOMMENTIERT`. Das spiegelt die Regel aus `Status.kannWechselnNach` im Backend wider. Das Backend prüft trotzdem selbst – das Frontend blendet nur Unpassendes aus.

**Statistik anzeigen (Bereich 2 aus Übung 7 im Frontend)**

```typescript
anzahlImStatus(status: Meldungsstatus): number {
  const stadtId = this.nutzer?.stadtId;
  if (this.statistik === null || !stadtId) {
    return 0;
  }
  return this.statistik.anzahlProStadtUndStatus[stadtId]?.[status] ?? 0;
}
```
1. `this.nutzer?.stadtId` – `?.` ist **Optional Chaining**: Ist `nutzer` `null`, ergibt der Ausdruck `undefined` statt eines Absturzes.
2. Noch keine Statistik oder keine Stadt → 0.
3. `anzahlProStadtUndStatus[stadtId]?.[status]` – in der verschachtelten Map erst die Stadt, dann den Status nachschlagen.
4. `?? 0` – **Nullish Coalescing**: Fehlt der Wert (Status ohne Meldungen fehlen in der API-Antwort), dann 0.

Im Template:
```html
@for (status of statusse; track status.wert) {
  <div class="statistik-kachel">
    <dt>{{ status.label }}</dt>
    <dd>{{ anzahlImStatus(status.wert) }}</dd>
  </div>
}
```
`@for` wiederholt den Block für jeden Status. `track status.wert` hilft Angular, Elemente wiederzuerkennen. `{{ ... }}` (**Interpolation**) gibt einen Wert als Text aus.

Nach jeder Aktion (zuweisen, kommentieren, abschließen) ruft `aktualisiereMeldung` erneut `ladeStatistik()` auf, damit die Zahlen stimmen.

**Meldung einreichen (Bürger)** – `reicheMeldungEin(form)` prüft Formular, Stadt, Kategorie, Betreff (nicht leer, max. 100 Zeichen) und Text, ruft `meldungenService.erstelleMeldung(...)` auf und zeigt danach mit `zeigeEingangsbestaetigung(meldung.id)` den Text der Benachrichtigung „Vielen Dank! Ihre Meldung ... ist bei uns eingegangen ...“, die das Backend erzeugt hat.

### Die Glocke: Benachrichtigungen per Polling

Die API kennt **kein Push** (keine WebSockets). Deshalb fragt die Glocke regelmäßig nach:

`app/src/app/notification-bell/notification-bell.component.ts`
```typescript
export const BENACHRICHTIGUNG_POLL_INTERVALL_MS = 30_000;
// ...
ngOnInit(): void {
  this.service.aktualisiereAnzahl();
  interval(BENACHRICHTIGUNG_POLL_INTERVALL_MS)
    .pipe(takeUntilDestroyed(this.destroyRef))
    .subscribe(() => this.aktualisiere());
  // Glocke verschwindet beim Logout: Zustand des Bürgers nicht stehen lassen.
  this.destroyRef.onDestroy(() => this.service.zuruecksetzen());
}
```
1. Beim Start einmal die Anzahl ungelesener Benachrichtigungen laden (`GET /api/benachrichtigungen/ungelesen/anzahl`).
2. `interval(30_000)` – ein RxJS-Timer, der alle 30 Sekunden feuert.
3. `takeUntilDestroyed(...)` – der Timer stoppt automatisch, wenn die Komponente verschwindet (kein Speicherleck).
4. Bei jedem Tick: Ist die Liste offen, alles neu laden, sonst nur die Anzahl.
5. Beim Verschwinden (Logout) wird der Zustand im Service geleert.

Das rote Badge zeigt die Zahl; ab 10 steht dort `9+` (`computed(() => this.anzahlUngelesen() > 9 ? '9+' : ...)`). Ein `computed`-Signal berechnet sich automatisch neu, wenn sich `anzahlUngelesen` ändert.

Klickt der Bürger eine Benachrichtigung an, wird sie als gelesen markiert (`PUT /api/benachrichtigungen/{id}/gelesen`) und das Dashboard mit `?meldung=<id>` geöffnet. „Alle als gelesen markieren“ schickt mit `forkJoin` ein `PUT` pro ungelesener Benachrichtigung, weil die API keinen Sammel-Endpunkt hat.

Den gemeinsamen Zustand (Liste, Anzahl, Ladeanzeige, Fehler) hält der `BenachrichtigungenService` in **Signals**. So sehen Glocke und Dashboard immer dieselben Daten.

### Registrierung

`RegistrationComponent.register(form)` schickt `POST /api/buerger` mit Vorname, Nachname, E-Mail. Bei Erfolg wird der neue Bürger direkt als eingeloggt gespeichert (`setCurrentUser({ id: buerger.id, rolle: 'BUERGER', stadtId: null })`) und zum Dashboard geleitet. Bei HTTP 409 erscheint „Diese E-Mail-Adresse ist bereits vergeben.“.

### Testdaten zum Ausprobieren (Profil `dev`)

Zum Anmelden genügt die E-Mail-Adresse. Die Testdaten der Kontexte passen zusammen: Wer sich als Test-Bürger anmeldet, sieht eigene Meldungen und Benachrichtigungen.

| Bürger | E-Mail | Eigene Meldungen | Ungelesene Benachrichtigungen |
| :--- | :--- | :---: | :---: |
| Max Mustermann | `max.mustermann@example.com` | 3 | 7 |
| Erika Musterfrau | `erika.musterfrau@example.com` | 3 | 8 |
| Felix Schneider | `felix.schneider@example.com` | 2 | 5 |
| Laura Fischer | `laura.fischer@example.com` | 2 | 3 |
| Simon Weber | `simon.weber@example.com` | 0 | 0 |

| Bearbeiter | E-Mail | Stadt | Abteilung | Laufend | Abgeschlossen |
| :--- | :--- | :--- | :--- | :---: | :---: |
| Anna Schmidt | `anna.schmidt@stadt.de` | Brandenburg an der Havel | Tiefbauamt | 1 | 1 |
| Lukas Becker | `lukas.becker@stadt.de` | Brandenburg an der Havel | Grünflächenamt | 1 | 0 |
| Jonas Müller | `jonas.mueller@stadt.de` | Potsdam | Umweltamt | 1 | 0 |
| Sophie Wagner | `sophie.wagner@stadt.de` | Potsdam | Ordnungsamt | 1 | 1 |
| Elif Yilmaz | `elif.yilmaz@stadt.de` | Rathenow | Straßenverkehrsamt | 1 | 0 |

Insgesamt gibt es **zehn Meldungen** in drei Städten, und jeder Status kommt vor. In jeder Stadt ist genau eine Meldung noch offen und niemandem zugewiesen. Die vollständige Liste steht in der README unter „Testuser und Testdaten“.

**Wie passen die Daten zusammen, obwohl die Kontexte sich nicht kennen?**

- Bürger, Bearbeiter und Städte haben **feste Ids** (`11111111-...`, `33333333-...`, `00000000-...`). Sie werden deshalb mit `rekonstruiere(...)` angelegt statt mit `erstelle...`, das eine zufällige Id vergeben würde.
- `MeldungTestdaten` verweist nur über diese UUIDs auf Bürger, Bearbeiter und Städte. Die Meldungen selbst entstehen über die echten Fachmethoden (`erstelleMeldung`, `bearbeiterZuweisen`, `kommentieren`, `erledigen`, `ablehnen`) und bekommen bei jedem Start neue Ids.
- Nach dem Speichern werden die Domain Events veröffentlicht. Dadurch legt die `BenachrichtigungPolicy` die Benachrichtigungen genauso an wie im echten Betrieb.
- Der Compiler würde eine falsche UUID nicht bemerken. Deshalb gibt es den `TestdatenZuordnungTest`.

(Code: `BuergerTestdaten`, `BearbeiterTestdaten`, `StadtTestdaten` und `MeldungTestdaten`, jeweils unter `infrastructure/testdaten/`. Die Reihenfolge beim Start steuert `@Order`: `StadtTestdaten` 1, `BearbeiterTestdaten` 2, `MeldungTestdaten` 3; `BuergerTestdaten` hat kein `@Order`.)

> Tipp zum Vorführen: Als `anna.schmidt@stadt.de` anmelden und die offene Meldung „Straßenlaterne defekt“ übernehmen und kommentieren. Danach als `max.mustermann@example.com` anmelden: Die Glocke zeigt zwei neue Benachrichtigungen. Simon Weber eignet sich, um die leere Ansicht zu zeigen. Nach einem Neustart der API gelten wieder die Ausgangsdaten.

---

## 7. Tests

### Analogie: Die Qualitätskontrolle in der Fabrik

- **Unit-Test** = ein einzelnes Bauteil auf dem Prüfstand (z. B. nur die Klasse `Meldung`).
- **Integrationstest** = mehrere Bauteile zusammen (z. B. Service + Datenbank + Policy).
- **Architekturtest** = der Bauprüfer, der kontrolliert, ob die Baupläne eingehalten wurden (wer darf wen benutzen?).
- **Frontend-Test** = Prüfung der Schalter im Bürgerbüro, ohne dass das Hinterhaus (Backend) wirklich läuft.

### Überblick

| Bereich | Werkzeug | Ort | Umfang (gezählt) |
| :--- | :--- | :--- | :--- |
| Backend | JUnit 5, Spring Boot Test, Mockito, MockMvc, ArchUnit | `api/src/test/java/...` | 42 Testdateien mit 332 `@Test`-, 12 `@ParameterizedTest`- und 7 `@ArchTest`-Einträgen, beim Ausführen 400 Tests |
| Frontend | Vitest über `@angular/build:unit-test` (`app/angular.json`) | `app/src/app/**/*.spec.ts` | 9 Spec-Dateien, 101 Tests beim Ausführen |

Tests im Backend laufen im Spring-Profil **`test`** (`api/src/test/resources/application-test.properties`): eigene, leere H2-Datenbank `cityfeedback-test`, keine Testdaten. Jeder Test legt an, was er braucht. Einzige Ausnahme ist der `TestdatenZuordnungTest`: Er startet die Anwendung im Profil `dev`, weil er genau diese Testdaten prüft.

Starten:
- Backend: `cd api && ./mvnw test`
- Frontend: `cd app && npx ng test` (in der CI mit `--watch=false`)

### Arten von Backend-Tests mit Beispielen

| Art | Beispiele | Besonderheit |
| :--- | :--- | :--- |
| **Domain-Unit-Tests** | `MeldungTest`, `MeldungDomainEventsTest`, `MeldungsKriteriumTest`, `BuergerTest`, `BearbeiterTest`, `EmailTest`, `StadtTest`, `BenachrichtigungTest`, `NachrichtTest`, `NachrichtenVorlagenTest`, `IdTest` | ohne Spring, ohne Datenbank → sehr schnell |
| **Domain-Service-Test** | `MeldungsAuswertungTest` | reine Funktionen: Eingabe rein, Ergebnis prüfen |
| **Application-Service-Tests** | `MeldungServiceTest`, `MeldungServiceEventsTest`, `BuergerServiceTest`, `BearbeiterServiceTest`, `NutzerLoginServiceTest`, `BenachrichtigungServiceTest`, `BenachrichtigungPolicyTest` | mit einem **Repository im Speicher** statt Datenbank |
| **Controller-Unit-Tests** | `MeldungControllerTest`, `BuergerControllerTest`, `BearbeiterControllerTest`, `LoginControllerTest`, `BenachrichtigungControllerTest`, `NutzerverwaltungExceptionHandlerTest` | z. B. mit Mockito (`@ExtendWith(MockitoExtension.class)`) |
| **Repository-Tests** | `JpaMeldungRepositoryTest`, `JpaBuergerRepositoryTest`, `JpaBearbeiterRepositoryTest`, `JpaStadtRepositoryTest`, `JpaBenachrichtigungRepositoryTest` | `@SpringBootTest` + `@ActiveProfiles("test")`, echte H2 |
| **Integrationstests** | `BenachrichtigungIntegrationTest`, `BearbeiterControllerIntegrationTest`, `StadtControllerIntegrationTest`, `CityfeedbackApiApplicationTests` | ganzer Spring-Kontext |
| **AOP-Test** | `BenachrichtigungLoggingAspectTest` | Aspekt ohne Spring mit `AspectJProxyFactory` |
| **Testdaten-Tests** | `MeldungTestdatenTest`, `BuergerTestdatenTest`, `BearbeiterTestdatenTest`, `StadtTestdatenTest`, `TestdatenZuordnungTest` | prüfen die `dev`-Testdaten; `TestdatenZuordnungTest` prüft, dass die Daten der Kontexte zusammenpassen (z. B. dass jeder Melder existiert) |
| **Architekturtest** | `ArchitekturTest` | ArchUnit, siehe unten |

#### Beispiel 1: Repository im Speicher (Unit-Test des Application-Service)

`api/src/test/java/.../meldungsverwaltung/application/service/MeldungServiceTest.java`
```java
private static class RepositoryImSpeicher implements MeldungRepository {
    private final List<Meldung> meldungen = new ArrayList<>();

    @Override
    public void save(Meldung m) {
        meldungen.remove(m);
        meldungen.add(m);
    }
    // ... findById, findAll, findByMelderId, findByStadtId mit Streams
}
// ...
@BeforeEach
void setUp() {
    repository = new RepositoryImSpeicher();
    service = new MeldungService(repository, event -> { });
    // ...
}
```
1. Eine Test-Klasse **implementiert das Domain-Interface** `MeldungRepository` mit einer einfachen Liste.
2. `save` entfernt eine vorhandene Meldung (gleiche Id → `equals` ist gleich) und fügt sie neu ein.
3. Der Service bekommt dieses Repository und als Event-Publisher ein **leeres Lambda** `event -> { }` (Events werden hier ignoriert).
4. So testet man den Service ohne Datenbank und ohne Spring. Das geht nur, weil der Service vom **Interface** abhängt (Dependency Inversion, Kapitel 3).

#### Beispiel 2: Integrationstest des ganzen Ablaufs

`api/src/test/java/.../benachrichtigung/BenachrichtigungIntegrationTest.java`
```java
@Test
@DisplayName("der ganze Workflow erzeugt vier Benachrichtigungen")
void workflow() {
    UUID id = einreichen().getId().value();
    meldungService.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(id, BEARBEITER));
    meldungService.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(id, BEARBEITER, "Auftrag erteilt", "Bauhof informiert"));
    meldungService.aendereStatus(new AendereMeldungStatusCommand(id, Status.ERLEDIGT));

    List<Benachrichtigung> liste = benachrichtigungService.benachrichtigungenFuer(melder);
    assertEquals(4, liste.size());
    // ...
    assertEquals(4, benachrichtigungService.anzahlUngelesen(melder));
}
```
1. `@SpringBootTest` (an der Klasse) startet die **ganze Anwendung** im Test, mit Datenbank, Events und AOP.
2. Meldung einreichen → Bearbeiter zuweisen → kommentieren → erledigen.
3. Erwartet: **vier** Benachrichtigungen (Eingang, Status „in Bearbeitung“, Kommentar, Status „erledigt“), alle ungelesen.
4. Ein weiterer Test (`fehlerOhneBenachrichtigung`) prüft: Ein **unerlaubter** Statuswechsel wirft `IllegalStateException` und erzeugt **keine** Benachrichtigung – genau das garantiert `@TransactionalEventListener`.

#### Beispiel 3: Den Aspekt ohne Spring testen

`api/src/test/java/.../benachrichtigung/infrastructure/logging/BenachrichtigungLoggingAspectTest.java`
```java
private static <T> T mitAspekt(T ziel) {
    AspectJProxyFactory factory = new AspectJProxyFactory(ziel);
    factory.setProxyTargetClass(true);
    factory.addAspect(new BenachrichtigungLoggingAspect());
    return factory.getProxy();
}
```
1. `AspectJProxyFactory` baut **von Hand** den Proxy, den sonst Spring baut.
2. `addAspect(...)` hängt den Logging-Aspekt an.
3. Der Test ruft dann z. B. `policy.beiMeldungEingereicht(event())` auf und liest das mitgeschnittene Log (`ListAppender`). Er prüft, dass genau zwei INFO-Zeilen entstehen („Aufruf: ...“ und „Benachrichtigung erstellt: ... verarbeitet in N ms“) und dass die Benachrichtigung trotzdem gespeichert wurde.

### ArchUnit: Die Architektur als Test

**ArchUnit** analysiert den kompilierten Code und prüft Regeln wie „Klassen im Paket X dürfen nicht von Paket Y abhängen“. Schlägt eine Regel fehl, wird der Build rot.

`api/src/test/java/de/vfh/mim/cityfeedback_api/ArchitekturTest.java`
```java
@AnalyzeClasses(packages = "de.vfh.mim.cityfeedback_api", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitekturTest {

    @ArchTest
    static final ArchRule domainIstFrameworkfrei = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "jakarta.validation..", "io.swagger..")
            .as("Die Domain hängt nicht von Spring, JPA, Bean Validation oder Swagger ab");
```
1. `@AnalyzeClasses(...)` – analysiere alle Klassen des Projekts, **ohne** die Testklassen.
2. `@ArchTest static final ArchRule ...` – jede Regel ist ein Feld; ArchUnit führt sie als Test aus.
3. `noClasses().that().resideInAPackage("..domain..")` – „keine Klasse in irgendeinem `domain`-Paket ...“
4. `.should().dependOnClassesThat().resideInAnyPackage(...)` – „... darf Klassen aus Spring, JPA, Bean Validation oder Swagger benutzen.“
5. `.as("...")` – lesbare Beschreibung, die bei einem Fehler angezeigt wird.

Alle sieben Regeln:

| Regel | Was sie prüft | Warum |
| :--- | :--- | :--- |
| `domainIstFrameworkfrei` | `domain` benutzt kein Spring, JPA, Bean Validation, Swagger | Fachlogik soll unabhängig von Technik sein (testbar, austauschbar) |
| `domainKenntKeineAnderenSchichten` | `domain` kennt weder `application`, `infrastructure` noch `interfaces` | Abhängigkeiten zeigen nach innen |
| `applicationKenntKeineAeusserenSchichten` | `application` kennt weder `infrastructure` noch `interfaces`, kein Swagger, keine Bean Validation | Anwendungsfälle sollen nicht von REST oder DB abhängen |
| `infrastrukturKenntKeineSchnittstellen` | `infrastructure` kennt `interfaces` nicht | DB-Technik hat mit REST nichts zu tun |
| `kontexteSindUnabhaengig` | die Pakete direkt unter `cityfeedback_api` (die Kontexte) hängen nicht voneinander ab – **Ausnahmen**: `shared` und `meldungsverwaltung.domain.event` | lose gekoppelte Bounded Contexts (Kapitel 3) |
| `sharedKernelHaengtVonKeinemKontextAb` | `shared` hängt nur von `java..` und sich selbst ab | der Shared Kernel bleibt fachneutral |
| `domainEventsSindEinfacheWerte` | die Domain Events benutzen nur `java..` und das eigene Event-Paket | sonst würden über die Events Klassen wie `Status` in andere Kontexte „durchsickern“ |

Die Regel `kontexteSindUnabhaengig` im Detail:

```java
@ArchTest
static final ArchRule kontexteSindUnabhaengig = slices()
        .matching("de.vfh.mim.cityfeedback_api.(*)..")
        .should().notDependOnEachOther()
        .ignoreDependency(DescribedPredicate.<JavaClass>alwaysTrue(),
                JavaClass.Predicates.resideInAPackage(MELDUNG_EVENTS))
        .ignoreDependency(DescribedPredicate.<JavaClass>alwaysTrue(),
                JavaClass.Predicates.resideInAPackage("de.vfh.mim.cityfeedback_api.shared.."))
        .as("Bounded Contexts importieren keine Klassen voneinander, nur gemeinsame Id "
                + "und Meldungs-Domain-Events");
```
1. `slices().matching("de.vfh.mim.cityfeedback_api.(*)..")` – teile das Projekt in „Scheiben“: Das `(*)` ist der erste Paketname nach `cityfeedback_api`, also `meldungsverwaltung`, `benachrichtigung`, `nutzerverwaltung`, `stadtverwaltung`, `shared`, `config`.
2. `.should().notDependOnEachOther()` – keine Scheibe darf eine andere benutzen.
3. `.ignoreDependency(alwaysTrue(), resideInAPackage(MELDUNG_EVENTS))` – **Ausnahme 1**: Jeder darf die Domain Events der Meldungsverwaltung benutzen (Published Language).
4. `.ignoreDependency(..., "...shared..")` – **Ausnahme 2**: Jeder darf `shared` benutzen (Shared Kernel).

### Frontend-Tests mit Vitest

Die Frontend-Tests ersetzen die echten Services durch **Attrappen (Mocks)**. So wird nur die Komponente getestet, ohne Backend.

`app/src/app/login/login.component.spec.ts`
```typescript
describe('LoginComponent', () => {
  const nutzerService = {
    registriereBuerger: vi.fn(),
    pruefeEmail: vi.fn()
  };
  const router = { navigate: vi.fn() };
  const sessionService = { setCurrentUser: vi.fn() };
  // ... TestBed.configureTestingModule mit diesen Attrappen

  it('sendet die E-Mail ans Backend und leitet bei einem Treffer zum Dashboard weiter', () => {
    const user = { id: 'buerger-id', rolle: 'BUERGER' as const };
    nutzerService.pruefeEmail.mockReturnValue(of(user));
    component.email = 'max@example.com';

    component.login({ invalid: false });

    expect(nutzerService.pruefeEmail).toHaveBeenCalledWith('max@example.com');
    expect(sessionService.setCurrentUser).toHaveBeenCalledWith(user);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
    // ...
  });
```
1. `describe(...)` gruppiert Tests, `it(...)` ist ein einzelner Testfall.
2. `vi.fn()` erzeugt eine **Spionfunktion**: Sie merkt sich, wie sie aufgerufen wurde.
3. `mockReturnValue(of(user))` – die Attrappe liefert sofort ein Observable mit einem Nutzer (`of` aus RxJS), statt HTTP zu machen.
4. `component.login({ invalid: false })` – Login mit „gültigem“ Formular auslösen.
5. `expect(...).toHaveBeenCalledWith(...)` – prüfen: Wurde die E-Mail gesendet? Wurde der Nutzer gespeichert? Wurde zum Dashboard navigiert?

| Spec-Datei | Testfälle | Prüft u. a. |
| :--- | :--- | :--- |
| `dashboard/dashboard.component.spec.ts` | 42 | Rollen, Listen, Buttons, Statistik, Einreichen, Fehlermeldungen |
| `benachrichtigungen.service.spec.ts` | 8 | HTTP-Aufrufe und Zustand der Benachrichtigungen |
| `meldungen.service.spec.ts` | 8 | richtige URLs und Parameter |
| `login/login.component.spec.ts` | 12 | Login-Erfolg und Fehlertexte |
| `notification-bell/notification-bell.component.spec.ts` | 8 | Badge, Öffnen, Markieren |
| `registration/registration.component.spec.ts` | 12 | Registrierung, 409-Fehler, Backend nicht erreichbar |
| `nutzer.service.spec.ts` | 7 | Login-Antwort und Rückfall |
| `header/header.component.spec.ts` | 3 | Navigation, Logout |
| `staedte.service.spec.ts` | 1 | `GET /api/staedte` |

### Test-Abdeckung und Code-Qualität

- **JaCoCo** misst im Backend, welcher Anteil des Codes durch Tests ausgeführt wird (Coverage). Der Bericht entsteht in der CI mit `./mvnw test jacoco:report`.
- Im Frontend misst Vitest die Coverage (`"coverage": true` in `angular.json`, Provider `@vitest/coverage-v8`).
- **Checkstyle** prüft den Java-Code-Stil (Konfiguration `api/config/checkstyle/checkstyle.xml`). Laut Kommentar in `api/pom.xml` läuft es in der `validate`-Phase, also bei jedem Maven-Build.

---

## 8. CI-Pipeline, Docker und Projektstart

### Analogie: Die Fertigungsstraße mit Prüfstationen

Jedes Mal, wenn jemand Code hochlädt (`git push`), läuft automatisch eine **Fertigungsstraße**: Erst wird geprüft, ob der Lieferschein korrekt ausgefüllt ist (Commit-Message), dann ob das Material sauber ist (Lint), dann ob alles funktioniert (Tests). Nur wenn alles grün ist, wird verpackt (Docker-Image) und ausgeliefert (Registry, Release). Fällt eine Station durch, stoppt das Band.

- **CI (Continuous Integration):** Jede Änderung wird sofort automatisch gebaut und getestet.
- **CD (Continuous Delivery/Deployment):** Das Ergebnis ist jederzeit auslieferbar (hier: Docker-Images und GitHub Releases).

### Die Pipeline: `.github/workflows/ci.yml`

**Wann läuft sie?**
```yaml
on:
  push:
    branches: [main, dev]
    paths-ignore: ['doc/**', '**/*.md']
  pull_request:
    branches: [main, dev]
    paths-ignore: ['doc/**', '**/*.md']
  workflow_dispatch:
```
1. Bei jedem **Push** auf `main` oder `dev`.
2. Bei jedem **Pull Request** nach `main` oder `dev`.
3. `paths-ignore` – Änderungen **nur** an Dokumentation (`doc/**`, alle `.md`-Dateien) lösen keine Pipeline aus. (Auch dieses Dokument nicht.)
4. `workflow_dispatch` – man kann sie auch von Hand in GitHub starten.

Es gibt zwei Abläufe.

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

Bei einem Pull Request werden die Images nur gebaut, beim Push auf `dev` auch in die Registry hochgeladen.

| Stufe | Job | Was passiert | Wichtiger Befehl |
| :--- | :--- | :--- | :--- |
| 1 | `commitlint` | Prüft, ob Commit-Messages den **Conventional Commits** folgen (`feat: ...`, `fix: ...`). Bei PRs von `dev` nach `main` und Pushes auf `main` übersprungen. | `npx commitlint --from ... --to ...` |
| 2 | `lint` | **Checkstyle** prüft den Java-Code-Stil. | `./mvnw -B -ntp checkstyle:check` |
| 3 | `test-api` | Alle Backend-Tests (inkl. ArchUnit), Coverage-Bericht, **SBOM** (Stückliste aller Bibliotheken, CycloneDX). Berichte werden als Artefakte hochgeladen. | `./mvnw -B -ntp test jacoco:report -Dcheckstyle.skip` |
| 3 | `test-ui` | Frontend-Tests mit Vitest, Coverage, SBOM. Läuft **parallel** zu `test-api`. | `npx ng test --watch=false ...`, `npm sbom --sbom-format=cyclonedx` |
| 4 | `release-preview` | Bei PRs und auf `dev`: **Probelauf** von semantic-release – zeigt, welche Version als Nächstes käme. Es wird nichts veröffentlicht. | `node .github/scripts/release-preview.mjs` |
| 4 | `release` | Nur auf `main`: **semantic-release** berechnet aus den Commit-Messages die nächste Version, erstellt Git-Tag und GitHub Release mit JAR. | `npx semantic-release` |
| 5 | `docker` | Baut je ein Image für API und UI (Matrix). Auf `main`/`dev` Push in die **GitHub Container Registry** (`ghcr.io`), in PRs nur bauen. | `docker/build-push-action@v7` |
| 6 | `docker-release-notes` | Nach einem Release: Image-Namen und Digests in die Release Notes schreiben. | `gh release edit ...` |

**Semantic Versioning** über Commit-Typen (aus `CONTRIBUTING.md` und `.releaserc.json`):

| Commit-Typ | Wirkung auf die Version |
| :--- | :--- |
| `feat: ...` | Minor: 1.**2**.0 |
| `fix: ...`, `perf: ...` | Patch: 1.1.**1** |
| `feat!: ...` oder `BREAKING CHANGE:` | Major: **2**.0.0 |
| `refactor`, `test`, `docs`, `style`, `build`, `ci`, `chore` | kein Release |

> Stand dieser Beschreibung: `ci.yml` auf `dev`, Commit `e2190a1` (27.12.2026).

**Image-Tags** (aus dem Job `docker`): auf `main` die Version (z. B. `1.4.0` und `1.4`), `main`, `latest` und `sha-<commit>`; auf `dev` der Tag `dev` und `sha-<commit>`.

Eine Python-Hilfe (`.github/scripts/ci-summary.py`) schreibt nach jedem Job eine lesbare Zusammenfassung (Tests, Coverage, Checkstyle, SBOM) in die GitHub-Job-Übersicht.

### Branch-Strategie

Aus `CONTRIBUTING.md`:
- `main` – stabiler Stand; jeder Merge kann ein Release auslösen. Geschützt, nur per Pull Request.
- `dev` – Integrationsbranch; Feature-Branches werden per Pull Request nach `dev` gemergt.
- Feature-Branches, z. B. `feature/meldung-anlegen` oder `fix/email-validierung`.

### Docker: Die Anwendung in Containern

**Analogie:** Ein Container ist wie ein **Umzugskarton**, in dem nicht nur die Möbel (der Code), sondern auch der passende Fußboden und die Steckdosen (Java, nginx, Konfiguration) stecken. Er läuft überall gleich – „works on my machine“ gilt dann für alle.

Beide Dockerfiles sind **Multi-Stage-Builds**: Eine große „Werkstatt“-Stufe baut, eine kleine „Auslieferungs“-Stufe enthält nur das Nötigste.

**Backend: `api/Dockerfile`**

| Stufe | Basis-Image | Was passiert |
| :--- | :--- | :--- |
| `build` | `eclipse-temurin:25-jdk` | Erst nur `pom.xml` und Maven-Wrapper kopieren und Abhängigkeiten laden (wird gecacht). Dann `src/` kopieren und mit `./mvnw package -DskipTests -Dcheckstyle.skip` ein JAR bauen (Tests liefen schon in der CI). Das JAR wird in **Schichten** zerlegt (`-Djarmode=tools ... extract --layers`). |
| Laufzeit | `eclipse-temurin:25-jre` | Nur Java-Laufzeit. Eigener Nutzer `spring` (nicht root, sicherer). Die Schichten werden von „selten geändert“ zu „oft geändert“ kopiert → bessere Cache-Nutzung. Start mit `java -XX:MaxRAMPercentage=75 -jar app.jar`, Port `8080`. |

**Frontend: `app/Dockerfile`**

| Stufe | Basis-Image | Was passiert |
| :--- | :--- | :--- |
| `build` | `node:24-alpine` | `npm ci` (gecacht), dann `npx ng build --configuration production`. |
| Laufzeit | `nginxinc/nginx-unprivileged:stable-alpine` | nginx ohne root liefert die fertigen Dateien aus `dist/first-app/browser/` aus. `ENV API_URL=http://api:8080`. Port `8080`. |

**nginx-Konfiguration** (`app/nginx/default.conf.template`):
```nginx
location /api/ {
    resolver ${NGINX_LOCAL_RESOLVERS} valid=30s ipv6=off;
    set $api_upstream ${API_URL};
    proxy_pass $api_upstream;
    # ...
}
# ...
location / {
    try_files $uri $uri/ /index.html;
}
```
1. Alles unter `/api/` wird an die API weitergeleitet (`${API_URL}` ersetzt das nginx-Image beim Start).
2. Der `resolver` sorgt dafür, dass nginx auch startet, wenn die API noch nicht erreichbar ist.
3. `try_files ... /index.html` – unbekannte Pfade wie `/dashboard` liefern `index.html`. Den Rest erledigt der Angular-Router (typisch für eine **Single-Page-App**).
4. Außerdem (nicht im Ausschnitt): `.js`/`.css` werden ein Jahr gecacht, `index.html` nie.

### Docker Compose

`docker-compose.yml` startet **zwei Container**:

```yaml
services:
  api:
    image: ghcr.io/xaazaaax/cityfeedback-api:${CITYFEEDBACK_TAG:-latest}
    environment:
      SPRING_PROFILES_ACTIVE: ${SPRING_PROFILES_ACTIVE:-dev}
    ports:
      - "${API_PORT:-8081}:8080"
    restart: unless-stopped

  ui:
    image: ghcr.io/xaazaaax/cityfeedback-ui:${CITYFEEDBACK_TAG:-latest}
    environment:
      API_URL: http://api:8080
    ports:
      - "${UI_PORT:-8080}:8080"
    depends_on:
      - api
    restart: unless-stopped
```
| Zeile | Bedeutung |
| :--- | :--- |
| `image: ghcr.io/...:${CITYFEEDBACK_TAG:-latest}` | Fertiges Image aus der Registry. Ohne Angabe Tag `latest`. |
| `SPRING_PROFILES_ACTIVE: ...dev` | Profil `dev` → Testdaten werden geladen. |
| `"${API_PORT:-8081}:8080"` | Port 8080 im Container ist auf dem Rechner unter **8081** erreichbar (für Swagger und H2-Konsole). |
| `API_URL: http://api:8080` | Die UI erreicht die API im internen Docker-Netz unter dem Service-Namen `api`. |
| `"${UI_PORT:-8080}:8080"` | Die Weboberfläche ist unter **http://localhost:8080** erreichbar. |
| `depends_on: - api` | Die UI wird nach der API gestartet. |
| `restart: unless-stopped` | Bei Absturz automatisch neu starten. |

`docker-compose.build.yml` ergänzt `build: context: ./api` bzw. `./app`, um die Images **lokal** aus den Dockerfiles zu bauen (`cityfeedback-api:local`, `cityfeedback-ui:local`).

```mermaid
flowchart LR
  Nutzer["Browser"] -- "localhost:8080" --> UI["Container ui: nginx mit Angular"]
  UI -- "/api an http://api:8080" --> API["Container api: Spring Boot"]
  API --> H2[("H2 im Arbeitsspeicher")]
  Entw["Entwickler"] -- "localhost:8081 Swagger, H2-Konsole" --> API
```

### Projekt starten

**Variante A: mit Docker (empfohlen für die Präsentation)**

| Was | Linux / macOS | Windows |
| :--- | :--- | :--- |
| Menü (fragt nach) | `./start.sh` | `start.bat` (Doppelklick) oder `.\start.ps1` |
| Fertige Images ziehen | `./start.sh pull` | `.\start.ps1 pull` |
| Bestimmte Version | `./start.sh pull dev` | `.\start.ps1 pull dev` |
| Lokal bauen | `./start.sh build` | `.\start.ps1 build` |
| Logs | `./start.sh logs` | `.\start.ps1 logs` |
| Stoppen | `./start.sh stop` | `.\start.ps1 stop` |

Danach:
- Weboberfläche: http://localhost:8080
- Swagger UI: http://localhost:8081/swagger-ui.html
- H2-Konsole: http://localhost:8081/h2-console (JDBC-URL `jdbc:h2:mem:cityfeedback`, Benutzer `sa`, kein Passwort)

Das Skript prüft vorher, ob Docker und Docker Compose v2 installiert sind und der Docker-Dienst läuft. Auf Apple Silicon / ARM werden die `linux/amd64`-Images per Emulation gestartet.

**Variante B: ohne Docker (Entwicklung)**

1. Backend (JDK 25 nötig): `cd api` und `./mvnw spring-boot:run` (unter macOS/Linux vorher einmal `chmod +x mvnw`) → läuft auf Port 8080, Profil `dev` ist Standard (`spring.profiles.default=dev`).
2. Frontend (Node.js 24): `cd app`, `npm ci`, dann `npm start` (= `ng serve`) → der Proxy (`proxy.conf.js`) leitet `/api` an `localhost:8080`. Die Angular-Adresse ist standardmäßig http://localhost:4200 (dazu passt auch `@CrossOrigin(origins = "http://localhost:4200")` an den meisten Controllern).

Beim Start schreibt `config/StartInfoLogger` die Adressen von Swagger UI und OpenAPI ins Log.

---

## 9. Glossar

| Begriff | Einfache Erklärung |
| :--- | :--- |
| **Advice** | Der Code eines Aspekts, der an einer Stelle ausgeführt wird (`@Before`, `@AfterReturning`, `@AfterThrowing`, `@Around`). |
| **Aggregat** | Gruppe von Objekten, die zusammen geändert und gespeichert werden (z. B. Meldung mit Kommentaren). |
| **Aggregate Root** | Das „Deckblatt“ eines Aggregats. Nur über sie darf man das Aggregat ändern (z. B. `Meldung`). |
| **Angular** | Framework von Google für Web-Oberflächen in TypeScript. |
| **Annotation** | Markierung mit `@` im Code, die dem Framework etwas sagt (`@Service`, `@Test`). |
| **AOP** | Aspektorientierte Programmierung: übergreifende Aufgaben (Logging ...) an einer Stelle bündeln. |
| **Application Service** | Steuert einen Anwendungsfall (laden, Fachmethode, speichern), enthält selbst keine Fachregeln. |
| **ArchUnit** | Bibliothek, die Architekturregeln als Tests prüft. |
| **Aspekt** | Klasse, die eine übergreifende Aufgabe bündelt (`@Aspect`). |
| **Bean** | Ein Objekt, das Spring erzeugt und verwaltet (`@Service`, `@Component`, `@Repository` ...). |
| **Bean Validation** | Prüfregeln per Annotation (`@NotNull`, `@NotBlank`, `@Size`), ausgelöst durch `@Valid`. |
| **Bounded Context** | Abgegrenzter fachlicher Bereich mit eigener Sprache und eigenem Modell (wie ein Amt). |
| **CI/CD** | Automatisches Bauen, Testen (CI) und Ausliefern (CD) bei jeder Änderung. |
| **Checkstyle** | Werkzeug, das den Java-Code-Stil prüft (Linting). |
| **Command** | Einfacher Datenbehälter, der einen Anwendungsfall beschreibt (`ReicheMeldungEinCommand`). |
| **Commitlint / Conventional Commits** | Regeln für Commit-Nachrichten (`feat:`, `fix:` ...), automatisch geprüft. |
| **Context Map** | Bild, das zeigt, wie Bounded Contexts zusammenhängen. |
| **Controller** | Klasse, die HTTP-Anfragen annimmt (`@RestController`). |
| **Core / Supporting / Generic Subdomain** | Kerngeschäft / unterstützend / allgemein üblich. |
| **Cross-cutting Concern** | Übergreifende Aufgabe: wird überall gebraucht, gehört fachlich nirgendwohin (Logging, Transaktionen). |
| **Dependency Injection** | Ein Objekt bekommt seine Helfer von außen (vom Framework), statt sie selbst zu erzeugen. |
| **Dependency Inversion** | Innere Schichten definieren Interfaces, äußere Schichten setzen sie um. |
| **Docker / Container / Image** | Image = Bauplan eines Containers; Container = laufende, abgeschottete Umgebung mit allem Nötigen. |
| **Docker Compose** | Startet mehrere Container gemeinsam aus einer YAML-Datei. |
| **Domain / Domäne** | Das Fachgebiet (hier: Meldungen an die Stadt) bzw. die Schicht mit den Fachregeln. |
| **Domain Event** | Nachricht „etwas Fachliches ist passiert“ (`MeldungEingereicht`). |
| **Domain Service** | Fachlogik, die zu keinem einzelnen Objekt gehört (`MeldungsAuswertung`). |
| **DTO** | Data Transfer Object: einfacher Datenbehälter für die Übertragung (JSON), z. B. `MeldungAusgabeDto`. |
| **Entity / Entität** | Objekt mit eigener Identität (Id), die über die Zeit gleich bleibt. |
| **enum** | Feste Liste erlaubter Werte (`Status`, `Kategorie`). |
| **Factory-Methode** | Statische Methode, die ein gültiges Objekt erzeugt (`Meldung.erstelleMeldung`). |
| **`filter` / `map` / `reduce`** | Stream-Operationen: aussortieren / umwandeln / zu einem Wert zusammenfassen. |
| **Funktionales Interface** | Interface mit genau einer abstrakten Methode; passt zu Lambdas (`MeldungsKriterium`). |
| **GHCR** | GitHub Container Registry: Ablage für Docker-Images. |
| **H2** | Kleine Java-Datenbank, hier im Arbeitsspeicher. |
| **HTTP-Statuscodes** | 200 OK, 201 Created, 204 No Content, 400 Bad Request, 404 Not Found, 409 Conflict. |
| **Invariante** | Regel, die immer gelten muss (z. B. „aus ERLEDIGT gibt es keinen Statuswechsel“). |
| **JaCoCo** | Misst die Testabdeckung (Coverage) im Java-Code. |
| **Join Point** | Stelle im Programm, an der ein Aspekt eingreifen kann (bei Spring: Methodenaufruf). |
| **JPA** | Java-Standard, um Objekte in relationalen Datenbanken zu speichern. |
| **JSON** | Textformat für Daten: `{"schluessel": "wert"}`. |
| **Lambda** | Namenlose Mini-Funktion: `meldung -> meldung.istOffen()`. |
| **Mapper** | Übersetzt zwischen Domain-Objekt und Datenbank-Objekt (`MeldungMapper`). |
| **Methodenreferenz** | Kurzform eines Lambdas: `Meldung::istOffen`. |
| **Mock** | Attrappe für Tests, die echtes Verhalten vortäuscht. |
| **nginx** | Webserver; liefert hier das Frontend aus und leitet `/api` weiter. |
| **Observable** | RxJS-Objekt für Werte, die später (asynchron) ankommen; wird mit `subscribe` abgeholt. |
| **Optional** | Schachtel mit einem oder keinem Wert – Alternative zu `null`. |
| **Pointcut** | Ausdruck, der festlegt, an welchen Join Points ein Advice greift. |
| **Policy** | Regel „wenn Ereignis X, dann tue Y“ (`BenachrichtigungPolicy`). |
| **Problem Details** | Standardformat (RFC 9457) für Fehlerantworten im JSON. |
| **Profil (Spring)** | Konfigurationsvariante, z. B. `dev` (mit Testdaten) oder `test` (leere DB). |
| **Proxy** | Stellvertreter-Objekt, das Aufrufe abfängt und weiterleitet (Grundlage von Spring AOP und `@Transactional`). |
| **Published Language** | Die „veröffentlichte Sprache“ eines Kontexts – hier die Domain Events. |
| **record** | Java-Kurzschreibweise für unveränderliche Datenklassen. |
| **Repository** | „Aktenschrank“ zum Speichern und Laden ganzer Aggregate. |
| **REST** | Architekturstil für Web-APIs mit HTTP-Methoden und Ressourcen-Pfaden. |
| **Router** | Angular-Teil, der je nach Adresse die passende Komponente zeigt. |
| **RxJS** | Bibliothek für Observables im Frontend (`of`, `interval`, `forkJoin`, `switchMap` ...). |
| **SBOM** | Software Bill of Materials: Stückliste aller verwendeten Bibliotheken. |
| **sealed interface** | Interface, das nur bestimmte Klassen umsetzen dürfen (`MeldungEvent`). |
| **Semantic Release / SemVer** | Automatische Versionsnummer MAJOR.MINOR.PATCH aus den Commit-Nachrichten. |
| **Service (Angular)** | Klasse mit `@Injectable`, die z. B. HTTP-Aufrufe kapselt. |
| **Shared Kernel** | Kleiner gemeinsamer Teil, den mehrere Kontexte nutzen (`shared/Id`). |
| **Signal (Angular)** | Reaktiver Wert; ändert er sich, aktualisiert Angular die Oberfläche. |
| **Spring Boot** | Java-Framework, das eine Webanwendung mit wenig Konfiguration startet. |
| **Standalone-Komponente** | Angular-Komponente ohne NgModule, die ihre Abhängigkeiten selbst importiert. |
| **Stream** | „Fließband“ für Daten in Java (`liste.stream().filter(...).toList()`). |
| **Swagger / OpenAPI** | Automatische, ausprobierbare API-Dokumentation. |
| **Transaktion** | „Alles oder nichts“ beim Speichern (`@Transactional`). |
| **TypeScript** | JavaScript mit Typen; Sprache des Frontends. |
| **Ubiquitous Language** | Gemeinsame Fachsprache von Fachleuten und Entwicklern, auch im Code. |
| **UUID** | Weltweit praktisch eindeutige Kennung (128 Bit). |
| **Value Object** | Objekt ohne Identität, nur durch Werte bestimmt, unveränderlich (`Email`). |
| **Vitest** | Test-Werkzeug für das Frontend. |
| **Weaving** | Verbinden von Aspekt und Fachcode; bei Spring zur Laufzeit über Proxys. |

---

## 10. Mögliche Prüfungsfragen

### Allgemein und Architektur

1. **Was macht CityFeedback?**
   Bürger melden Probleme in ihrer Stadt (Schlagloch, Müll ...). Bearbeiter der Stadt übernehmen, kommentieren und schließen die Meldungen ab. Bürger werden bei jeder Änderung benachrichtigt.

2. **Welche Technologien nutzt ihr?**
   Frontend: Angular (TypeScript), Tests mit Vitest. Backend: Java 25, Spring Boot, JPA, H2, ArchUnit. Betrieb: Docker, nginx, GitHub Actions.

3. **Beschreibe den Weg eines Requests vom Button bis zur Datenbank.**
   Komponente → Angular-Service (`HttpClient`) → `/api` (Proxy/nginx) → Controller (DTO validieren, Command bauen) → Application-Service (laden, Fachmethode, speichern, Events veröffentlichen) → Domain (Regeln) → Repository-Interface → JPA-Implementierung → H2. Die Antwort geht als DTO/JSON zurück.

4. **Warum gibt es DTOs, Commands und Domain-Objekte – ist das nicht dreimal dasselbe?**
   Jede Schicht hat ihr eigenes Modell. DTOs tragen REST-/Swagger-/Validierungs-Annotationen, Commands sind die Eingabe der Application-Schicht, Domain-Objekte enthalten die Regeln. So hängt keine innere Schicht von einer äußeren ab.

5. **Wie werden Fehler zu HTTP-Statuscodes?**
   Über `@RestControllerAdvice`-Klassen je Kontext, z. B. `MeldungExceptionHandler`: nicht gefunden → 404, `IllegalStateException` → 409, `IllegalArgumentException` → 400. Format: Problem Details.

6. **Wo werden die Daten gespeichert und was passiert beim Neustart?**
   In einer H2-Datenbank im Arbeitsspeicher. Beim Neustart sind die Daten weg; im Profil `dev` werden zehn Meldungen mit passenden Bürgern, Bearbeitern und Benachrichtigungen neu angelegt.

### DDD

7. **Was ist ein Bounded Context? Welche habt ihr?**
   Ein abgegrenzter Fachbereich mit eigenem Modell. Im Code: `meldungsverwaltung` (Core), `benachrichtigung` (Supporting), `nutzerverwaltung` und `stadtverwaltung` (Generic).

8. **Wie kommunizieren die Kontexte miteinander?**
   Nur über UUIDs als Werte und über die Domain Events der Meldungsverwaltung (Published Language). Klassen anderer Kontexte werden nicht importiert. Ausnahme: der Shared Kernel `shared/Id`.

9. **Was ist der Shared Kernel und warum ist er so klein?**
   `shared/Id`, ein record um eine UUID. Er ist fachneutral, damit kein Kontext über ihn an Fachklassen eines anderen gekoppelt wird. ArchUnit prüft, dass er nur von Java abhängt.

10. **Was ist der Unterschied zwischen Entity und Value Object?**
    Entity: hat eine Identität (Id), `equals` vergleicht nur die Id (z. B. `Meldung`). Value Object: keine Identität, nur Werte, unveränderlich, prüft sich selbst (z. B. `Email`, `MeldungInhalt`).

11. **Was ist eine Aggregate Root? Nenne ein Beispiel.**
    Der einzige Zugangspunkt zu einem Aggregat. `Meldung` verwaltet ihre Kommentare; man bekommt die Liste nur schreibgeschützt (`Collections.unmodifiableList`) und kann nur über `kommentieren(...)` etwas hinzufügen.

12. **Wo steht die Regel, welche Statuswechsel erlaubt sind?**
    In `Status.kannWechselnNach(...)`. `Meldung.wechsleStatus(...)` nutzt sie und wirft sonst eine `IllegalStateException`.

13. **Warum gibt es `erstelleMeldung` und `rekonstruiere`?**
    `erstelleMeldung` legt fachlich neu an (neue Id, Status `EINGEREICHT`, Event `MeldungEingereicht`). `rekonstruiere` stellt aus der Datenbank wieder her – ohne Events, denn Laden ist kein fachliches Ereignis.

14. **Warum liegt das Repository-Interface in der Domain, die Implementierung aber in der Infrastruktur?**
    Dependency Inversion: Die Domain sagt, was sie braucht; die Technik liefert es. So bleibt die Domain frei von JPA, und in Tests kann man ein Repository im Speicher einsetzen.

15. **Warum enthalten die Domain Events Strings statt des `Status`-Enums?**
    Damit die Benachrichtigung keine Klasse der Meldungsverwaltung importieren muss. ArchUnit-Regel `domainEventsSindEinfacheWerte`.

16. **Warum entsteht beim Kommentieren kein `MeldungStatusGeaendert`?**
    Sonst bekäme der Bürger für einen Vorgang zwei Nachrichten. Es gibt bewusst nur `MeldungKommentiert`.

17. **Wann genau wird eine Benachrichtigung erzeugt?**
    Nach dem erfolgreichen Commit der Meldungs-Transaktion (`@TransactionalEventListener`, Phase `AFTER_COMMIT`), in einer eigenen neuen Transaktion (`REQUIRES_NEW`). Schlägt der Anwendungsfall fehl, gibt es keine Benachrichtigung.

18. **Wo wird geprüft, dass eine E-Mail nur einmal vergeben ist – und warum dort?**
    Im `BuergerService` bzw. `BearbeiterService` mit `repository.existsByEmail(...)`. Ein einzelnes Aggregat kennt die anderen nicht, deshalb ist das eine Regel der Anwendungsschicht.

### AOP

19. **Was ist eine übergreifende Aufgabe (Cross-Cutting Concern)? Beispiele?**
    Eine Aufgabe, die überall gebraucht wird, aber fachlich nirgends hingehört: Logging, Transaktionen, Sicherheit, Zeitmessung.

20. **Erkläre Join Point, Pointcut, Advice und Weaving am Projekt.**
    Join Point: ein Methodenaufruf einer Spring-Bean. Pointcut: z. B. `within(...benachrichtigung.application..*)`. Advice: z. B. `@Before protokolliereAufruf`. Weaving: Spring baut zur Laufzeit einen Proxy um Policy und Service.

21. **Welche Advices nutzt ihr und wofür?**
    `@Before`: Aufruf mit Argumenten loggen. `@AfterReturning`: Ergebnis der Service-Abfragen loggen (Listen nur mit Anzahl). `@AfterThrowing`: fachliche Fehler als WARN, technische als ERROR. `@Around`: Dauer der Event-Verarbeitung messen, ab 500 ms WARN.

22. **Was passiert, wenn man in `@Around` `proceed()` vergisst?**
    Die echte Methode wird nie ausgeführt – die Policy würde keine Benachrichtigung speichern.

23. **Ist `@Transactional` auch AOP?**
    Ja. Spring legt auch dafür einen Proxy um die Bean, der die Transaktion öffnet und schließt.

24. **Wie testet ihr den Aspekt?**
    Ohne Spring mit `AspectJProxyFactory` (`BenachrichtigungLoggingAspectTest`) und im ganzen Spring-Kontext (`BenachrichtigungIntegrationTest`). Das Log wird mit einem `ListAppender` mitgeschnitten.

### Funktionale Programmierung

25. **Was ist ein Lambda, was eine Methodenreferenz?**
    Lambda: namenlose Funktion `m -> m.istOffen()`. Methodenreferenz: Kurzform `Meldung::istOffen`.

26. **Was macht `alleOffenenMeldungen()`?**
    Lädt alle Meldungen, filtert mit `.filter(Meldung::istOffen)` und sammelt sie in einer Liste. Die Regel „offen“ steht einmal in `Status.istAbgeschlossen` und `Meldung.istOffen`.

27. **Was ist `MeldungsKriterium` und warum nicht einfach `Predicate`?**
    Ein eigenes `@FunctionalInterface` (`Meldung -> boolean`) mit `und`, `oder`, `nicht` und Fabrikmethoden wie `inStadt`, `mitKategorie`, `offen`. Es trägt einen fachlichen Namen (Ubiquitous Language).

28. **Wie funktioniert `erstelleStatistik` mit optionalen Filtern?**
    Jeder gesetzte Parameter wird per `Optional.map` zu einem Kriterium, leere fallen mit `flatMap(Optional::stream)` weg, `reduce(alle(), und)` verknüpft den Rest. `alle()` ist das neutrale Startelement.

29. **Was macht das verschachtelte `groupingBy`?**
    Erst Gruppen pro Stadt, darin Gruppen pro Status (in einer `EnumMap`), in jeder Gruppe wird mit `counting()` gezählt. Ergebnis: `Map<UUID, Map<Status, Long>>`.

30. **Warum liefert `haeufigsteKategorie` ein `Optional`?**
    Wenn keine Meldung passt, gibt es keine häufigste Kategorie. `Optional` macht das im Typ sichtbar statt `null` zu liefern. Im JSON wird daraus `null` (`orElse(null)` im DTO).

31. **Was hat sich in Bereich 3 durch `Optional` verbessert?**
    Statt einer mit `null` vorbelegten Hilfsvariable liefert `statuswechselBeiZuweisung()` ein `Optional<Status>`; das Event wird mit `ifPresent(this::registriereStatuswechsel)` registriert. Neue Abfragen `zugewiesenerBearbeiter()` und `hatBearbeiter()`.

32. **Wie wird aus einem `Optional` eine HTTP-Antwort 200 oder 204?**
    In `MeldungController.zugewiesenerBearbeiter`: `.map(BearbeiterAusgabeDto::new).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build())`.

33. **Was ist eine reine Funktion? Beispiel?**
    Gleiche Eingabe → gleiche Ausgabe, keine Nebenwirkungen. Die statischen Methoden in `MeldungsAuswertung`.

### Frontend

34. **Wie ist das Frontend aufgebaut?**
    Standalone-Komponenten (Home, Login, Registration, Dashboard, Header, Footer, NotificationBell), Routing in `app.config.ts`, Services für HTTP (`MeldungenService`, `NutzerService`, `StaedteService`, `BenachrichtigungenService`) und `SessionService` für den eingeloggten Nutzer.

35. **Wie merkt sich die App, wer eingeloggt ist?**
    `SessionService` speichert die `NutzerSitzung` (Id, Rolle, Stadt) in einem Angular-Signal und im `sessionStorage` des Browsers.

36. **Gibt es Route Guards oder Interceptors?**
    Nein. Das Dashboard prüft in `ngOnInit`, ob ein Nutzer eingeloggt ist, und leitet sonst zu `/login`. Es gibt keine Passwörter und keine Tokens – der Login prüft nur die E-Mail.

37. **Wie kommen neue Benachrichtigungen in die Glocke?**
    Per Polling: Alle 30 Sekunden (`interval(30_000)`) wird die Anzahl ungelesener bzw. die Liste neu geladen. Die API kennt kein Push.

38. **Wie erreicht das Frontend die API, ohne die Adresse fest einzutragen?**
    Alle Aufrufe gehen relativ an `/api/...`. In der Entwicklung leitet `proxy.conf.js` an `localhost:8080`, in Docker leitet nginx an `http://api:8080`.

### Tests, CI und Docker

39. **Was prüft der `ArchitekturTest`?**
    Sieben Regeln: Domain frameworkfrei und unabhängig von anderen Schichten, Application kennt keine äußeren Schichten, Infrastruktur kennt keine REST-Schicht, Kontexte unabhängig (außer `shared` und Meldungs-Events), Shared Kernel nur von Java abhängig, Domain Events nur aus einfachen Java-Typen.

40. **Welche Stufen hat eure Pipeline?**
    commitlint → Checkstyle → Tests API und UI (parallel, mit Coverage und SBOM) → Release-Vorschau (PR/dev) bzw. semantic-release (main) → Docker-Images bauen und nach GHCR pushen → Images in den Release Notes verlinken.

41. **Wie entsteht die Versionsnummer?**
    semantic-release liest die Commit-Messages (Conventional Commits): `fix` → Patch, `feat` → Minor, Breaking Change → Major.

42. **Warum Multi-Stage-Dockerfiles?**
    Die Build-Stufe enthält JDK/Node und Werkzeuge, das Laufzeit-Image nur JRE bzw. nginx und das fertige Ergebnis. Das Image wird kleiner und sicherer; außerdem laufen beide ohne root.

43. **Wie startet man das ganze Projekt?**
    `./start.sh` (bzw. `start.bat`/`start.ps1`) oder `docker compose pull && docker compose up -d`. Weboberfläche auf Port 8080, Swagger und H2-Konsole auf Port 8081.

