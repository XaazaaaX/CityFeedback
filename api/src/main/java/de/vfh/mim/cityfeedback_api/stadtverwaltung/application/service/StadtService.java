package de.vfh.mim.cityfeedback_api.stadtverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt.Stadt;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository.StadtRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Anwendungsservice für Städte.
 */
@Service
@Transactional(readOnly = true)
public class StadtService {

    private final StadtRepository repository;

    public StadtService(StadtRepository repository) {
        this.repository = repository;
    }

    public List<Stadt> alleStaedte() {
        return repository.findAll();
    }
}
