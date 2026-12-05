import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export type Meldungskategorie = 'VERKEHR' | 'UMWELT' | 'INFRASTRUKTUR' | 'SONSTIGES';

export interface MeldungKommentar {
  betreff: string;
  text: string;
  erstellZeitpunkt: string;
  erstellerId: string;
}

export interface Meldung {
  id: string;
  melderId: string;
  bearbeiterId: string | null;
  kategorie: Meldungskategorie;
  status: string;
  betreff: string;
  text: string;
  erstellZeitpunkt: string;
  kommentare?: readonly MeldungKommentar[];
}

export interface NeueMeldung {
  kategorie: Meldungskategorie;
  betreff: string;
  text: string;
}

@Injectable({ providedIn: 'root' })
export class MeldungenService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/meldungen';

  findeMeldungenFuerBuerger(melderId: string): Observable<Meldung[]> {
    return this.http.get<Meldung[]>(this.apiUrl, { params: { melderId } });
  }

  findeAlleMeldungen(): Observable<Meldung[]> {
    return this.http.get<Meldung[]>(this.apiUrl);
  }

  erstelleMeldung(melderId: string, meldung: NeueMeldung): Observable<Meldung> {
    return this.http.post<Meldung>(this.apiUrl, { melderId, ...meldung });
  }
}
