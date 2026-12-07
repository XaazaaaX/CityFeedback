import { DatePipe } from '@angular/common';
import { Component, computed, DestroyRef, ElementRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { interval } from 'rxjs';
import { Benachrichtigung, BenachrichtigungenService, BenachrichtigungsArt } from '../benachrichtigungen.service';

/** Abstand, in dem neue Benachrichtigungen abgefragt werden (die API kennt kein Push). */
export const BENACHRICHTIGUNG_POLL_INTERVALL_MS = 30_000;

/**
 * Glocke im Header für Bürger: zeigt die Anzahl ungelesener Benachrichtigungen und
 * öffnet eine Liste aller Benachrichtigungen aus der API.
 */
@Component({
  selector: 'app-notification-bell',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './notification-bell.component.html',
  styleUrl: './notification-bell.component.css',
  host: {
    '(document:click)': 'beiDokumentKlick($event)',
    '(document:keydown.escape)': 'schliesse()'
  }
})
export class NotificationBellComponent implements OnInit {
  private readonly service = inject(BenachrichtigungenService);
  private readonly router = inject(Router);
  private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly destroyRef = inject(DestroyRef);

  readonly benachrichtigungen = this.service.benachrichtigungen;
  readonly anzahlUngelesen = this.service.anzahlUngelesen;
  readonly isLoading = this.service.isLoading;
  readonly fehler = this.service.fehler;
  readonly offen = signal(false);
  readonly badgeText = computed(() => this.anzahlUngelesen() > 9 ? '9+' : String(this.anzahlUngelesen()));
  readonly glockenLabel = computed(() => {
    const anzahl = this.anzahlUngelesen();
    return anzahl === 0
      ? 'Benachrichtigungen'
      : `Benachrichtigungen, ${anzahl} ungelesen`;
  });

  private readonly artLabels: Record<BenachrichtigungsArt, string> = {
    MELDUNG_EINGEREICHT: 'Eingang',
    STATUS_GEAENDERT: 'Status',
    KOMMENTAR_HINZUGEFUEGT: 'Kommentar'
  };

  ngOnInit(): void {
    this.service.aktualisiereAnzahl();
    interval(BENACHRICHTIGUNG_POLL_INTERVALL_MS)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.aktualisiere());
    // Glocke verschwindet beim Logout: Zustand des Bürgers nicht stehen lassen.
    this.destroyRef.onDestroy(() => this.service.zuruecksetzen());
  }

  umschalten(): void {
    if (this.offen()) {
      this.schliesse();
      return;
    }
    this.offen.set(true);
    this.service.ladeBenachrichtigungen();
  }

  schliesse(): void {
    this.offen.set(false);
  }

  artLabel(art: BenachrichtigungsArt): string {
    return this.artLabels[art] ?? art;
  }

  /** Markiert die Benachrichtigung als gelesen und öffnet die zugehörige Meldung im Dashboard. */
  oeffne(benachrichtigung: Benachrichtigung): void {
    this.service.markiere(benachrichtigung);
    this.schliesse();
    void this.router.navigate(['/dashboard'], { queryParams: { meldung: benachrichtigung.meldungId } });
  }

  markiereAlsGelesen(benachrichtigung: Benachrichtigung, event: Event): void {
    event.stopPropagation();
    this.service.markiere(benachrichtigung);
  }

  markiereAlleAlsGelesen(): void {
    this.service.markiereAlleAlsGelesen();
  }

  beiDokumentKlick(event: Event): void {
    // composedPath statt contains: funktioniert auch, wenn das geklickte Element inzwischen entfernt wurde.
    if (this.offen() && !event.composedPath().includes(this.elementRef.nativeElement)) {
      this.schliesse();
    }
  }

  private aktualisiere(): void {
    if (this.offen()) {
      this.service.ladeBenachrichtigungen();
    } else {
      this.service.aktualisiereAnzahl();
    }
  }
}
