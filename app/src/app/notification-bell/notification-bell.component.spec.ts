import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Benachrichtigung, BenachrichtigungenService } from '../benachrichtigungen.service';
import { BENACHRICHTIGUNG_POLL_INTERVALL_MS, NotificationBellComponent } from './notification-bell.component';

describe('NotificationBellComponent', () => {
  const service = {
    benachrichtigungen: signal<Benachrichtigung[]>([]),
    anzahlUngelesen: signal(0),
    isLoading: signal(false),
    fehler: signal(''),
    aktualisiereAnzahl: vi.fn(),
    ladeBenachrichtigungen: vi.fn(),
    markiere: vi.fn(),
    markiereAlleAlsGelesen: vi.fn(),
    zuruecksetzen: vi.fn()
  };
  const router = { navigate: vi.fn() };
  let fixture: ComponentFixture<NotificationBellComponent>;
  let element: HTMLElement;

  beforeEach(() => {
    vi.clearAllMocks();
    service.benachrichtigungen.set([]);
    service.anzahlUngelesen.set(0);
    service.isLoading.set(false);
    service.fehler.set('');
    TestBed.configureTestingModule({
      imports: [NotificationBellComponent],
      providers: [
        { provide: BenachrichtigungenService, useValue: service },
        { provide: Router, useValue: router }
      ]
    });
  });

  afterEach(() => {
    vi.useRealTimers();
    TestBed.resetTestingModule();
  });

  function erstelle(): void {
    fixture = TestBed.createComponent(NotificationBellComponent);
    element = fixture.nativeElement;
    fixture.detectChanges();
  }

  function glocke(): HTMLButtonElement {
    return element.querySelector('.bell-button') as HTMLButtonElement;
  }

  it('lädt beim Start die Anzahl ungelesener Benachrichtigungen und zeigt sie im Badge', () => {
    service.anzahlUngelesen.set(3);
    erstelle();

    expect(service.aktualisiereAnzahl).toHaveBeenCalledOnce();
    expect(element.querySelector('.bell-badge')?.textContent?.trim()).toBe('3');
    expect(glocke().getAttribute('aria-label')).toBe('Benachrichtigungen, 3 ungelesen');
  });

  it('blendet das Badge ohne ungelesene Benachrichtigungen aus und kürzt große Zahlen', () => {
    erstelle();
    expect(element.querySelector('.bell-badge')).toBeNull();

    service.anzahlUngelesen.set(12);
    fixture.detectChanges();
    expect(element.querySelector('.bell-badge')?.textContent?.trim()).toBe('9+');
  });

  it('öffnet die Liste, lädt die Benachrichtigungen und zeigt ungelesene hervorgehoben', () => {
    service.benachrichtigungen.set([
      benachrichtigung('b-1', false, 'STATUS_GEAENDERT'),
      benachrichtigung('b-2', true, 'KOMMENTAR_HINZUGEFUEGT')
    ]);
    service.anzahlUngelesen.set(1);
    erstelle();

    glocke().click();
    fixture.detectChanges();

    expect(service.ladeBenachrichtigungen).toHaveBeenCalledOnce();
    expect(glocke().getAttribute('aria-expanded')).toBe('true');
    const eintraege = element.querySelectorAll('.bell-list li');
    expect(eintraege).toHaveLength(2);
    expect(eintraege[0].classList).toContain('unread');
    expect(eintraege[1].classList).not.toContain('unread');
    expect(eintraege[0].textContent).toContain('Status');
    expect(eintraege[1].textContent).toContain('Kommentar');
  });

  it('zeigt einen Hinweis, wenn keine Benachrichtigungen vorhanden sind', () => {
    erstelle();
    glocke().click();
    fixture.detectChanges();

    expect(element.textContent).toContain('Keine Benachrichtigungen vorhanden.');
    expect(element.textContent).not.toContain('Alle als gelesen markieren');
  });

  it('markiert beim Anklicken als gelesen und öffnet die zugehörige Meldung', () => {
    const eintrag = benachrichtigung('b-1', false, 'STATUS_GEAENDERT');
    service.benachrichtigungen.set([eintrag]);
    erstelle();
    glocke().click();
    fixture.detectChanges();

    (element.querySelector('.bell-item') as HTMLButtonElement).click();
    fixture.detectChanges();

    expect(service.markiere).toHaveBeenCalledWith(eintrag);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard'], { queryParams: { meldung: 'meldung-b-1' } });
    expect(element.querySelector('.bell-panel')).toBeNull();
  });

  it('markiert einzelne oder alle Benachrichtigungen als gelesen, ohne die Liste zu schließen', () => {
    const eintrag = benachrichtigung('b-1', false, 'MELDUNG_EINGEREICHT');
    service.benachrichtigungen.set([eintrag]);
    service.anzahlUngelesen.set(1);
    erstelle();
    glocke().click();
    fixture.detectChanges();

    (element.querySelector('.mark-read') as HTMLButtonElement).click();
    (element.querySelector('.bell-panel-header .link-button') as HTMLButtonElement).click();
    fixture.detectChanges();

    expect(service.markiere).toHaveBeenCalledWith(eintrag);
    expect(service.markiereAlleAlsGelesen).toHaveBeenCalledOnce();
    expect(router.navigate).not.toHaveBeenCalled();
    expect(element.querySelector('.bell-panel')).not.toBeNull();
  });

  it('schließt die Liste mit Escape und bei einem Klick außerhalb', () => {
    erstelle();
    glocke().click();
    fixture.detectChanges();

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    fixture.detectChanges();
    expect(element.querySelector('.bell-panel')).toBeNull();

    glocke().click();
    fixture.detectChanges();
    document.body.click();
    fixture.detectChanges();
    expect(element.querySelector('.bell-panel')).toBeNull();
  });

  it('fragt regelmäßig nach neuen Benachrichtigungen und setzt den Zustand beim Entfernen zurück', () => {
    vi.useFakeTimers();
    erstelle();
    expect(service.aktualisiereAnzahl).toHaveBeenCalledTimes(1);

    vi.advanceTimersByTime(BENACHRICHTIGUNG_POLL_INTERVALL_MS);
    expect(service.aktualisiereAnzahl).toHaveBeenCalledTimes(2);

    fixture.destroy();
    expect(service.zuruecksetzen).toHaveBeenCalledOnce();
    vi.advanceTimersByTime(BENACHRICHTIGUNG_POLL_INTERVALL_MS);
    expect(service.aktualisiereAnzahl).toHaveBeenCalledTimes(2);
  });

  function benachrichtigung(
    id: string,
    gelesen: boolean,
    art: Benachrichtigung['art']
  ): Benachrichtigung {
    return {
      id,
      empfaengerId: 'buerger-1',
      meldungId: `meldung-${id}`,
      art,
      betreff: `Betreff ${id}`,
      text: `Text ${id}`,
      erstelltAm: '2026-12-05T12:00:00',
      gelesen
    };
  }
});
