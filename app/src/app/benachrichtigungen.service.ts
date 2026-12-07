import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { catchError, finalize, forkJoin, Observable, of, shareReplay, tap } from 'rxjs';
import { SessionService } from './session.service';

export type BenachrichtigungsArt = 'MELDUNG_EINGEREICHT' | 'STATUS_GEAENDERT' | 'KOMMENTAR_HINZUGEFUEGT';

/** Benachrichtigung wie sie die API unter /api/benachrichtigungen liefert. */
export interface Benachrichtigung {
  id: string;
  empfaengerId: string;
  meldungId: string;
  art: BenachrichtigungsArt;
  betreff: string;
  text: string;
  erstelltAm: string;
  gelesen: boolean;
}

/**
 * Zugriff auf die Benachrichtigungs-API und gemeinsamer Zustand (Liste und Anzahl ungelesen)
 * für den eingeloggten Bürger. Die Benachrichtigungen selbst erzeugt ausschließlich das Backend.
 */
@Injectable({ providedIn: 'root' })
export class BenachrichtigungenService {
  private readonly http = inject(HttpClient);
  private readonly sessionService = inject(SessionService);
  private readonly apiUrl = '/api/benachrichtigungen';

  private readonly benachrichtigungenState = signal<Benachrichtigung[]>([]);
  private readonly anzahlUngelesenState = signal(0);
  private readonly isLoadingState = signal(false);
  private readonly fehlerState = signal('');

  readonly benachrichtigungen = this.benachrichtigungenState.asReadonly();
  readonly anzahlUngelesen = this.anzahlUngelesenState.asReadonly();
  readonly isLoading = this.isLoadingState.asReadonly();
  readonly fehler = this.fehlerState.asReadonly();

  // --- API ----------------------------------------------------------------

  findeFuer(empfaengerId: string): Observable<Benachrichtigung[]> {
    return this.http.get<Benachrichtigung[]>(this.apiUrl, { params: { empfaengerId } });
  }

  zaehleUngelesene(empfaengerId: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/ungelesen/anzahl`, { params: { empfaengerId } });
  }

  markiereAlsGelesen(id: string): Observable<Benachrichtigung> {
    return this.http.put<Benachrichtigung>(`${this.apiUrl}/${id}/gelesen`, null);
  }

  // --- Zustand ------------------------------------------------------------

  /** Lädt nur die Anzahl ungelesener Benachrichtigungen (für das Badge). */
  aktualisiereAnzahl(): void {
    const empfaengerId = this.empfaengerId();
    if (empfaengerId === null) {
      this.zuruecksetzen();
      return;
    }

    this.zaehleUngelesene(empfaengerId).subscribe({
      next: (anzahl) => this.anzahlUngelesenState.set(anzahl),
      error: () => {
        // Badge bleibt beim letzten bekannten Wert; beim nächsten Abruf erneut versuchen.
      }
    });
  }

  /**
   * Lädt alle Benachrichtigungen des Bürgers neu. Liefert die Liste zusätzlich als Observable,
   * damit Aufrufer (z. B. das Dashboard) darauf reagieren können.
   */
  ladeBenachrichtigungen(): Observable<Benachrichtigung[]> {
    const empfaengerId = this.empfaengerId();
    if (empfaengerId === null) {
      this.zuruecksetzen();
      return of([]);
    }

    this.isLoadingState.set(true);
    this.fehlerState.set('');
    // Ein einziger Request, auch wenn der Aufrufer zusätzlich abonniert.
    const benachrichtigungen$ = this.findeFuer(empfaengerId).pipe(
      tap((benachrichtigungen) => this.setzeBenachrichtigungen(benachrichtigungen)),
      catchError(() => {
        this.fehlerState.set('Benachrichtigungen konnten nicht geladen werden.');
        return of<Benachrichtigung[]>([]);
      }),
      finalize(() => this.isLoadingState.set(false)),
      shareReplay(1)
    );
    benachrichtigungen$.subscribe();
    return benachrichtigungen$;
  }

  /** Markiert eine Benachrichtigung über die API als gelesen und aktualisiert den Zustand. */
  markiere(benachrichtigung: Benachrichtigung): void {
    if (benachrichtigung.gelesen) {
      return;
    }

    this.markiereAlsGelesen(benachrichtigung.id).subscribe({
      next: (aktualisiert) => this.ersetze([aktualisiert]),
      error: () => this.fehlerState.set('Die Benachrichtigung konnte nicht als gelesen markiert werden.')
    });
  }

  /**
   * Markiert alle ungelesenen Benachrichtigungen als gelesen.
   * Die API kennt dafür keinen eigenen Endpunkt, daher ein PUT je Benachrichtigung.
   */
  markiereAlleAlsGelesen(): void {
    const ungelesene = this.benachrichtigungenState().filter((b) => !b.gelesen);
    if (ungelesene.length === 0) {
      return;
    }

    forkJoin(ungelesene.map((b) => this.markiereAlsGelesen(b.id))).subscribe({
      next: (aktualisierte) => this.ersetze(aktualisierte),
      error: () => {
        this.fehlerState.set('Nicht alle Benachrichtigungen konnten als gelesen markiert werden.');
        this.ladeBenachrichtigungen();
      }
    });
  }

  /** Leert den Zustand, z. B. beim Logout. */
  zuruecksetzen(): void {
    this.benachrichtigungenState.set([]);
    this.anzahlUngelesenState.set(0);
    this.isLoadingState.set(false);
    this.fehlerState.set('');
  }

  private setzeBenachrichtigungen(benachrichtigungen: Benachrichtigung[]): void {
    const sortiert = [...benachrichtigungen].sort((a, b) =>
      Date.parse(b.erstelltAm) - Date.parse(a.erstelltAm)
    );
    this.benachrichtigungenState.set(sortiert);
    this.anzahlUngelesenState.set(sortiert.filter((b) => !b.gelesen).length);
  }

  private ersetze(aktualisierte: Benachrichtigung[]): void {
    const nachId = new Map(aktualisierte.map((b) => [b.id, b]));
    this.setzeBenachrichtigungen(
      this.benachrichtigungenState().map((b) => nachId.get(b.id) ?? b)
    );
  }

  private empfaengerId(): string | null {
    const nutzer = this.sessionService.getCurrentUser();
    return nutzer?.rolle === 'BUERGER' ? nutzer.id : null;
  }
}
