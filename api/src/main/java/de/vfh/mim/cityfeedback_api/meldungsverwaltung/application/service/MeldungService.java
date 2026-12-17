package de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.AendereMeldungStatusCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.FuegeKommentarHinzuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.ReicheMeldungEinCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.WeiseBearbeiterZuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.exception.MeldungNichtGefundenException;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.repository.MeldungRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Anwendungsservice für Meldungen (Bounded Context: Meldungsverwaltung).
 * <p>
 * Steuert die Anwendungsfälle Einreichen, Bearbeiter-Zuweisung, Kommentieren
 * und Statuswechsel.
 * <p>
 * Nach dem Speichern werden die Domain Events der Meldung veröffentlicht.
 * Empfänger wie die Benachrichtigung reagieren erst, wenn die Transaktion
 * erfolgreich abgeschlossen ist ({@code @TransactionalEventListener}).
 */
@Service
@Transactional
public class MeldungService {

    private final MeldungRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public MeldungService(MeldungRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<Meldung> alleMeldungen() {
        return repository.findAll();
    }

    /**
     * Funktionaler Stil - Gab es vorher nicht, daher kein Vorher/Nacher vergleich!
     */
    @Transactional(readOnly = true)
    public List<Meldung> alleOffenenMeldungen() {
        return repository.findAll()
                .stream()
                .filter(Meldung::istOffen)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Meldung findeMeldung(UUID id) {
        return ladeMeldungBeiId(id);
    }

    @Transactional(readOnly = true)
    public List<Meldung> findeMeldungenZuBuerger(UUID melderId) {
        return repository.findByMelderId(melderId);
    }

    @Transactional(readOnly = true)
    public List<Meldung> findeMeldungenZuStadt(UUID stadtId) {
        return repository.findByStadtId(stadtId);
    }

    public Meldung reicheMeldungEin(ReicheMeldungEinCommand command) {
        Meldung meldung = Meldung.erstelleMeldung(
                command.melderId(),
                command.stadtId(),
                command.kategorie(),
                command.betreff(),
                command.text());
        speichereUndVeroeffentliche(meldung);
        return meldung;
    }

    public Meldung weiseBearbeiterZu(WeiseBearbeiterZuCommand command) {
        Meldung meldung = ladeMeldungBeiId(command.meldungId());
        meldung.bearbeiterZuweisen(command.bearbeiterId());
        speichereUndVeroeffentliche(meldung);
        return meldung;
    }

    public Meldung hebeBearbeiterZuordnungAuf(UUID meldungId) {
        Meldung meldung = ladeMeldungBeiId(meldungId);
        meldung.hebeBearbeiterZuordnungAuf();
        repository.save(meldung);
        return meldung;
    }

    public Meldung fuegeKommentarHinzu(FuegeKommentarHinzuCommand command) {
        Meldung meldung = ladeMeldungBeiId(command.meldungId());
        meldung.kommentieren(command.bearbeiterId(), command.betreff(), command.text());
        speichereUndVeroeffentliche(meldung);
        return meldung;
    }

    public Meldung aendereStatus(AendereMeldungStatusCommand command) {
        Meldung meldung = ladeMeldungBeiId(command.meldungId());
        if (command.neuerStatus() == Status.ERLEDIGT) {
            meldung.erledigen();
        } else if (command.neuerStatus() == Status.ABGELEHNT) {
            meldung.ablehnen();
        } else {
            throw new IllegalArgumentException("Direkte Statusänderung auf " + command.neuerStatus()
                    + " ist nicht vorgesehen. Bitte entsprechende Fachmethode nutzen.");
        }
        speichereUndVeroeffentliche(meldung);
        return meldung;
    }

    private void speichereUndVeroeffentliche(Meldung meldung) {
        repository.save(meldung);
        meldung.entnehmeDomainEvents().forEach(eventPublisher::publishEvent);
    }

    private Meldung ladeMeldungBeiId(UUID id) {
        return repository.findById(Id.of(id))
                .orElseThrow(() -> new MeldungNichtGefundenException(id));
    }
}
