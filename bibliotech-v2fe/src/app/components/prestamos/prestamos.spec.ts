import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Prestamos } from './prestamos';

describe('Prestamos', () => {
  let fixture: ComponentFixture<Prestamos>;
  let component: Prestamos;
  let httpMock: HttpTestingController;
  const base = 'http://localhost:8080/api';

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Prestamos],
      providers: [provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();

    fixture = TestBed.createComponent(Prestamos);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  afterEach(() => httpMock.verify());

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('no envía si faltan los IDs', () => {
    component.registrarPrestamo();

    expect(component.esError()).toBe(true);
    httpMock.expectNone(r => r.url === `${base}/prestamos`);
  });

  it('no registra un estudiante con nombre o DNI en blanco', () => {
    component.formEstudiante.patchValue({ nombre: '   ', dni: '   ' });

    component.registrarEstudiante();

    expect(component.formEstudiante.invalid).toBe(true);
    expect(component.esError()).toBe(true);
    httpMock.expectNone(`${base}/estudiantes`);
  });

  it('registra un préstamo y muestra su ID', () => {
    component.formPrestamo.patchValue({ estudianteId: 1, libroId: 2 });

    component.registrarPrestamo();
    httpMock.expectOne(r => r.url === `${base}/prestamos`).flush({ id: 9, estado: 'ACTIVO' });

    expect(component.mensaje()).toContain('Préstamo registrado correctamente (ID 9)');
    expect(component.esError()).toBe(false);
    expect(component.formDevolucion.value.prestamoId).toBe(9);
  });

  it('muestra el mensaje del backend cuando se rechaza el préstamo', () => {
    component.formPrestamo.patchValue({ estudianteId: 1, libroId: 2 });

    component.registrarPrestamo();
    httpMock.expectOne(r => r.url === `${base}/prestamos`)
      .flush({ mensaje: 'No hay ejemplares disponibles' }, { status: 400, statusText: 'Bad Request' });

    expect(component.mensaje()).toBe('No hay ejemplares disponibles');
    expect(component.esError()).toBe(true);
  });

  it('devuelve un libro', () => {
    component.formDevolucion.patchValue({ prestamoId: 9 });

    component.devolver();
    httpMock.expectOne(`${base}/prestamos/9/devolucion`).flush({ id: 9, estado: 'DEVUELTO' });

    expect(component.mensaje()).toContain('devuelto');
    expect(component.esError()).toBe(false);
  });

  it('devolver un préstamo inexistente muestra el error 404', () => {
    component.formDevolucion.patchValue({ prestamoId: 99 });

    component.devolver();
    httpMock.expectOne(`${base}/prestamos/99/devolucion`)
      .flush({ mensaje: 'El préstamo no existe' }, { status: 404, statusText: 'Not Found' });

    expect(component.mensaje()).toBe('El préstamo no existe');
    expect(component.esError()).toBe(true);
  });

  it('registra un estudiante y lo deja listo para el préstamo', () => {
    component.formEstudiante.patchValue({ nombre: 'Ana', dni: '12345678' });

    component.registrarEstudiante();
    httpMock.expectOne(`${base}/estudiantes`).flush({ id: 4, nombre: 'Ana', dni: '12345678', estado: 'ACTIVO' });

    expect(component.mensaje()).toContain('ID 4');
    expect(component.formPrestamo.value.estudianteId).toBe(4);
  });
});
