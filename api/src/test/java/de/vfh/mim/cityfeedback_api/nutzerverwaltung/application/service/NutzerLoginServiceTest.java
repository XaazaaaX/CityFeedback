package de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerIdentitaet;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerRolle;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.bearbeiter.Abteilung;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.bearbeiter.Bearbeiter;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.buerger.Buerger;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Nachname;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Vorname;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BearbeiterRepository;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BuergerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NutzerLoginServiceTest {

    private static final Email EMAIL = Email.of("max@example.com");
    private static final UUID BUERGER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BEARBEITER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID STADT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Mock
    private BuergerRepository buergerRepository;

    @Mock
    private BearbeiterRepository bearbeiterRepository;

    private NutzerLoginService service;

    @BeforeEach
    void setUp() {
        service = new NutzerLoginService(buergerRepository, bearbeiterRepository);
    }

    @Test
    void liefertIdentitaetFuerExistierendenBuerger() {
        when(buergerRepository.findByEmail(EMAIL)).thenReturn(Optional.of(buerger()));

        Optional<NutzerIdentitaet> identitaet = service.findeNutzerMitEmail(EMAIL.value());

        assertEquals(Optional.of(new NutzerIdentitaet(BUERGER_ID, NutzerRolle.BUERGER)), identitaet);
        verifyNoInteractions(bearbeiterRepository);
    }

    @Test
    void liefertIdentitaetFuerExistierendenBearbeiter() {
        when(bearbeiterRepository.findByEmail(EMAIL)).thenReturn(Optional.of(bearbeiter()));

        Optional<NutzerIdentitaet> identitaet = service.findeNutzerMitEmail(EMAIL.value());

        assertEquals(Optional.of(new NutzerIdentitaet(BEARBEITER_ID, NutzerRolle.BEARBEITER, STADT_ID)), identitaet);
        verify(buergerRepository).findByEmail(EMAIL);
    }

    @Test
    void liefertLeeresErgebnisWennKeinNutzerDieEmailHat() {
        assertTrue(service.findeNutzerMitEmail(EMAIL.value()).isEmpty());

        verify(buergerRepository).findByEmail(EMAIL);
        verify(bearbeiterRepository).findByEmail(EMAIL);
    }

    @Test
    void normalisiertDieEmailVorDerSuche() {
        when(buergerRepository.findByEmail(EMAIL)).thenReturn(Optional.of(buerger()));

        assertTrue(service.findeNutzerMitEmail(" MAX@EXAMPLE.COM ").isPresent());

        verify(buergerRepository).findByEmail(EMAIL);
    }

    private static Buerger buerger() {
        return Buerger.rekonstruiere(
                Id.of(BUERGER_ID),
                Nachname.of("Mustermann"),
                Vorname.of("Max"),
                EMAIL);
    }

    private static Bearbeiter bearbeiter() {
        return Bearbeiter.rekonstruiere(
                Id.of(BEARBEITER_ID),
                Nachname.of("Mustermann"),
                Vorname.of("Max"),
                EMAIL,
                Abteilung.of("Bauamt"),
                STADT_ID);
    }
}
