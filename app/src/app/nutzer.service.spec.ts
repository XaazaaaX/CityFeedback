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

    const request = http.expectOne('http://localhost:8080/api/buerger');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(buerger);
    request.flush({ id: 'buerger-id', ...buerger });
  });

  it('sendet die Login-E-Mail an die Login-API', () => {
    service.pruefeEmail('max@example.com').subscribe();

    const request = http.expectOne('http://localhost:8080/api/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ email: 'max@example.com' });
    request.flush(true);
  });
});
