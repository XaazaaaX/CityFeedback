package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung;

import de.vfh.mim.cityfeedback_api.shared.Id;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MeldungsKriterium (funktionales Interface)")
class MeldungsKriteriumTest {

    private static final UUID MELDER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID STADT_A = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID STADT_B = UUID.fromString("00000000-0000-0000-0000-00000000000b");

    private static Meldung meldung(UUID stadtId, Kategorie kategorie, Status status) {
        return Meldung.rekonstruiere(Id.neu(), MeldungInhalt.of("Betreff", "Text"), kategorie, status,
                MELDER, stadtId, null, List.of());
    }

    private final Meldung verkehrInA = meldung(STADT_A, Kategorie.VERKEHR, Status.EINGEREICHT);
    private final Meldung umweltInA = meldung(STADT_A, Kategorie.UMWELT, Status.IN_BEARBEITUNG);
    private final Meldung erledigtInB = meldung(STADT_B, Kategorie.VERKEHR, Status.ERLEDIGT);

    @Test
    @DisplayName("inStadt trifft nur Meldungen der Stadt")
    void inStadt() {
        MeldungsKriterium kriterium = MeldungsKriterium.inStadt(STADT_A);

        assertTrue(kriterium.erfuelltVon(verkehrInA));
        assertFalse(kriterium.erfuelltVon(erledigtInB));
    }

    @Test
    @DisplayName("mitKategorie trifft nur Meldungen der Kategorie")
    void mitKategorie() {
        MeldungsKriterium kriterium = MeldungsKriterium.mitKategorie(Kategorie.UMWELT);

        assertTrue(kriterium.erfuelltVon(umweltInA));
        assertFalse(kriterium.erfuelltVon(verkehrInA));
    }

    @Test
    @DisplayName("mitStatus(EINGEREICHT, IN_BEARBEITUNG) trifft beide, nicht ERLEDIGT")
    void mitStatus() {
        MeldungsKriterium kriterium = MeldungsKriterium.mitStatus(Status.EINGEREICHT, Status.IN_BEARBEITUNG);

        assertTrue(kriterium.erfuelltVon(verkehrInA));
        assertTrue(kriterium.erfuelltVon(umweltInA));
        assertFalse(kriterium.erfuelltVon(erledigtInB));
    }

    @Test
    @DisplayName("offen schließt erledigte Meldungen aus")
    void offen() {
        assertTrue(MeldungsKriterium.offen().erfuelltVon(verkehrInA));
        assertFalse(MeldungsKriterium.offen().erfuelltVon(erledigtInB));
    }

    @Test
    @DisplayName("und verlangt beide Kriterien")
    void und() {
        MeldungsKriterium kriterium = MeldungsKriterium.inStadt(STADT_A)
                .und(MeldungsKriterium.mitKategorie(Kategorie.VERKEHR));

        assertTrue(kriterium.erfuelltVon(verkehrInA));
        assertFalse(kriterium.erfuelltVon(umweltInA));
        assertFalse(kriterium.erfuelltVon(erledigtInB));
    }

    @Test
    @DisplayName("oder verlangt mindestens ein Kriterium")
    void oder() {
        MeldungsKriterium kriterium = MeldungsKriterium.mitKategorie(Kategorie.UMWELT)
                .oder(MeldungsKriterium.inStadt(STADT_B));

        assertTrue(kriterium.erfuelltVon(umweltInA));
        assertTrue(kriterium.erfuelltVon(erledigtInB));
        assertFalse(kriterium.erfuelltVon(verkehrInA));
    }

    @Test
    @DisplayName("nicht kehrt das Kriterium um")
    void nicht() {
        MeldungsKriterium kriterium = MeldungsKriterium.inStadt(STADT_A).nicht();

        assertFalse(kriterium.erfuelltVon(verkehrInA));
        assertTrue(kriterium.erfuelltVon(erledigtInB));
    }

    @Test
    @DisplayName("alle trifft jede Meldung")
    void alle() {
        assertTrue(List.of(verkehrInA, umweltInA, erledigtInB).stream()
                .allMatch(MeldungsKriterium.alle()::erfuelltVon));
    }

    @Test
    @DisplayName("Kriterium als Lambda und null-Prüfung bei Kombination")
    void lambdaUndNull() {
        MeldungsKriterium mitBearbeiter = m -> m.getBearbeiterId() != null;

        assertFalse(mitBearbeiter.erfuelltVon(verkehrInA));
        assertThrows(NullPointerException.class, () -> mitBearbeiter.und(null));
        assertThrows(NullPointerException.class, () -> MeldungsKriterium.inStadt(null));
    }
}
