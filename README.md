# BiblioTech — Estrategia integral de pruebas (Unidad 1)

Repositorio: <https://github.com/jorgecahui/PDS-U01>

Producto académico de **Pruebas y Despliegue del Software**. El repositorio contiene el backend Spring Boot, el frontend Angular y las pruebas de los cinco niveles: unitarias, camino básico, Mockito, controlador, integración, Angular, E2E y API.

## Estructura

```text
PDS-U01/
├── bibliotech_v2/                 # Backend Spring Boot
│   ├── src/main/java/upeu/bibliotech_v2/
│   │   ├── Controller/            # Libro, Estudiante y Prestamo
│   │   ├── service/               # Reglas RN-01 a RN-04
│   │   ├── repository/            # Spring Data JPA
│   │   ├── model/                 # Libro, Estudiante, Prestamo
│   │   └── exception/             # Manejo de 400 y 404
│   ├── src/test/java/upeu/bibliotech_v2/
│   │   ├── unitarias/             # JUnit 5 + camino básico
│   │   ├── mockito/               # @Mock, @InjectMocks, verify
│   │   └── integracion/           # @WebMvcTest y @SpringBootTest
│   ├── docs/                      # Informe, casos de prueba, grafos, resultados
│   └── postman/                   # Colección y entorno Newman
├── bibliotech-v2fe/               # Frontend Angular
│   ├── src/app/components/libros/     # Pantalla /libros
│   ├── src/app/components/prestamos/  # Pantalla /prestamos
│   ├── src/app/services/              # LibroService, Prestamo, EstudianteService
│   └── cypress/e2e/                   # Flujos 1, 2 y 3
└── README.md
```

## Requisitos

- Java 21 y Maven Wrapper incluido (`mvnw.cmd`).
- Node.js 22+ y npm 11+.
- PostgreSQL 17 (desarrollo) o H2 (solo pruebas automáticas).

## Configuración de la base de datos

Crear la base `bibliotech_db` (una sola vez):

```sql
CREATE DATABASE bibliotech_db;
```

El backend usa por defecto:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/bibliotech_db}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:123456}
```

Se puede cambiar sin editar el código:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/bibliotech_db"
$env:DB_USER="postgres"
$env:DB_PASSWORD="mi_clave"
```

Hibernate crea/actualiza las tablas con `spring.jpa.hibernate.ddl-auto=update` (incluye `isbn` en `libros` y `dni` en `estudiantes`).

## Ejecutar la aplicación

```powershell
# Backend -> http://localhost:8080
cd bibliotech_v2
.\mvnw.cmd spring-boot:run

# Frontend -> http://localhost:4200 (en otra terminal)
cd bibliotech-v2fe
npm install
npx ng serve
```

Pantallas:

- `http://localhost:4200/libros` — catálogo y registro de libros (RN-01).
- `http://localhost:4200/prestamos` — registro de estudiante, préstamo y devolución (RN-02, RN-03 y RN-04).

## Comandos de prueba

| Comando | Dónde | Qué ejecuta |
|---|---|---|
| `.\mvnw.cmd test` | `bibliotech_v2` | Unitarias, camino básico y Mockito |
| `.\mvnw.cmd verify` | `bibliotech_v2` | Todo lo anterior + `@WebMvcTest`, `@SpringBootTest` y JaCoCo |
| `npx ng test --watch=false --coverage` | `bibliotech-v2fe` | Pruebas Angular (Vitest + TestBed) |
| `npx cypress run` | `bibliotech-v2fe` | E2E (requiere backend y frontend levantados) |
| `npx newman run postman/coleccion.json` | `bibliotech_v2` | API (12 requests) |

Reporte de cobertura: `bibliotech_v2/target/site/jacoco/index.html`.

## Resultados actuales

| Nivel | Cantidad | Resultado |
|---|---:|---|
| JUnit 5 (validadores RN-01/RN-02) | 13 | En verde |
| Camino básico (RN-03/RN-04) | 8 | En verde |
| Mockito | 16 | En verde |
| Contexto Spring Boot | 1 | En verde |
| Controlador (`@WebMvcTest`) | 6 | En verde |
| Integración (`@SpringBootTest`) | 5 | En verde |
| **Backend total** | **49** | **En verde** |
| Angular | 23 | En verde |
| Cypress E2E | 5 | En verde |
| Newman | 12 requests / 27 aserciones | En verde |
| JaCoCo | 86.13 % líneas / 91.95 % instrucciones | ≥ 80 % |

Detalle completo en [`bibliotech_v2/docs/resultados.md`](bibliotech_v2/docs/resultados.md).

## Documentación del producto

| Documento | Contenido |
|---|---|
| [`bibliotech_v2/docs/camino-basico.md`](bibliotech_v2/docs/camino-basico.md) | Código, grafos de flujo, V(G) y caminos de `registrarPrestamo()` y `devolverLibro()` |
| [`bibliotech_v2/docs/casos-prueba.xlsx`](bibliotech_v2/docs/casos-prueba.xlsx) | Matriz CP01–CP09 (RN-01), RN-02, RN-03/04, Angular, E2E y API |
| [`bibliotech_v2/docs/resultados.md`](bibliotech_v2/docs/resultados.md) | Resultados por nivel, cobertura y hallazgos |
| [`bibliotech_v2/docs/informe.md`](bibliotech_v2/docs/informe.md) | Informe del producto (versión Markdown) |
| [`bibliotech_v2/docs/informe.pdf`](bibliotech_v2/docs/informe.pdf) | Informe final en PDF |
| [`bibliotech_v2/postman/coleccion.json`](bibliotech_v2/postman/coleccion.json) | Colección Postman/Newman |

## Hallazgos principales

1. **Cypress 16 eliminó `Cypress.env()`**: el flujo 3 fallaba. Se migró a `expose` + `Cypress.expose('apiUrl')`; ahora 5/5 E2E en verde.
2. **Validación Angular de solo espacios**: `Validators.required` aceptaba `"   "` y el error aparecía recién en el backend. Se agregó `requeridoSinEspacios` y se recortan los valores antes del POST.
3. **Credenciales embebidas**: se reemplazaron por variables de entorno con valores por defecto.
4. **Riesgo abierto**: dos préstamos simultáneos podrían consumir el mismo último ejemplar; se recomienda bloqueo optimista (`@Version`) como trabajo futuro.

## Notas de compatibilidad

- Angular 22 usa **Vitest**; la cobertura se pide con `--coverage` (no `--code-coverage`).
- Cypress 16 usa `expose` para configuración pública; `env` queda reservado para secretos con `cy.env()`.
- Las pruebas de integración usan H2 (`src/test/resources/application.properties`) y no tocan PostgreSQL.
