package de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.persistence;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.repository.BenachrichtigungRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Umsetzung des {@link BenachrichtigungRepository} mit Spring Data JPA.
 */
@Repository
public class JpaBenachrichtigungRepository implements BenachrichtigungRepository {

    private final SpringDataBenachrichtigungRepository jpaRepository;

    JpaBenachrichtigungRepository(SpringDataBenachrichtigungRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Benachrichtigung benachrichtigung) {
        jpaRepository.save(BenachrichtigungMapper.toJpaEntity(benachrichtigung));
    }

    @Override
    public Optional<Benachrichtigung> findById(Id id) {
        return jpaRepository.findById(id.value()).map(BenachrichtigungMapper::toDomain);
    }

    @Override
    public List<Benachrichtigung> findByEmpfaengerId(UUID empfaengerId) {
        return jpaRepository.findByEmpfaengerIdOrderByErstelltAmDesc(empfaengerId).stream()
                .map(BenachrichtigungMapper::toDomain)
                .toList();
    }
}
