package de.vfh.mim.cityfeedback_api.stadtverwaltung.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface SpringDataStadtRepository extends JpaRepository<StadtJpaEntity, UUID> {

    List<StadtJpaEntity> findAllByOrderByNameAsc();
}
