import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Libros } from './libros';

describe('Libros', () => {
  let fixture: ComponentFixture<Libros>;
  let component: Libros;
  let httpMock: HttpTestingController;
  const url = 'http://localhost:8080/api/libros';

  const lista = [
    { id: 1, isbn: '111', titulo: 'Clean Code', autor: 'Martin', ejemplaresDisponibles: 3, estado: 'DISPONIBLE' },
    { id: 2, isbn: '222', titulo: 'DDD', autor: 'Evans', ejemplaresDisponibles: 0, estado: 'NO DISPONIBLE' }
  ];

  async function iniciar(datos: unknown[] = lista) {
    fixture.detectChanges();
    httpMock.expectOne(url).flush(datos);
    await fixture.whenStable();
    fixture.detectChanges();
  }

  const el = () => fixture.nativeElement as HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Libros],
      providers: [provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();

    fixture = TestBed.createComponent(Libros);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lista los libros del backend', async () => {
    await iniciar();

    const filas = el().querySelectorAll('tr.fila-libro');
    expect(filas.length).toBe(2);
    expect(filas[0].textContent).toContain('Clean Code');
    expect(filas[1].textContent).toContain('NO DISPONIBLE');
  });

  it('muestra mensaje cuando no hay libros', async () => {
    await iniciar([]);

    expect(el().querySelectorAll('tr.fila-libro').length).toBe(0);
    expect(el().textContent).toContain('No hay libros registrados');
  });

  it('ISBN obligatorio: no envía y muestra el error', async () => {
    await iniciar();
    component.form.patchValue({ titulo: 'T', autor: 'A', ejemplares: 1 });

    component.guardar();
    fixture.detectChanges();

    expect(component.form.controls.isbn.hasError('required')).toBe(true);
    expect(el().querySelector('#error-isbn')?.textContent).toContain('El ISBN es obligatorio');
    httpMock.expectNone(url);
  });

  it('ISBN/título/autor con solo espacios: no envía y muestra el error', async () => {
    await iniciar();
    component.form.patchValue({ isbn: '   ', titulo: '   ', autor: '   ', ejemplares: 1 });

    component.guardar();
    fixture.detectChanges();

    expect(component.form.controls.isbn.hasError('required')).toBe(true);
    expect(component.form.controls.titulo.hasError('required')).toBe(true);
    expect(component.form.controls.autor.hasError('required')).toBe(true);
    expect(el().querySelector('#error-isbn')?.textContent).toContain('El ISBN es obligatorio');
    httpMock.expectNone(url);
  });

  it('ejemplares negativos: no envía y muestra el error', async () => {
    await iniciar();
    component.form.patchValue({ isbn: '333', titulo: 'T', autor: 'A', ejemplares: -1 });

    component.guardar();
    fixture.detectChanges();

    expect(component.form.controls.ejemplares.hasError('min')).toBe(true);
    expect(el().querySelector('#error-ejemplares')?.textContent).toContain('negativos');
    httpMock.expectNone(url);
  });

  it('formulario válido: hace POST y recarga la lista', async () => {
    await iniciar();
    component.form.patchValue({ isbn: '333', titulo: 'Nuevo', autor: 'Autor', ejemplares: 4 });

    component.guardar();

    const post = httpMock.expectOne(r => r.method === 'POST');
    expect(post.request.body).toEqual({ isbn: '333', titulo: 'Nuevo', autor: 'Autor', ejemplaresDisponibles: 4 });
    post.flush({ id: 3 });
    httpMock.expectOne(r => r.method === 'GET').flush(lista);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(component.mensaje()).toContain('registrado');
    expect(component.esError()).toBe(false);
  });

  it('muestra el mensaje de error del backend (ISBN duplicado)', async () => {
    await iniciar();
    component.form.patchValue({ isbn: '111', titulo: 'T', autor: 'A', ejemplares: 1 });

    component.guardar();
    httpMock.expectOne(r => r.method === 'POST')
      .flush({ mensaje: 'El ISBN ya está registrado' }, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(el().querySelector('#resultado')?.textContent).toContain('El ISBN ya está registrado');
  });
});
