import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export type Meldungskategorie = 'VERKEHR' | 'UMWELT' | 'INFRASTRUKTUR' | 'SONSTIGES';
export type MeldungsEndstatus = 'ERLEDIGT' | 'ABGELEHNT';
export type Meldungsstatus = 'EINGEREICHT' | 'IN_BEARBEITUNG' | 'KOMMENTIERT' | MeldungsEndstatus;

export interface MeldungKommentar {
  betreff: string;
  text: string;
  erstellZeitpunkt: string;
  erstellerId: string;
}

export interface Meldung {
  id: string;
  melderId: string;
  stadtId: string;
  bearbeiterId: string | null;
  kategorie: Meldungskategorie;
  status: string;
  betreff: string;
  text: string;
  erstellZeitpunkt: string;
  kommentare?: readonly MeldungKommentar[];
}

export interface NeueMeldung {
  stadtId: string;
  kategorie: Meldungskategorie;
  betreff: string;
  text: string;
}

export interface NeuerKommentar {
  betreff: string;
  text: string;
}

/** Antwort von GET /api/meldungen/statistik. Städte und Status ohne Meldung fehlen in der Map. */
export interface MeldungsStatistik {
  anzahlProStadtUndStatus: Record<string, Partial<Record<Meldungsstatus, number>>>;
  gesamt: number;
  haeufigsteKategorie: Meldungskategorie | null;
}

@Injectable({ providedIn: 'root' })
export class MeldungenService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/meldungen';

  findeMeldungenFuerBuerger(melderId: string): Observable<Meldung[]> {
    return this.http.get<Meldung[]>(this.apiUrl, { params: { melderId } });
  }

  findeMeldung(meldungId: string): Observable<Meldung> {
    return this.http.get<Meldung>(`${this.apiUrl}/${meldungId}`);
  }

  findeMeldungenFuerStadt(stadtId: string): Observable<Meldung[]> {
    return this.http.get<Meldung[]>(this.apiUrl, { params: { stadtId } });
  }

  ladeStatistik(stadtId: string): Observable<MeldungsStatistik> {
    return this.http.get<MeldungsStatistik>(`${this.apiUrl}/statistik`, { params: { stadtId } });
  }

  erstelleMeldung(melderId: string, meldung: NeueMeldung): Observable<Meldung> {
    return this.http.post<Meldung>(this.apiUrl, { melderId, ...meldung });
  }

  weiseBearbeiterZu(meldungId: string, bearbeiterId: string): Observable<Meldung> {
    return this.http.put<Meldung>(`${this.apiUrl}/${meldungId}/bearbeiter`, { bearbeiterId });
  }

  hebeBearbeiterZuordnungAuf(meldungId: string): Observable<Meldung> {
    return this.http.delete<Meldung>(`${this.apiUrl}/${meldungId}/bearbeiter`);
  }

  fuegeKommentarHinzu(
    meldungId: string,
    bearbeiterId: string,
    kommentar: NeuerKommentar
  ): Observable<Meldung> {
    return this.http.post<Meldung>(`${this.apiUrl}/${meldungId}/kommentare`, {
      bearbeiterId,
      ...kommentar
    });
  }

  aendereStatus(meldungId: string, status: MeldungsEndstatus): Observable<Meldung> {
    return this.http.put<Meldung>(`${this.apiUrl}/${meldungId}/status`, { status });
  }
}
