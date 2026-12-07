import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { Benachrichtigung, BenachrichtigungenService } from './benachrichtigungen.service';
import { SessionService } from './session.service';

describe('BenachrichtigungenService', () => {
  const apiUrl = '/api/benachrichtigungen';
  let service: BenachrichtigungenService;
  let sessionService: SessionService;
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(BenachrichtigungenService);
    sessionService = TestBed.inject(SessionService);
    http = TestBed.inject(HttpTestingController);
    sessionService.setCurrentUser({ id: 'buerger-1', rolle: 'BUERGER' });
  });

  afterEach(() => {
    http.verify();
    sessionStorage.clear();
    TestBed.resetTestingModule();
  });

  it('ruft die Benachrichtigungen eines Bürgers über die API ab', () => {
    service.findeFuer('buerger-1').subscribe();

    const request = http.expectOne((r) => r.url === apiUrl);
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('empfaengerId')).toBe('buerger-1');
    request.flush([]);
  });

  it('fragt die Anzahl ungelesener Benachrichtigungen ab und übernimmt sie für das Badge', () => {
    service.aktualisiereAnzahl();

    const request = http.expectOne((r) => r.url === `${apiUrl}/ungelesen/anzahl`);
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('empfaengerId')).toBe('buerger-1');
    request.flush(4);

    expect(service.anzahlUngelesen()).toBe(4);
  });

  it('lädt die Liste mit genau einem Request, sortiert die neuesten nach oben und zählt ungelesene', () => {
    const alt = benachrichtigung('b-1', '2026-12-05T09:00:00', true);
    const neu = benachrichtigung('b-2', '2026-12-05T15:00:00', false);
    let geliefert: Benachrichtigung[] = [];

    service.ladeBenachrichtigungen().subscribe((liste) => (geliefert = liste));
    expect(service.isLoading()).toBe(true);
    http.expectOne((r) => r.url === apiUrl).flush([alt, neu]);

    expect(service.benachrichtigungen()).toEqual([neu, alt]);
    expect(geliefert).toEqual([alt, neu]);
    expect(service.anzahlUngelesen()).toBe(1);
    expect(service.isLoading()).toBe(false);
  });

  it('meldet einen Fehler, wenn die Liste nicht geladen werden kann', () => {
    service.ladeBenachrichtigungen();
    http.expectOne((r) => r.url === apiUrl).flush(null, { status: 500, statusText: 'Server Error' });

    expect(service.fehler()).toBe('Benachrichtigungen konnten nicht geladen werden.');
    expect(service.isLoading()).toBe(false);
  });

  it('markiert eine Benachrichtigung per PUT als gelesen und aktualisiert Liste und Anzahl', () => {
    const ungelesen = benachrichtigung('b-1', '2026-12-05T09:00:00', false);
    service.ladeBenachrichtigungen();
    http.expectOne((r) => r.url === apiUrl).flush([ungelesen]);

    service.markiere(ungelesen);

    const request = http.expectOne(`${apiUrl}/b-1/gelesen`);
    expect(request.request.method).toBe('PUT');
    request.flush({ ...ungelesen, gelesen: true });

    expect(service.benachrichtigungen()[0].gelesen).toBe(true);
    expect(service.anzahlUngelesen()).toBe(0);
  });

  it('sendet für bereits gelesene Benachrichtigungen keinen Request', () => {
    service.markiere(benachrichtigung('b-1', '2026-12-05T09:00:00', true));

    http.expectNone(`${apiUrl}/b-1/gelesen`);
  });

  it('markiert alle ungelesenen Benachrichtigungen mit je einem PUT als gelesen', () => {
    const a = benachrichtigung('b-1', '2026-12-05T09:00:00', false);
    const b = benachrichtigung('b-2', '2026-12-05T10:00:00', true);
    const c = benachrichtigung('b-3', '2026-12-05T11:00:00', false);
    service.ladeBenachrichtigungen();
    http.expectOne((r) => r.url === apiUrl).flush([a, b, c]);

    service.markiereAlleAlsGelesen();

    http.expectOne(`${apiUrl}/b-1/gelesen`).flush({ ...a, gelesen: true });
    http.expectOne(`${apiUrl}/b-3/gelesen`).flush({ ...c, gelesen: true });
    http.expectNone(`${apiUrl}/b-2/gelesen`);
    expect(service.benachrichtigungen().every((eintrag) => eintrag.gelesen)).toBe(true);
    expect(service.anzahlUngelesen()).toBe(0);
  });

  it('fragt für Bearbeiter keine Benachrichtigungen ab', () => {
    sessionService.setCurrentUser({ id: 'bearbeiter-1', rolle: 'BEARBEITER' });

    service.aktualisiereAnzahl();
    service.ladeBenachrichtigungen();

    http.expectNone(() => true);
    expect(service.benachrichtigungen()).toEqual([]);
    expect(service.anzahlUngelesen()).toBe(0);
  });

  function benachrichtigung(id: string, erstelltAm: string, gelesen: boolean): Benachrichtigung {
    return {
      id,
      empfaengerId: 'buerger-1',
      meldungId: `meldung-${id}`,
      art: 'STATUS_GEAENDERT',
      betreff: 'Neuer Status: in Bearbeitung',
      text: 'Der Status Ihrer Meldung „Schlagloch“ lautet jetzt: in Bearbeitung.',
      erstelltAm,
      gelesen
    };
  }
});
