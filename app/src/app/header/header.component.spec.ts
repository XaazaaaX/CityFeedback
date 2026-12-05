import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HomeComponent } from '../home/home.component';
import { SessionService } from '../session.service';
import { HeaderComponent } from './header.component';

describe('HeaderComponent', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [HeaderComponent],
      providers: [provideRouter([{ path: '', component: HomeComponent }])]
    });
  });

  afterEach(() => {
    sessionStorage.clear();
    TestBed.resetTestingModule();
  });

  it('zeigt Login und Registrierung nach dem Logout wieder an', () => {
    const fixture = TestBed.createComponent(HeaderComponent);
    const sessionService = TestBed.inject(SessionService);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Login');
    expect(fixture.nativeElement.textContent).toContain('Registrieren');
    expect(fixture.nativeElement.querySelector('button')).toBeNull();

    sessionService.setCurrentUser({ id: 'buerger-1', rolle: 'BUERGER' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Logout');
    expect(fixture.nativeElement.querySelector('a[routerLink="/login"]')).toBeNull();
    expect(fixture.nativeElement.querySelector('a[routerLink="/registration"]')).toBeNull();

    fixture.nativeElement.querySelector('button').click();
    fixture.detectChanges();

    expect(sessionService.getCurrentUser()).toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Login');
    expect(fixture.nativeElement.textContent).toContain('Registrieren');
    expect(fixture.nativeElement.querySelector('button')).toBeNull();
  });

  it('zeigt Logout für eine bereits gespeicherte Sitzung', () => {
    sessionStorage.setItem('cityfeedback.nutzer', JSON.stringify({
      id: 'bearbeiter-1',
      rolle: 'BEARBEITER'
    }));

    const fixture = TestBed.createComponent(HeaderComponent);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Logout');
    expect(fixture.nativeElement.querySelector('a[routerLink="/login"]')).toBeNull();
  });
});
