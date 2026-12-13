package de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.shared.Id;

import java.util.Objects;

/**
 * Entität einer Stadt.
 */
public class Stadt {

    private final Id id;
    private final String name;

    private Stadt(Id id, String name) {
        this.id = Objects.requireNonNull(id, "Id darf nicht null sein.");
        this.name = Objects.requireNonNull(name, "Name darf nicht null sein.").trim();
        if (this.name.isEmpty()) {
            throw new IllegalArgumentException("Name darf nicht leer sein.");
        }
    }

    public static Stadt erstelle(String name) {
        return new Stadt(Id.neu(), name);
    }

    public static Stadt rekonstruiere(Id id, String name) {
        return new Stadt(id, name);
    }

    public Id getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Stadt stadt)) {
            return false;
        }
        return id.equals(stadt.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
