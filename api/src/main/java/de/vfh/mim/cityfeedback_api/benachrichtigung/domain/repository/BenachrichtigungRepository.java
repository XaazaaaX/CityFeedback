package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.repository;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository für Benachrichtigungen (Domain-Layer, frei von Spring und JPA).
 */
public interface BenachrichtigungRepository {

    void save(Benachrichtigung benachrichtigung);

    Optional<Benachrichtigung> findById(Id id);

    /** Alle Benachrichtigungen eines Bürgers, die neuesten zuerst. */
    List<Benachrichtigung> findByEmpfaengerId(UUID empfaengerId);
}
