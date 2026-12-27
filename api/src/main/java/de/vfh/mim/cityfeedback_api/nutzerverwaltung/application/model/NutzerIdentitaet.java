package de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model;

import java.util.UUID;

public record NutzerIdentitaet(UUID id, NutzerRolle rolle, UUID stadtId) {

    public NutzerIdentitaet(UUID id, NutzerRolle rolle) {
        this(id, rolle, null);
    }
}
