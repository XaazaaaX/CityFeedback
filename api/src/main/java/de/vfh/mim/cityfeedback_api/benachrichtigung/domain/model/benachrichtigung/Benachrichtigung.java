package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate Root Benachrichtigung (Bounded Context: Benachrichtigung).
 * <p>
 * Eine Benachrichtigung informiert einen Bürger über eine Änderung an seiner Meldung.
 * Bürger und Meldung werden nur über ihre UUID referenziert; es werden keine Klassen
 * aus der Nutzer- oder Meldungsverwaltung importiert.
 * <p>
 * Neue Benachrichtigungen sind ungelesen. Der Bürger kann sie als gelesen markieren.
 */
public class Benachrichtigung {

    private final Id id;
    private final UUID empfaengerId;
    private final UUID meldungId;
    private final BenachrichtigungsArt art;
    private final Nachricht nachricht;
    private final LocalDateTime erstelltAm;
    private boolean gelesen;

    private Benachrichtigung(Id id, UUID empfaengerId, UUID meldungId, BenachrichtigungsArt art,
                             Nachricht nachricht, LocalDateTime erstelltAm, boolean gelesen) {
        this.id = Objects.requireNonNull(id, "Id darf nicht null sein.");
        this.empfaengerId = Objects.requireNonNull(empfaengerId, "EmpfaengerId darf nicht null sein.");
        this.meldungId = Objects.requireNonNull(meldungId, "MeldungId darf nicht null sein.");
        this.art = Objects.requireNonNull(art, "Art darf nicht null sein.");
        this.nachricht = Objects.requireNonNull(nachricht, "Nachricht darf nicht null sein.");
        this.erstelltAm = Objects.requireNonNull(erstelltAm, "Erstellzeitpunkt darf nicht null sein.");
        this.gelesen = gelesen;
    }

    // --- Factory -----------------------------------------------------------

    /**
     * Factory-Methode: erzeugt eine neue, ungelesene Benachrichtigung mit neuer Id.
     *
     * @param empfaengerId Id des Bürgers, der benachrichtigt wird
     * @param meldungId    Id der Meldung, um die es geht
     * @param art          Anlass der Benachrichtigung
     * @param nachricht    Betreff und Text
     * @param erstelltAm   Zeitpunkt des auslösenden Ereignisses
     */
    public static Benachrichtigung erstelle(UUID empfaengerId, UUID meldungId, BenachrichtigungsArt art,
                                            Nachricht nachricht, LocalDateTime erstelltAm) {
        return new Benachrichtigung(Id.neu(), empfaengerId, meldungId, art, nachricht, erstelltAm, false);
    }

    /**
     * Stellt eine gespeicherte Benachrichtigung wieder her (nur für die Persistenz).
     */
    public static Benachrichtigung rekonstruiere(Id id, UUID empfaengerId, UUID meldungId, BenachrichtigungsArt art,
                                                 Nachricht nachricht, LocalDateTime erstelltAm, boolean gelesen) {
        return new Benachrichtigung(id, empfaengerId, meldungId, art, nachricht, erstelltAm, gelesen);
    }

    // --- Fachmethoden -------------------------------------------------------

    /**
     * Markiert die Benachrichtigung als gelesen. Mehrfaches Markieren ändert nichts.
     */
    public void markiereAlsGelesen() {
        this.gelesen = true;
    }

    // --- Getter -------------------------------------------------------------

    public Id getId() {
        return id;
    }

    public UUID getEmpfaengerId() {
        return empfaengerId;
    }

    public UUID getMeldungId() {
        return meldungId;
    }

    public BenachrichtigungsArt getArt() {
        return art;
    }

    public Nachricht getNachricht() {
        return nachricht;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }

    public boolean istGelesen() {
        return gelesen;
    }

    // --- Identität (Entity-Semantik) ----------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Benachrichtigung other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** Ohne Nachrichtentext, damit beim Logging keine Inhalte in die Logdateien gelangen. */
    @Override
    public String toString() {
        return "Benachrichtigung{id=" + id + ", art=" + art + ", meldungId=" + meldungId
                + ", empfaengerId=" + empfaengerId + ", gelesen=" + gelesen + "}";
    }
}
