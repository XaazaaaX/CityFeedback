/**
 * Domain-Layer des Bounded Context <b>Nutzerverwaltung</b> (Generic Subdomain).
 * <p>
 * Registrierung und Login, Verwaltung von Bürgern und Bearbeitern.
 * <p>
 * Aggregate: {@code Bearbeiter} (Aggregate Root mit eigenem Repository),
 * später {@code Buerger}. Alle verwenden die gemeinsame, domänenübergreifende
 * {@code Id} (UUID) aus {@code de.vfh.mim.cityfeedback_api.shared}.
 */
package de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain;
