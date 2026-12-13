package de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt.Stadt;

import java.util.List;

/**
 * Repository für Städte.
 */
public interface StadtRepository {

    void save(Stadt stadt);

    List<Stadt> findAll();
}
