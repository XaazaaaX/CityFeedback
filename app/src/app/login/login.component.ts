import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { NutzerService } from '../nutzer.service';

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
      next: (exists) => {
        this.isSubmitting = false;
        if (exists) {
          void this.router.navigate(['/dashboard']);
        } else {
          this.errorMessage = 'Die E-Mail-Adresse existiert nicht.';
        }
      },
      error: (error: HttpErrorResponse) => {
        this.isSubmitting = false;
        this.errorMessage = error.status === 400
          ? 'Bitte geben Sie eine gültige E-Mail-Adresse ein.'
          : 'Die Anmeldung ist fehlgeschlagen. Bitte versuchen Sie es erneut.';
      }
    });
  }
}
