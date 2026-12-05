import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { NutzerService } from '../nutzer.service';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  const nutzerService = {
    registriereBuerger: vi.fn(),
    pruefeEmail: vi.fn()
  };
  const router = { navigate: vi.fn() };
  let component: LoginComponent;

  beforeEach(() => {
    vi.clearAllMocks();
    TestBed.configureTestingModule({
      providers: [
        { provide: NutzerService, useValue: nutzerService },
        { provide: Router, useValue: router }
      ]
    });
    component = TestBed.runInInjectionContext(() => new LoginComponent());
  });

  afterEach(() => TestBed.resetTestingModule());

  it('sendet die E-Mail ans Backend und leitet bei einem Treffer zum Dashboard weiter', () => {
    nutzerService.pruefeEmail.mockReturnValue(of(true));
    component.email = 'max@example.com';

    component.login({ invalid: false });

    expect(nutzerService.pruefeEmail).toHaveBeenCalledWith('max@example.com');
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
    expect(component.errorMessage).toBe('');
    expect(component.isSubmitting).toBe(false);
  });

  it('zeigt eine Fehlermeldung an, wenn die E-Mail keinem Nutzer zugeordnet ist', () => {
    nutzerService.pruefeEmail.mockReturnValue(of(false));

    component.login({ invalid: false });

    expect(component.errorMessage).toBe('Die E-Mail-Adresse existiert nicht.');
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
});
