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
    expect(sessionService.setCurrentUser).toHaveBeenCalledWith({ id: 'buerger-id', rolle: 'BUERGER' });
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
});
