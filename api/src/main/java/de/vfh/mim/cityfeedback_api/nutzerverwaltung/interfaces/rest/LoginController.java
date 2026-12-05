package de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.service.NutzerLoginService;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest.dto.LoginAnfrageDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Login", description = "Prüfung der E-Mail-Adresse eines Nutzers")
public class LoginController {

    private final NutzerLoginService service;

    public LoginController(NutzerLoginService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Prüfen, ob ein Nutzer mit dieser E-Mail-Adresse existiert")
    public boolean pruefeEmail(@Valid @RequestBody LoginAnfrageDto anfrage) {
        return service.existiertNutzerMitEmail(anfrage.email());
    }
}
