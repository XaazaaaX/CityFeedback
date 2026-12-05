package de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BearbeiterRepository;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BuergerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NutzerLoginService {

    private final BuergerRepository buergerRepository;
    private final BearbeiterRepository bearbeiterRepository;

    public NutzerLoginService(BuergerRepository buergerRepository, BearbeiterRepository bearbeiterRepository) {
        this.buergerRepository = buergerRepository;
        this.bearbeiterRepository = bearbeiterRepository;
    }

    public boolean existiertNutzerMitEmail(String email) {
        Email nutzerEmail = Email.of(email);
        return buergerRepository.existsByEmail(nutzerEmail)
                || bearbeiterRepository.existsByEmail(nutzerEmail);
    }
}
