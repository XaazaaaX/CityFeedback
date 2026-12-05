import { DatePipe } from '@angular/common';
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Meldung, Meldungskategorie, MeldungenService, MeldungsEndstatus } from '../meldungen.service';
import { NutzerSitzung, SessionService } from '../session.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [DatePipe, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  private readonly meldungenService = inject(MeldungenService);
  private readonly sessionService = inject(SessionService);
  private readonly router = inject(Router);
  private readonly changeDetectorRef = inject(ChangeDetectorRef);

  readonly kategorien: { wert: Meldungskategorie; label: string }[] = [
    { wert: 'VERKEHR', label: 'Verkehr' },
    { wert: 'UMWELT', label: 'Umwelt' },
    { wert: 'INFRASTRUKTUR', label: 'Infrastruktur' },
    { wert: 'SONSTIGES', label: 'Sonstiges' }
  ];
  readonly maxBetreffLaenge = 100;

  nutzer: NutzerSitzung | null = null;
  eigeneMeldungen: Meldung[] = [];
  zugeordneteMeldungen: Meldung[] = [];
  abgeschlosseneMeldungen: Meldung[] = [];
  offeneMeldungen: Meldung[] = [];
  ausgewaehlteMeldung: Meldung | null = null;
  formularAnzeigen = false;
  kategorie: Meldungskategorie | '' = '';
  betreff = '';
  text = '';
  kommentarBetreff = '';
  kommentarText = '';
  submitted = false;
  isSubmitting = false;
  isAssigning = false;
  isCommenting = false;
  isChangingStatus = false;
  isLoading = false;
  errorMessage = '';
  formErrorMessage = '';
  successMessage = '';
  detailErrorMessage = '';
  detailSuccessMessage = '';

  get istBuerger(): boolean {
    return this.nutzer?.rolle === 'BUERGER';
  }

  get istBearbeiter(): boolean {
    return this.nutzer?.rolle === 'BEARBEITER';
  }

  get kannKommentarSchreiben(): boolean {
    const meldung = this.ausgewaehlteMeldung;
    return this.istBearbeiter
      && this.nutzer !== null
      && meldung !== null
      && meldung.bearbeiterId === this.nutzer.id
      && !this.istEndstatus(meldung.status);
  }

  get kannStatusAendern(): boolean {
    const meldung = this.ausgewaehlteMeldung;
    return this.istBearbeiter
      && this.nutzer !== null
      && meldung !== null
      && meldung.bearbeiterId === this.nutzer.id
      && meldung.status === 'KOMMENTIERT';
  }

  get kannZuordnungFreigeben(): boolean {
    const meldung = this.ausgewaehlteMeldung;
    return this.istBearbeiter
      && this.nutzer !== null
      && meldung?.bearbeiterId === this.nutzer.id
      && meldung.status !== 'ERLEDIGT'
      && meldung.status !== 'ABGELEHNT';
  }

  zeigeBeschreibung(text: string): string {
    const zeichen = Array.from(text);
    return zeichen.length > 250 ? `${zeichen.slice(0, 250).join('')}...` : text;
  }

  oeffneMeldung(meldung: Meldung): void {
    this.ausgewaehlteMeldung = meldung;
    this.kommentarBetreff = '';
    this.kommentarText = '';
    this.detailErrorMessage = '';
    this.detailSuccessMessage = '';
  }

  schliesseMeldung(): void {
    this.ausgewaehlteMeldung = null;
    this.detailErrorMessage = '';
    this.detailSuccessMessage = '';
  }

  schliesseFormular(): void {
    this.formularAnzeigen = false;
    this.submitted = false;
    this.formErrorMessage = '';
  }

  weiseMeldungMirZu(): void {
    const meldung = this.ausgewaehlteMeldung;
    if (!this.istBearbeiter || this.nutzer === null || meldung === null
      || meldung.bearbeiterId !== null || this.isAssigning) {
      return;
    }

    this.isAssigning = true;
    this.detailErrorMessage = '';
    this.detailSuccessMessage = '';
    this.meldungenService.weiseBearbeiterZu(meldung.id, this.nutzer.id).subscribe({
      next: (aktualisierteMeldung) => {
        this.aktualisiereMeldung(aktualisierteMeldung);
        this.isAssigning = false;
        this.detailSuccessMessage = 'Die Meldung wurde Ihnen zugeordnet.';
        this.changeDetectorRef.detectChanges();
      },
      error: (error: HttpErrorResponse) => {
        this.isAssigning = false;
        this.detailErrorMessage = this.aktionsFehlermeldung(error);
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  hebeZuordnungAuf(): void {
    const meldung = this.ausgewaehlteMeldung;
    if (!this.istBearbeiter || this.nutzer === null || meldung === null
      || meldung.bearbeiterId !== this.nutzer.id || !this.kannZuordnungFreigeben || this.isAssigning) {
      return;
    }

    this.isAssigning = true;
    this.detailErrorMessage = '';
    this.detailSuccessMessage = '';
    this.meldungenService.hebeBearbeiterZuordnungAuf(meldung.id).subscribe({
      next: (aktualisierteMeldung) => {
        this.aktualisiereMeldung(aktualisierteMeldung);
        this.isAssigning = false;
        this.detailSuccessMessage = 'Die Zuordnung wurde freigegeben.';
        this.changeDetectorRef.detectChanges();
      },
      error: (error: HttpErrorResponse) => {
        this.isAssigning = false;
        this.detailErrorMessage = this.aktionsFehlermeldung(error);
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  reicheKommentarEin(form: Pick<NgForm, 'invalid' | 'resetForm'>): void {
    const meldung = this.ausgewaehlteMeldung;
    const betreff = this.kommentarBetreff.trim();
    const text = this.kommentarText.trim();
    if (form.invalid || !this.kannKommentarSchreiben || this.nutzer === null || meldung === null
      || betreff === '' || text === '' || this.isCommenting) {
      return;
    }

    this.isCommenting = true;
    this.detailErrorMessage = '';
    this.detailSuccessMessage = '';
    this.meldungenService.fuegeKommentarHinzu(meldung.id, this.nutzer.id, { betreff, text }).subscribe({
      next: (aktualisierteMeldung) => {
        this.aktualisiereMeldung(aktualisierteMeldung);
        this.isCommenting = false;
        this.kommentarBetreff = '';
        this.kommentarText = '';
        form.resetForm();
        this.detailSuccessMessage = 'Der Kommentar wurde hinzugefügt.';
        this.changeDetectorRef.detectChanges();
      },
      error: (error: HttpErrorResponse) => {
        this.isCommenting = false;
        this.detailErrorMessage = this.aktionsFehlermeldung(error);
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  aendereStatus(status: MeldungsEndstatus): void {
    const meldung = this.ausgewaehlteMeldung;
    if (!this.istBearbeiter || this.nutzer === null || meldung === null
      || meldung.bearbeiterId !== this.nutzer.id || meldung.status !== 'KOMMENTIERT'
      || this.isChangingStatus) {
      return;
    }

    this.isChangingStatus = true;
    this.detailErrorMessage = '';
    this.detailSuccessMessage = '';
    this.meldungenService.aendereStatus(meldung.id, status).subscribe({
      next: (aktualisierteMeldung) => {
        this.aktualisiereMeldung(aktualisierteMeldung);
        this.isChangingStatus = false;
        this.detailSuccessMessage = status === 'ABGELEHNT'
          ? 'Die Meldung wurde abgelehnt.'
          : 'Die Bearbeitung wurde abgeschlossen.';
        this.changeDetectorRef.detectChanges();
      },
      error: (error: HttpErrorResponse) => {
        this.isChangingStatus = false;
        this.detailErrorMessage = this.aktionsFehlermeldung(error);
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  ngOnInit(): void {
    this.nutzer = this.sessionService.getCurrentUser();
    if (this.nutzer === null) {
      void this.router.navigate(['/login']);
      return;
    }

    this.ladeMeldungen(this.nutzer);
  }

  reicheMeldungEin(form: Pick<NgForm, 'invalid' | 'resetForm'>): void {
    this.submitted = true;
    this.formErrorMessage = '';
    this.successMessage = '';
    const betreff = this.betreff.trim();
    const text = this.text.trim();
    if (form.invalid || !this.istBuerger || this.nutzer === null || this.kategorie === ''
      || betreff === '' || betreff.length > this.maxBetreffLaenge || text === '') {
      return;
    }

    this.isSubmitting = true;
    this.meldungenService.erstelleMeldung(this.nutzer.id, {
      kategorie: this.kategorie,
      betreff,
      text
    }).subscribe({
      next: (meldung) => {
        this.eigeneMeldungen = this.sortiereNachErstelldatum([...this.eigeneMeldungen, meldung]);
        this.formularAnzeigen = false;
        this.formErrorMessage = '';
        this.successMessage = 'Ihre Meldung wurde übermittelt.';
        this.isSubmitting = false;
        this.submitted = false;
        this.kategorie = '';
        this.betreff = '';
        this.text = '';
        form.resetForm();
        this.changeDetectorRef.detectChanges();
      },
      error: (error: HttpErrorResponse) => {
        this.formErrorMessage = error.status === 0
          ? 'Das Backend ist derzeit nicht erreichbar.'
          : 'Die Meldung konnte nicht gespeichert werden.';
        this.isSubmitting = false;
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  private ladeMeldungen(nutzer: NutzerSitzung): void {
    this.isLoading = true;
    this.errorMessage = '';
    const meldungen$ = nutzer.rolle === 'BUERGER'
      ? this.meldungenService.findeMeldungenFuerBuerger(nutzer.id)
      : this.meldungenService.findeAlleMeldungen();

    meldungen$.subscribe({
      next: (meldungen) => {
        const sortierteMeldungen = this.sortiereNachErstelldatum(meldungen);
        if (nutzer.rolle === 'BUERGER') {
          this.eigeneMeldungen = sortierteMeldungen;
        } else {
          const mirZugeordneteMeldungen = sortierteMeldungen
            .filter((meldung) => meldung.bearbeiterId === nutzer.id);
          this.zugeordneteMeldungen = mirZugeordneteMeldungen
            .filter((meldung) => !this.istEndstatus(meldung.status));
          this.abgeschlosseneMeldungen = mirZugeordneteMeldungen
            .filter((meldung) => this.istEndstatus(meldung.status));
          this.offeneMeldungen = sortierteMeldungen
            .filter((meldung) => meldung.bearbeiterId === null && !this.istEndstatus(meldung.status));
        }
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      },
      error: () => {
        this.errorMessage = 'Meldungen konnten nicht geladen werden.';
        this.isLoading = false;
        this.changeDetectorRef.detectChanges();
      }
    });
  }

  private sortiereNachErstelldatum(meldungen: Meldung[]): Meldung[] {
    return [...meldungen].sort((a, b) =>
      Date.parse(b.erstellZeitpunkt) - Date.parse(a.erstellZeitpunkt)
    );
  }

  private aktualisiereMeldung(meldung: Meldung): void {
    this.ausgewaehlteMeldung = meldung;
    if (this.nutzer === null) {
      return;
    }

    if (this.nutzer.rolle === 'BUERGER') {
      this.eigeneMeldungen = this.aktualisiereListe(
        this.eigeneMeldungen,
        meldung,
        meldung.melderId === this.nutzer.id
      );
      return;
    }

    this.zugeordneteMeldungen = this.aktualisiereListe(
      this.zugeordneteMeldungen,
      meldung,
      meldung.bearbeiterId === this.nutzer.id && !this.istEndstatus(meldung.status)
    );
    this.abgeschlosseneMeldungen = this.aktualisiereListe(
      this.abgeschlosseneMeldungen,
      meldung,
      meldung.bearbeiterId === this.nutzer.id && this.istEndstatus(meldung.status)
    );
    this.offeneMeldungen = this.aktualisiereListe(
      this.offeneMeldungen,
      meldung,
      meldung.bearbeiterId === null && !this.istEndstatus(meldung.status)
    );
  }

  private istEndstatus(status: string): boolean {
    return status === 'ERLEDIGT' || status === 'ABGELEHNT';
  }

  private aktualisiereListe(liste: Meldung[], meldung: Meldung, aufnehmen: boolean): Meldung[] {
    const ohneMeldung = liste.filter((eintrag) => eintrag.id !== meldung.id);
    return this.sortiereNachErstelldatum(aufnehmen ? [...ohneMeldung, meldung] : ohneMeldung);
  }

  private aktionsFehlermeldung(error: HttpErrorResponse): string {
    if (error.status === 0) {
      return 'Das Backend ist derzeit nicht erreichbar.';
    }
    if (error.status === 409) {
      return 'Der Meldungsstatus erlaubt diese Aktion derzeit nicht.';
    }
    return 'Die Aktion konnte nicht gespeichert werden.';
  }
}
