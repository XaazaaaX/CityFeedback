package de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA-Abbildung einer Benachrichtigung auf die Tabelle {@code benachrichtigung}.
 * Reines Persistenzmodell ohne fachliche Logik.
 */
@Entity
@Table(name = "benachrichtigung")
public class BenachrichtigungJpaEntity {

    @Id
    private UUID id;

    @Column(name = "empfaenger_id", nullable = false)
    private UUID empfaengerId;

    @Column(name = "meldung_id", nullable = false)
    private UUID meldungId;

    @Column(nullable = false, length = 50)
    private String art;

    @Column(nullable = false)
    private String betreff;

    @Column(nullable = false, length = 2000)
    private String text;

    @Column(name = "erstellt_am", nullable = false)
    private LocalDateTime erstelltAm;

    @Column(nullable = false)
    private boolean gelesen;

    /** Für JPA. */
    protected BenachrichtigungJpaEntity() {
    }

    public BenachrichtigungJpaEntity(UUID id, UUID empfaengerId, UUID meldungId, String art, String betreff,
                                     String text, LocalDateTime erstelltAm, boolean gelesen) {
        this.id = id;
        this.empfaengerId = empfaengerId;
        this.meldungId = meldungId;
        this.art = art;
        this.betreff = betreff;
        this.text = text;
        this.erstelltAm = erstelltAm;
        this.gelesen = gelesen;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmpfaengerId() {
        return empfaengerId;
    }

    public UUID getMeldungId() {
        return meldungId;
    }

    public String getArt() {
        return art;
    }

    public String getBetreff() {
        return betreff;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }

    public boolean isGelesen() {
        return gelesen;
    }
}
