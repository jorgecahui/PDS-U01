# Pruebas de rendimiento con JMeter

## 1. Objetivo y alcance

Medir el comportamiento de los dos endpoints críticos de BiblioTech bajo concurrencia:

- `GET /api/libros`: catálogo consultado por la pantalla principal.
- `POST /api/prestamos`: registro de un préstamo (escritura con reglas RN-03).

Se agregó `PUT /api/prestamos/{id}/devolucion` para devolver el ejemplar en la misma iteración y mantener el escenario estable (cada estudiante tiene como máximo 3 préstamos activos por RN-03).

## 2. Plan JMeter

Archivo: [`performance/bibliotech.jmx`](../performance/bibliotech.jmx)

| Elemento | Configuración |
|---|---|
| Setup Thread Group | 1 hilo, 100 iteraciones: crea 100 estudiantes y 100 libros con ISBN/DNI únicos |
| Thread Group de carga | 20 usuarios, ramp-up 10 s, duración 60 s, loop infinito |
| Iteración | `GET /api/libros` → `POST /api/prestamos` → `PUT /api/prestamos/{id}/devolucion` |
| Think time | 300 ms entre iteraciones |
| Datos | Cada préstamo elige un par estudiante/libro aleatorio de los 100 creados |
| Aserciones | 200 en GET/PUT, 201 en POST; cualquier otro código cuenta como error |
| Parametrización | `-Jusers`, `-Jramp`, `-Jduration`, `-Jstudents`, `-Jhost`, `-Jport`, `-Jprotocol` |

El plan se validó primero con 5 usuarios, 20 estudiantes y 10 s: **0 errores**. Luego se ejecutó la corrida oficial.

## 3. Entorno de ejecución

| Elemento | Detalle |
|---|---|
| Fecha | 28/11/2026, 19:02 PET |
| JMeter | 5.6.3 |
| Java | 21.0.8 |
| Backend | Contenedor `bibliotech-backend:local` (Spring Boot 4.0.8) |
| Base de datos | PostgreSQL 17 en contenedor, volumen local |
| Frontend | Contenedor Nginx (no participa en la carga) |
| Hardware | Windows 11, Docker Desktop, misma máquina para JMeter y servidor |
| Catálogo | 250+ libros acumulados por las corridas de validación |

## 4. Resultados

Comando:

```powershell
jmeter -n -t performance/bibliotech.jmx `
  -l performance/resultados.jtl `
  -e -o performance/reporte `
  -Jusers=20 -Jramp=10 -Jduration=60 -Jstudents=100
```

| Transacción | Muestras | Errores | Avg (ms) | Mediana (ms) | p90 (ms) | p95 (ms) | p99 (ms) | Máx (ms) | Throughput (req/s) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| `GET /api/libros` | 1161 | 0 (0.00 %) | 7.9 | 7.0 | 12.0 | 13.0 | 21.4 | 43 | 19.51 |
| `POST /api/prestamos` | 1155 | 0 (0.00 %) | 15.8 | 13.0 | 24.0 | 27.0 | 51.0 | 174 | 19.51 |
| `PUT /api/prestamos/{id}/devolucion` | 1147 | 0 (0.00 %) | 13.2 | 11.0 | 22.0 | 24.0 | 30.5 | 128 | 19.50 |
| `POST /api/estudiantes` (setup) | 100 | 0 (0.00 %) | 10.1 | 9.0 | 11.0 | 12.9 | 65.6 | 66 | 30.66 |
| `POST /api/libros` (setup) | 100 | 0 (0.00 %) | 9.2 | 9.0 | 11.0 | 12.0 | 19.0 | 19 | 31.50 |
| **Total** | **3663** | **0 (0.00 %)** | **12.1** | **10.0** | **21.0** | **24.0** | **31.0** | **174** | **57.90** |

Evidencias:

- JTL crudo: [`performance/resultados.jtl`](../performance/resultados.jtl)
- Reporte HTML: [`docs/evidencias/jmeter-reporte.zip`](evidencias/jmeter-reporte.zip)
- Salida de consola: [`docs/evidencias/jmeter-ejecucion.txt`](evidencias/jmeter-ejecucion.txt)
- Tabla generada: [`performance/resumen-tabla.md`](../performance/resumen-tabla.md)

## 5. Análisis

1. **Cumple el objetivo**: 0 % de errores y p95 de 24 ms en la carga total. El endpoint más lento es `POST /api/prestamos` (p95 27 ms, p99 51 ms), consistente con la escritura en PostgreSQL y las reglas de negocio.
2. **Throughput estable**: 57.9 req/s con 20 usuarios y 300 ms de think time. La tasa por usuario (~2.9 req/s) coincide con el modelo: 3 peticiones por iteración + pausa.
3. **Cola de escritura**: el máximo de 174 ms en `POST` ocurre en picos de concurrencia; no hay errores ni timeouts. El pool Hikari del perfil `prod` es de 5 conexiones, suficiente para 20 usuarios en esta prueba.
4. **Lectura liviana**: `GET /api/libros` responde en 7.9 ms promedio, pero devuelve el catálogo completo sin paginación. Con 250+ libros el cuerpo crece; a mayor volumen conviene paginar.
5. **Riesgo funcional**: dos préstamos simultáneos podrían competir por el último ejemplar (condición de carrera detectada en la Unidad 1). La prueba de carga no la fuerza porque cada libro tiene 100 000 ejemplares; se recomienda bloqueo optimista (`@Version`).

## 6. Recomendaciones

| Acción | Prioridad | Impacto esperado |
|---|---|---|
| Paginar `GET /api/libros` (`page`, `size`) | Alta | Menos bytes y menor tiempo de respuesta con catálogos grandes |
| Añadir `@Version` a `Libro` y reintentar en conflicto | Alta | Evita sobreventa del último ejemplar |
| Subir `DB_POOL_SIZE` a 10–20 y medir de nuevo | Media | Mayor throughput en escrituras concurrentes |
| Añadir índice a `prestamos(estudiante_id, estado)` | Media | Acelera el conteo de préstamos activos de RN-03 |
| Probar 50 y 100 usuarios | Media | Encontrar el punto de saturación real |
| Cachear el catálogo (Caffeine/Redis) | Baja | Reduce carga a PostgreSQL en lecturas repetidas |

## 7. Reproducción

```powershell
# 1. Levantar el sistema
docker compose up -d --build

# 2. Ejecutar JMeter (con la instalación local)
jmeter -n -t performance/bibliotech.jmx `
  -l performance/resultados.jtl `
  -e -o performance/reporte `
  -Jusers=20 -Jramp=10 -Jduration=60 -Jstudents=100

# 3. Regenerar la tabla
python performance/resumir.py
```
