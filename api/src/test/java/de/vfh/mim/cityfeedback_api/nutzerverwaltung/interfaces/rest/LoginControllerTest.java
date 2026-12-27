package de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerIdentitaet;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.model.NutzerRolle;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.service.NutzerLoginService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    private static final String URL = "/api/login";
    private static final String EMAIL = "max@example.com";
    private static final UUID NUTZER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID STADT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Mock
    private NutzerLoginService service;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new LoginController(service)).build();
    }

    @Test
    void gibtIdentitaetDesBuergerNutzersZurueck() throws Exception {
        when(service.findeNutzerMitEmail(EMAIL))
                .thenReturn(Optional.of(new NutzerIdentitaet(NUTZER_ID, NutzerRolle.BUERGER)));

        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(NUTZER_ID.toString()))
                .andExpect(jsonPath("$.rolle").value("BUERGER"));

        verify(service).findeNutzerMitEmail(EMAIL);
    }

    @Test
    void gibtIdentitaetDesBearbeiterNutzersZurueck() throws Exception {
        when(service.findeNutzerMitEmail(EMAIL))
                .thenReturn(Optional.of(new NutzerIdentitaet(NUTZER_ID, NutzerRolle.BEARBEITER, STADT_ID)));

        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rolle").value("BEARBEITER"))
                .andExpect(jsonPath("$.stadtId").value(STADT_ID.toString()));
    }

    @Test
    void gibt404WennEmailNichtExistiert() throws Exception {
        when(service.findeNutzerMitEmail(EMAIL)).thenReturn(Optional.empty());

        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void lehntUngueltigeEmailVorDemServiceAufrufAb() throws Exception {
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"keine-email\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
