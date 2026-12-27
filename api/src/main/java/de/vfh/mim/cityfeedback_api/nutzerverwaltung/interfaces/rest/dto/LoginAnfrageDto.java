package de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "LoginAnfrage", description = "E-Mail-Adresse für die Anmeldung")
public record LoginAnfrageDto(
        @Schema(example = "max.mustermann@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Email @Size(max = 255)
        String email) {
}
