import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { NutzerService } from '../nutzer.service';
import { SessionService } from '../session.service';
import { RegistrationComponent } from './registration.component';

describe('RegistrationComponent', () => {
  const nutzerService = {
    registriereBuerger: vi.fn(),
    pruefeEmail: vi.fn()
  };
  const router = { navigate: vi.fn() };
  const sessionService = { setCurrentUser: vi.fn() };
  let component: RegistrationComponent;

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [RegistrationComponent],
      providers: [
        { provide: NutzerService, useValue: nutzerService },
        { provide: Router, useValue: router },
        { provide: SessionService, useValue: sessionService }
      ]
    });
    component = TestBed.runInInjectionContext(() => new RegistrationComponent());
  });

  afterEach(() => TestBed.resetTestingModule());

  it('sendet die eingegebenen Bürgerdaten und leitet nach Erfolg zum Dashboard weiter', () => {
    nutzerService.registriereBuerger.mockReturnValue(of({ id: 'buerger-id' }));
    component.firstName = 'Max';
    component.lastName = 'Mustermann';
    component.email = 'max@example.com';
    const form = {
      invalid: false,
      resetForm: vi.fn()
    } satisfies Pick<NgForm, 'invalid' | 'resetForm'>;

    component.register(form);

    expect(nutzerService.registriereBuerger).toHaveBeenCalledWith({
      vorname: 'Max',
      nachname: 'Mustermann',
      email: 'max@example.com'
    });
    expect(form.resetForm).toHaveBeenCalledOnce();
    expect(sessionService.setCurrentUser).toHaveBeenCalledWith({
      id: 'buerger-id',
      rolle: 'BUERGER',
      stadtId: null
    });
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
    expect(component.confirmationMessage).toBe('Registrierung erfolgreich.');
    expect(component.isSubmitting).toBe(false);
  });

  it('sendet bei ungültigem Formular keine Registrierungsanfrage', () => {
    component.register({
      invalid: true,
      resetForm: vi.fn()
    });

    expect(nutzerService.registriereBuerger).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
    expect(component.submitted).toBe(true);
  });

  it('zeigt bei bereits vergebener E-Mail eine passende Fehlermeldung', () => {
    nutzerService.registriereBuerger.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 409 }))
    );

    component.register({
      invalid: false,
      resetForm: vi.fn()
    });

    expect(component.errorMessage).toBe('Diese E-Mail-Adresse ist bereits vergeben.');
    expect(component.isSubmitting).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('zeigt bei einem sonstigen Backendfehler eine allgemeine Fehlermeldung', () => {
    nutzerService.registriereBuerger.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 500 }))
    );

    component.register({
      invalid: false,
      resetForm: vi.fn()
    });

    expect(component.errorMessage).toBe('Die Registrierung ist fehlgeschlagen. Bitte versuchen Sie es erneut.');
    expect(component.isSubmitting).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it.each([0, 502, 503, 504])('meldet bei Status %i, dass das Backend nicht erreichbar ist', (status) => {
    nutzerService.registriereBuerger.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status }))
    );

    component.register({
      invalid: false,
      resetForm: vi.fn()
    });

    expect(component.errorMessage).toBe('Das Backend ist derzeit nicht erreichbar.');
    expect(component.isSubmitting).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('zeigt für ein leeres Formular alle erforderlichen Pflichtfeldhinweise', async () => {
    const fixture = TestBed.createComponent(RegistrationComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    fixture.nativeElement.querySelector('form')
      .dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie Ihren Vornamen ein.');
    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie Ihren Nachnamen ein.');
    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie Ihre E-Mail-Adresse ein.');
    expect(nutzerService.registriereBuerger).not.toHaveBeenCalled();
  });

  it('zeigt für eine ungültig formatierte E-Mail den Formatfehler', async () => {
    const fixture = TestBed.createComponent(RegistrationComponent);
    fixture.componentInstance.email = 'keine-email';
    fixture.detectChanges();
    await fixture.whenStable();

    fixture.nativeElement.querySelector('form')
      .dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie eine gültige E-Mail-Adresse ein.');
    expect(nutzerService.registriereBuerger).not.toHaveBeenCalled();
  });

  it('rendert die erfolgreiche Registrierung als Statusmeldung', () => {
    nutzerService.registriereBuerger.mockReturnValue(of({ id: 'buerger-id' }));
    const fixture = TestBed.createComponent(RegistrationComponent);
    Object.assign(fixture.componentInstance, {
      firstName: 'Max',
      lastName: 'Mustermann',
      email: 'max@example.com'
    });

    fixture.componentInstance.register({
      invalid: false,
      resetForm: vi.fn()
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="status"]').textContent)
      .toContain('Registrierung erfolgreich.');
  });

  it('rendert einen Registrierungsfehler als zugängliche Meldung', () => {
    nutzerService.registriereBuerger.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 500 }))
    );
    const fixture = TestBed.createComponent(RegistrationComponent);
    Object.assign(fixture.componentInstance, {
      firstName: 'Max',
      lastName: 'Mustermann',
      email: 'max@example.com'
    });

    fixture.componentInstance.register({
      invalid: false,
      resetForm: vi.fn()
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent)
      .toContain('Die Registrierung ist fehlgeschlagen.');
  });
});
