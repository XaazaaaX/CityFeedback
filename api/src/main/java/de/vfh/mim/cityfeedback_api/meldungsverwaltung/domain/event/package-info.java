/**
 * Domain Events der Meldungsverwaltung.
 * <p>
 * Die Events sind die <b>veröffentlichte Sprache</b> (Published Language) dieses Bounded Context:
 * Andere Kontexte (z. B. die Benachrichtigung) dürfen <i>nur</i> diese Klassen verwenden, nicht das
 * übrige Modell der Meldungsverwaltung. Deshalb enthalten die Events ausschließlich einfache Werte
 * (UUID, String, Zeitpunkt) und keine Typen wie {@code Meldung} oder {@code Status}.
 * Beide Regeln werden im ArchitekturTest geprüft.
 */
package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event;
