package de.vfh.mim.cityfeedback_api.stadtverwaltung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.application.service.StadtService;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.interfaces.rest.dto.StadtAusgabeDto;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST-Schnittstelle für Städte.
 */
@RestController
@RequestMapping("/api/staedte")
@CrossOrigin(origins = "http://localhost:4200")
public class StadtController {

    private final StadtService service;

    public StadtController(StadtService service) {
        this.service = service;
    }

    @GetMapping
    public List<StadtAusgabeDto> alleStaedte() {
        return service.alleStaedte().stream()
                .map(StadtAusgabeDto::von)
                .toList();
    }
}
