package de.vfh.mim.cityfeedback_api.stadtverwaltung.interfaces.rest.dto;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt.Stadt;

import java.util.UUID;

/**
 * Antwort-DTO für eine Stadt.
 */
public record StadtAusgabeDto(UUID id, String name) {

    public static StadtAusgabeDto von(Stadt stadt) {
        return new StadtAusgabeDto(stadt.getId().value(), stadt.getName());
    }
}
