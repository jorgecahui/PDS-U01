import { AbstractControl, ValidationErrors } from '@angular/forms';

/**
 * Igual que Validators.required, pero también rechaza cadenas compuestas
 * solo por espacios. Devuelve el error "required" para reutilizar los
 * mensajes y las pruebas existentes.
 */
export function requeridoSinEspacios(control: AbstractControl): ValidationErrors | null {
  const valor = control.value;

  if (valor === null || valor === undefined) {
    return { required: true };
  }
  if (typeof valor === 'string' && valor.trim().length === 0) {
    return { required: true };
  }
  return null;
}
