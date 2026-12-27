package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.service;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.MeldungsKriterium;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Domain Service: zustandslose Auswertungen über eine Menge von Meldungen.
 * <p>
 * Die Methoden sind reine Funktionen (keine Seiteneffekte, kein Framework) und
 * arbeiten ausschließlich mit der Stream API.
 */
public final class MeldungsAuswertung {

    private MeldungsAuswertung() {
    }

    /**
     * Gruppierung: zählt die Meldungen pro Stadt und innerhalb jeder Stadt pro Status.
     * <p>
     * Ablauf: Zuerst wird mit dem Kriterium gefiltert. Das äußere {@code groupingBy}
     * bildet die Gruppen nach {@code stadtId}. Für jede dieser Gruppen läuft ein
     * zweites {@code groupingBy} nach {@code status}, das in eine {@link EnumMap}
     * schreibt (Reihenfolge wie im Enum) und per {@code counting()} zählt.
     * Status ohne Meldung erscheinen nicht in der inneren Map.
     *
     * @return Stadt-ID -> (Status -> Anzahl)
     */
    public static Map<UUID, Map<Status, Long>> anzahlProStadtUndStatus(
            Collection<Meldung> meldungen, MeldungsKriterium kriterium) {
        return meldungen.stream()
                .filter(kriterium::erfuelltVon)
                .collect(Collectors.groupingBy(
                        Meldung::getStadtId,
                        Collectors.groupingBy(
                                Meldung::getStatus,
                                () -> new EnumMap<>(Status.class),
                                Collectors.counting())));
    }

    /**
     * Reduktion: Gesamtzahl über alle Gruppen. Die verschachtelten Werte werden mit
     * {@code flatMap} zu einem Strom von Anzahlen und mit {@code reduce} summiert.
     */
    public static long gesamtAnzahl(Map<UUID, Map<Status, Long>> gruppiert) {
        return gruppiert.values().stream()
                .flatMap(proStatus -> proStatus.values().stream())
                .reduce(0L, Long::sum);
    }

    /**
     * Aggregation: häufigste Kategorie der passenden Meldungen.
     * <p>
     * Bei Gleichstand gewinnt die Kategorie, die im Enum zuerst steht (die
     * {@link EnumMap} liefert die Einträge in Enum-Reihenfolge, {@code max} behält
     * bei Gleichheit das erste Element).
     *
     * @return leeres Optional, wenn keine Meldung das Kriterium erfüllt
     */
    public static Optional<Kategorie> haeufigsteKategorie(
            Collection<Meldung> meldungen, MeldungsKriterium kriterium) {
        return meldungen.stream()
                .filter(kriterium::erfuelltVon)
                .collect(Collectors.groupingBy(
                        Meldung::getKategorie,
                        () -> new EnumMap<>(Kategorie.class),
                        Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }
}
