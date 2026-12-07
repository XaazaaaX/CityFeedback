package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain Event: Der Status einer Meldung hat sich geändert
 * (Bearbeiter zugewiesen, erledigt oder abgelehnt).
 * <p>
 * Ein Statuswechsel durch einen Kommentar wird nicht hierüber, sondern über
 * {@link MeldungKommentiert} gemeldet, damit Empfänger nicht zwei Ereignisse
 * für denselben Vorgang erhalten.
 *
 * @param alterStatus Name des bisherigen Status (z. B. "EINGEREICHT")
 * @param neuerStatus Name des neuen Status (z. B. "IN_BEARBEITUNG")
 */
public record MeldungStatusGeaendert(UUID meldungId, UUID melderId, String betreff, String alterStatus,
                                     String neuerStatus, LocalDateTime zeitpunkt) implements MeldungEvent {

    public MeldungStatusGeaendert {
        Objects.requireNonNull(meldungId, "MeldungId darf nicht null sein.");
        Objects.requireNonNull(melderId, "MelderId darf nicht null sein.");
        Objects.requireNonNull(betreff, "Betreff darf nicht null sein.");
        Objects.requireNonNull(alterStatus, "Alter Status darf nicht null sein.");
        Objects.requireNonNull(neuerStatus, "Neuer Status darf nicht null sein.");
        Objects.requireNonNull(zeitpunkt, "Zeitpunkt darf nicht null sein.");
    }
}
