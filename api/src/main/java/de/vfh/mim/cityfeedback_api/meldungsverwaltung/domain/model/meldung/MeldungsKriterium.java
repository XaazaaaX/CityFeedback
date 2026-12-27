package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung;

import java.util.EnumSet;
import java.util.Objects;
import java.util.UUID;

/**
 * Fachliches Filterkriterium für Meldungen (eigenes funktionales Interface).
 * <p>
 * Ein Kriterium ist eine Funktion {@code Meldung -> boolean}. Einzelne Kriterien
 * werden über die Default-Methoden {@link #und}, {@link #oder} und {@link #nicht}
 * zu zusammengesetzten Filtern kombiniert, z. B.
 * {@code inStadt(id).und(mitKategorie(VERKEHR)).und(offen())}.
 * <p>
 * Im Unterschied zu {@code java.util.function.Predicate<Meldung>} trägt das Interface
 * einen fachlichen Namen und bündelt die gängigen Kriterien als Fabrikmethoden.
 */
@FunctionalInterface
public interface MeldungsKriterium {

    /**
     * Prüft, ob die Meldung das Kriterium erfüllt.
     */
    boolean erfuelltVon(Meldung meldung);

    /**
     * Beide Kriterien müssen erfüllt sein.
     */
    default MeldungsKriterium und(MeldungsKriterium anderes) {
        Objects.requireNonNull(anderes, "Kriterium darf nicht null sein.");
        return meldung -> erfuelltVon(meldung) && anderes.erfuelltVon(meldung);
    }

    /**
     * Mindestens eines der beiden Kriterien muss erfüllt sein.
     */
    default MeldungsKriterium oder(MeldungsKriterium anderes) {
        Objects.requireNonNull(anderes, "Kriterium darf nicht null sein.");
        return meldung -> erfuelltVon(meldung) || anderes.erfuelltVon(meldung);
    }

    /**
     * Kehrt das Kriterium um.
     */
    default MeldungsKriterium nicht() {
        return meldung -> !erfuelltVon(meldung);
    }

    /**
     * Neutrales Element für {@link #und}: trifft jede Meldung.
     */
    static MeldungsKriterium alle() {
        return meldung -> true;
    }

    static MeldungsKriterium inStadt(UUID stadtId) {
        Objects.requireNonNull(stadtId, "StadtId darf nicht null sein.");
        return meldung -> stadtId.equals(meldung.getStadtId());
    }

    static MeldungsKriterium mitKategorie(Kategorie kategorie) {
        Objects.requireNonNull(kategorie, "Kategorie darf nicht null sein.");
        return meldung -> meldung.getKategorie() == kategorie;
    }

    /**
     * Trifft Meldungen, deren Status einem der angegebenen Status entspricht.
     */
    static MeldungsKriterium mitStatus(Status erster, Status... weitere) {
        EnumSet<Status> erlaubt = EnumSet.of(erster, weitere);
        return meldung -> erlaubt.contains(meldung.getStatus());
    }

    /**
     * Trifft nicht abgeschlossene Meldungen (Method Reference auf {@link Meldung#istOffen()}).
     */
    static MeldungsKriterium offen() {
        return Meldung::istOffen;
    }
}
