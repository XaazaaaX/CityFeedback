package de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.persistence;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Nachricht;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;

/**
 * Wandelt zwischen der Domain-Entität {@link Benachrichtigung} und {@link BenachrichtigungJpaEntity} um.
 */
final class BenachrichtigungMapper {

    private BenachrichtigungMapper() {
    }

    static BenachrichtigungJpaEntity toJpaEntity(Benachrichtigung b) {
        return new BenachrichtigungJpaEntity(
                b.getId().value(),
                b.getEmpfaengerId(),
                b.getMeldungId(),
                b.getArt().name(),
                b.getNachricht().betreff(),
                b.getNachricht().text(),
                b.getErstelltAm(),
                b.istGelesen());
    }

    static Benachrichtigung toDomain(BenachrichtigungJpaEntity e) {
        return Benachrichtigung.rekonstruiere(
                Id.of(e.getId()),
                e.getEmpfaengerId(),
                e.getMeldungId(),
                BenachrichtigungsArt.valueOf(e.getArt()),
                Nachricht.of(e.getBetreff(), e.getText()),
                e.getErstelltAm(),
                e.isGelesen());
    }
}
