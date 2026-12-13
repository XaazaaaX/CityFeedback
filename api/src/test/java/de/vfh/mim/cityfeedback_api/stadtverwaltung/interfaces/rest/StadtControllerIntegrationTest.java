package de.vfh.mim.cityfeedback_api.stadtverwaltung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt.Stadt;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository.StadtRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("REST /api/staedte")
class StadtControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StadtRepository repository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        repository.save(Stadt.erstelle("Potsdam"));
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    @DisplayName("liefert verfügbare Städte mit UUID und Namen")
    void alleStaedte() throws Exception {
        mvc.perform(get("/api/staedte"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Potsdam"))
                .andExpect(jsonPath("$[0].id").isString());
    }
}
