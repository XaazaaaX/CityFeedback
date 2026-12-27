package de.vfh.mim.cityfeedback_api.meldungsverwaltung.interfaces.rest.dto;

import java.util.Map;
import java.util.UUID;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.MeldungsStatistik;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Antwort-DTO für die Auswertung der Meldungen pro Stadt und Status.
 */
@Schema(name = "MeldungsStatistik", description = "Anzahl der Meldungen pro Stadt und Status")
public record MeldungsStatistikDto(
        @Schema(description = "Stadt-Id -> (Status -> Anzahl); Städte und Status ohne Meldung fehlen",
        example = "{\"00000000-0000-0000-0000-000000000001\": {\"EINGEREICHT\": 2, \"ERLEDIGT\": 1}}")
        Map<UUID, Map<Status, Long>> anzahlProStadtUndStatus,
        @Schema(description = "Summe aller gezählten Meldungen", example = "3")
        long gesamt,
        @Schema(description = "Häufigste Kategorie, null wenn keine Meldung passt", example = "VERKEHR", nullable = true)
        Kategorie haeufigsteKategorie
) {
    public static MeldungsStatistikDto von(MeldungsStatistik statistik) {
        return new MeldungsStatistikDto(
                statistik.anzahlProStadtUndStatus(),
                statistik.gesamt(),
                statistik.haeufigsteKategorie().orElse(null));
    }
}
