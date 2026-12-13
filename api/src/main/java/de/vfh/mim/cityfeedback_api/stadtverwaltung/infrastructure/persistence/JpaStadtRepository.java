package de.vfh.mim.cityfeedback_api.stadtverwaltung.infrastructure.persistence;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt.Stadt;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository.StadtRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA-Umsetzung des Stadt-Repositories.
 */
@Repository
public class JpaStadtRepository implements StadtRepository {

    private final SpringDataStadtRepository jpaRepository;

    JpaStadtRepository(SpringDataStadtRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Stadt stadt) {
        jpaRepository.save(new StadtJpaEntity(stadt.getId().value(), stadt.getName()));
    }

    @Override
    public List<Stadt> findAll() {
        return jpaRepository.findAllByOrderByNameAsc().stream()
                .map(entity -> Stadt.rekonstruiere(Id.of(entity.getId()), entity.getName()))
                .toList();
    }
}
