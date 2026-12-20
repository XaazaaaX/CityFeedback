package de.vfh.mim.cityfeedback_api;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Architekturregeln nach DDD, automatisch geprüft mit ArchUnit.
 * <p>
 * Schlägt ein Test fehl, wurde eine der Regeln aus der README
 * (Implementierungsstrategie) verletzt.
 */
@AnalyzeClasses(packages = "de.vfh.mim.cityfeedback_api", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitekturTest {

    // --- Domain -------------------------------------------------------------

    /** README, Punkt 6: Domäne frameworkfrei halten. */
    @ArchTest
    static final ArchRule domainIstFrameworkfrei = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "jakarta.validation..", "io.swagger..")
            .as("Die Domain hängt nicht von Spring, JPA, Bean Validation oder Swagger ab");

    @ArchTest
    static final ArchRule domainKenntKeineAnderenSchichten = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application..", "..infrastructure..", "..interfaces..")
            .as("Die Domain kennt weder Application, Infrastructure noch Interfaces");

    // --- Application ----------------------------------------------------------

    @ArchTest
    static final ArchRule applicationKenntKeineAeusserenSchichten = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..infrastructure..", "..interfaces..", "io.swagger..", "jakarta.validation..")
            .as("Die Application-Schicht kennt weder Infrastruktur noch Schnittstellen-Technik");

    // --- Infrastructure -------------------------------------------------------

    @ArchTest
    static final ArchRule infrastrukturKenntKeineSchnittstellen = noClasses()
            .that().resideInAPackage("..infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..interfaces..")
            .as("Die Infrastruktur kennt die Schnittstellen (REST) nicht");

    // --- Bounded Contexts -----------------------------------------------------

    /** Paket der Domain Events der Meldungsverwaltung (deren veröffentlichte Sprache). */
    private static final String MELDUNG_EVENTS = "de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event..";

    /**
     * README, Punkt 5: Kontextgrenzen erhalten.
     * Jeder Kontext hat eigene Fachklassen; verwiesen wird nur über Werte.
     * Ausnahmen sind die gemeinsame `Id` sowie die Domain Events der Meldungsverwaltung:
     * Die `Id` ist ein fachlich neutraler Shared-Baustein, die Domain Events sind die
     * definierte Schnittstelle, auf die andere Kontexte (Benachrichtigung) reagieren dürfen.
     */
    @ArchTest
    static final ArchRule kontexteSindUnabhaengig = slices()
            .matching("de.vfh.mim.cityfeedback_api.(*)..")
            .should().notDependOnEachOther()
            .ignoreDependency(DescribedPredicate.<JavaClass>alwaysTrue(),
                    JavaClass.Predicates.resideInAPackage(MELDUNG_EVENTS))
            .ignoreDependency(DescribedPredicate.<JavaClass>alwaysTrue(),
                    JavaClass.Predicates.resideInAPackage("de.vfh.mim.cityfeedback_api.shared.."))
            .as("Bounded Contexts importieren keine Klassen voneinander, nur gemeinsame Id "
                    + "und Meldungs-Domain-Events");

    /**
     * Der Shared Kernel ist fachneutral: Er hängt nur von Java und sich selbst ab, also von
     * keinem Bounded Context.
     */
    @ArchTest
    static final ArchRule sharedKernelHaengtVonKeinemKontextAb = classes()
            .that().resideInAPackage("de.vfh.mim.cityfeedback_api.shared..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "de.vfh.mim.cityfeedback_api.shared..")
            .as("Der Shared Kernel (shared) hängt nur von Java und sich selbst ab, von keinem Bounded Context");

    /**
     * Die Domain Events dürfen selbst nur einfache Java-Typen verwenden. Sonst würden über sie
     * doch wieder Klassen der Meldungsverwaltung (z. B. Status) in andere Kontexte gelangen.
     */
    @ArchTest
    static final ArchRule domainEventsSindEinfacheWerte = classes()
            .that().resideInAPackage(MELDUNG_EVENTS)
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..", MELDUNG_EVENTS)
            .as("Domain Events der Meldungsverwaltung verwenden nur einfache Java-Typen");
}
