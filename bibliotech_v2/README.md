# BiblioTech — Backend (Spring Boot)

API REST del sistema de biblioteca. Implementa RN-01 a RN-04 y expone los endpoints de libros, estudiantes y préstamos.

## Requisitos

- Java 21
- PostgreSQL 17 (o H2 solo para las pruebas automáticas)
- Maven Wrapper incluido

## Base de datos

```sql
CREATE DATABASE bibliotech_db;
```

Configuración por defecto en `src/main/resources/application.properties`:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/bibliotech_db}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:123456}
```

Se puede sobrescribir con las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.

## Ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`.

## Endpoints

| Método | Ruta | Regla |
|---|---|---|
| GET | `/api/libros` | RN-01 |
| GET | `/api/libros/{id}` | RN-01 |
| POST | `/api/libros` | RN-01 |
| POST | `/api/estudiantes` | RN-02 |
| POST | `/api/prestamos?estudianteId=&libroId=` | RN-03 |
| PUT | `/api/prestamos/{id}/devolucion` | RN-04 |

## Pruebas

```powershell
.\mvnw.cmd test       # unitarias, camino básico y Mockito
.\mvnw.cmd verify     # + @WebMvcTest, @SpringBootTest y JaCoCo
```

Reporte de cobertura: `target/site/jacoco/index.html`.

| Nivel | Clases | Cantidad |
|---|---|---:|
| Unitarias | `LibroValidatorTest`, `EstudianteValidatorTest` | 13 |
| Camino básico | `CaminoBasicoTest` | 8 |
| Mockito | `PrestamoServiceTest`, `LibroEstudianteServiceTest` | 16 |
| Controlador | `LibroControllerIT` | 6 |
| Integración | `FlujoPrestamoIT`, `BibliotechV2ApplicationTests` | 6 |

Cobertura actual: **86.13 % de líneas** y **91.95 % de instrucciones**.

## Documentación

- `docs/camino-basico.md`: grafos, V(G) y caminos de RN-03/RN-04.
- `docs/casos-prueba.xlsx`: matriz de casos CP01–CP09, API, Angular, E2E y RN-03/04.
- `docs/resultados.md`: resultados por nivel, cobertura y hallazgos.
- `docs/informe.pdf`: informe del producto.
- `postman/coleccion.json`: colección para `newman run`.
