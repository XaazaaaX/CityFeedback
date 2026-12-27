import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface Stadt {
  id: string;
  name: string;
}

@Injectable({ providedIn: 'root' })
export class StaedteService {
  private readonly http = inject(HttpClient);

  ladeStaedte(): Observable<Stadt[]> {
    return this.http.get<Stadt[]>('/api/staedte');
  }
}
