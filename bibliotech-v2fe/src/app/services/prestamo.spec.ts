import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Prestamo } from './prestamo';
import { EstudianteService } from './estudiante.service';

describe('Prestamo (servicio)', () => {
  let service: Prestamo;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(Prestamo);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('registra un préstamo con POST y parámetros', () => {
    let resultado: unknown;
    service.registrarPrestamo(1, 2).subscribe(r => (resultado = r));

    const req = httpMock.expectOne(r =>
      r.url === 'http://localhost:8080/api/prestamos' &&
      r.params.get('estudianteId') === '1' &&
      r.params.get('libroId') === '2');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 7, estado: 'ACTIVO' });

    expect(resultado).toEqual({ id: 7, estado: 'ACTIVO' });
  });

  it('devuelve un préstamo con PUT a /devolucion', () => {
    let resultado: unknown;
    service.devolverPrestamo(7).subscribe(r => (resultado = r));

    const req = httpMock.expectOne('http://localhost:8080/api/prestamos/7/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({ id: 7, estado: 'DEVUELTO' });

    expect(resultado).toEqual({ id: 7, estado: 'DEVUELTO' });
  });

  it('propaga el error 400 del backend', () => {
    let status = 0;
    service.registrarPrestamo(1, 2).subscribe({ error: e => (status = e.status) });

    httpMock.expectOne(r => r.url === 'http://localhost:8080/api/prestamos')
      .flush({ mensaje: 'No hay ejemplares disponibles' }, { status: 400, statusText: 'Bad Request' });

    expect(status).toBe(400);
  });

  it('EstudianteService registra con POST', () => {
    const est = TestBed.inject(EstudianteService);
    let resultado: unknown;
    est.registrar('Ana', '12345678').subscribe(r => (resultado = r));

    const req = httpMock.expectOne('http://localhost:8080/api/estudiantes');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ nombre: 'Ana', dni: '12345678' });
    req.flush({ id: 3, nombre: 'Ana', dni: '12345678', estado: 'ACTIVO' });

    expect(resultado).toEqual({ id: 3, nombre: 'Ana', dni: '12345678', estado: 'ACTIVO' });
  });
});
