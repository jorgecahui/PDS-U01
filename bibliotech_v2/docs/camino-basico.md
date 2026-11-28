# Método del camino básico

## registrarPrestamo(estudianteId, libroId)  (RN-03)

```java
Optional<Libro> libroOpt = libroRepository.findById(libroId);
if (libroOpt.isEmpty()) { ... }                                   // D1
Libro libro = libroOpt.get();
if (libro.getEjemplaresDisponibles() <= 0) { ... }                // D2
Estudiante estudiante = estudianteRepository.findById(estudianteId).orElseThrow(...);
if (!"ACTIVO".equals(estudiante.getEstado())) { ... }             // D3
if (prestamoRepository.countByEstudianteIdAndEstado(id,"ACTIVO") >= 3) { ... }  // D4
// baja ejemplar, guarda libro, crea y guarda préstamo
```

Grafo de flujo (nodos = bloques, aristas = flujo):

```mermaid
flowchart TD
  N1[1 buscar libro] --> D1{D1 existe?}
  D1 -- no --> E1[Error: libro no existe]
  D1 -- si --> D2{D2 ejemplares > 0?}
  D2 -- no --> E2[Error: sin ejemplares]
  D2 -- si --> N2[2 buscar estudiante] --> D3{D3 ACTIVO?}
  D3 -- no --> E3[Error: inactivo]
  D3 -- si --> D4{D4 activos < 3?}
  D4 -- no --> E4[Error: límite 3]
  D4 -- si --> N3[3 bajar ejemplar, guardar] --> FIN[Retorna préstamo]
```

V(G) = decisiones + 1 = 4 + 1 = **5**  (aristas − nodos + 2 = 5)

| Camino | Ruta | Entrada | Resultado esperado | Prueba |
|---|---|---|---|---|
| C1 | D1=no | libro inexistente | RecursoNoEncontradoException | c1_libroNoExiste |
| C2 | D1=si, D2=no | libro con 0 ejemplares | ReglaNegocioException | c2_sinEjemplares |
| C3 | D1,D2=si, D3=no | estudiante INACTIVO | ReglaNegocioException | c3_estudianteInactivo |
| C4 | D1,D2,D3=si, D4=no | 3 préstamos activos | ReglaNegocioException | c4_tresPrestamosActivos |
| C5 | todas = si | libro con 2, estudiante ACTIVO, 2 activos | préstamo ACTIVO, ejemplares −1 | c5_prestamoExitoso |

Nota: la búsqueda del estudiante usa `orElseThrow(lambda)`, que no cuenta como decisión del grafo.

## devolverLibro(prestamoId)  (RN-04)

Decisiones: D1 ¿el préstamo existe? · D2 ¿está ACTIVO?

```mermaid
flowchart TD
  A[buscar préstamo] --> D1{D1 existe?}
  D1 -- no --> E1[Error 404]
  D1 -- si --> D2{D2 ACTIVO?}
  D2 -- no --> E2[Error: ya devuelto]
  D2 -- si --> B[subir ejemplar, estado DEVUELTO] --> FIN[Retorna préstamo]
```

V(G) = 2 + 1 = **3**

| Camino | Ruta | Entrada | Resultado | Prueba |
|---|---|---|---|---|
| D1 | D1=no | id inexistente | RecursoNoEncontradoException | d1_prestamoNoExiste |
| D2 | D1=si, D2=no | préstamo DEVUELTO | ReglaNegocioException | d2_prestamoYaDevuelto |
| D3 | ambos = si | préstamo ACTIVO | DEVUELTO, ejemplares +1 | d3_devolucionExitosa |
