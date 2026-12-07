package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung;

/**
 * Anlass einer Benachrichtigung.
 */
public enum BenachrichtigungsArt {

    /** Die Meldung des Bürgers ist eingegangen. */
    MELDUNG_EINGEREICHT,

    /** Der Status der Meldung hat sich geändert (in Bearbeitung, erledigt, abgelehnt). */
    STATUS_GEAENDERT,

    /** Ein Bearbeiter hat die Meldung kommentiert. */
    KOMMENTAR_HINZUGEFUEGT
}
