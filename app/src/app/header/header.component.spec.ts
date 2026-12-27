import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { BenachrichtigungenService } from '../benachrichtigungen.service';
import { HomeComponent } from '../home/home.component';
import { SessionService } from '../session.service';
import { HeaderComponent } from './header.component';

describe('HeaderComponent', () => {
  const benachrichtigungenService = {
    benachrichtigungen: signal([]),
    anzahlUngelesen: signal(0),
    isLoading: signal(false),
    fehler: signal(''),
    aktualisiereAnzahl: vi.fn(),
    ladeBenachrichtigungen: vi.fn(),
    markiere: vi.fn(),
    markiereAlleAlsGelesen: vi.fn(),
    zuruecksetzen: vi.fn()
  };

  beforeEach(() => {
    vi.clearAllMocks();
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [HeaderComponent],
      providers: [
        provideRouter([{ path: '', component: HomeComponent }]),
        { provide: BenachrichtigungenService, useValue: benachrichtigungenService }
      ]
    });
  });

  afterEach(() => {
    sessionStorage.clear();
    TestBed.resetTestingModule();
  });

  function logoutButton(element: HTMLElement): HTMLButtonElement | undefined {
    return Array.from(element.querySelectorAll('button'))
      .find((button) => button.textContent?.trim() === 'Logout');
  }

  it('zeigt Login und Registrierung nach dem Logout wieder an', () => {
    const fixture = TestBed.createComponent(HeaderComponent);
    const sessionService = TestBed.inject(SessionService);
    const buttons = () => Array.from(fixture.nativeElement.querySelectorAll('button')) as HTMLButtonElement[];
    const buttonWithText = (text: string) => buttons().find((button) => button.textContent?.trim() === text);

    fixture.detectChanges();

    expect(buttonWithText('Login')).toBeDefined();
    expect(buttonWithText('Registrieren')).toBeDefined();
    expect(buttonWithText('Logout')).toBeUndefined();

    sessionService.setCurrentUser({ id: 'buerger-1', rolle: 'BUERGER' });
    fixture.detectChanges();

    expect(buttonWithText('Logout')).toBeDefined();
    expect(buttonWithText('Login')).toBeUndefined();
    expect(buttonWithText('Registrieren')).toBeUndefined();

    const logoutButton = buttonWithText('Logout');
    expect(logoutButton).toBeTruthy();
    logoutButton?.click();
    fixture.detectChanges();

    expect(sessionService.getCurrentUser()).toBeNull();
    expect(buttonWithText('Login')).toBeDefined();
    expect(buttonWithText('Registrieren')).toBeDefined();
    expect(buttonWithText('Logout')).toBeUndefined();
    expect(buttonWithText('app-notification-bell')).toBeUndefined();
  });

  it('zeigt Logout für eine bereits gespeicherte Sitzung', () => {
    sessionStorage.setItem('cityfeedback.nutzer', JSON.stringify({
      id: 'bearbeiter-1',
      rolle: 'BEARBEITER',
      stadtId: 'stadt-1'
    }));

    const fixture = TestBed.createComponent(HeaderComponent);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Logout');
    const buttons = Array.from(fixture.nativeElement.querySelectorAll('button')) as HTMLButtonElement[];
    expect(buttons.some((button) => button.textContent?.trim() === 'Login')).toBe(false);
  });

  it('zeigt die Benachrichtigungsglocke nur für Bürger', () => {
    const fixture = TestBed.createComponent(HeaderComponent);
    const sessionService = TestBed.inject(SessionService);

    sessionService.setCurrentUser({ id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('app-notification-bell')).toBeNull();

    sessionService.setCurrentUser({ id: 'buerger-1', rolle: 'BUERGER' });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('app-notification-bell')).not.toBeNull();
    expect(benachrichtigungenService.aktualisiereAnzahl).toHaveBeenCalled();
  });
});
