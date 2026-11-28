import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Prestamo } from '../../services/prestamo';
import { EstudianteService } from '../../services/estudiante.service';
import { mensajeDeError } from '../../services/mensaje-error';
import { requeridoSinEspacios } from '../../services/validadores';

@Component({
  selector: 'app-prestamos',
  imports: [ReactiveFormsModule],
  templateUrl: './prestamos.html',
  styleUrl: './prestamos.css'
})
export class Prestamos {

  private readonly prestamoService = inject(Prestamo);
  private readonly estudianteService = inject(EstudianteService);

  readonly mensaje = signal('');
  readonly esError = signal(false);

  readonly formEstudiante = new FormGroup({
    nombre: new FormControl('', { nonNullable: true, validators: [requeridoSinEspacios] }),
    dni: new FormControl('', { nonNullable: true, validators: [requeridoSinEspacios] })
  });

  readonly formPrestamo = new FormGroup({
    estudianteId: new FormControl<number | null>(null, [Validators.required]),
    libroId: new FormControl<number | null>(null, [Validators.required])
  });

  readonly formDevolucion = new FormGroup({
    prestamoId: new FormControl<number | null>(null, [Validators.required])
  });

  registrarEstudiante(): void {
    if (this.formEstudiante.invalid) {
      this.mostrar('Complete el nombre y el DNI.', true);
      return;
    }
    const { nombre, dni } = this.formEstudiante.getRawValue();
    this.estudianteService.registrar(nombre.trim(), dni.trim()).subscribe({
      next: (e) => {
        this.mostrar(`Estudiante registrado con ID ${e.id}.`, false);
        this.formPrestamo.patchValue({ estudianteId: e.id });
        this.formEstudiante.reset({ nombre: '', dni: '' });
      },
      error: (err) => this.mostrar(mensajeDeError(err, 'No se pudo registrar el estudiante'), true)
    });
  }

  registrarPrestamo(): void {
    if (this.formPrestamo.invalid) {
      this.mostrar('Ingrese el ID del estudiante y del libro.', true);
      return;
    }
    const { estudianteId, libroId } = this.formPrestamo.getRawValue();
    this.prestamoService.registrarPrestamo(estudianteId!, libroId!).subscribe({
      next: (p) => {
        this.mostrar(`Préstamo registrado correctamente (ID ${p.id}).`, false);
        this.formDevolucion.patchValue({ prestamoId: p.id });
      },
      error: (err) => this.mostrar(mensajeDeError(err, 'No se pudo registrar el préstamo'), true)
    });
  }

  devolver(): void {
    if (this.formDevolucion.invalid) {
      this.mostrar('Ingrese el ID del préstamo.', true);
      return;
    }
    const { prestamoId } = this.formDevolucion.getRawValue();
    this.prestamoService.devolverPrestamo(prestamoId!).subscribe({
      next: () => this.mostrar('Libro devuelto correctamente.', false),
      error: (err) => this.mostrar(mensajeDeError(err, 'No se pudo devolver el libro'), true)
    });
  }

  private mostrar(texto: string, error: boolean): void {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}
