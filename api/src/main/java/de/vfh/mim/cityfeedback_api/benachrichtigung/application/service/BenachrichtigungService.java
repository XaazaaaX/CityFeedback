package de.vfh.mim.cityfeedback_api.benachrichtigung.application.service;

import de.vfh.mim.cityfeedback_api.benachrichtigung.application.exception.BenachrichtigungNichtGefundenException;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.repository.BenachrichtigungRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Anwendungsservice für Benachrichtigungen: Abrufen und als gelesen markieren.
 * Das Anlegen übernimmt die {@code BenachrichtigungPolicy} als Reaktion auf Domain Events.
 */
@Service
@Transactional
public class BenachrichtigungService {

    private final BenachrichtigungRepository repository;

    public BenachrichtigungService(BenachrichtigungRepository repository) {
        this.repository = repository;
    }

    /** Alle Benachrichtigungen eines Bürgers, die neuesten zuerst. */
    @Transactional(readOnly = true)
    public List<Benachrichtigung> benachrichtigungenFuer(UUID empfaengerId) {
        return repository.findByEmpfaengerId(empfaengerId);
    }

    /** Anzahl der ungelesenen Benachrichtigungen eines Bürgers. */
    @Transactional(readOnly = true)
    public long anzahlUngelesen(UUID empfaengerId) {
        return repository.findByEmpfaengerId(empfaengerId).stream()
                .filter(b -> !b.istGelesen())
                .count();
    }

    /**
     * Markiert eine Benachrichtigung als gelesen.
     *
     * @throws BenachrichtigungNichtGefundenException wenn es die Benachrichtigung nicht gibt
     */
    public Benachrichtigung markiereAlsGelesen(UUID id) {
        Benachrichtigung benachrichtigung = repository.findById(Id.of(id))
                .orElseThrow(() -> new BenachrichtigungNichtGefundenException(id));
        benachrichtigung.markiereAlsGelesen();
        repository.save(benachrichtigung);
        return benachrichtigung;
    }
}
