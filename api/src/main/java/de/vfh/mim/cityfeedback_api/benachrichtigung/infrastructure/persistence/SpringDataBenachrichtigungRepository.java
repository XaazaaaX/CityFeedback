package de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring-Data-Repository für {@link BenachrichtigungJpaEntity} (nur im Infrastructure-Layer).
 */
interface SpringDataBenachrichtigungRepository extends JpaRepository<BenachrichtigungJpaEntity, UUID> {

    List<BenachrichtigungJpaEntity> findByEmpfaengerIdOrderByErstelltAmDesc(UUID empfaengerId);
}
