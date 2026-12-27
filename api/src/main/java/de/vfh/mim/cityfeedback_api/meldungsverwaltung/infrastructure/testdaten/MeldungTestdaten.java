package de.vfh.mim.cityfeedback_api.meldungsverwaltung.infrastructure.testdaten;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.repository.MeldungRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Legt beim Start einige Test-Meldungen in der In-Memory-Datenbank an,
 * <b>nur im Profil {@code dev}</b>.
 * <p>
 * Die Ids der Bürger, Bearbeiter und Städte entsprechen denen in {@code BuergerTestdaten},
 * {@code BearbeiterTestdaten} und {@code StadtTestdaten}. Sie sind hier als Werte wiederholt,
 * weil Bounded Contexts keine Klassen voneinander importieren (siehe {@code ArchitekturTest}).
 * Dass sie zusammenpassen, prüft {@code TestdatenZuordnungTest}.
 * <p>
 * Jede Stadt hat eine offene Meldung, jeder Bearbeiter mindestens eine laufende Meldung aus
 * der eigenen Stadt, und jeder Status kommt vor. Der Bürger Simon Weber hat bewusst keine Meldung.
 * <p>
 * Wie im {@code MeldungService} werden nach dem Speichern die Domain Events veröffentlicht. Daraus
 * entstehen nach dem Commit die Benachrichtigungen der Testbürger; {@code run} braucht dafür eine Transaktion.
 */
@Component
@Profile("dev")
@Order(3)
class MeldungTestdaten implements ApplicationRunner {

    private final MeldungRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    // Bürger (BuergerTestdaten)
    private static final UUID MAX = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ERIKA = UUID.fromString("11111111-1111-1111-1111-111111111112");
    private static final UUID FELIX = UUID.fromString("11111111-1111-1111-1111-111111111113");
    private static final UUID LAURA = UUID.fromString("11111111-1111-1111-1111-111111111114");

    // Bearbeiter (BearbeiterTestdaten)
    private static final UUID ANNA_TIEFBAUAMT = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID JONAS_UMWELTAMT = UUID.fromString("33333333-3333-3333-3333-333333333334");
    private static final UUID ELIF_VERKEHRSAMT = UUID.fromString("33333333-3333-3333-3333-333333333335");
    private static final UUID LUKAS_GRUENFLAECHENAMT = UUID.fromString("33333333-3333-3333-3333-333333333336");
    private static final UUID SOPHIE_ORDNUNGSAMT = UUID.fromString("33333333-3333-3333-3333-333333333337");

    // Städte (StadtTestdaten)
    private static final UUID BRANDENBURG = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID POTSDAM = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID RATHENOW = UUID.fromString("00000000-0000-0000-0000-000000000003");

    MeldungTestdaten(MeldungRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }

        brandenburg();
        potsdam();
        rathenow();
    }

    private void brandenburg() {
        offen(MAX, BRANDENBURG, Kategorie.INFRASTRUKTUR, "Straßenlaterne defekt",
                "Laterne vor Haus Nr. 12 flackert und geht immer wieder aus.");

        inBearbeitung(MAX, BRANDENBURG, ANNA_TIEFBAUAMT, Kategorie.VERKEHR, "Schlagloch in der Hauptstraße",
                "Tiefes Schlagloch auf Höhe der Bushaltestelle.");

        Meldung ast = zugewiesen(FELIX, BRANDENBURG, LUKAS_GRUENFLAECHENAMT, Kategorie.UMWELT,
                "Abgebrochener Ast im Park", "Ein großer Ast hängt über dem Weg am Spielplatz.");
        ast.kommentieren(LUKAS_GRUENFLAECHENAMT, "Weg gesperrt", "Der Ast wird in den nächsten Tagen entfernt.");
        speichere(ast);

        Meldung gehweg = zugewiesen(ERIKA, BRANDENBURG, ANNA_TIEFBAUAMT, Kategorie.INFRASTRUKTUR,
                "Lose Gehwegplatte", "Vor der Bäckerei wackelt eine Platte, Stolpergefahr.");
        gehweg.kommentieren(ANNA_TIEFBAUAMT, "Repariert", "Die Platte wurde neu verlegt.");
        gehweg.erledigen();
        speichere(gehweg);
    }

    private void potsdam() {
        offen(ERIKA, POTSDAM, Kategorie.VERKEHR, "Zugeparkter Radweg",
                "Auf dem Radweg am Bahnhof stehen täglich Autos.");

        Meldung muell = zugewiesen(ERIKA, POTSDAM, JONAS_UMWELTAMT, Kategorie.UMWELT,
                "Wilder Müll im Stadtpark", "Mehrere Säcke Bauschutt am Waldrand abgeladen.");
        muell.kommentieren(JONAS_UMWELTAMT, "Auftrag erteilt", "Bauhof wurde zur Entsorgung beauftragt.");
        speichere(muell);

        inBearbeitung(LAURA, POTSDAM, SOPHIE_ORDNUNGSAMT, Kategorie.SONSTIGES, "Lärm in der Nacht",
                "Auf dem Marktplatz ist es nach 22 Uhr regelmäßig sehr laut.");

        Meldung zaun = zugewiesen(MAX, POTSDAM, SOPHIE_ORDNUNGSAMT, Kategorie.SONSTIGES,
                "Zaun des Nachbarn beschädigt", "Am Gartenzaun nebenan fehlen mehrere Latten.");
        zaun.kommentieren(SOPHIE_ORDNUNGSAMT, "Nicht zuständig", "Für private Zäune ist die Stadt nicht zuständig.");
        zaun.ablehnen();
        speichere(zaun);
    }

    private void rathenow() {
        offen(LAURA, RATHENOW, Kategorie.INFRASTRUKTUR, "Schaukel auf dem Spielplatz kaputt",
                "An der Schaukel ist eine Kette gerissen.");

        inBearbeitung(FELIX, RATHENOW, ELIF_VERKEHRSAMT, Kategorie.VERKEHR, "Ampel ausgefallen",
                "Die Fußgängerampel an der Schule zeigt kein Signal.");
    }

    private void offen(UUID melder, UUID stadt, Kategorie kategorie, String betreff, String text) {
        speichere(Meldung.erstelleMeldung(melder, stadt, kategorie, betreff, text));
    }

    private void inBearbeitung(UUID melder, UUID stadt, UUID bearbeiter, Kategorie kategorie,
                               String betreff, String text) {
        speichere(zugewiesen(melder, stadt, bearbeiter, kategorie, betreff, text));
    }

    private void speichere(Meldung meldung) {
        repository.save(meldung);
        meldung.entnehmeDomainEvents().forEach(eventPublisher::publishEvent);
    }

    /** Erstellt eine zugewiesene Meldung, ohne sie zu speichern. */
    private static Meldung zugewiesen(UUID melder, UUID stadt, UUID bearbeiter, Kategorie kategorie,
                                      String betreff, String text) {
        Meldung meldung = Meldung.erstelleMeldung(melder, stadt, kategorie, betreff, text);
        meldung.bearbeiterZuweisen(bearbeiter);
        return meldung;
    }
}
