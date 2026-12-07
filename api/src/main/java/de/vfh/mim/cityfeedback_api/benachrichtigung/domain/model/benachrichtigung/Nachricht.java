package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung;

import java.util.Objects;

/**
 * Value Object: Betreff und Text einer Benachrichtigung.
 */
public record Nachricht(String betreff, String text) {

    /** Maximale Länge des Betreffs (siehe Spalte in schema.sql). */
    public static final int MAX_BETREFF = 255;

    /** Maximale Länge des Textes (siehe Spalte in schema.sql). */
    public static final int MAX_TEXT = 2000;

    public Nachricht {
        Objects.requireNonNull(betreff, "Betreff darf nicht null sein.");
        Objects.requireNonNull(text, "Text darf nicht null sein.");
        betreff = betreff.trim();
        text = text.trim();
        if (betreff.isEmpty()) {
            throw new IllegalArgumentException("Betreff darf nicht leer sein.");
        }
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Text darf nicht leer sein.");
        }
        if (betreff.length() > MAX_BETREFF) {
            throw new IllegalArgumentException("Betreff darf höchstens " + MAX_BETREFF + " Zeichen lang sein.");
        }
        if (text.length() > MAX_TEXT) {
            throw new IllegalArgumentException("Text darf höchstens " + MAX_TEXT + " Zeichen lang sein.");
        }
    }

    public static Nachricht of(String betreff, String text) {
        return new Nachricht(betreff, text);
    }
}
