package de.vfh.mim.cityfeedback_api;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.repository.BenachrichtigungRepository;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.repository.MeldungRepository;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BearbeiterRepository;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BuergerRepository;
import de.vfh.mim.cityfeedback_api.shared.Id;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository.StadtRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prüft, dass die Testdaten der einzelnen Kontexte zusammenpassen. Die Ids stehen in jedem
 * Kontext als eigene Werte, der Compiler bemerkt Abweichungen daher nicht.
 */
@SpringBootTest
@ActiveProfiles("dev")
@DisplayName("Zuordnung der Testdaten im Profil dev")
class TestdatenZuordnungTest {

    @Autowired
    private MeldungRepository meldungen;
    @Autowired
    private BuergerRepository buerger;
    @Autowired
    private BearbeiterRepository bearbeiter;
    @Autowired
    private StadtRepository staedte;
    @Autowired
    private BenachrichtigungRepository benachrichtigungen;

    @Test
    @DisplayName("jede Meldung stammt von einem vorhandenen Bürger")
    void melderExistiert() {
        for (Meldung meldung : meldungen.findAll()) {
            assertTrue(buerger.findById(Id.of(meldung.getMelderId())).isPresent(), meldung::toString);
        }
    }

    @Test
    @DisplayName("zugewiesene Bearbeiter und Kommentar-Ersteller existieren und gehören zur Stadt der Meldung")
    void bearbeiterPasstZurStadt() {
        for (Meldung meldung : meldungen.findAll()) {
            meldung.zugewiesenerBearbeiter().ifPresent(id -> assertEquals(meldung.getStadtId(),
                    bearbeiter.findById(Id.of(id)).orElseThrow().getStadtId(), meldung::toString));
            meldung.getKommentare().forEach(kommentar -> assertEquals(meldung.getStadtId(),
                    bearbeiter.findById(Id.of(kommentar.erstellerId())).orElseThrow().getStadtId(),
                    meldung::toString));
        }
    }

    @Test
    @DisplayName("jede Stadt hat eine offene Meldung ohne Bearbeiter")
    void jedeStadtHatOffeneMeldung() {
        staedte.findAll().forEach(stadt -> assertTrue(
                meldungen.findByStadtId(stadt.getId().value()).stream()
                        .anyMatch(m -> m.istOffen() && !m.hatBearbeiter()), stadt::toString));
    }

    @Test
    @DisplayName("jeder Bearbeiter hat mindestens eine laufende Meldung")
    void jederBearbeiterHatMeldung() {
        bearbeiter.findAll().forEach(b -> assertTrue(meldungen.findAll().stream()
                .anyMatch(m -> m.istOffen() && b.getId().value().equals(m.getBearbeiterId())), b::toString));
    }

    @Test
    @DisplayName("nur Simon Weber hat keine Meldung")
    void nurSimonOhneMeldung() {
        Set<Email> ohneMeldung = buerger.findAll().stream()
                .filter(b -> meldungen.findByMelderId(b.getId().value()).isEmpty())
                .map(b -> b.getEmail())
                .collect(Collectors.toSet());

        assertEquals(Set.of(Email.of("simon.weber@example.com")), ohneMeldung);
    }

    @Test
    @DisplayName("Melder haben zu jeder Meldung die passenden ungelesenen Benachrichtigungen")
    void benachrichtigungenPassenZurMeldung() {
        for (Meldung meldung : meldungen.findAll()) {
            List<Benachrichtigung> zurMeldung = benachrichtigungen.findByEmpfaengerId(meldung.getMelderId()).stream()
                    .filter(b -> b.getMeldungId().equals(meldung.getId().value()))
                    .toList();

            assertEquals(erwarteteArten(meldung),
                    zurMeldung.stream().map(Benachrichtigung::getArt).sorted().toList(), meldung::toString);
            assertTrue(zurMeldung.stream().noneMatch(Benachrichtigung::istGelesen), meldung::toString);
        }
    }

    @Test
    @DisplayName("Simon Weber hat keine Benachrichtigungen")
    void simonOhneBenachrichtigung() {
        var simon = buerger.findByEmail(Email.of("simon.weber@example.com")).orElseThrow();

        assertTrue(benachrichtigungen.findByEmpfaengerId(simon.getId().value()).isEmpty());
    }

    /** Eingang, Zuweisung, je Kommentar und Abschluss lösen jeweils eine Benachrichtigung aus. */
    private static List<BenachrichtigungsArt> erwarteteArten(Meldung meldung) {
        List<BenachrichtigungsArt> arten = new ArrayList<>();
        arten.add(BenachrichtigungsArt.MELDUNG_EINGEREICHT);
        if (meldung.hatBearbeiter()) {
            arten.add(BenachrichtigungsArt.STATUS_GEAENDERT);
        }
        meldung.getKommentare().forEach(k -> arten.add(BenachrichtigungsArt.KOMMENTAR_HINZUGEFUEGT));
        if (!meldung.istOffen()) {
            arten.add(BenachrichtigungsArt.STATUS_GEAENDERT);
        }
        return arten.stream().sorted().toList();
    }

    @Test
    @DisplayName("jeder Status kommt vor")
    void alleStatusVorhanden() {
        Set<Status> vorhanden = meldungen.findAll().stream().map(Meldung::getStatus).collect(Collectors.toSet());

        assertEquals(EnumSet.allOf(Status.class), vorhanden);
    }
}
