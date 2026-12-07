package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain Event: Ein Bearbeiter hat eine Meldung kommentiert.
 *
 * @param kommentarBetreff Betreff des neuen Kommentars
 * @param bearbeiterId     Id des kommentierenden Bearbeiters
 */
public record MeldungKommentiert(UUID meldungId, UUID melderId, String betreff, String kommentarBetreff,
                                 UUID bearbeiterId, LocalDateTime zeitpunkt) implements MeldungEvent {

    public MeldungKommentiert {
        Objects.requireNonNull(meldungId, "MeldungId darf nicht null sein.");
        Objects.requireNonNull(melderId, "MelderId darf nicht null sein.");
        Objects.requireNonNull(betreff, "Betreff darf nicht null sein.");
        Objects.requireNonNull(kommentarBetreff, "Kommentar-Betreff darf nicht null sein.");
        Objects.requireNonNull(bearbeiterId, "BearbeiterId darf nicht null sein.");
        Objects.requireNonNull(zeitpunkt, "Zeitpunkt darf nicht null sein.");
    }
}
