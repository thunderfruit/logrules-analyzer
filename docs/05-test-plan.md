# 05. Plan de pruebas

## 1. Estrategia

JUnit 5. Cada integrante escribe las pruebas de su módulo (`@DisplayName` empieza con el ID). Las pruebas de integración terminan en `IT` y las ejecuta `maven-failsafe`. Datos pequeños y manuales en `data/samples/`. La cobertura mínima y el rendimiento se retiraron como compromisos; JaCoCo no está configurado.

## 2. Catálogo y trazabilidad

| ID de prueba | Requisito | Qué comprueba | Estado (2026-11-03) |
| --- | --- | --- | --- |
| UT-LEX-001 | RFS-01 | Tokens y posiciones línea:columna | pasa |
| UT-LEX-002 | RFS-01 | Cadena sin cerrar y carácter ilegal, con posición | pasa |
| UT-LEX-003 | RFS-01 | Comentarios y escapes | pasa |
| UT-PAR-001 | RFS-02 | Reglas válidas producen el AST | pasa |
| UT-PAR-002 | RFS-02 | Error de sintaxis con línea, columna y token esperado | pasa |
| UT-PAR-005 | RFS-02 | Error al final del archivo se ubica en el último token | pasa |
| UT-PAR-003 | RFS-02 | Falta `msg` es error de sintaxis | pasa |
| UT-PAR-004 | RFS-02 | Archivo vacío o solo comentarios | pasa |
| UT-SEM-001 | RFS-03 | Reglas válidas sin errores | pasa |
| UT-SEM-002 | RFS-03 | ID duplicado | pasa |
| UT-SEM-003 | RFS-03 | Campo, operador o valor inválido | pasa |
| UT-SEM-004 | RFS-03 | Estado fuera de 100-599 y `nocase` fuera de `uri` | pasa |
| UT-LOG-001 | RFS-04 | Extrae método, URI y estado | pasa |
| UT-LOG-002 | RFS-04 | Línea incompleta y línea vacía contadas y omitidas | pasa |
| UT-LOG-003 | RFS-04 | Tamaño `-` y finales CRLF | pasa |
| UT-ENG-001 | RFS-05 | `contains` con y sin coincidencia, mayúsculas y `nocase` | pasa |
| UT-ENG-002 | RFS-05 | Igualdad de método y de estado | pasa |
| UT-ENG-003 | RFS-05 | Varias coincidencias, una por pareja línea-regla | pasa |
| UT-CLI-001 | RFS-06 | Argumentos incorrectos: uso y código 2 | pasa |
| UT-CLI-002 | RFS-06 | Archivo inaccesible: mensaje claro | pasa |
| UT-CLI-003 | RNFS-03 | Reglas inválidas: nada en la salida estándar, código 1 | pasa |
| IT-001 | RFS-06 | El lote de muestra da exactamente `expected-report.txt` | pasa |
| ST-001 | RNFS-01 | `./build.sh` genera, compila y prueba | pasa (ver bitácora) |
| ST-002 | RNFS-02 | `generate.sh` con `cup -expect 0` aborta ante conflictos | pasa, 0 conflictos |
| ST-003 | RNFS-03 | Dos corridas dan la misma salida; no se ejecutan payloads | pasa (IT-001 corre dos veces) |

Estado de las 22 pruebas automáticas: 21 unitarias y 1 de integración, todas en verde con `./mvnw verify`.

## 3. Casos mínimos del plan (cobertura)

Tokens y posiciones, cadena sin cerrar, error de sintaxis, ID duplicado, campo u operador no admitido, estado fuera de rango, log incompleto y línea vacía, `contains` con y sin coincidencia, `nocase`, igualdad de método y estado, múltiples coincidencias, archivo inaccesible, reporte con contadores exactos: todos cubiertos por las pruebas de la tabla.

## 4. Datos

`data/samples/example.rules` (4 reglas), `data/samples/access.log` (6 válidas, 1 vacía, 1 errónea), `data/samples/expected-report.txt` (revisado a mano línea por línea). Texto inerte: ninguna URI se envía a una aplicación.

## 5. Seguridad

No se ejecutan payloads ni se abren conexiones. Las cadenas como `union select` son texto en archivos de muestra y solo producen coincidencias textuales.

## 6. Pendiente de otra persona

Revisión de los cambios entre módulos por un segundo integrante (parte de la definición de terminado).
