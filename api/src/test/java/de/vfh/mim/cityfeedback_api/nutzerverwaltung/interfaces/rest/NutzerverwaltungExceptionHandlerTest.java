package de.vfh.mim.cityfeedback_api.nutzerverwaltung.interfaces.rest;

import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.exception.BearbeiterNichtGefundenException;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.exception.BuergerNichtGefundenException;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.application.exception.EmailBereitsVergebenException;
import de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Der gemeinsame Handler liefert für Bürger und Bearbeiter die passenden Problem Details.
 */
@DisplayName("NutzerverwaltungExceptionHandler")
class NutzerverwaltungExceptionHandlerTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000099");

    private final NutzerverwaltungExceptionHandler handler = new NutzerverwaltungExceptionHandler();

    @Test
    @DisplayName("404 mit eigenem Titel, wenn ein Bürger fehlt")
    void buergerNichtGefunden() {
        pruefe(handler.buergerNichtGefunden(new BuergerNichtGefundenException(ID)),
                HttpStatus.NOT_FOUND, "Bürger nicht gefunden", "Bürger mit Id " + ID + " wurde nicht gefunden.");
    }

    @Test
    @DisplayName("404 mit eigenem Titel, wenn ein Bearbeiter fehlt")
    void bearbeiterNichtGefunden() {
        pruefe(handler.bearbeiterNichtGefunden(new BearbeiterNichtGefundenException(ID)),
                HttpStatus.NOT_FOUND, "Bearbeiter nicht gefunden", "Bearbeiter mit Id " + ID + " wurde nicht gefunden.");
    }

    @Test
    @DisplayName("409, wenn die E-Mail bereits vergeben ist")
    void emailVergeben() {
        pruefe(handler.emailVergeben(new EmailBereitsVergebenException(Email.of("max@stadt.de"))),
                HttpStatus.CONFLICT, "E-Mail bereits vergeben", "Die E-Mail-Adresse max@stadt.de ist bereits vergeben.");
    }

    @Test
    @DisplayName("409 ohne technische Details, wenn die Datenbank das Speichern ablehnt")
    void datenkonflikt() {
        pruefe(handler.datenkonflikt(new DataIntegrityViolationException("UNIQUE email")),
                HttpStatus.CONFLICT, "Datenkonflikt",
                "Die Daten widersprechen einem bereits gespeicherten Datensatz (z. B. E-Mail bereits vergeben).");
    }

    @Test
    @DisplayName("400, wenn die Domain einen Wert ablehnt")
    void ungueltigeEingabe() {
        pruefe(handler.ungueltigeEingabe(new IllegalArgumentException("Vorname darf nicht leer sein.")),
                HttpStatus.BAD_REQUEST, "Ungültige Eingabe", "Vorname darf nicht leer sein.");
    }

    private static void pruefe(ProblemDetail problem, HttpStatus status, String titel, String detail) {
        assertEquals(status.value(), problem.getStatus());
        assertEquals(titel, problem.getTitle());
        assertEquals(detail, problem.getDetail());
    }
}
