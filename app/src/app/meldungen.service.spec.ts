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
      stadtId: 'Potsdam',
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

  it('lädt Meldungen gefiltert nach der Stadt für die Mitarbeiteransicht', () => {
    service.findeMeldungenFuerStadt('Potsdam').subscribe();

    const request = http.expectOne((req) =>
      req.url === '/api/meldungen'
      && req.params.get('stadtId') === 'Potsdam'
    );
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });

  it('lädt die Statistik der Meldungen für eine Stadt', () => {
    const statistik = {
      anzahlProStadtUndStatus: { 'stadt-1': { EINGEREICHT: 2, ERLEDIGT: 1 } },
      gesamt: 3,
      haeufigsteKategorie: 'VERKEHR' as const
    };
    let ergebnis: unknown;

    service.ladeStatistik('stadt-1').subscribe((antwort) => (ergebnis = antwort));

    const request = http.expectOne((req) =>
      req.url === '/api/meldungen/statistik'
      && req.params.get('stadtId') === 'stadt-1'
    );
    expect(request.request.method).toBe('GET');
    request.flush(statistik);
    expect(ergebnis).toEqual(statistik);
  });

  it('weist eine Meldung dem angegebenen Bearbeiter zu', () => {
    service.weiseBearbeiterZu('meldung-1', 'bearbeiter-1').subscribe();

    const request = http.expectOne('/api/meldungen/meldung-1/bearbeiter');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ bearbeiterId: 'bearbeiter-1' });
    request.flush({
      id: 'meldung-1',
      melderId: 'buerger-1',
      bearbeiterId: 'bearbeiter-1',
      kategorie: 'VERKEHR',
      status: 'IN_BEARBEITUNG',
      betreff: 'Schlagloch',
      text: 'Ein tiefes Schlagloch.',
      erstellZeitpunkt: '2026-12-05T12:00:00',
      kommentare: []
    });
  });

  it('hebt die Bearbeiterzuordnung per DELETE auf', () => {
    service.hebeBearbeiterZuordnungAuf('meldung-1').subscribe();

    const request = http.expectOne('/api/meldungen/meldung-1/bearbeiter');
    expect(request.request.method).toBe('DELETE');
    request.flush({
      id: 'meldung-1',
      melderId: 'buerger-1',
      bearbeiterId: null,
      kategorie: 'VERKEHR',
      status: 'EINGEREICHT',
      betreff: 'Schlagloch',
      text: 'Ein tiefes Schlagloch.',
      erstellZeitpunkt: '2026-12-05T12:00:00',
      kommentare: []
    });
  });

  it('sendet Kommentarbetreff, Text und Bearbeiter-Id an die Kommentar-API', () => {
    const kommentar = { betreff: 'Bearbeitungsstand', text: 'Die Reparatur ist beauftragt.' };
    service.fuegeKommentarHinzu('meldung-1', 'bearbeiter-1', kommentar).subscribe();

    const request = http.expectOne('/api/meldungen/meldung-1/kommentare');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      bearbeiterId: 'bearbeiter-1',
      ...kommentar
    });
    request.flush({
      id: 'meldung-1',
      melderId: 'buerger-1',
      bearbeiterId: 'bearbeiter-1',
      kategorie: 'VERKEHR',
      status: 'KOMMENTIERT',
      betreff: 'Schlagloch',
      text: 'Ein tiefes Schlagloch.',
      erstellZeitpunkt: '2026-12-05T12:00:00',
      kommentare: [{
        ...kommentar,
        erstellerId: 'bearbeiter-1',
        erstellZeitpunkt: '2026-12-05T13:00:00'
      }]
    });
  });

  it('setzt den Meldungsstatus über den Status-Endpunkt des Backends', () => {
    service.aendereStatus('meldung-1', 'ERLEDIGT').subscribe();

    const request = http.expectOne('/api/meldungen/meldung-1/status');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ status: 'ERLEDIGT' });
    request.flush({
      id: 'meldung-1',
      melderId: 'buerger-1',
      bearbeiterId: 'bearbeiter-1',
      kategorie: 'VERKEHR',
      status: 'ERLEDIGT',
      betreff: 'Schlagloch',
      text: 'Ein tiefes Schlagloch.',
      erstellZeitpunkt: '2026-12-05T12:00:00',
      kommentare: []
    });
  });
});
