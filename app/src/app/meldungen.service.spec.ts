import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { MeldungenService } from './meldungen.service';

describe('MeldungenService', () => {
  let service: MeldungenService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(MeldungenService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    TestBed.resetTestingModule();
  });

  it('sendet eine neue Meldung einschließlich Bürger-Id an die API', () => {
    const data = {
      kategorie: 'VERKEHR' as const,
      betreff: 'Schlagloch',
      text: 'Ein tiefes Schlagloch.'
    };

    service.erstelleMeldung('buerger-1', data).subscribe();

    const request = http.expectOne('/api/meldungen');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ melderId: 'buerger-1', ...data });
    request.flush({
      id: 'meldung-1',
      melderId: 'buerger-1',
      bearbeiterId: null,
      ...data,
      status: 'EINGEREICHT',
      erstellZeitpunkt: '2026-12-05T12:00:00'
    });
  });

  it('lädt Meldungen gefiltert nach der Bürger-Id', () => {
    service.findeMeldungenFuerBuerger('buerger-1').subscribe();

    const request = http.expectOne((req) =>
      req.url === '/api/meldungen'
      && req.params.get('melderId') === 'buerger-1'
    );
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });

  it('lädt alle Meldungen für die Mitarbeiteransicht', () => {
    service.findeAlleMeldungen().subscribe();

    const request = http.expectOne('/api/meldungen');
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });
});
