import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { NutzerService } from './nutzer.service';

describe('NutzerService', () => {
  let service: NutzerService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(NutzerService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    TestBed.resetTestingModule();
  });

  it('legt Bürger über die Bürger-API mit allen eingegebenen Daten an', () => {
    const buerger = {
      vorname: 'Max',
      nachname: 'Mustermann',
      email: 'max@example.com'
    };

    service.registriereBuerger(buerger).subscribe();

    const request = http.expectOne('/api/buerger');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(buerger);
    request.flush({ id: 'buerger-id', ...buerger });
  });

  it('sendet die Login-E-Mail an die Login-API', () => {
    service.pruefeEmail('max@example.com').subscribe();

    const request = http.expectOne('/api/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ email: 'max@example.com' });
    request.flush({ id: 'buerger-id', rolle: 'BUERGER' });
  });

  it('löst bei der älteren booleschen API-Antwort die Bürger-Identität über die Bürgerliste auf', () => {
    let user: unknown;
    service.pruefeEmail('max@example.com').subscribe((response) => user = response);

    http.expectOne('/api/login').flush(true);
    const request = http.expectOne('/api/buerger');
    expect(request.request.method).toBe('GET');
    request.flush([{ id: 'buerger-1', email: 'MAX@example.com' }]);

    expect(user).toEqual({ id: 'buerger-1', rolle: 'BUERGER' });
    http.expectNone('/api/bearbeiter');
  });

  it('löst bei der älteren booleschen API-Antwort die Bearbeiter-Identität auf', () => {
    let user: unknown;
    service.pruefeEmail('mitarbeiter@example.com').subscribe((response) => user = response);

    http.expectOne('/api/login').flush(true);
    http.expectOne('/api/buerger').flush([]);
    const request = http.expectOne('/api/bearbeiter');
    expect(request.request.method).toBe('GET');
    request.flush([{ id: 'bearbeiter-1', email: 'mitarbeiter@example.com' }]);

    expect(user).toEqual({ id: 'bearbeiter-1', rolle: 'BEARBEITER' });
  });
});
