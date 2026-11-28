import { HttpErrorResponse } from '@angular/common/http';

/** Devuelve el mensaje que manda el backend ({ mensaje }) o uno por defecto. */
export function mensajeDeError(err: unknown, porDefecto: string): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor';
    }
    return err.error?.mensaje ?? porDefecto;
  }
  return porDefecto;
}
