import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { LibroService } from '../../services/libro.service';
import { Libro } from '../../models/libro';
import { mensajeDeError } from '../../services/mensaje-error';

@Component({
  selector: 'app-libros',
  imports: [ReactiveFormsModule],
  templateUrl: './libros.html',
  styleUrl: './libros.css'
})
export class Libros implements OnInit {

  private readonly libroService = inject(LibroService);

  readonly libros = signal<Libro[]>([]);
  readonly mensaje = signal('');
  readonly esError = signal(false);
  readonly enviado = signal(false);

  readonly form = new FormGroup({
    isbn: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    titulo: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    autor: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    ejemplares: new FormControl<number | null>(0, { validators: [Validators.required, Validators.min(0)] })
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: (lista) => this.libros.set(lista),
      error: (err) => this.mostrar(mensajeDeError(err, 'No se pudo cargar la lista de libros'), true)
    });
  }

  guardar(): void {
    this.enviado.set(true);
    if (this.form.invalid) {
      return;
    }
    const v = this.form.getRawValue();
    const libro: Libro = {
      isbn: v.isbn,
      titulo: v.titulo,
      autor: v.autor,
      ejemplaresDisponibles: v.ejemplares ?? 0
    };
    this.libroService.registrar(libro).subscribe({
      next: () => {
        this.mostrar('Libro registrado correctamente.', false);
        this.form.reset({ isbn: '', titulo: '', autor: '', ejemplares: 0 });
        this.enviado.set(false);
        this.cargar();
      },
      error: (err) => this.mostrar(mensajeDeError(err, 'No se pudo registrar el libro'), true)
    });
  }

  private mostrar(texto: string, error: boolean): void {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}
