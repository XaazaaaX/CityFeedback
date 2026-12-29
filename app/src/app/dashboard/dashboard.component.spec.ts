import { ChangeDetectorRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { NgForm } from '@angular/forms';
import { ActivatedRoute, convertToParamMap, ParamMap, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { BehaviorSubject, of, Subject, throwError } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Benachrichtigung, BenachrichtigungenService } from '../benachrichtigungen.service';
import { Meldung, MeldungenService, MeldungsEndstatus, MeldungsStatistik } from '../meldungen.service';
import { NutzerSitzung, SessionService } from '../session.service';
import { StaedteService } from '../staedte.service';
import { DashboardComponent } from './dashboard.component';

describe('DashboardComponent', () => {
  const findeAlleMeldungen = vi.fn();
  const meldungenService = {
    findeMeldungenFuerBuerger: vi.fn(),
    findeAlleMeldungen,
    findeMeldungenFuerStadt: findeAlleMeldungen,
    findeMeldung: vi.fn(),
    erstelleMeldung: vi.fn(),
    weiseBearbeiterZu: vi.fn(),
    hebeBearbeiterZuordnungAuf: vi.fn(),
    fuegeKommentarHinzu: vi.fn(),
    aendereStatus: vi.fn(),
    ladeStatistik: vi.fn()
  };
  const sessionService = { getCurrentUser: vi.fn() };
  const router = { navigate: vi.fn() };
  const benachrichtigungenService = { ladeBenachrichtigungen: vi.fn() };
  const staedteService = { ladeStaedte: vi.fn() };
  let queryParamMap: BehaviorSubject<ParamMap>;
  let component: DashboardComponent;

  beforeEach(() => {
    vi.resetAllMocks();
    benachrichtigungenService.ladeBenachrichtigungen.mockReturnValue(of([]));
    staedteService.ladeStaedte.mockReturnValue(of([{ id: 'stadt-1', name: 'Potsdam' }]));
    meldungenService.ladeStatistik.mockReturnValue(of(statistik({})));
    queryParamMap = new BehaviorSubject(convertToParamMap({}));
    TestBed.configureTestingModule({
      providers: [
        { provide: MeldungenService, useValue: meldungenService },
        { provide: SessionService, useValue: sessionService },
        { provide: Router, useValue: router },
        { provide: BenachrichtigungenService, useValue: benachrichtigungenService },
        { provide: StaedteService, useValue: staedteService },
        { provide: ActivatedRoute, useValue: { queryParamMap } },
        { provide: ChangeDetectorRef, useValue: { detectChanges: vi.fn() } }
      ]
    });
    component = TestBed.runInInjectionContext(() => new DashboardComponent());
  });

  afterEach(() => TestBed.resetTestingModule());

  it('lädt für Bürger nur eigene Meldungen und ermöglicht deren Übermittlung', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER', stadtId: null };
    const existingReport = report('meldung-1', user.id, null, '2026-12-05T12:00:00');
    const olderReport = report('meldung-alt', user.id, null, '2026-12-05T09:00:00');
    const newReport = report('meldung-2', user.id, null, '2026-12-05T15:00:00');
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([olderReport, existingReport]));
    meldungenService.erstelleMeldung.mockReturnValue(of(newReport));
    benachrichtigungenService.ladeBenachrichtigungen.mockReturnValue(of([
      benachrichtigung('b-2', 'meldung-2', 'MELDUNG_EINGEREICHT',
        'Vielen Dank! Ihre Meldung „Schlagloch“ ist bei uns eingegangen und wird bald bearbeitet.'),
      benachrichtigung('b-1', 'meldung-1', 'MELDUNG_EINGEREICHT', 'Andere Meldung')
    ]));

    component.ngOnInit();

    expect(component.istBuerger).toBe(true);
    expect(meldungenService.findeMeldungenFuerBuerger).toHaveBeenCalledWith(user.id);
    expect(meldungenService.findeMeldungenFuerStadt).not.toHaveBeenCalled();
    expect(component.eigeneMeldungen).toEqual([existingReport, olderReport]);

    component.kategorie = 'VERKEHR';
    component.stadtId = 'stadt-1';
    component.betreff = 'Schlagloch';
    component.text = 'Ein tiefes Schlagloch auf der Straße.';
    const form = {
      invalid: false,
      resetForm: vi.fn()
    } satisfies Pick<NgForm, 'invalid' | 'resetForm'>;

    component.reicheMeldungEin(form);

    expect(meldungenService.erstelleMeldung).toHaveBeenCalledWith(user.id, {
      stadtId: 'stadt-1',
      kategorie: 'VERKEHR',
      betreff: 'Schlagloch',
      text: 'Ein tiefes Schlagloch auf der Straße.'
    });
    expect(component.eigeneMeldungen).toEqual([newReport, existingReport, olderReport]);
    expect(component.formularAnzeigen).toBe(false);
    expect(form.resetForm).toHaveBeenCalledOnce();
    expect(benachrichtigungenService.ladeBenachrichtigungen).toHaveBeenCalledOnce();
    expect(component.successMessage)
      .toBe('Vielen Dank! Ihre Meldung „Schlagloch“ ist bei uns eingegangen und wird bald bearbeitet.');
  });

  it('zeigt keine selbst erzeugte Erfolgsmeldung, wenn die API keine Eingangsbestätigung liefert', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    component.nutzer = user;
    component.stadtId = 'stadt-1';
    component.kategorie = 'VERKEHR';
    component.betreff = 'Schlagloch';
    component.text = 'Text';
    meldungenService.erstelleMeldung.mockReturnValue(of(report('meldung-1', user.id, null)));

    component.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });

    expect(benachrichtigungenService.ladeBenachrichtigungen).toHaveBeenCalledOnce();
    expect(component.successMessage).toBe('');
  });

  it('öffnet für Bürger die Meldung aus einer Benachrichtigung mit aktuellem Stand', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    const alt = report('meldung-1', user.id, null);
    const aktuell = { ...alt, status: 'IN_BEARBEITUNG', bearbeiterId: 'bearbeiter-1' };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([alt]));
    meldungenService.findeMeldung.mockReturnValue(of(aktuell));

    component.ngOnInit();
    expect(meldungenService.findeMeldung).not.toHaveBeenCalled();

    queryParamMap.next(convertToParamMap({ meldung: 'meldung-1' }));

    expect(meldungenService.findeMeldung).toHaveBeenCalledWith('meldung-1');
    expect(component.ausgewaehlteMeldung).toEqual(aktuell);
    expect(component.eigeneMeldungen).toEqual([aktuell]);
    expect(router.navigate).toHaveBeenCalledWith([], expect.objectContaining({
      queryParams: { meldung: null },
      replaceUrl: true
    }));
  });

  it('reagiert für Bearbeiter nicht auf Meldungs-Parameter aus Benachrichtigungen', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' });
    meldungenService.findeAlleMeldungen.mockReturnValue(of([]));
    queryParamMap.next(convertToParamMap({ meldung: 'meldung-1' }));

    component.ngOnInit();

    expect(meldungenService.findeMeldung).not.toHaveBeenCalled();
  });

  it('zeigt Mitarbeitern eigene Zuordnungen und nicht zugewiesene Meldungen, aber keinen Erstellen-Button', () => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    const assignedToUser = report('meldung-1', 'buerger-1', user.id, '2026-12-05T10:00:00');
    const commentedAssignedToUser = {
      ...report('meldung-8', 'buerger-8', user.id, '2026-12-05T11:00:00'),
      status: 'KOMMENTIERT'
    };
    const newerAssignedToUser = report('meldung-4', 'buerger-4', user.id, '2026-12-05T12:00:00');
    const completedAssignedToUser = {
      ...report('meldung-6', 'buerger-6', user.id, '2026-12-05T13:00:00'),
      status: 'ERLEDIGT'
    };
    const rejectedAssignedToUser = {
      ...report('meldung-7', 'buerger-7', user.id, '2026-12-05T14:00:00'),
      status: 'ABGELEHNT'
    };
    const assignedToOther = report('meldung-2', 'buerger-2', 'bearbeiter-2');
    const unassigned = report('meldung-3', 'buerger-3', null, '2026-12-05T09:00:00');
    const newerUnassigned = report('meldung-5', 'buerger-5', null, '2026-12-05T11:00:00');
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeAlleMeldungen.mockReturnValue(of([
      assignedToUser,
      assignedToOther,
      unassigned,
      commentedAssignedToUser,
      newerAssignedToUser,
      newerUnassigned,
      completedAssignedToUser,
      rejectedAssignedToUser
    ]));

    component.ngOnInit();

    expect(component.istBearbeiter).toBe(true);
    expect(component.istBuerger).toBe(false);
    expect(meldungenService.findeMeldungenFuerStadt).toHaveBeenCalledWith(user.stadtId);
    expect(component.zugeordneteMeldungen)
      .toEqual([newerAssignedToUser, commentedAssignedToUser, assignedToUser]);
    expect(component.abgeschlosseneMeldungen).toEqual([rejectedAssignedToUser, completedAssignedToUser]);
    expect(component.offeneMeldungen).toEqual([newerUnassigned, unassigned]);
  });

  it('zeigt Bearbeitern die Statistik ihrer Stadt mit Anzahl pro Status und häufigster Kategorie', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' });
    meldungenService.findeAlleMeldungen.mockReturnValue(of([]));
    meldungenService.ladeStatistik.mockReturnValue(of(statistik(
      { 'stadt-1': { EINGEREICHT: 2, KOMMENTIERT: 1, ERLEDIGT: 4 } },
      'INFRASTRUKTUR'
    )));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    expect(meldungenService.ladeStatistik).toHaveBeenCalledWith('stadt-1');
    const section = fixture.nativeElement.querySelector('.statistik-section');
    const kacheln = Array.from(section.querySelectorAll('.statistik-kachel') as NodeListOf<HTMLElement>)
      .map((kachel) => [kachel.querySelector('dt')!.textContent!.trim(), kachel.querySelector('dd')!.textContent!.trim()]);
    expect(kacheln).toEqual([
      ['Gesamt', '7'],
      ['Eingereicht', '2'],
      ['In Bearbeitung', '0'],
      ['Kommentiert', '1'],
      ['Erledigt', '4'],
      ['Abgelehnt', '0']
    ]);
    expect(section.querySelector('.statistik-kategorie').textContent).toContain('Infrastruktur');
  });

  it('zeigt ohne Meldungen keine häufigste Kategorie an', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' });
    meldungenService.findeAlleMeldungen.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    const section = fixture.nativeElement.querySelector('.statistik-section');
    expect(section.querySelector('.statistik-gesamt dd').textContent.trim()).toBe('0');
    expect(section.querySelector('.statistik-kategorie').textContent).toContain('Keine Meldungen');
  });

  it('zeigt einen Fehler, wenn die Statistik nicht geladen werden kann', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' });
    meldungenService.findeAlleMeldungen.mockReturnValue(of([]));
    meldungenService.ladeStatistik.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 500 })));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.statistik-section [role="alert"]').textContent)
      .toContain('Die Statistik konnte nicht geladen werden.');
    expect(fixture.nativeElement.querySelector('.statistik-liste')).toBeNull();
  });

  it('lädt für Bürger keine Statistik', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    expect(meldungenService.ladeStatistik).not.toHaveBeenCalled();
    expect(fixture.nativeElement.querySelector('.statistik-section')).toBeNull();
  });

  it('lädt die Statistik nach dem Zuordnen einer Meldung neu', () => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    const offen = report('meldung-1', 'buerger-1', null);
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeAlleMeldungen.mockReturnValue(of([offen]));
    meldungenService.weiseBearbeiterZu.mockReturnValue(of({ ...offen, bearbeiterId: user.id, status: 'IN_BEARBEITUNG' }));
    component.ngOnInit();
    component.oeffneMeldung(offen);

    component.weiseMeldungMirZu();

    expect(meldungenService.ladeStatistik).toHaveBeenCalledTimes(2);
  });

  it('öffnet Bürgern das Formular mit Kategorie, Betreff, Meldungstext und Bestätigen-Button', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.create-report').click();
    fixture.detectChanges();

    const dialog = fixture.nativeElement.querySelector('[role="dialog"]');
    expect(dialog.classList.contains('report-detail-dialog')).toBe(true);
    expect(dialog.getAttribute('aria-modal')).toBe('true');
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
    expect(card.querySelector('.report-card-title').textContent).toBe(unsafeReport.betreff);
    expect(card.querySelector('.report-card-description').textContent).toBe(unsafeReport.text);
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

    expect(fixture.nativeElement.querySelector('.report-card-description').textContent)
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
    sessionService.getCurrentUser.mockReturnValue({ id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' });
    meldungenService.findeAlleMeldungen.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.create-report')).toBeNull();
    expect(fixture.nativeElement.querySelector('.assigned-section')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('.unassigned-section')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('.bearbeitet-section')).not.toBeNull();
  });

  it('öffnet Bürgern die vollständige Meldung und zeigt Kommentare ohne Zuordnungsdaten oder Schreibformular', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    const ownReport: Meldung = {
      ...report('meldung-1', user.id, 'bearbeiter-1'),
      betreff: 'Eigene Meldung',
      text: 'Vollständige Beschreibung',
      kommentare: [{
        betreff: 'Bearbeitungsstand',
        text: 'Die Reparatur ist beauftragt.',
        erstellerId: 'bearbeiter-1',
        erstellZeitpunkt: '2026-12-05T13:00:00'
      }]
    };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([ownReport]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.report-card').click();
    fixture.detectChanges();

    const dialog = fixture.nativeElement.querySelector('[role="dialog"]');
    expect(dialog.textContent).toContain('Vollständige Beschreibung');
    expect(dialog.textContent).toContain('Die Reparatur ist beauftragt.');
    expect(dialog.querySelector('.report-detail-header time').textContent.trim())
      .toBe('05.12.2026, 12:00 Uhr');
    expect(dialog.textContent).not.toContain(ownReport.id);
    expect(dialog.textContent).not.toContain(ownReport.melderId);
    expect(dialog.textContent).not.toContain(ownReport.bearbeiterId);
    expect(dialog.textContent).not.toContain('Zuordnung');
    expect(dialog.textContent).not.toContain('Mir zuordnen');
    expect(dialog.querySelector('.comment-form')).toBeNull();
  });

  it('ordnet ein Ticket dem angemeldeten Bearbeiter zu und verschiebt es in dessen Liste', () => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    const unassigned = report('meldung-1', 'buerger-1', null);
    const assigned = { ...unassigned, bearbeiterId: user.id, status: 'IN_BEARBEITUNG' };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeAlleMeldungen.mockReturnValue(of([unassigned]));
    meldungenService.weiseBearbeiterZu.mockReturnValue(of(assigned));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.unassigned-section .report-card').click();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.open-report-count').textContent.trim()).toBe('1 Offen');
    expect(fixture.nativeElement.querySelector('[role="dialog"]').textContent).toContain('Mir zuweisen');

    fixture.nativeElement.querySelector('[role="dialog"] .assignment-toggle').click();
    fixture.detectChanges();

    expect(meldungenService.weiseBearbeiterZu).toHaveBeenCalledWith(unassigned.id, user.id);
    expect(fixture.componentInstance.zugeordneteMeldungen).toEqual([assigned]);
    expect(fixture.componentInstance.offeneMeldungen).toEqual([]);
    expect(fixture.nativeElement.querySelector('.open-report-count').textContent.trim()).toBe('0 Offen');
    expect(fixture.nativeElement.querySelector('.comment-form')).not.toBeNull();
    expect(fixture.nativeElement.querySelectorAll('.comment-form button[type="button"]')).toHaveLength(0);
  });

  it('zeigt Mitarbeitern Meldungsdetails ohne Bürgerdaten oder technische IDs', () => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    const assigned = {
      ...report('interne-meldungs-id', 'interne-buerger-id', user.id),
      betreff: 'Schlagloch vor der Schule',
      status: 'IN_BEARBEITUNG',
      kommentare: [{
        betreff: 'Status',
        text: 'Wird geprüft.',
        erstellerId: 'interne-bearbeiter-id',
        erstellZeitpunkt: '2026-12-05T13:00:00'
      }]
    };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeAlleMeldungen.mockReturnValue(of([assigned]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.open-report-count').textContent.trim()).toBe('0 Offen');
    fixture.nativeElement.querySelector('.assigned-section .report-card').click();
    fixture.detectChanges();

    const dialog = fixture.nativeElement.querySelector('[role="dialog"]');
    expect(dialog.textContent).toContain('Dir zugewiesen');
    expect(dialog.textContent).toContain('Zuweisung freigeben');
    expect(dialog.textContent).not.toContain('Meldender Bürger');
    expect(dialog.textContent).not.toContain('Meldungs-ID');
    expect(dialog.textContent).not.toContain('Bürger-ID');
    expect(dialog.textContent).not.toContain('Bearbeiter-ID');
    expect(dialog.textContent).not.toContain('interne-meldungs-id');
    expect(dialog.textContent).not.toContain('interne-buerger-id');
    expect(dialog.textContent).not.toContain('interne-bearbeiter-id');
  });

  it('gibt eine eigene Zuordnung frei und verschiebt die Meldung in die offenen Meldungen', () => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    const assigned = {
      ...report('meldung-1', 'buerger-1', user.id),
      status: 'IN_BEARBEITUNG'
    };
    const unassigned = { ...assigned, bearbeiterId: null, status: 'EINGEREICHT' };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeAlleMeldungen.mockReturnValue(of([assigned]));
    meldungenService.hebeBearbeiterZuordnungAuf.mockReturnValue(of(unassigned));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.assigned-section .report-card').click();
    fixture.detectChanges();
    fixture.nativeElement.querySelector('.assignment-toggle').click();
    fixture.detectChanges();

    expect(meldungenService.hebeBearbeiterZuordnungAuf).toHaveBeenCalledWith(assigned.id);
    expect(fixture.componentInstance.zugeordneteMeldungen).toEqual([]);
    expect(fixture.componentInstance.offeneMeldungen).toEqual([unassigned]);
    expect(fixture.nativeElement.querySelector('.open-report-count').textContent.trim()).toBe('1 Offen');
    expect(fixture.nativeElement.querySelector('[role="dialog"]').textContent).toContain('Mir zuweisen');
    expect(fixture.componentInstance.detailSuccessMessage).toBe('Die Zuordnung wurde freigegeben.');
  });

  it('sendet Kommentare für zugewiesene Meldungen des angemeldeten Bearbeiters', () => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    const assigned = report('meldung-1', 'buerger-1', user.id);
    const updated = {
      ...assigned,
      status: 'KOMMENTIERT',
      kommentare: [{
        betreff: 'Bearbeitungsstand',
        text: 'Die Reparatur ist beauftragt.',
        erstellerId: user.id,
        erstellZeitpunkt: '2026-12-05T13:00:00'
      }]
    };
    component.nutzer = user;
    component.ausgewaehlteMeldung = assigned;
    component.kommentarBetreff = 'Bearbeitungsstand';
    component.kommentarText = 'Die Reparatur ist beauftragt.';
    meldungenService.fuegeKommentarHinzu.mockReturnValue(of(updated));
    const form = { invalid: false, resetForm: vi.fn() };

    component.reicheKommentarEin(form);

    expect(meldungenService.fuegeKommentarHinzu).toHaveBeenCalledWith(assigned.id, user.id, {
      betreff: 'Bearbeitungsstand',
      text: 'Die Reparatur ist beauftragt.'
    });
    expect(component.ausgewaehlteMeldung).toEqual(updated);
    expect(form.resetForm).toHaveBeenCalledOnce();
    expect(component.detailSuccessMessage).toBe('Der Kommentar wurde hinzugefügt.');
  });

  it.each([
    ['lehnt eine Meldung ab', 'ABGELEHNT', 'Ablehnen'],
    ['schließt eine Meldung ab', 'ERLEDIGT', 'Bearbeitung abschließen']
  ] as const)(
    '%s und verschiebt sie in die abgeschlossenen Meldungen',
    (_beschreibung, status: MeldungsEndstatus, buttonText) => {
      const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
      const assigned = { ...report('meldung-status', 'buerger-1', user.id), status: 'KOMMENTIERT' };
      const updated = { ...assigned, status };
      sessionService.getCurrentUser.mockReturnValue(user);
      meldungenService.findeAlleMeldungen.mockReturnValue(of([assigned]));
      meldungenService.aendereStatus.mockReturnValue(of(updated));
      const fixture = TestBed.createComponent(DashboardComponent);
      fixture.detectChanges();

      fixture.nativeElement.querySelector('.assigned-section .report-card').click();
      fixture.detectChanges();
      const buttons = fixture.nativeElement.querySelectorAll('.comment-form button') as NodeListOf<HTMLButtonElement>;
      const action = Array.from(buttons)
        .find((button) => button.textContent?.trim() === buttonText);

      expect(action).toBeDefined();
      action?.click();
      fixture.detectChanges();

      expect(meldungenService.aendereStatus).toHaveBeenCalledWith(assigned.id, status);
      expect(fixture.componentInstance.zugeordneteMeldungen).toEqual([]);
      expect(fixture.componentInstance.abgeschlosseneMeldungen).toEqual([updated]);
      expect(fixture.nativeElement.querySelector('.bearbeitet-section .report-card')).not.toBeNull();
      expect(fixture.nativeElement.querySelector('.bearbeitet-section .report-card').textContent)
        .toContain(assigned.betreff);
    }
  );

  it('verhindert Statusänderungen bei nicht kommentierten oder fremd zugewiesenen Meldungen', () => {
    component.nutzer = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    component.ausgewaehlteMeldung = report('meldung-1', 'buerger-1', 'bearbeiter-1');
    component.aendereStatus('ERLEDIGT');

    component.ausgewaehlteMeldung = {
      ...report('meldung-2', 'buerger-2', 'bearbeiter-2'),
      status: 'KOMMENTIERT'
    };
    component.aendereStatus('ABGELEHNT');

    expect(meldungenService.aendereStatus).not.toHaveBeenCalled();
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

  it('zeigt einen Ladefehler an und beendet den Ladezustand', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 500 }))
    );
    const fixture = TestBed.createComponent(DashboardComponent);

    fixture.detectChanges();

    expect(fixture.componentInstance.isLoading).toBe(false);
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent)
      .toContain('Meldungen konnten nicht geladen werden.');
  });

  it('zeigt den Ladezustand bis Meldungen vom Backend eintreffen', () => {
    const response = new Subject<Meldung[]>();
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(response);
    const fixture = TestBed.createComponent(DashboardComponent);

    fixture.detectChanges();

    expect(fixture.componentInstance.isLoading).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Meldungen werden geladen');
    response.next([]);
    fixture.detectChanges();

    expect(fixture.componentInstance.isLoading).toBe(false);
    expect(fixture.nativeElement.textContent).toContain('Sie haben noch keine Meldungen erstellt.');
  });

  it('zeigt Validierungsfehler beim Absenden des leeren Meldungsformulars', async () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    await fixture.whenStable();

    fixture.nativeElement.querySelector('.create-report').click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.nativeElement.querySelector('.report-detail-dialog form')
      .dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Bitte wählen Sie eine Kategorie.');
    expect(fixture.nativeElement.textContent).toContain('Bitte wählen Sie die betroffene Stadt.');
    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie einen Betreff ein.');
    expect(fixture.nativeElement.textContent).toContain('Bitte geben Sie den Text der Meldung ein.');
    expect(meldungenService.erstelleMeldung).not.toHaveBeenCalled();
  });

  it('schließt Erstellformular und Meldungsdetails über ihre Schaltflächen', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([
      report('meldung-1', user.id, null)
    ]));
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();

    fixture.nativeElement.querySelector('.create-report').click();
    fixture.detectChanges();
    fixture.componentInstance.submitted = true;
    fixture.componentInstance.formErrorMessage = 'Fehler';
    fixture.nativeElement.querySelector('[aria-label="Formular schließen"]').click();
    fixture.detectChanges();

    expect(fixture.componentInstance.formularAnzeigen).toBe(false);
    expect(fixture.componentInstance.submitted).toBe(false);
    expect(fixture.componentInstance.formErrorMessage).toBe('');

    fixture.nativeElement.querySelector('.report-card').click();
    fixture.detectChanges();
    fixture.componentInstance.detailErrorMessage = 'Fehler';
    fixture.componentInstance.detailSuccessMessage = 'Erfolg';
    fixture.nativeElement.querySelector('[aria-label="Meldung schließen"]').click();
    fixture.detectChanges();

    expect(fixture.componentInstance.ausgewaehlteMeldung).toBeNull();
    expect(fixture.componentInstance.detailErrorMessage).toBe('');
    expect(fixture.componentInstance.detailSuccessMessage).toBe('');
  });

  it.each([
    [0, 'Das Backend ist derzeit nicht erreichbar.'],
    [502, 'Das Backend ist derzeit nicht erreichbar.'],
    [500, 'Die Meldung konnte nicht gespeichert werden.']
  ])('zeigt bei fehlgeschlagener Meldungsübermittlung für HTTP-Status %i eine Fehlermeldung', (status, message) => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER' };
    sessionService.getCurrentUser.mockReturnValue(user);
    meldungenService.findeMeldungenFuerBuerger.mockReturnValue(of([]));
    meldungenService.erstelleMeldung.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status }))
    );
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    fixture.componentInstance.formularAnzeigen = true;
    fixture.componentInstance.kategorie = 'VERKEHR';
    fixture.componentInstance.stadtId = 'stadt-1';
    fixture.componentInstance.betreff = 'Schlagloch';
    fixture.componentInstance.text = 'Beschreibung';

    fixture.componentInstance.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });
    fixture.detectChanges();

    expect(fixture.componentInstance.isSubmitting).toBe(false);
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain(message);
  });

  it.each([
    ['zuweisen', 0, 'Das Backend ist derzeit nicht erreichbar.'],
    ['zuweisen', 502, 'Das Backend ist derzeit nicht erreichbar.'],
    ['freigeben', 409, 'Der Meldungsstatus erlaubt diese Aktion derzeit nicht.'],
    ['kommentieren', 500, 'Die Aktion konnte nicht gespeichert werden.'],
    ['abschließen', 500, 'Die Aktion konnte nicht gespeichert werden.']
  ])('zeigt bei einem Fehler beim Aktionstyp "%s" eine Fehlermeldung', (aktion, status, message) => {
    const user: NutzerSitzung = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    const meldung = report(
      'meldung-1',
      'buerger-1',
      aktion === 'zuweisen' ? null : user.id
    );
    if (aktion === 'abschließen') {
      meldung.status = 'KOMMENTIERT';
    }

    component.nutzer = user;
    component.ausgewaehlteMeldung = meldung;
    const error = () => throwError(() => new HttpErrorResponse({ status }));

    if (aktion === 'zuweisen') {
      meldungenService.weiseBearbeiterZu.mockReturnValue(error());
      component.weiseMeldungMirZu();
    } else if (aktion === 'freigeben') {
      meldungenService.hebeBearbeiterZuordnungAuf.mockReturnValue(error());
      component.hebeZuordnungAuf();
    } else if (aktion === 'kommentieren') {
      component.kommentarBetreff = 'Status';
      component.kommentarText = 'Wird bearbeitet.';
      meldungenService.fuegeKommentarHinzu.mockReturnValue(error());
      component.reicheKommentarEin({ invalid: false, resetForm: vi.fn() });
    } else {
      meldungenService.aendereStatus.mockReturnValue(error());
      component.aendereStatus('ERLEDIGT');
    }

    expect(component.detailErrorMessage).toBe(message);
    expect(component.isAssigning).toBe(false);
    expect(component.isCommenting).toBe(false);
    expect(component.isChangingStatus).toBe(false);
  });

  it('sendet keine Meldung, wenn Betreff oder Meldungstext nur Leerzeichen enthält', () => {
    sessionService.getCurrentUser.mockReturnValue({ id: 'buerger-1', rolle: 'BUERGER' });
    component.nutzer = { id: 'buerger-1', rolle: 'BUERGER' };
    component.stadtId = 'stadt-1';
    component.kategorie = 'VERKEHR';
    component.betreff = '   ';
    component.text = 'Text';

    component.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });

    expect(meldungenService.erstelleMeldung).not.toHaveBeenCalled();
  });

  it('sendet keine Meldung, wenn der Betreff länger als 100 Zeichen ist', () => {
    component.nutzer = { id: 'buerger-1', rolle: 'BUERGER' };
    component.stadtId = 'stadt-1';
    component.kategorie = 'VERKEHR';
    component.betreff = 'a'.repeat(101);
    component.text = 'Text';

    component.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });

    expect(meldungenService.erstelleMeldung).not.toHaveBeenCalled();
  });

  it('akzeptiert einen Betreff mit genau 100 Zeichen', () => {
    const user: NutzerSitzung = { id: 'buerger-1', rolle: 'BUERGER', stadtId: null };
    const betreff = 'a'.repeat(100);
    component.nutzer = user;
    component.stadtId = 'stadt-1';
    component.kategorie = 'VERKEHR';
    component.betreff = betreff;
    component.text = 'Text';
    meldungenService.erstelleMeldung.mockReturnValue(of(report('meldung-1', user.id, null)));

    component.reicheMeldungEin({ invalid: false, resetForm: vi.fn() });

    expect(meldungenService.erstelleMeldung).toHaveBeenCalledWith(user.id, {
      stadtId: 'stadt-1',
      kategorie: 'VERKEHR',
      betreff,
      text: 'Text'
    });
  });

  it('verhindert das Zuordnen und Kommentieren durch einen Bürger', () => {
    component.nutzer = { id: 'buerger-1', rolle: 'BUERGER' };
    component.ausgewaehlteMeldung = report('meldung-1', 'buerger-1', null);

    component.weiseMeldungMirZu();
    component.reicheKommentarEin({ invalid: false, resetForm: vi.fn() });

    expect(meldungenService.weiseBearbeiterZu).not.toHaveBeenCalled();
    expect(meldungenService.fuegeKommentarHinzu).not.toHaveBeenCalled();
  });

  function benachrichtigung(
    id: string,
    meldungId: string,
    art: Benachrichtigung['art'],
    text: string
  ): Benachrichtigung {
    return {
      id,
      empfaengerId: 'buerger-1',
      meldungId,
      art,
      betreff: 'Ihre Meldung ist eingegangen',
      text,
      erstelltAm: '2026-12-05T15:00:00',
      gelesen: false
    };
  }

  it('verhindert das Freigeben fremder oder abgeschlossener Zuordnungen', () => {
    component.nutzer = { id: 'bearbeiter-1', rolle: 'BEARBEITER', stadtId: 'stadt-1' };
    component.ausgewaehlteMeldung = report('meldung-fremd', 'buerger-1', 'bearbeiter-2');
    component.hebeZuordnungAuf();

    component.ausgewaehlteMeldung = {
      ...report('meldung-abgeschlossen', 'buerger-2', 'bearbeiter-1'),
      status: 'ERLEDIGT'
    };
    component.hebeZuordnungAuf();

    expect(meldungenService.hebeBearbeiterZuordnungAuf).not.toHaveBeenCalled();
  });

  function statistik(
    anzahlProStadtUndStatus: MeldungsStatistik['anzahlProStadtUndStatus'],
    haeufigsteKategorie: MeldungsStatistik['haeufigsteKategorie'] = null
  ): MeldungsStatistik {
    const gesamt = Object.values(anzahlProStadtUndStatus)
      .flatMap((proStatus) => Object.values(proStatus))
      .reduce((summe, anzahl) => summe + (anzahl ?? 0), 0);
    return { anzahlProStadtUndStatus, gesamt, haeufigsteKategorie };
  }

  function report(
    id: string,
    melderId: string,
    bearbeiterId: string | null,
    erstellZeitpunkt = '2026-12-05T12:00:00'
  ): Meldung {
    return {
      id,
      melderId,
      stadtId: 'stadt-1',
      bearbeiterId,
      kategorie: 'VERKEHR',
      status: 'EINGEREICHT',
      betreff: `Meldung ${id}`,
      text: 'Beschreibung',
      erstellZeitpunkt
    };
  }
});
