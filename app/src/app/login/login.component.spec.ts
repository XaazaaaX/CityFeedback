import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { NutzerService } from '../nutzer.service';
import { SessionService } from '../session.service';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  const nutzerService = {
    registriereBuerger: vi.fn(),
    pruefeEmail: vi.fn()
  };
  const router = { navigate: vi.fn() };
  const sessionService = { setCurrentUser: vi.fn() };
  let component: LoginComponent;

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        { provide: NutzerService, useValue: nutzerService },
        { provide: Router, useValue: router },
        { provide: SessionService, useValue: sessionService },
        { provide: ChangeDetectorRef, useValue: { detectChanges: vi.fn() } }
      ]
    });
    component = TestBed.runInInjectionContext(() => new LoginComponent());
  });

  afterEach(() => TestBed.resetTestingModule());

  it('sendet die E-Mail ans Backend und leitet bei einem Treffer zum Dashboard weiter', () => {
    const user = { id: 'buerger-id', rolle: 'BUERGER' as const };
    nutzerService.pruefeEmail.mockReturnValue(of(user));
    component.email = 'max@example.com';

    component.login({ invalid: false });

    expect(nutzerService.pruefeEmail).toHaveBeenCalledWith('max@example.com');
    expect(sessionService.setCurrentUser).toHaveBeenCalledWith(user);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
    expect(component.errorMessage).toBe('');
    expect(component.isSubmitting).toBe(false);
  });

  it('zeigt eine Fehlermeldung an, wenn die E-Mail keinem Nutzer zugeordnet ist', () => {
    nutzerService.pruefeEmail.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 404 }))
    );

    component.login({ invalid: false });

    expect(component.errorMessage).toBe('Die E-Mail-Adresse existiert nicht.');
    expect(sessionService.setCurrentUser).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
    expect(component.isSubmitting).toBe(false);
  });

  it('sendet bei ungültigem Formular keine Login-Anfrage', () => {
    component.login({ invalid: true });

    expect(nutzerService.pruefeEmail).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('zeigt einen Backendfehler an und beendet den Ladezustand', () => {
    nutzerService.pruefeEmail.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 500 }))
    );

    component.login({ invalid: false });

    expect(component.errorMessage).toBe('Die Anmeldung ist fehlgeschlagen. Bitte versuchen Sie es erneut.');
    expect(component.isSubmitting).toBe(false);
  });

  it.each([0, 502, 503, 504])('meldet bei Status %i, dass das Backend nicht erreichbar ist', (status) => {
    nutzerService.pruefeEmail.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status }))
    );

    component.login({ invalid: false });

    expect(component.errorMessage).toBe('Das Backend ist derzeit nicht erreichbar.');
    expect(component.isSubmitting).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('zeigt bei einer ungültigen Backend-Anfrage den E-Mail-Formatfehler', () => {
    nutzerService.pruefeEmail.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 400 }))
    );

    component.login({ invalid: false });

    expect(component.errorMessage).toBe('Bitte geben Sie eine gültige E-Mail-Adresse ein.');
    expect(component.isSubmitting).toBe(false);
  });

  it('zeigt beim Absenden des leeren Formulars den Pflichtfeldhinweis', async () => {
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    fixture.nativeElement.querySelector('form')
      .dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie Ihre E-Mail-Adresse ein.');
    expect(nutzerService.pruefeEmail).not.toHaveBeenCalled();
  });

  it('zeigt für eine ungültig formatierte E-Mail den Formatfehler', async () => {
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.componentInstance.email = 'keine-email';
    fixture.detectChanges();
    await fixture.whenStable();

    fixture.nativeElement.querySelector('form')
      .dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie eine gültige E-Mail-Adresse ein.');
    expect(nutzerService.pruefeEmail).not.toHaveBeenCalled();
  });

  it('rendert einen Login-Backendfehler als zugängliche Meldung', () => {
    nutzerService.pruefeEmail.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 404 }))
    );
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.componentInstance.email = 'unbekannt@example.com';

    fixture.componentInstance.login({ invalid: false });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent)
      .toContain('Die E-Mail-Adresse existiert nicht.');
  });
});
