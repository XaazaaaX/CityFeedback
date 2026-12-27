package de.vfh.mim.cityfeedback_api.benachrichtigung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.benachrichtigung.application.service.BenachrichtigungService;
import de.vfh.mim.cityfeedback_api.benachrichtigung.interfaces.rest.dto.BenachrichtigungAusgabeDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST-Schnittstelle für Benachrichtigungen.
 * <p>
 * Benachrichtigungen werden nicht über die API angelegt, sondern automatisch als
 * Reaktion auf Ereignisse der Meldungsverwaltung (siehe {@code BenachrichtigungPolicy}).
 */
@RestController
@RequestMapping("/api/benachrichtigungen")
@Tag(name = "Benachrichtigungen", description = "Benachrichtigungen an Bürger zu ihren Meldungen")
public class BenachrichtigungController {

    private final BenachrichtigungService service;

    public BenachrichtigungController(BenachrichtigungService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Benachrichtigungen eines Bürgers abrufen", description = "Die neuesten zuerst.")
    @ApiResponse(responseCode = "200", description = "Liste der Benachrichtigungen")
    @ApiResponse(responseCode = "400", description = "empfaengerId fehlt oder ist keine UUID",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<BenachrichtigungAusgabeDto> benachrichtigungenFuer(
            @Parameter(description = "Id des Bürgers (UUID)", example = "11111111-1111-1111-1111-111111111111")
            @RequestParam UUID empfaengerId) {
        return service.benachrichtigungenFuer(empfaengerId).stream()
                .map(BenachrichtigungAusgabeDto::von)
                .toList();
    }

    @GetMapping("/ungelesen/anzahl")
    @Operation(summary = "Anzahl ungelesener Benachrichtigungen eines Bürgers", description = "Z. B. für ein Badge im Frontend.")
    @ApiResponse(responseCode = "200", description = "Anzahl")
    public long anzahlUngelesen(
            @Parameter(description = "Id des Bürgers (UUID)") @RequestParam UUID empfaengerId) {
        return service.anzahlUngelesen(empfaengerId);
    }

    @PutMapping("/{id}/gelesen")
    @Operation(summary = "Benachrichtigung als gelesen markieren")
    @ApiResponse(responseCode = "200", description = "Benachrichtigung markiert")
    @ApiResponse(responseCode = "404", description = "Benachrichtigung nicht gefunden",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public BenachrichtigungAusgabeDto markiereAlsGelesen(
            @Parameter(description = "Id der Benachrichtigung (UUID)") @PathVariable UUID id) {
        return BenachrichtigungAusgabeDto.von(service.markiereAlsGelesen(id));
    }
}
