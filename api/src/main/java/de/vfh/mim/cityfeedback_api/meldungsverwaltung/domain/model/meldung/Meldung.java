package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEingereicht;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEvent;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungKommentiert;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungStatusGeaendert;
import de.vfh.mim.cityfeedback_api.shared.Id;

/**
 * Aggregate Root Meldung (Bounded Context: Meldungsverwaltung).
 * <p>
 * Eine Meldung wird von einem Bürger eingereicht und von einem Bearbeiter
 * bearbeitet. Der Lebenszyklus folgt dem Workflow:
 * {@code EINGEREICHT → IN_BEARBEITUNG → KOMMENTIERT → ERLEDIGT | ABGELEHNT}.
 * Eine Zuordnung kann vor der ersten Kommentierung auf {@code EINGEREICHT}
 * zurückgesetzt werden.
 * <p>
 * Bürger und Bearbeiter werden nur über ihre UUID referenziert, es werden
 * keine Klassen aus der Nutzerverwaltung importiert.
 * <p>
 * Kommentare sind Value Objects innerhalb dieses Aggregats und werden über
 * die Meldung verwaltet. Nur Bearbeiter dürfen kommentieren.
 * <p>
 * <b>Domain Events:</b> Fachlich relevante Änderungen (Einreichen, Statuswechsel,
 * Kommentar) werden als {@link MeldungEvent} gesammelt. Der Anwendungsservice
 * entnimmt sie nach dem Speichern mit {@link #entnehmeDomainEvents()} und
 * veröffentlicht sie. Beim Rekonstruieren aus der Datenbank entstehen keine Events.
 */
public class Meldung {

    private final Id id;
    private MeldungInhalt inhalt;
    private Kategorie kategorie;
    private Status status;
    private final UUID melderId;
    private final UUID stadtId;
    private UUID bearbeiterId;
    private final List<Kommentar> kommentare;
    private final List<MeldungEvent> domainEvents = new ArrayList<>();

    private Meldung(Id id, MeldungInhalt inhalt, Kategorie kategorie, Status status,
            UUID melderId, UUID stadtId, UUID bearbeiterId, List<Kommentar> kommentare) {
        this.id = Objects.requireNonNull(id, "Id darf nicht null sein.");
        this.inhalt = Objects.requireNonNull(inhalt, "Inhalt darf nicht null sein.");
        this.kategorie = Objects.requireNonNull(kategorie, "Kategorie darf nicht null sein.");
        this.status = Objects.requireNonNull(status, "Status darf nicht null sein.");
        this.melderId = Objects.requireNonNull(melderId, "MelderId darf nicht null sein.");
        this.stadtId = Objects.requireNonNull(stadtId, "StadtId darf nicht null sein.");
        this.bearbeiterId = bearbeiterId; // darf null sein (noch nicht zugewiesen)
        this.kommentare = new ArrayList<>(Objects.requireNonNull(kommentare, "Kommentarliste darf nicht null sein."));
    }

    // --- Factory -----------------------------------------------------------

    /**
     * Factory-Methode: erzeugt eine neue Meldung mit Status
     * {@link Status#EINGEREICHT}.
     *
     * @param melderId  UUID des meldenden Bürgers
     * @param kategorie Kategorie der Meldung
     * @param betreff   Betreff der Meldung
     * @param text      Text der Meldung
     * @throws NullPointerException     wenn ein Pflichtwert fehlt
     * @throws IllegalArgumentException bei ungültigen Werten
     */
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

    /**
     * Stellt eine bereits existierende Meldung wieder her (z. B. aus der
     * Datenbank).
     */
    public static Meldung rekonstruiere(Id id, MeldungInhalt inhalt, Kategorie kategorie,
            Status status, UUID melderId, UUID stadtId, UUID bearbeiterId,
            List<Kommentar> kommentare) {
        return new Meldung(id, inhalt, kategorie, status, melderId, stadtId, bearbeiterId, kommentare);
    }

    // --- Fachmethoden -------------------------------------------------------

    /**
     * Prüft, ob die Meldung noch offen ist (also weder {@link Status#ERLEDIGT}
     * noch {@link Status#ABGELEHNT}).
     */
    public boolean istOffen() {
        return !this.status.istAbgeschlossen();
    }

    /**
     * Weist einen Bearbeiter zu. Eingereichte Meldungen wechseln zu
     * {@link Status#IN_BEARBEITUNG}; kommentierte Meldungen behalten ihren Status.
     *
     * @param bearbeiterId UUID des zugewiesenen Bearbeiters
     * @throws IllegalStateException wenn der Status den Wechsel nicht erlaubt
     */
    public void bearbeiterZuweisen(UUID bearbeiterId) {
        Objects.requireNonNull(bearbeiterId, "BearbeiterId darf nicht null sein.");
        Optional<Status> alterStatus = statuswechselBeiZuweisung();
        this.bearbeiterId = bearbeiterId;
        // Event nur bei echtem Statuswechsel (nicht beim erneuten Zuweisen einer kommentierten Meldung)
        alterStatus.ifPresent(this::registriereStatuswechsel);
    }

    /**
     * Liefert den alten Status, wenn die Zuweisung einen Statuswechsel auslöst.
     * Kommentierte Meldungen behalten ihren Status (leeres Optional), dürfen aber
     * nur ohne bestehenden Bearbeiter neu zugewiesen werden.
     *
     * @throws IllegalStateException wenn bereits ein Bearbeiter zugeordnet ist oder
     *                               der Status den Wechsel nicht erlaubt
     */
    private Optional<Status> statuswechselBeiZuweisung() {
        if (status == Status.KOMMENTIERT) {
            if (hatBearbeiter()) {
                throw new IllegalStateException("Meldung ist bereits einem Bearbeiter zugeordnet.");
            }
            return Optional.empty();
        }
        return Optional.of(wechsleStatus(Status.IN_BEARBEITUNG));
    }

    /**
     * Hebt die Bearbeiterzuordnung auf. Vor der ersten Kommentierung wird der
     * Status auf {@link Status#EINGEREICHT} zurückgesetzt; danach bleibt er
     * {@link Status#KOMMENTIERT}.
     *
     * @throws IllegalStateException wenn keine Zuordnung besteht oder die Meldung abgeschlossen ist
     */
    public void hebeBearbeiterZuordnungAuf() {
        zugewiesenerBearbeiter()
                .orElseThrow(() -> new IllegalStateException("Meldung ist keinem Bearbeiter zugeordnet."));
        if (status != Status.KOMMENTIERT) {
            wechsleStatus(Status.EINGEREICHT);
        }
        bearbeiterId = null;
    }

    /**
     * Fügt einen Kommentar hinzu und setzt den Status auf
     * {@link Status#KOMMENTIERT}.
     * Nur Bearbeiter dürfen kommentieren.
     *
     * @param erstellerId UUID des kommentierenden Bearbeiters
     * @param betreff     Betreff des Kommentars
     * @param text        Text des Kommentars
     * @throws NullPointerException     wenn ein Pflichtwert fehlt
     * @throws IllegalArgumentException wenn Betreff oder Text leer ist
     * @throws IllegalStateException    wenn der Status den Wechsel nicht erlaubt
     */
    public void kommentieren(UUID erstellerId, String betreff, String text) {
        // erst den Kommentar prüfen, dann den Status wechseln: kein halb geänderter Zustand
        Kommentar kommentar = Kommentar.of(erstellerId, betreff, text);
        wechsleStatus(Status.KOMMENTIERT);
        this.kommentare.add(kommentar);
        // bewusst nur ein Event (kein zusätzliches MeldungStatusGeaendert), siehe MeldungKommentiert
        domainEvents.add(new MeldungKommentiert(id.value(), melderId, inhalt.betreff(),
                kommentar.betreff(), erstellerId, kommentar.erstellZeitpunkt()));
    }

    /**
     * Markiert die Meldung als erledigt.
     *
     * @throws IllegalStateException wenn der Status den Wechsel nicht erlaubt
     */
    public void erledigen() {
        registriereStatuswechsel(wechsleStatus(Status.ERLEDIGT));
    }

    /**
     * Lehnt die Meldung ab.
     *
     * @throws IllegalStateException wenn der Status den Wechsel nicht erlaubt
     */
    public void ablehnen() {
        registriereStatuswechsel(wechsleStatus(Status.ABGELEHNT));
    }

    /**
     * Wechselt den Status, falls erlaubt.
     *
     * @return der bisherige Status
     */
    private Status wechsleStatus(Status neuerStatus) {
        if (!this.status.kannWechselnNach(neuerStatus)) {
            throw new IllegalStateException(
                    "Statuswechsel von " + this.status + " nach " + neuerStatus + " ist nicht erlaubt.");
        }
        Status alterStatus = this.status;
        this.status = neuerStatus;
        return alterStatus;
    }

    private void registriereStatuswechsel(Status alterStatus) {
        domainEvents.add(new MeldungStatusGeaendert(id.value(), melderId, inhalt.betreff(),
                alterStatus.name(), status.name(), LocalDateTime.now()));
    }

    // --- Domain Events ------------------------------------------------------

    /**
     * Gibt alle seit dem letzten Aufruf gesammelten Domain Events zurück und leert die Liste.
     * Wird vom Anwendungsservice nach dem Speichern aufgerufen.
     */
    public List<MeldungEvent> entnehmeDomainEvents() {
        List<MeldungEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    // --- Getter -------------------------------------------------------------

    public Id getId() {
        return id;
    }

    public MeldungInhalt getInhalt() {
        return inhalt;
    }

    public Kategorie getKategorie() {
        return kategorie;
    }

    public Status getStatus() {
        return status;
    }

    public UUID getMelderId() {
        return melderId;
    }

    public UUID getStadtId() {
        return stadtId;
    }

    public UUID getBearbeiterId() {
        return bearbeiterId;
    }

    /**
     * Zugewiesener Bearbeiter; leer, wenn die Meldung niemandem zugeordnet ist.
     */
    public Optional<UUID> zugewiesenerBearbeiter() {
        return Optional.ofNullable(bearbeiterId);
    }

    /**
     * Prüft, ob der Meldung ein Bearbeiter zugeordnet ist.
     */
    public boolean hatBearbeiter() {
        return zugewiesenerBearbeiter().isPresent();
    }

    /**
     * Gibt eine unveränderliche Sicht auf die Kommentarliste zurück.
     */
    public List<Kommentar> getKommentare() {
        return Collections.unmodifiableList(kommentare);
    }

    // --- Identität (Entity-Semantik) ----------------------------------------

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

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Meldung{id=" + id + ", status=" + status + ", kategorie=" + kategorie
                + ", betreff=" + inhalt.betreff() + "}";
    }
}
