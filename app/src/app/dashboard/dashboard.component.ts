import { DatePipe } from '@angular/common';
import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Meldung, Meldungskategorie, MeldungenService } from '../meldungen.service';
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
  offeneMeldungen: Meldung[] = [];
  formularAnzeigen = false;
  kategorie: Meldungskategorie | '' = '';
  betreff = '';
  text = '';
  submitted = false;
  isSubmitting = false;
  isLoading = false;
  errorMessage = '';
  successMessage = '';

  get istBuerger(): boolean {
    return this.nutzer?.rolle === 'BUERGER';
  }

  get istBearbeiter(): boolean {
    return this.nutzer?.rolle === 'BEARBEITER';
  }

  zeigeBeschreibung(text: string): string {
    const zeichen = Array.from(text);
    return zeichen.length > 250 ? `${zeichen.slice(0, 250).join('')}...` : text;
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
    this.errorMessage = '';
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
        this.errorMessage = error.status === 0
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
          this.zugeordneteMeldungen = sortierteMeldungen
            .filter((meldung) => meldung.bearbeiterId === nutzer.id);
          this.offeneMeldungen = sortierteMeldungen.filter((meldung) => meldung.bearbeiterId === null);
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
}
