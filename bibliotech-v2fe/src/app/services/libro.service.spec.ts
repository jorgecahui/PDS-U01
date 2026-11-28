import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibroService } from './libro.service';

describe('LibroService', () => {
  let service: LibroService;
  let httpMock: HttpTestingController;
  const url = 'http://localhost:8080/api/libros';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(LibroService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('listar hace GET a /api/libros', () => {
    const datos = [{ id: 1, isbn: '111', titulo: 'T', autor: 'A', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' }];
    let resultado: unknown;
    service.listar().subscribe(r => (resultado = r));

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush(datos);

    expect(resultado).toEqual(datos);
  });

  it('registrar hace POST con el libro', () => {
    const libro = { isbn: '222', titulo: 'T2', autor: 'A2', ejemplaresDisponibles: 1 };
    let resultado: unknown;
    service.registrar(libro).subscribe(r => (resultado = r));

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(libro);
    req.flush({ ...libro, id: 5 });

    expect(resultado).toEqual({ ...libro, id: 5 });
  });
});
