package de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest.dto;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerIdentitaet;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerRolle;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(name = "NutzerLogin", description = "Identität des angemeldeten Nutzers")
public record NutzerLoginAusgabeDto(
        @Schema(description = "Id des Nutzers")
        UUID id,
        @Schema(description = "Rolle des Nutzers", example = "BUERGER")
        NutzerRolle rolle,
        @Schema(description = "Id der Stadt für Mitarbeitende")
        UUID stadtId) {

    public static NutzerLoginAusgabeDto von(NutzerIdentitaet identitaet) {
        return new NutzerLoginAusgabeDto(identitaet.id(), identitaet.rolle(), identitaet.stadtId());
    }
}
