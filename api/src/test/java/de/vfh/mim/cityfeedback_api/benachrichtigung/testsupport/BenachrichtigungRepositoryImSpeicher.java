package de.vfh.mim.cityfeedback_api.benachrichtigung.testsupport;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.repository.BenachrichtigungRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository im Speicher für Unit-Tests (ohne Spring und Datenbank).
 */
public class BenachrichtigungRepositoryImSpeicher implements BenachrichtigungRepository {

    private final List<Benachrichtigung> gespeichert = new ArrayList<>();

    @Override
    public void save(Benachrichtigung b) {
        gespeichert.remove(b);
        gespeichert.add(b);
    }

    @Override
    public Optional<Benachrichtigung> findById(Id id) {
        return gespeichert.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    @Override
    public List<Benachrichtigung> findByEmpfaengerId(UUID empfaengerId) {
        return gespeichert.stream()
                .filter(b -> b.getEmpfaengerId().equals(empfaengerId))
                .sorted(Comparator.comparing(Benachrichtigung::getErstelltAm).reversed())
                .toList();
    }

    public List<Benachrichtigung> alle() {
        return List.copyOf(gespeichert);
    }
}
