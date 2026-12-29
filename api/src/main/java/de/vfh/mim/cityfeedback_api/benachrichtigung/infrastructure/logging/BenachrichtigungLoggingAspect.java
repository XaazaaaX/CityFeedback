package de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.logging;

import de.vfh.mim.cityfeedback_api.benachrichtigung.application.exception.BenachrichtigungNichtGefundenException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Logging-Aspekt für den Bounded Context <b>Benachrichtigung</b> (Aspect Oriented Programming).
 * <p>
 * Logging ist eine <i>übergreifende Aufgabe</i> (Cross-Cutting Concern): Es wird überall gebraucht,
 * gehört aber fachlich in keine Klasse. Statt Log-Ausgaben in Policy und Service zu verteilen,
 * beschreibt dieser Aspekt an einer Stelle, <i>wo</i> (Pointcuts) und <i>was</i> (Advices)
 * protokolliert wird. Policy und Service enthalten dadurch keine einzige Log-Zeile.
 * <ul>
 *   <li><b>Join Points:</b> Aufrufe öffentlicher Methoden der Spring-Beans im Paket
 *       {@code benachrichtigung.application} (Spring AOP kennt nur Methodenaufrufe).</li>
 *   <li><b>Pointcuts:</b> {@link #anwendungsschicht()}, {@link #ereignisVerarbeitung()} und
 *       {@link #abfragen()}.</li>
 *   <li><b>Advices:</b> {@code @Before} (Aufruf), {@code @AfterReturning} (Ergebnis),
 *       {@code @AfterThrowing} (Fehler) und {@code @Around} (Dauer der Ereignisverarbeitung).</li>
 *   <li><b>Weaving:</b> zur Laufzeit durch Spring AOP. Spring erzeugt für die betroffenen
 *       Beans Proxys, die die Advices vor und nach dem eigentlichen Methodenaufruf ausführen.</li>
 * </ul>
 * Nachrichtentexte werden nicht protokolliert (siehe {@code Benachrichtigung#toString()}).
 */
@Aspect
@Component
public class BenachrichtigungLoggingAspect {

    /** Ab dieser Dauer wird die Verarbeitung eines Ereignisses als Warnung protokolliert. */
    static final long LANGSAM_AB_MILLIS = 500;

    private static final Logger LOG = LoggerFactory.getLogger(BenachrichtigungLoggingAspect.class);

    // --- Pointcuts ------------------------------------------------------------

    /** Alle Methoden der Anwendungsschicht der Benachrichtigung (Policy und Service). */
    @Pointcut("within(de.vfh.mim.cityfeedback_api.benachrichtigung.application..*)")
    public void anwendungsschicht() {
        // Pointcut-Signatur, kein Code
    }

    /** Die Reaktionen auf Domain Events der Meldungsverwaltung (BenachrichtigungPolicy). */
    @Pointcut("execution(* de.vfh.mim.cityfeedback_api.benachrichtigung.application.policy.*.*(..))")
    public void ereignisVerarbeitung() {
        // Pointcut-Signatur, kein Code
    }

    /** Alle übrigen Anwendungsfälle (Abrufen, als gelesen markieren). */
    @Pointcut("anwendungsschicht() && !ereignisVerarbeitung()")
    public void abfragen() {
        // Pointcut-Signatur, kein Code
    }

    // --- Advices --------------------------------------------------------------

    /** Before Advice: protokolliert jeden Aufruf mit seinen Argumenten. */
    @Before("anwendungsschicht()")
    public void protokolliereAufruf(JoinPoint joinPoint) {
        LOG.info("Aufruf: {}({})", methode(joinPoint), argumente(joinPoint));
    }

    /** After-Returning Advice: protokolliert das Ergebnis eines erfolgreichen Anwendungsfalls. */
    @AfterReturning(pointcut = "abfragen()", returning = "ergebnis")
    public void protokolliereErgebnis(JoinPoint joinPoint, Object ergebnis) {
        LOG.info("Erfolgreich: {} -> {}", methode(joinPoint), beschreibe(ergebnis));
    }

    /**
     * After-Throwing Advice: protokolliert Fehler. Erwartbare fachliche Fehler
     * (z. B. "nicht gefunden") als Warnung, alles andere als Fehler mit Stacktrace.
     */
    @AfterThrowing(pointcut = "anwendungsschicht()", throwing = "fehler")
    public void protokolliereFehler(JoinPoint joinPoint, Throwable fehler) {
        if (fehler instanceof BenachrichtigungNichtGefundenException || fehler instanceof IllegalArgumentException) {
            LOG.warn("Abgelehnt: {} -> {}", methode(joinPoint), fehler.getMessage());
        } else {
            LOG.error("Fehler in {}: {}", methode(joinPoint), fehler.getMessage(), fehler);
        }
    }

    /**
     * Around Advice: misst, wie lange die Reaktion auf ein Domain Event dauert.
     * Langsame Verarbeitungen werden als Warnung protokolliert.
     */
    @Around("ereignisVerarbeitung()")
    public Object messeEreignisVerarbeitung(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        Object ergebnis = joinPoint.proceed();
        long dauerMillis = (System.nanoTime() - start) / 1_000_000;

        String ereignis = joinPoint.getArgs().length > 0 ? joinPoint.getArgs()[0].getClass().getSimpleName() : "-";
        if (dauerMillis >= LANGSAM_AB_MILLIS) {
            LOG.warn("Langsam: Ereignis {} in {} verarbeitet in {} ms", ereignis, methode(joinPoint), dauerMillis);
        } else {
            LOG.info("Benachrichtigung erstellt: Ereignis {} verarbeitet in {} ms", ereignis, dauerMillis);
        }
        return ergebnis;
    }

    // --- Hilfsmethoden --------------------------------------------------------

    private static String methode(JoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName() + "." + joinPoint.getSignature().getName();
    }

    private static String argumente(JoinPoint joinPoint) {
        return Arrays.stream(joinPoint.getArgs())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    /** Listen werden nur mit ihrer Größe protokolliert, damit das Log lesbar bleibt. */
    static String beschreibe(Object ergebnis) {
        if (ergebnis instanceof Collection<?> liste) {
            return liste.size() + " Einträge";
        }
        return String.valueOf(ergebnis);
    }
}
