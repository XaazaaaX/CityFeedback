import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { BACKEND_NICHT_ERREICHBAR, istBackendNichtErreichbar } from '../backend-fehler';
import { NutzerService } from '../nutzer.service';
import { SessionService } from '../session.service';

@Component({
  selector: 'app-registration',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './registration.component.html',
  styleUrl: './registration.component.css'
})
export class RegistrationComponent {
  private readonly nutzerService = inject(NutzerService);
  private readonly router = inject(Router);
  private readonly sessionService = inject(SessionService);

  firstName = '';
  lastName = '';
  email = '';
  submitted = false;
  confirmationMessage = '';
  errorMessage = '';
  isSubmitting = false;

  register(form: Pick<NgForm, 'invalid' | 'resetForm'>): void {
    this.submitted = true;

    if (form.invalid) {
      this.confirmationMessage = '';
      this.errorMessage = '';
      return;
    }

    this.isSubmitting = true;
    this.confirmationMessage = '';
    this.errorMessage = '';
    this.nutzerService.registriereBuerger({
      vorname: this.firstName,
      nachname: this.lastName,
      email: this.email
    }).subscribe({
      next: (buerger) => {
        this.sessionService.setCurrentUser({ id: buerger.id, rolle: 'BUERGER', stadtId: null });
        this.confirmationMessage = 'Registrierung erfolgreich.';
        this.isSubmitting = false;
        this.submitted = false;
        form.resetForm();
        void this.router.navigate(['/dashboard']);
      },
      error: (error: HttpErrorResponse) => {
        if (istBackendNichtErreichbar(error)) {
          this.errorMessage = BACKEND_NICHT_ERREICHBAR;
        } else {
          this.errorMessage = error.status === 409
            ? 'Diese E-Mail-Adresse ist bereits vergeben.'
            : 'Die Registrierung ist fehlgeschlagen. Bitte versuchen Sie es erneut.';
        }
        this.isSubmitting = false;
      }
    });
  }
}
