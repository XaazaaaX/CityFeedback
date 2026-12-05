package de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.service.NutzerLoginService;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest.dto.LoginAnfrageDto;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest.dto.NutzerLoginAusgabeDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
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
    @ApiResponse(responseCode = "200", description = "Nutzer gefunden")
    @ApiResponse(responseCode = "400", description = "Ungültige E-Mail-Adresse",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Kein Nutzer mit dieser E-Mail-Adresse gefunden")
    public ResponseEntity<NutzerLoginAusgabeDto> pruefeEmail(@Valid @RequestBody LoginAnfrageDto anfrage) {
        return service.findeNutzerMitEmail(anfrage.email())
                .map(NutzerLoginAusgabeDto::von)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
