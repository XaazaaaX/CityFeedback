import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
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

    expect(user).toEqual({ id: 'buerger-1', rolle: 'BUERGER', stadtId: null });
    http.expectNone('/api/bearbeiter');
  });

  it('löst bei der älteren booleschen API-Antwort die Bearbeiter-Identität auf', () => {
    let user: unknown;
    service.pruefeEmail('mitarbeiter@example.com').subscribe((response) => user = response);

    http.expectOne('/api/login').flush(true);
    http.expectOne('/api/buerger').flush([]);
    const request = http.expectOne('/api/bearbeiter');
    expect(request.request.method).toBe('GET');
    request.flush([{ id: 'bearbeiter-1', email: 'mitarbeiter@example.com', stadtId: 'stadt-1' }]);

    expect(user).toEqual({ id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' });
  });

  it('lehnt eine negative Login-Antwort ab, ohne Legacy-Nutzerlisten zu laden', () => {
    let error: unknown;
    service.pruefeEmail('unbekannt@example.com').subscribe({ error: (response) => error = response });

    http.expectOne('/api/login').flush(false);

    expect(error).toBeInstanceOf(HttpErrorResponse);
    expect((error as HttpErrorResponse).status).toBe(404);
    http.expectNone('/api/buerger');
    http.expectNone('/api/bearbeiter');
  });

  it('lehnt eine ungültige Login-Antwort des Backends ausdrücklich ab', () => {
    let error: unknown;
    service.pruefeEmail('max@example.com').subscribe({ error: (response) => error = response });

    http.expectOne('/api/login').flush({ id: 42, rolle: 'BUERGER' });

    expect(error).toBeInstanceOf(Error);
    expect((error as Error).message).toContain('ungültige Login-Antwort');
  });

  it('liefert 404, wenn die Legacy-Antwort weder Bürger noch Bearbeiter findet', () => {
    let error: unknown;
    service.pruefeEmail('unbekannt@example.com').subscribe({ error: (response) => error = response });

    http.expectOne('/api/login').flush(true);
    http.expectOne('/api/buerger').flush([]);
    http.expectOne('/api/bearbeiter').flush([]);

    expect(error).toBeInstanceOf(HttpErrorResponse);
    expect((error as HttpErrorResponse).status).toBe(404);
  });
});
