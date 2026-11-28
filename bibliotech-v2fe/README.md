# BiblioTech — Frontend (Angular 22)

Interfaz del sistema de biblioteca. Contiene las dos pantallas del producto y sus pruebas de componente, servicio y E2E.

## Pantallas

- `/libros`: catálogo y registro de libros (RN-01).
- `/prestamos`: registro de estudiante (RN-02), registro de préstamo (RN-03) y devolución (RN-04).

El backend debe estar en `http://localhost:8080`. Los servicios apuntan a esa URL.

## Ejecutar

```powershell
npm install
npx ng serve
```

Abrir `http://localhost:4200`.

## Pruebas

```powershell
npx ng test --watch=false --coverage
```

En Angular 22 el runner es **Vitest** y la opción de cobertura es `--coverage` (no `--code-coverage`).

Cobertura actual: **93.67 % de líneas**, **91.56 % de ramas** y 23 pruebas en verde.

## E2E con Cypress

Con el backend y `ng serve` levantados:

```powershell
npx cypress run
```

| Flujo | Archivo |
|---|---|
| 1. Registrar libro y verlo en la lista | `cypress/e2e/flujo1-libro.cy.ts` |
| 2. Registrar estudiante y rechazar DNI duplicado | `cypress/e2e/flujo2-estudiante.cy.ts` |
| 3. Prestar un libro y ver bajar sus ejemplares | `cypress/e2e/flujo3-prestamo.cy.ts` |

Cypress 16 usa `expose` para configuración pública. El valor `apiUrl` está en `cypress.config.ts` y se lee con `Cypress.expose('apiUrl')`.

## Estructura

```text
src/app/
├── components/libros/       # Pantalla 1 + pruebas
├── components/prestamos/    # Pantalla 2 + pruebas
├── models/libro.ts
└── services/                # LibroService, Prestamo, EstudianteService, validadores
```
