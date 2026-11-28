# Resultados de la estrategia de pruebas — BiblioTech

Fecha de ejecución: **28/11/2026**

## Entorno utilizado

| Elemento | Versión / detalle |
|---|---|
| Sistema operativo | Windows 11 |
| Java | 21.0.8 |
| Spring Boot | 4.0.8 |
| Base de datos de desarrollo | PostgreSQL 17.6 (`bibliotech_db`) |
| Base de datos de pruebas | H2 en memoria (`MODE=PostgreSQL`) |
| Node.js | 22.23.2 |
| Angular | 22.2.0 |
| Cypress | 16.1.0 |
| Newman | 6.2.3 |
| JaCoCo | 0.8.13 |

## 1. Resumen de ejecución

| Nivel | Comando | Pruebas | Resultado |
|---|---|---:|---|
| Unitarias JUnit 5 (RN-01 y RN-02) | `mvn test` | 13 | 13/13 en verde |
| Camino básico (RN-03 y RN-04) | `mvn test` | 8 | 8/8 en verde |
| Mockito (PrestamoService, LibroService, EstudianteService) | `mvn test` | 16 | 16/16 en verde |
| Contexto Spring Boot | `mvn test` | 1 | 1/1 en verde |
| Controlador (`@WebMvcTest` + MockMvc) | `mvn verify` | 6 | 6/6 en verde |
| Integración (`@SpringBootTest` + H2) | `mvn verify` | 5 | 5/5 en verde |
| **Total backend** | `mvn verify` | **49** | **49/49 en verde** |
| Angular (componentes y servicios) | `ng test --watch=false --coverage` | 23 | 23/23 en verde |
| E2E Cypress | `npx cypress run` | 5 | 5/5 en verde |
| API Postman/Newman | `npx newman run postman/coleccion.json` | 12 requests / 27 aserciones | 12/12 y 27/27 en verde |

## 2. Detalle del backend

| Clase de prueba | Cantidad | Qué cubre |
|---|---:|---|
| `LibroValidatorTest` | 9 | CP01–CP09: válido, ISBN vacío/nulo/duplicado, título y autor vacíos, ejemplares negativos y borde 0 |
| `EstudianteValidatorTest` | 4 | RN-02: válido, DNI vacío/duplicado y nombre vacío |
| `CaminoBasicoTest` | 8 | C1–C5 de `registrarPrestamo()` y D1–D3 de `devolverLibro()` |
| `PrestamoServiceTest` | 9 | Éxito y rechazos de RN-03/RN-04 con `@Mock`, `@InjectMocks`, `verify` y `never()` |
| `LibroEstudianteServiceTest` | 7 | Registro, duplicados y listado de libros/estudiantes con repositorios simulados |
| `BibliotechV2ApplicationTests` | 1 | Carga del contexto |
| `LibroControllerIT` | 6 | 200 (lista y detalle), 201, 400 por regla, 400 por duplicado en base y 404 |
| `FlujoPrestamoIT` | 5 | Flujo completo con H2: préstamo baja ejemplar, sin ejemplares rechaza, devolución restituye, 404 y duplicados |

## 3. Cobertura JaCoCo (backend)

Reporte completo: `target/site/jacoco/index.html` (se genera con `mvn verify`).

| Métrica | Cubierto | Total | Porcentaje |
|---|---:|---:|---:|
| Instrucciones | 571 | 621 | **91.95 %** |
| Ramas | 47 | 52 | **90.38 %** |
| Líneas | 149 | 173 | **86.13 %** |
| Métodos | 57 | 68 | **83.82 %** |

### Cobertura por clase

| Paquete / clase | Líneas cubiertas | % líneas |
|---|---:|---:|
| `service.PrestamoService` | 32/32 | 100.00 % |
| `service.LibroValidator` | 11/11 | 100.00 % |
| `service.LibroService` | 11/11 | 100.00 % |
| `service.EstudianteService` | 9/9 | 100.00 % |
| `service.EstudianteValidator` | 7/7 | 100.00 % |
| `Controller.LibroController` | 6/6 | 100.00 % |
| `Controller.PrestamoController` | 6/6 | 100.00 % |
| `Controller.EstudianteController` | 4/4 | 100.00 % |
| `exception.ManejadorExcepciones` | 5/5 | 100.00 % |
| `config.CorsConfig` | 5/5 | 100.00 % |
| `model.Estudiante` | 17/23 | 73.91 % |
| `model.Libro` | 16/24 | 66.67 % |
| `model.Prestamo` | 15/23 | 65.22 % |
| `BibliotechV2Application` | 1/3 | 33.33 % |

### Clases con menor cobertura y acciones tomadas

- **`BibliotechV2Application` (33 %)**: solo el método `main`, que no se ejecuta en pruebas. No se fuerza su cobertura porque no contiene lógica de negocio.
- **Modelos `Libro`, `Prestamo` y `Estudiante` (65–74 %)**: los métodos no cubiertos son *getters/setters* que el flujo real no utiliza. La lógica relevante (`Libro.getEstado()`) sí está cubierta al 100 %.
- **`ManejadorExcepciones`**: inicialmente tenía el manejador de `DataIntegrityViolationException` sin cubrir. Se agregó `registrar_duplicadoEnBase_devuelve400` en `LibroControllerIT` y quedó al 100 %.
- **`LibroController`**: se agregó `obtener_existe_devuelve200` para cubrir el camino exitoso del detalle; quedó al 100 %.
- **Ramas de `LibroService`/`EstudianteService`**: la rama restante corresponde al cortocircuito de `isbn/dni` nulo o vacío; el comportamiento ya está validado con las pruebas de los validadores.

## 4. Frontend Angular

| Archivo | % líneas | % ramas |
|---|---:|---:|
| `libros.ts` | 95.83 % | 92.85 % |
| `libros.html` | 98.00 % | 100.00 % |
| `prestamos.ts` | 91.17 % | 93.75 % |
| `prestamos.html` | 90.62 % | 50.00 % |
| `validadores.ts` | 83.33 % | 87.50 % |
| `mensaje-error.ts` | 60.00 % | 50.00 % |
| **Total** | **93.67 %** | **91.56 %** |

## 5. E2E Cypress

| Flujo | Pruebas | Resultado |
|---|---:|---|
| Flujo 1: registrar libro y verlo en la lista | 2 | En verde |
| Flujo 2: registrar estudiante y rechazar DNI duplicado | 2 | En verde |
| Flujo 3: prestar un libro y ver bajar sus ejemplares | 1 | En verde |

Comando: `npx cypress run` (con backend en `:8080` y `ng serve` en `:4200`).

## 6. API Postman/Newman

Colección: `postman/coleccion.json` (12 requests, 27 aserciones).

| Bloque | Requests | Qué valida |
|---|---:|---|
| Libros | 5 | 201, 200, ISBN obligatorio, ISBN duplicado y ejemplares negativos |
| Estudiantes | 2 | 201 con estado ACTIVO y 400 sin DNI |
| Préstamos | 5 | 201 con ejemplar descontado, 404 de libro, devolución 200, doble devolución 400 y 404 |

Resultado: **12/12 requests y 27/27 aserciones en verde**.

## 7. Hallazgos (defectos y riesgos)

### Hallazgo 1 — `Cypress.env()` eliminado en Cypress 16 (defecto real, corregido)

- **Síntoma:** el flujo 3 fallaba con `CypressError: Cypress.env() was removed in Cypress version 16.0.0`.
- **Causa:** el proyecto usa Cypress 16.1.0 y el spec leía `apiUrl` con la API eliminada.
- **Corrección:** se movió `apiUrl` a la clave `expose` de `cypress.config.ts` y se cambió el spec a `Cypress.expose('apiUrl')`.
- **Evidencia:** antes 4/5 pruebas; después 5/5 en verde.

### Hallazgo 2 — Validación Angular aceptaba valores en blanco (defecto real, corregido)

- **Síntoma:** `Validators.required` considera válido un valor como `"   "`. El formulario enviaba el POST y el backend lo rechazaba con 400, mostrando un error tardío.
- **Corrección:** se creó `requeridoSinEspacios` (`src/app/services/validadores.ts`), se aplicó a ISBN, título, autor, nombre y DNI, y se recortan los valores antes de enviarlos. Se agregaron 2 pruebas (libros y estudiantes).
- **Evidencia:** las pruebas nuevas pasan y la cobertura del frontend subió a 93.67 % de líneas.

### Hallazgo 3 — Credenciales de base de datos embebidas (riesgo, mitigado)

- **Riesgo:** `application.properties` contenía usuario y contraseña fijos.
- **Mitigación:** ahora se leen de `DB_URL`, `DB_USER` y `DB_PASSWORD`, con los valores locales como respaldo. No cambia la ejecución local, pero permite configurar otros entornos sin editar el código.

### Riesgo abierto — concurrencia en el préstamo

`registrarPrestamo()` lee los ejemplares, resta uno y guarda sin bloqueo optimista. Dos solicitudes simultáneas podrían prestar el mismo último ejemplar. Se deja documentado como trabajo futuro (agregar `@Version` o bloqueo pesimista y una prueba de concurrencia).

## 8. Cómo reproducir

```bash
# Backend (desde bibliotech_v2)
./mvnw verify                 # unitarias + Mockito + integración + JaCoCo
# Reporte: target/site/jacoco/index.html

# Frontend (desde bibliotech-v2fe)
npm install
npx ng test --watch=false --coverage
npx ng serve                  # http://localhost:4200

# E2E (con backend y frontend levantados)
npx cypress run

# API (desde bibliotech_v2)
npx newman run postman/coleccion.json
```
