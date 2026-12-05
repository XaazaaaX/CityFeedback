import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface BuergerRegistrierung {
  vorname: string;
  nachname: string;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class NutzerService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api';

  registriereBuerger(buerger: BuergerRegistrierung): Observable<unknown> {
    return this.http.post(`${this.apiUrl}/buerger`, buerger);
  }

  pruefeEmail(email: string): Observable<boolean> {
    return this.http.post<boolean>(`${this.apiUrl}/login`, { email });
  }
}
