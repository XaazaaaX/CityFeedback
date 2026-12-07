package de.vfh.mim.cityfeedback_api.benachrichtigung.application.policy;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.NachrichtenVorlagen;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.repository.BenachrichtigungRepository;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEingereicht;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungKommentiert;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungStatusGeaendert;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Policy (Domain Event Handler): Reagiert auf die Domain Events der Meldungsverwaltung
 * und legt für den meldenden Bürger eine Benachrichtigung an.
 * <p>
 * Die Methoden laufen erst <b>nach dem erfolgreichen Commit</b> der Meldung
 * ({@link TransactionalEventListener}, Phase AFTER_COMMIT). Wird die Meldung nicht
 * gespeichert, entsteht also auch keine Benachrichtigung. Jede Benachrichtigung wird
 * in einer eigenen Transaktion gespeichert.
 * <p>
 * Die Methoden sind {@code void}: Einen Rückgabewert würde Spring als neues Event veröffentlichen.
 * <p>
 * Protokolliert wird hier bewusst nichts: Das übernimmt der {@code BenachrichtigungLoggingAspect} (AOP).
 */
@Component
public class BenachrichtigungPolicy {

    private final BenachrichtigungRepository repository;

    public BenachrichtigungPolicy(BenachrichtigungRepository repository) {
        this.repository = repository;
    }

    /** Bestätigt dem Bürger den Eingang seiner Meldung. */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void beiMeldungEingereicht(MeldungEingereicht event) {
        speichere(Benachrichtigung.erstelle(event.melderId(), event.meldungId(),
                BenachrichtigungsArt.MELDUNG_EINGEREICHT,
                NachrichtenVorlagen.eingereicht(event.betreff()),
                event.zeitpunkt()));
    }

    /** Informiert den Bürger über einen neuen Status (in Bearbeitung, erledigt, abgelehnt). */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void beiStatusGeaendert(MeldungStatusGeaendert event) {
        speichere(Benachrichtigung.erstelle(event.melderId(), event.meldungId(),
                BenachrichtigungsArt.STATUS_GEAENDERT,
                NachrichtenVorlagen.statusGeaendert(event.betreff(), event.neuerStatus()),
                event.zeitpunkt()));
    }

    /** Informiert den Bürger über einen neuen Kommentar eines Bearbeiters. */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void beiKommentarHinzugefuegt(MeldungKommentiert event) {
        speichere(Benachrichtigung.erstelle(event.melderId(), event.meldungId(),
                BenachrichtigungsArt.KOMMENTAR_HINZUGEFUEGT,
                NachrichtenVorlagen.kommentiert(event.betreff(), event.kommentarBetreff()),
                event.zeitpunkt()));
    }

    private void speichere(Benachrichtigung benachrichtigung) {
        repository.save(benachrichtigung);
    }
}
