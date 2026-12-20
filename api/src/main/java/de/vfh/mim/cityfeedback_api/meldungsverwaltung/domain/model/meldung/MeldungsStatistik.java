package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Value Object: Ergebnis einer Auswertung der Meldungen.
 *
 * @param anzahlProStadtUndStatus Stadt-ID -> (Status -> Anzahl); Städte ohne passende Meldung fehlen
 * @param gesamt                  Summe aller gezählten Meldungen
 * @param haeufigsteKategorie     häufigste Kategorie, leer wenn keine Meldung passt
 */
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
