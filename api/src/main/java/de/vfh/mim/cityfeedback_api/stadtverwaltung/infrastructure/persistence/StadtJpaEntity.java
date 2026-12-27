package de.vfh.mim.cityfeedback_api.stadtverwaltung.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * JPA-Abbildung einer Stadt.
 */
@Entity
@Table(name = "stadt")
public class StadtJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    protected StadtJpaEntity() {
    }

    StadtJpaEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    UUID getId() {
        return id;
    }

    String getName() {
        return name;
    }
}
