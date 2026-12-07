import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { NotificationBellComponent } from '../notification-bell/notification-bell.component';
import { SessionService } from '../session.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterLink, NotificationBellComponent],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent {
  private readonly router = inject(Router);
  private readonly sessionService = inject(SessionService);
  readonly currentUser = this.sessionService.currentUser;

  logout(): void {
    this.sessionService.logout();
    void this.router.navigate(['/']);
  }
}
