package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain Event: Ein Bürger hat eine neue Meldung eingereicht.
 *
 * @param kategorie Name der Kategorie (z. B. "VERKEHR")
 */
public record MeldungEingereicht(UUID meldungId, UUID melderId, String betreff, String kategorie,
                                 LocalDateTime zeitpunkt) implements MeldungEvent {

    public MeldungEingereicht {
        Objects.requireNonNull(meldungId, "MeldungId darf nicht null sein.");
        Objects.requireNonNull(melderId, "MelderId darf nicht null sein.");
        Objects.requireNonNull(betreff, "Betreff darf nicht null sein.");
        Objects.requireNonNull(kategorie, "Kategorie darf nicht null sein.");
        Objects.requireNonNull(zeitpunkt, "Zeitpunkt darf nicht null sein.");
    }
}
