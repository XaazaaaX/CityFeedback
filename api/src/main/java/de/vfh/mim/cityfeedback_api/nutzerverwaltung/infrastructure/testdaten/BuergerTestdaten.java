package de.vfh.mim.cityfeedback_api.nutzerverwaltung.infrastructure.testdaten;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.buerger.Buerger;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Nachname;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Vorname;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BuergerRepository;
import de.vfh.mim.cityfeedback_api.shared.Id;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Legt beim Start einige Test-Bürger in der In-Memory-Datenbank an,
 * <b>nur im Profil {@code dev}</b> (Standardprofil, siehe application.properties).
 * In Tests (Profil {@code test}) und später in Produktion werden keine Testdaten geladen.
 * <p>
 * Die Bürger haben feste Ids, damit die Test-Meldungen auf sie verweisen können
 * (siehe {@code MeldungTestdaten}). Name und E-Mail durchlaufen dieselben Regeln wie
 * bei fachlich angelegten Bürgern. Ist die Datenbank nicht leer, passiert nichts.
 * <p>
 * Simon Weber hat bewusst keine Meldungen und keine Benachrichtigungen, um die leere Ansicht zeigen zu können.
 */
@Component
@Profile("dev")
class BuergerTestdaten implements ApplicationRunner {

    private final BuergerRepository repository;

    BuergerTestdaten(BuergerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        anlegen("11111111-1111-1111-1111-111111111111", "Mustermann", "Max", "max.mustermann@example.com");
        anlegen("11111111-1111-1111-1111-111111111112", "Musterfrau", "Erika", "erika.musterfrau@example.com");
        anlegen("11111111-1111-1111-1111-111111111113", "Schneider", "Felix", "felix.schneider@example.com");
        anlegen("11111111-1111-1111-1111-111111111114", "Fischer", "Laura", "laura.fischer@example.com");
        anlegen("11111111-1111-1111-1111-111111111115", "Weber", "Simon", "simon.weber@example.com");
    }

    private void anlegen(String id, String nachname, String vorname, String email) {
        repository.save(Buerger.rekonstruiere(Id.of(id), Nachname.of(nachname),
                Vorname.of(vorname), Email.of(email)));
    }
}
