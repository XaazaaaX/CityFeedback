package de.vfh.mim.cityfeedback_api.shared;

import java.util.Objects;
import java.util.UUID;

/**
 * Gemeinsame, unveränderliche UUID-Identität für Aggregate in allen
 * Bounded Contexts der Anwendung.
 * <p>
 * Die Klasse enthält ausschließlich domänenneutrales ID-Verhalten. Fachliche
 * Kontextgrenzen werden durch die jeweiligen Aggregate und deren Repositories
 * erhalten.
 */
public record Id(UUID value) {

    public Id {
        Objects.requireNonNull(value, "Id darf nicht null sein.");
    }

    /** Erzeugt eine neue, zufällige Id. */
    public static Id neu() {
        return new Id(UUID.randomUUID());
    }

    public static Id of(UUID value) {
        return new Id(value);
    }

    /**
     * Liest eine Id aus ihrer Textform.
     *
     * @throws IllegalArgumentException wenn der Text keine gültige UUID ist
     */
    public static Id of(String value) {
        Objects.requireNonNull(value, "Id darf nicht null sein.");
        try {
            return new Id(UUID.fromString(value.trim()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ungültige Id: " + value, e);
        }
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
