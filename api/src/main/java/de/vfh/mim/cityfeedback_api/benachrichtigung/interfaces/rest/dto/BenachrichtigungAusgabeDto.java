package de.vfh.mim.cityfeedback_api.benachrichtigung.interfaces.rest.dto;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Antwort-DTO der REST-Schnittstelle für eine Benachrichtigung.
 */
@Schema(name = "Benachrichtigung", description = "Eine Benachrichtigung an einen Bürger zu seiner Meldung")
public record BenachrichtigungAusgabeDto(
        @Schema(description = "Eindeutige Id (UUID)") UUID id,
        @Schema(description = "Id des benachrichtigten Bürgers") UUID empfaengerId,
        @Schema(description = "Id der betroffenen Meldung") UUID meldungId,
        @Schema(description = "Anlass", example = "STATUS_GEAENDERT") String art,
        @Schema(example = "Neuer Status: in Bearbeitung") String betreff,
        @Schema(example = "Der Status Ihrer Meldung „Schlagloch“ lautet jetzt: in Bearbeitung.") String text,
        @Schema(description = "Zeitpunkt des auslösenden Ereignisses") LocalDateTime erstelltAm,
        @Schema(description = "Ob der Bürger die Benachrichtigung gelesen hat") boolean gelesen) {

    public static BenachrichtigungAusgabeDto von(Benachrichtigung b) {
        return new BenachrichtigungAusgabeDto(
                b.getId().value(),
                b.getEmpfaengerId(),
                b.getMeldungId(),
                b.getArt().name(),
                b.getNachricht().betreff(),
                b.getNachricht().text(),
                b.getErstelltAm(),
                b.istGelesen());
    }
}
