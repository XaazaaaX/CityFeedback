import { Injectable, signal } from '@angular/core';

export type NutzerRolle = 'BUERGER' | 'BEARBEITER';

export interface NutzerSitzung {
  id: string;
  rolle: NutzerRolle;
  stadtId?: string | null;
}

export function isNutzerSitzung(value: unknown): value is NutzerSitzung {
  if (typeof value !== 'object' || value === null || !('id' in value) || !('rolle' in value)) {
    return false;
  }

  if (typeof value.id !== 'string') {
    return false;
  }

  if (value.rolle === 'BUERGER') {
    return !('stadtId' in value) || value.stadtId === null;
  }

  return value.rolle === 'BEARBEITER'
    && 'stadtId' in value
    && typeof value.stadtId === 'string';
}

const SESSION_KEY = 'cityfeedback.nutzer';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly currentUserState = signal<NutzerSitzung | null>(this.readStoredUser());
  readonly currentUser = this.currentUserState.asReadonly();

  getCurrentUser(): NutzerSitzung | null {
    return this.currentUserState();
  }

  setCurrentUser(user: NutzerSitzung): void {
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(user));
    this.currentUserState.set(user);
  }

  logout(): void {
    sessionStorage.removeItem(SESSION_KEY);
    this.currentUserState.set(null);
  }

  private readStoredUser(): NutzerSitzung | null {
    const storedUser = sessionStorage.getItem(SESSION_KEY);
    if (storedUser === null) {
      return null;
    }

    const user: unknown = JSON.parse(storedUser);
    if (!isNutzerSitzung(user)) {
      sessionStorage.removeItem(SESSION_KEY);
      return null;
    }
    return user;
  }
}
