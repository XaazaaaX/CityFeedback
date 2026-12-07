package de.vfh.mim.cityfeedback_api.benachrichtigung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.benachrichtigung.application.exception.BenachrichtigungNichtGefundenException;
import de.vfh.mim.cityfeedback_api.benachrichtigung.application.service.BenachrichtigungService;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Nachricht;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("BenachrichtigungController (Unit)")
class BenachrichtigungControllerTest {

    private static final String URL = "/api/benachrichtigungen";
    private static final UUID BUERGER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID MELDUNG = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    @Mock
    private BenachrichtigungService service;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new BenachrichtigungController(service))
                .setControllerAdvice(new BenachrichtigungExceptionHandler())
                .build();
    }

    private static Benachrichtigung benachrichtigung(boolean gelesen) {
        return Benachrichtigung.rekonstruiere(Id.of(ID), BUERGER, MELDUNG, BenachrichtigungsArt.STATUS_GEAENDERT,
                Nachricht.of("Neuer Status: erledigt", "Ihre Meldung ist erledigt."), LocalDateTime.of(2026, 12, 1, 10, 0), gelesen);
    }

    @Test
    @DisplayName("GET liefert die Benachrichtigungen des Bürgers")
    void liste() throws Exception {
        when(service.benachrichtigungenFuer(BUERGER)).thenReturn(List.of(benachrichtigung(false)));

        mvc.perform(get(URL).param("empfaengerId", BUERGER.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ID.toString()))
                .andExpect(jsonPath("$[0].meldungId").value(MELDUNG.toString()))
                .andExpect(jsonPath("$[0].art").value("STATUS_GEAENDERT"))
                .andExpect(jsonPath("$[0].betreff").value("Neuer Status: erledigt"))
                .andExpect(jsonPath("$[0].gelesen").value(false));
    }

    @Test
    @DisplayName("GET ohne empfaengerId liefert 400")
    void ohneEmpfaenger() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("GET mit ungültiger empfaengerId liefert 400")
    void ungueltigeEmpfaengerId() throws Exception {
        mvc.perform(get(URL).param("empfaengerId", "keine-uuid")).andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("GET /ungelesen/anzahl liefert die Anzahl")
    void anzahl() throws Exception {
        when(service.anzahlUngelesen(BUERGER)).thenReturn(3L);

        mvc.perform(get(URL + "/ungelesen/anzahl").param("empfaengerId", BUERGER.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));
    }

    @Test
    @DisplayName("PUT /{id}/gelesen liefert die markierte Benachrichtigung")
    void gelesen() throws Exception {
        when(service.markiereAlsGelesen(ID)).thenReturn(benachrichtigung(true));

        mvc.perform(put(URL + "/" + ID + "/gelesen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gelesen").value(true));
    }

    @Test
    @DisplayName("PUT /{id}/gelesen mit unbekannter Id liefert 404 als Problem Details")
    void unbekannt() throws Exception {
        when(service.markiereAlsGelesen(ID)).thenThrow(new BenachrichtigungNichtGefundenException(ID));

        mvc.perform(put(URL + "/" + ID + "/gelesen"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Benachrichtigung nicht gefunden"));
    }
}
