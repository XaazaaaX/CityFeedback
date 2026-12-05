package de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BearbeiterRepository;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.repository.BuergerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NutzerLoginServiceTest {

    private static final Email EMAIL = Email.of("max@example.com");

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
    void erkenntExistierendenBuerger() {
        when(buergerRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertTrue(service.existiertNutzerMitEmail(EMAIL.value()));

        verifyNoInteractions(bearbeiterRepository);
    }

    @Test
    void erkenntExistierendenBearbeiter() {
        when(bearbeiterRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertTrue(service.existiertNutzerMitEmail(EMAIL.value()));

        verify(buergerRepository).existsByEmail(EMAIL);
    }

    @Test
    void gibtFalseWennKeinNutzerDieEmailHat() {
        assertFalse(service.existiertNutzerMitEmail(EMAIL.value()));

        verify(buergerRepository).existsByEmail(EMAIL);
        verify(bearbeiterRepository).existsByEmail(EMAIL);
    }

    @Test
    void normalisiertDieEmailVorDerSuche() {
        when(buergerRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertTrue(service.existiertNutzerMitEmail(" MAX@EXAMPLE.COM "));

        verify(buergerRepository).existsByEmail(EMAIL);
    }
}
