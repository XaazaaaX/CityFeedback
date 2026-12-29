import { HttpErrorResponse } from '@angular/common/http';

export const BACKEND_NICHT_ERREICHBAR = 'Das Backend ist derzeit nicht erreichbar.';

/**
 * Erkennt, ob die Anfrage das Backend gar nicht erreicht hat: Status 0 (keine Verbindung) oder
 * 502, 503 und 504 (der Webserver nginx läuft, bekommt aber keine Antwort von der API).
 */
export function istBackendNichtErreichbar(error: HttpErrorResponse): boolean {
  return [0, 502, 503, 504].includes(error.status);
}
