package de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.shared;

import java.util.Objects;
import java.util.UUID;

/**
 * Identität der Aggregate im Bounded Context Stadtverwaltung.
 */
public record Id(UUID value) {

    public Id {
        Objects.requireNonNull(value, "Id darf nicht null sein.");
    }

    public static Id neu() {
        return new Id(UUID.randomUUID());
    }

    public static Id of(UUID value) {
        return new Id(value);
    }
}
