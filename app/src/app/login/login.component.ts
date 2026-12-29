import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { BACKEND_NICHT_ERREICHBAR, istBackendNichtErreichbar } from '../backend-fehler';
import { NutzerService } from '../nutzer.service';
import { SessionService } from '../session.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  private readonly nutzerService = inject(NutzerService);
  private readonly router = inject(Router);
  private readonly sessionService = inject(SessionService);
  private readonly changeDetectorRef = inject(ChangeDetectorRef);

  email = '';
  submitted = false;
  isSubmitting = false;
  errorMessage = '';

  login(form: Pick<NgForm, 'invalid'>): void {
    this.submitted = true;
    this.errorMessage = '';

    if (form.invalid) {
      return;
    }

    this.isSubmitting = true;
    this.nutzerService.pruefeEmail(this.email).subscribe({
      next: (user) => {
        this.isSubmitting = false;
        this.sessionService.setCurrentUser(user);
        this.changeDetectorRef.detectChanges();
        void this.router.navigate(['/dashboard']);
      },
      error: (error: HttpErrorResponse) => {
        this.isSubmitting = false;
        if (error.status === 404) {
          this.errorMessage = 'Die E-Mail-Adresse existiert nicht.';
        } else if (istBackendNichtErreichbar(error)) {
          this.errorMessage = BACKEND_NICHT_ERREICHBAR;
        } else {
          this.errorMessage = error.status === 400
            ? 'Bitte geben Sie eine gültige E-Mail-Adresse ein.'
            : 'Die Anmeldung ist fehlgeschlagen. Bitte versuchen Sie es erneut.';
        }
        this.changeDetectorRef.detectChanges();
      }
    });
  }
}
