package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEingereicht;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEvent;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungKommentiert;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungStatusGeaendert;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.shared.Id;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Meldung: Domain Events")
class MeldungDomainEventsTest {

    private static final UUID MELDER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BEARBEITER = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID STADT = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private static Meldung neueMeldung() {
        return Meldung.erstelleMeldung(MELDER, STADT, Kategorie.VERKEHR, "Schlagloch", "Vor der Schule");
    }

    /** Meldung im Status KOMMENTIERT, ohne bereits gesammelte Events. */
    private static Meldung kommentierteMeldung() {
        Meldung m = neueMeldung();
        m.bearbeiterZuweisen(BEARBEITER);
        m.kommentieren(BEARBEITER, "Auftrag erteilt", "Bauhof informiert");
        m.entnehmeDomainEvents();
        return m;
    }

    @Test
    @DisplayName("erstelleMeldung erzeugt MeldungEingereicht mit allen Daten")
    void eingereicht() {
        Meldung m = neueMeldung();

        List<MeldungEvent> events = m.entnehmeDomainEvents();

        assertEquals(1, events.size());
        MeldungEingereicht e = assertInstanceOf(MeldungEingereicht.class, events.getFirst());
        assertEquals(m.getId().value(), e.meldungId());
        assertEquals(MELDER, e.melderId());
        assertEquals("Schlagloch", e.betreff());
        assertEquals("VERKEHR", e.kategorie());
        assertNotNull(e.zeitpunkt());
    }

    @Test
    @DisplayName("entnehmeDomainEvents leert die Liste")
    void entnehmenLeert() {
        Meldung m = neueMeldung();

        m.entnehmeDomainEvents();

        assertTrue(m.entnehmeDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("die zurückgegebene Liste ist unveränderlich")
    void listeUnveraenderlich() {
        List<MeldungEvent> events = neueMeldung().entnehmeDomainEvents();

        assertThrows(UnsupportedOperationException.class, events::clear);
    }

    @Test
    @DisplayName("bearbeiterZuweisen erzeugt MeldungStatusGeaendert EINGEREICHT -> IN_BEARBEITUNG")
    void bearbeiterZugewiesen() {
        Meldung m = neueMeldung();
        m.entnehmeDomainEvents();

        m.bearbeiterZuweisen(BEARBEITER);

        List<MeldungEvent> events = m.entnehmeDomainEvents();
        assertEquals(1, events.size());
        MeldungStatusGeaendert e = assertInstanceOf(MeldungStatusGeaendert.class, events.getFirst());
        assertEquals("EINGEREICHT", e.alterStatus());
        assertEquals("IN_BEARBEITUNG", e.neuerStatus());
        assertEquals(MELDER, e.melderId());
        assertEquals("Schlagloch", e.betreff());
    }

    @Test
    @DisplayName("kommentieren erzeugt genau ein MeldungKommentiert (kein zusätzliches Status-Event)")
    void kommentiert() {
        Meldung m = neueMeldung();
        m.bearbeiterZuweisen(BEARBEITER);
        m.entnehmeDomainEvents();

        m.kommentieren(BEARBEITER, "Auftrag erteilt", "Bauhof informiert");

        List<MeldungEvent> events = m.entnehmeDomainEvents();
        assertEquals(1, events.size());
        MeldungKommentiert e = assertInstanceOf(MeldungKommentiert.class, events.getFirst());
        assertEquals("Auftrag erteilt", e.kommentarBetreff());
        assertEquals(BEARBEITER, e.bearbeiterId());
        assertEquals(m.getKommentare().getFirst().erstellZeitpunkt(), e.zeitpunkt());
    }

    @Test
    @DisplayName("erledigen erzeugt MeldungStatusGeaendert KOMMENTIERT -> ERLEDIGT")
    void erledigt() {
        Meldung m = kommentierteMeldung();

        m.erledigen();

        MeldungStatusGeaendert e = assertInstanceOf(MeldungStatusGeaendert.class, m.entnehmeDomainEvents().getFirst());
        assertEquals("KOMMENTIERT", e.alterStatus());
        assertEquals("ERLEDIGT", e.neuerStatus());
    }

    @Test
    @DisplayName("ablehnen erzeugt MeldungStatusGeaendert KOMMENTIERT -> ABGELEHNT")
    void abgelehnt() {
        Meldung m = kommentierteMeldung();

        m.ablehnen();

        MeldungStatusGeaendert e = assertInstanceOf(MeldungStatusGeaendert.class, m.entnehmeDomainEvents().getFirst());
        assertEquals("ABGELEHNT", e.neuerStatus());
    }

    @Test
    @DisplayName("ein unerlaubter Statuswechsel erzeugt kein Event")
    void unerlaubterWechselOhneEvent() {
        Meldung m = neueMeldung();
        m.entnehmeDomainEvents();

        assertThrows(IllegalStateException.class, m::erledigen);

        assertTrue(m.entnehmeDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("mehrere Schritte erzeugen die Events in der richtigen Reihenfolge")
    void reihenfolge() {
        Meldung m = neueMeldung();
        m.bearbeiterZuweisen(BEARBEITER);
        m.kommentieren(BEARBEITER, "Auftrag erteilt", "Bauhof informiert");
        m.erledigen();

        List<MeldungEvent> events = m.entnehmeDomainEvents();

        assertEquals(4, events.size());
        assertInstanceOf(MeldungEingereicht.class, events.get(0));
        assertInstanceOf(MeldungStatusGeaendert.class, events.get(1));
        assertInstanceOf(MeldungKommentiert.class, events.get(2));
        assertInstanceOf(MeldungStatusGeaendert.class, events.get(3));
    }

    @Test
    @DisplayName("rekonstruiere erzeugt keine Events (Laden ist kein fachliches Ereignis)")
    void rekonstruiertOhneEvents() {
        Meldung m = Meldung.rekonstruiere(Id.neu(), MeldungInhalt.of("Schlagloch", "Vor der Schule"),
                Kategorie.VERKEHR, Status.EINGEREICHT, MELDER, STADT, null, List.of());

        assertTrue(m.entnehmeDomainEvents().isEmpty());
    }
}
