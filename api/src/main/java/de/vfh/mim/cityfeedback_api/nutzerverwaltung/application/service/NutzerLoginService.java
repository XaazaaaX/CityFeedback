package de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerIdentitaet;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerRolle;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BearbeiterRepository;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BuergerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class NutzerLoginService {

    private final BuergerRepository buergerRepository;
    private final BearbeiterRepository bearbeiterRepository;

    public NutzerLoginService(BuergerRepository buergerRepository, BearbeiterRepository bearbeiterRepository) {
        this.buergerRepository = buergerRepository;
        this.bearbeiterRepository = bearbeiterRepository;
    }

    public Optional<NutzerIdentitaet> findeNutzerMitEmail(String email) {
        Email nutzerEmail = Email.of(email);
        Optional<NutzerIdentitaet> buerger = buergerRepository.findByEmail(nutzerEmail)
                .map(nutzer -> new NutzerIdentitaet(nutzer.getId().value(), NutzerRolle.BUERGER, null));
        return buerger.or(() -> bearbeiterRepository.findByEmail(nutzerEmail)
                .map(nutzer -> new NutzerIdentitaet(nutzer.getId().value(), NutzerRolle.BEARBEITER,
                        nutzer.getStadtId())));
    }
}
