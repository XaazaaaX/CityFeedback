import { ChangeDetectorRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Meldung, MeldungenService } from '../meldungen.service';
import { NutzerSitzung, SessionService } from '../session.service';
import { DashboardComponent } from './dashboard.component';

describe('DashboardComponent', () => {
  const meldungenService = {
    findeMeldungenFuerBuerger: vi.fn(),
    findeAlleMeldungen: vi.fn(),
    erstelleMeldung: vi.fn()
  };
  const sessionService = { getCurrentUser: vi.fn() };
  const router = { navigate: vi.fn() };
  let component: DashboardComponent;

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      providers: [
        { provide: MeldungenService, useValue: meldungenService },
        { provide: SessionService, useValue: sessionService },
        { provide: Router, useValue: router },
        { provide: ChangeDetectorRef, useValue: { detectChanges: vi.fn() } }
      ]
    });
    component = TestBed.runInInjectionContext(() => new DashboardComponent());
  });

  afterEach(() => TestBed.resetTestingModule());

  it('lädt für Bürger nur eigene Meldungen und ermöglicht deren Übermittlung', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    const existingReport = report('meldung-1', user.id, null, '2026-12-05T12:00:00');
    const olderReport = report('meldung-alt', user.id, null, '2026-12-05T09:00:00');
    const newReport = report('meldung-2', user.id, null, '2026-12-05T15:00:00');
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([olderReport, existingReport]));
    meldungenService.erstelleMeldung.mockReturnValue(of(newReport));

    component.ngOnInit();

    expect(component.istBuerger).toBe(true);
    expect(meldungenService.findeMeldungenFuerBuerger).toHaveBeenCalledWith(user.id);
    expect(meldungenService.findeAlleMeldungen).not.toHaveBeenCalled();
    expect(component.eigeneMeldungen).toEqual([existingReport, olderReport]);

    component.kategorie = 'VERKEHR';
    component.betreff = 'Schlagloch';
    component.text = 'Ein tiefes Schlagloch auf der Straße.';
    const form = {
      invalid: false,
      resetForm: vi.fn()
    } satisfies Pick<NgForm, 'invalid' | 'resetForm'>;

    component.reicheMeldungEin(form);

    expect(meldungenService.erstelleMeldung).toHaveBeenCalledWith(user.id, {
      kategorie: 'VERKEHR',
      betreff: 'Schlagloch',
      text: 'Ein tiefes Schlagloch auf der Straße.'
    });
    expect(component.eigeneMeldungen).toEqual([newReport, existingReport, olderReport]);
    expect(component.formularAnzeigen).toBe(false);
    expect(form.resetForm).toHaveBeenCalledOnce();
    expect(component.successMessage).toBe('Ihre Meldung wurde übermittelt.');
  });

  it('zeigt Mitarbeitern eigene Zuordnungen und nicht zugewiesene Meldungen, aber keinen Erstellen-Button', () => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER' };
    const assignedToUser = report('meldung-1', 'buerger-1', user.id, '2026-12-05T10:00:00');
    const newerAssignedToUser = report('meldung-4', 'buerger-4', user.id, '2026-12-05T12:00:00');
    const assignedToOther = report('meldung-2', 'buerger-2', 'bearbeiter-2');
    const unassigned = report('meldung-3', 'buerger-3', null, '2026-12-05T09:00:00');
    const newerUnassigned = report('meldung-5', 'buerger-5', null, '2026-12-05T11:00:00');
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeAlleMeldungen.mockReturnValue(of([
      assignedToUser,
      assignedToOther,
      unassigned,
      newerAssignedToUser,
      newerUnassigned
    ]));

    component.ngOnInit();

    expect(component.istBearbeiter).toBe(true);
    expect(component.istBuerger).toBe(false);
    expect(meldungenService.findeAlleMeldungen).toHaveBeenCalledOnce();
    expect(component.zugeordneteMeldungen).toEqual([newerAssignedToUser, assignedToUser]);
    expect(component.offeneMeldungen).toEqual([newerUnassigned, unassigned]);
  });

  it('öffnet Bürgern das Formular mit Kategorie, Betreff, Meldungstext und Bestätigen-Button', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.create-report').click();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('select[name="category"]')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('input[name="subject"]').getAttribute('maxlength')).toBe('100');
    expect(fixture.nativeElement.querySelector('textarea[name="reportText"]')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('button[type="submit"]').textContent).toContain('Bestätigen');
  });

  it('zeigt Meldungen als sichere Karten mit deutschem Datum und Kommentaranzahl an', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    const unsafeReport: Meldung = {
      ...report('meldung-xss', user.id, null),
      betreff: '<img src=x onerror=alert(1)>',
      text: '<script>alert(1)</script>',
      erstellZeitpunkt: '2026-12-05T16:00:00',
      kommentare: [
        { betreff: '1', text: '1', erstellZeitpunkt: '2026-12-05T16:01:00', erstellerId: 'bearbeiter-1' },
        { betreff: '2', text: '2', erstellZeitpunkt: '2026-12-05T16:02:00', erstellerId: 'bearbeiter-1' }
      ]
    };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([unsafeReport]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    const card = fixture.nativeElement.querySelector('.report-card');

    expect(card.querySelector('img, script')).toBeNull();
    expect(card.querySelector('h3').textContent).toBe(unsafeReport.betreff);
    expect(card.querySelector('p').textContent).toBe(unsafeReport.text);
    expect(card.textContent).toContain('2 Kommentare');
    expect(card.querySelector('time').textContent.trim()).toBe('05.12.2026, 16:00 Uhr');
  });

  it('kürzt lange Beschreibungen in der Meldungskarte nach 250 Zeichen', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    const text = 'a'.repeat(251);
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([
      { ...report('meldung-lang', user.id, null), text }
    ]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.report-card > p').textContent)
      .toBe(`${'a'.repeat(250)}...`);
  });

  it('kürzt erst oberhalb von 250 Unicode-Zeichen und trennt keine Emoji-Zeichen', () => {
    const exakt250Zeichen = `${'a'.repeat(249)}😀`;
    const laengerAls250Zeichen = `${exakt250Zeichen}b`;

    expect(Array.from(exakt250Zeichen)).toHaveLength(250);
    expect(component.zeigeBeschreibung(exakt250Zeichen)).toBe(exakt250Zeichen);
    expect(component.zeigeBeschreibung(laengerAls250Zeichen)).toBe(`${exakt250Zeichen}...`);
  });

  it('zeigt Mitarbeitern beide optisch getrennten Meldungsbereiche ohne Erstellen-Button', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'bearbeiter-1', rolle: 'BEARBEITER' });
    meldungenService.findeAlleMeldungen.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.create-report')).toBeNull();
    expect(fixture.nativeElement.querySelector('.assigned-section')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('.unassigned-section')).not.toBeNull();
  });

  it('leitet Nutzer ohne Sitzung zum Login weiter', () => {
    sessionService.getCurrentUser.mockReturnValue(null);

    component.ngOnInit();

    expect(router.navigate).toHaveBeenCalledWith(['/login']);
    expect(meldungenService.findeAlleMeldungen).not.toHaveBeenCalled();
    expect(meldungenService.findeMeldungenFuerBuerger).not.toHaveBeenCalled();
  });

  it('sendet keine Meldung, wenn Formular ungültig ist', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([]));
    component.ngOnInit();

    component.reicheMeldungEin({ invalid: true, resetForm: vi.fn() });

    expect(meldungenService.erstelleMeldung).not.toHaveBeenCalled();
  });

  it('sendet keine Meldung, wenn Betreff oder Meldungstext nur Leerzeichen enthält', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    component.nutzer = { id: 'buerger-1', rolle: 'BUERGER' };
    component.kategorie = 'VERKEHR';
    component.betreff = '   ';
    component.text = 'Text';

    component.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });

    expect(meldungenService.erstelleMeldung).not.toHaveBeenCalled();
  });

  it('sendet keine Meldung, wenn der Betreff länger als 100 Zeichen ist', () => {
    component.nutzer = { id: 'buerger-1', rolle: 'BUERGER' };
    component.kategorie = 'VERKEHR';
    component.betreff = 'a'.repeat(101);
    component.text = 'Text';

    component.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });

    expect(meldungenService.erstelleMeldung).not.toHaveBeenCalled();
  });

  it('akzeptiert einen Betreff mit genau 100 Zeichen', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    const betreff = 'a'.repeat(100);
    component.nutzer = user;
    component.kategorie = 'VERKEHR';
    component.betreff = betreff;
    component.text = 'Text';
    meldungenService.erstelleMeldung.mockReturnValue(of(report('meldung-1', user.id, null)));

    component.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });

    expect(meldungenService.erstelleMeldung).toHaveBeenCalledWith(user.id, {
      kategorie: 'VERKEHR',
      betreff,
      text: 'Text'
    });
  });

  function report(
    id: string,
    melderId: string,
    bearbeiterId: string | null,
    erstellZeitpunkt = '2026-12-05T12:00:00'
  ): Meldung {
    return {
      id,
      melderId,
      bearbeiterId,
      kategorie: 'VERKEHR',
      status: 'EINGEREICHT',
      betreff: `Meldung ${id}`,
      text: 'Beschreibung',
      erstellZeitpunkt
    };
  }
});
