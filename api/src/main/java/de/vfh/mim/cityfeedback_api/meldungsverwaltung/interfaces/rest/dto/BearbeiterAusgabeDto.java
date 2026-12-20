package de.vfh.mim.cityfeedback_api.meldungsverwaltung.interfaces.rest.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Antwort-DTO für den zugewiesenen Bearbeiter einer Meldung.
 */
@Schema(name = "Bearbeiter", description = "Zugewiesener Bearbeiter einer Meldung")
public record BearbeiterAusgabeDto(
        @Schema(description = "Id des Bearbeiters (UUID)", example = "33333333-3333-3333-3333-333333333333")
        UUID bearbeiterId
) {
}
