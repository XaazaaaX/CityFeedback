import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, of, switchMap, throwError } from 'rxjs';
import { isNutzerSitzung, type NutzerSitzung } from './session.service';

export interface BuergerRegistrierung {
  vorname: string;
  nachname: string;
  email: string;
}

export interface BuergerRegistrierungErgebnis {
  id: string;
}

interface NutzerKonto {
  id: string;
  email: string;
  stadtId?: string;
}

@Injectable({ providedIn: 'root' })
export class NutzerService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api';

  registriereBuerger(buerger: BuergerRegistrierung): Observable<BuergerRegistrierungErgebnis> {
    return this.http.post<BuergerRegistrierungErgebnis>(`${this.apiUrl}/buerger`, buerger);
  }

  pruefeEmail(email: string): Observable<NutzerSitzung> {
    return this.http.post<unknown>(`${this.apiUrl}/login`, { email }).pipe(
      switchMap((antwort) => {
        if (typeof antwort === 'boolean') {
          return antwort
            ? this.findeLegacyNutzer(email)
            : throwError(() => new HttpErrorResponse({ status: 404, statusText: 'Not Found' }));
        }

        return isNutzerSitzung(antwort)
          ? of(antwort)
          : throwError(() => new Error('Das Backend hat eine ungültige Login-Antwort geliefert.'));
      })
    );
  }

  private findeLegacyNutzer(email: string): Observable<NutzerSitzung> {
    const normalisierteEmail = email.trim().toLowerCase();
    return this.http.get<NutzerKonto[]>(`${this.apiUrl}/buerger`).pipe(
      switchMap((buerger) => {
        const gefundenerBuerger = buerger.find((nutzer) => nutzer.email.toLowerCase() === normalisierteEmail);
        if (gefundenerBuerger) {
          return of({ id: gefundenerBuerger.id, rolle: 'BUERGER' as const, stadtId: null });
        }

        return this.http.get<NutzerKonto[]>(`${this.apiUrl}/bearbeiter`).pipe(
          switchMap((bearbeiter) => {
            const gefundenerBearbeiter = bearbeiter
              .find((nutzer) => nutzer.email.toLowerCase() === normalisierteEmail);
            return gefundenerBearbeiter && gefundenerBearbeiter.stadtId
              ? of({
                id: gefundenerBearbeiter.id,
                rolle: 'BEARBEITER' as const,
                stadtId: gefundenerBearbeiter.stadtId
              })
              : throwError(() => new HttpErrorResponse({ status: 404, statusText: 'Not Found' }));
          })
        );
      })
    );
  }
}
