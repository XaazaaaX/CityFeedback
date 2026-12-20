package de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.AendereMeldungStatusCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.FuegeKommentarHinzuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.ReicheMeldungEinCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.WeiseBearbeiterZuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.exception.MeldungNichtGefundenException;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.MeldungsKriterium;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.MeldungsStatistik;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.service.MeldungsAuswertung;
import de.vfh.mim.cityfeedback_api.shared.Id;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.repository.MeldungRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    /**
     * Auswertung der Meldungen pro Stadt und Status (Übung 7, Collection Processing).
     * <p>
     * Alle Parameter sind optional und werden zu einem gemeinsamen
     * {@link MeldungsKriterium} verknüpft: Jeder gesetzte Parameter wird über
     * {@code Optional.map} zu einem Kriterium, nicht gesetzte fallen durch
     * {@code flatMap(Optional::stream)} weg, und {@code reduce} verknüpft den Rest mit
     * {@code und}, ausgehend von {@link MeldungsKriterium#alle()}.
     *
     * @param stadtId   nur Meldungen dieser Stadt, {@code null} für alle Städte
     * @param kategorie nur Meldungen dieser Kategorie, {@code null} für alle Kategorien
     * @param nurOffene {@code true}, um erledigte und abgelehnte Meldungen auszuschließen
     */
    @Transactional(readOnly = true)
    public MeldungsStatistik erstelleStatistik(UUID stadtId, Kategorie kategorie, boolean nurOffene) {
        MeldungsKriterium kriterium = Stream.of(
                        Optional.ofNullable(stadtId).map(MeldungsKriterium::inStadt),
                        Optional.ofNullable(kategorie).map(MeldungsKriterium::mitKategorie),
                        Optional.of(MeldungsKriterium.offen()).filter(k -> nurOffene))
                .flatMap(Optional::stream)
                .reduce(MeldungsKriterium.alle(), MeldungsKriterium::und);

        List<Meldung> meldungen = repository.findAll();
        Map<UUID, Map<Status, Long>> gruppiert =
                MeldungsAuswertung.anzahlProStadtUndStatus(meldungen, kriterium);
        return new MeldungsStatistik(
                gruppiert,
                MeldungsAuswertung.gesamtAnzahl(gruppiert),
                MeldungsAuswertung.haeufigsteKategorie(meldungen, kriterium));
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
