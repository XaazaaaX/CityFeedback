package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Gemeinsame Schnittstelle aller Domain Events einer Meldung.
 * <p>
 * Jedes Event beschreibt etwas, das fachlich bereits passiert ist (Vergangenheitsform),
 * und enthält die Daten, die ein Empfänger braucht, ohne die Meldung erneut laden zu müssen.
 */
public sealed interface MeldungEvent permits MeldungEingereicht, MeldungStatusGeaendert, MeldungKommentiert {

    /** Id der betroffenen Meldung. */
    UUID meldungId();

    /** Id des Bürgers, der die Meldung eingereicht hat. */
    UUID melderId();

    /** Betreff der Meldung, z. B. für Benachrichtigungstexte. */
    String betreff();

    /** Zeitpunkt, zu dem das Ereignis eingetreten ist. */
    LocalDateTime zeitpunkt();
}
