package de.vfh.mim.cityfeedback_api.nutzerverwaltung.infrastructure.testdaten;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.bearbeiter.Bearbeiter;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.bearbeiter.Abteilung;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Nachname;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Vorname;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BearbeiterRepository;
import de.vfh.mim.cityfeedback_api.shared.Id;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Legt beim Start einige Test-Bearbeiter in der In-Memory-Datenbank an,
 * <b>nur im Profil {@code dev}</b> (Standardprofil, siehe application.properties).
 * In Tests (Profil {@code test}) und später in Produktion werden keine Testdaten geladen.
 * <p>
 * Die Bearbeiter haben feste Ids, damit die Test-Meldungen auf sie verweisen können
 * (siehe {@code MeldungTestdaten}). Name, E-Mail und Abteilung durchlaufen dieselben Regeln
 * wie bei fachlich angelegten Bearbeitern. Ist die Datenbank nicht leer, passiert nichts.
 */
@Component
@Profile("dev")
@Order(2)
class BearbeiterTestdaten implements ApplicationRunner {

    private static final UUID BRANDENBURG_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID POTSDAM_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID RATHENOW_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    private final BearbeiterRepository repository;

    BearbeiterTestdaten(BearbeiterRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        anlegen("33333333-3333-3333-3333-333333333333", "Schmidt", "Anna", "anna.schmidt@stadt.de", "Tiefbauamt", BRANDENBURG_ID);
        anlegen("33333333-3333-3333-3333-333333333334", "Müller", "Jonas", "jonas.mueller@stadt.de", "Umweltamt", POTSDAM_ID);
        anlegen("33333333-3333-3333-3333-333333333335", "Yilmaz", "Elif", "elif.yilmaz@stadt.de", "Straßenverkehrsamt", RATHENOW_ID);
        anlegen("33333333-3333-3333-3333-333333333336", "Becker", "Lukas", "lukas.becker@stadt.de", "Grünflächenamt", BRANDENBURG_ID);
        anlegen("33333333-3333-3333-3333-333333333337", "Wagner", "Sophie", "sophie.wagner@stadt.de", "Ordnungsamt", POTSDAM_ID);
    }

    private void anlegen(String id, String nachname, String vorname, String email,
                         String abteilung, UUID stadtId) {
        repository.save(Bearbeiter.rekonstruiere(Id.of(id), Nachname.of(nachname), Vorname.of(vorname),
                Email.of(email), Abteilung.of(abteilung), stadtId));
    }
}
