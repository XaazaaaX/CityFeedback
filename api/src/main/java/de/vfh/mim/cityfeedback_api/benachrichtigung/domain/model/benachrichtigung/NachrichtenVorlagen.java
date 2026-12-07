package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung;

/**
 * Erzeugt die Texte der Benachrichtigungen (fachliche Regel: was erfährt der Bürger wann).
 * <p>
 * Arbeitet nur mit einfachen Werten, damit die Domain der Benachrichtigung nicht von
 * den Klassen der Meldungsverwaltung abhängt.
 */
public final class NachrichtenVorlagen {

    private NachrichtenVorlagen() {
    }

    /** Die Meldung ist eingegangen. */
    public static Nachricht eingereicht(String meldungBetreff) {
        return Nachricht.of(
                "Ihre Meldung ist eingegangen",
                "Vielen Dank! Ihre Meldung „" + meldungBetreff + "“ ist bei uns eingegangen und wird bald bearbeitet.");
    }

    /** Der Status hat sich geändert. */
    public static Nachricht statusGeaendert(String meldungBetreff, String neuerStatus) {
        return Nachricht.of(
                "Neuer Status: " + statusText(neuerStatus),
                "Der Status Ihrer Meldung „" + meldungBetreff + "“ lautet jetzt: " + statusText(neuerStatus) + ".");
    }

    /** Ein Bearbeiter hat kommentiert. */
    public static Nachricht kommentiert(String meldungBetreff, String kommentarBetreff) {
        return Nachricht.of(
                "Neuer Kommentar zu Ihrer Meldung",
                "Zu Ihrer Meldung „" + meldungBetreff + "“ gibt es einen neuen Kommentar: „" + kommentarBetreff + "“.");
    }

    /**
     * Übersetzt den technischen Statusnamen der Meldungsverwaltung in einen lesbaren Text.
     * Unbekannte Werte werden unverändert übernommen.
     */
    static String statusText(String status) {
        return switch (status) {
            case "EINGEREICHT" -> "eingereicht";
            case "IN_BEARBEITUNG" -> "in Bearbeitung";
            case "KOMMENTIERT" -> "kommentiert";
            case "ERLEDIGT" -> "erledigt";
            case "ABGELEHNT" -> "abgelehnt";
            default -> status;
        };
    }
}
