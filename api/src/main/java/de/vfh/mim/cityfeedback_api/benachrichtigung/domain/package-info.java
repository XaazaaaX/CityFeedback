/**
 * Domain-Layer des Bounded Context <b>Benachrichtigung</b> (Supporting Subdomain).
 * <p>
 * Benachrichtigung der Bürger über Änderungen an ihren Meldungen.
 * <p>
 * <b>Kontextgrenze:</b> Reagiert auf die Domain Events der Meldungsverwaltung
 * ({@code meldungsverwaltung.domain.event}, deren veröffentlichte Sprache) und kennt
 * Bürger und Meldungen nur über ihre UUID. Andere Klassen fremder Kontexte werden
 * nicht importiert (geprüft durch den ArchitekturTest).
 */
package de.vfh.mim.cityfeedback_api.benachrichtigung.domain;
