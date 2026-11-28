# 02. Requisitos

Todos son Must del alcance reducido. Un ID de prueba indica trabajo previsto, no una prueba ejecutada.

| ID | Dueño | Capacidad | Prueba | Aceptación |
| --- | --- | --- | --- | --- |
| RFS-01 | P1 | Tokens de reglas con posiciones | UT-LEX-001 | Tokens y errores coinciden con los fixtures |
| RFS-02 | P2 | Parser y AST tipado | UT-PAR-001 | Entradas válidas dan AST; errores indican ubicación |
| RFS-03 | P3 | Validación semántica básica | UT-SEM-001 | Detecta duplicados y combinaciones campo/operador/valor inválidas |
| RFS-04 | P1 | Lectura del formato fijo de log | UT-LOG-001 | Extrae método, URI y estado; distingue líneas erróneas y vacías |
| RFS-05 | P3 | Evaluación de las tres operaciones | UT-ENG-001 | Coincidencias y no coincidencias esperadas |
| RFS-06 | P4 | Reporte de consola e integración | IT-001 | El lote produce coincidencias y totales exactos |
| RNFS-01 | P4 | Build Java 17, JFlex/CUP y JUnit 5 | ST-001 | Se genera, compila y prueba con un comando |
| RNFS-02 | P2 | Cero conflictos CUP | ST-002 | La generación falla ante conflictos no permitidos |
| RNFS-03 | P4 | Seguridad y repetibilidad | ST-003 | Mismas entradas, mismos resultados; no se ejecutan payloads |

## Operaciones permitidas

| Campo | Operación | Política |
| --- | --- | --- |
| `uri` | `contains` | subcadena; `nocase` solo aquí |
| `method` | `equals` | igualdad exacta; valores iniciales GET y POST |
| `status` | `equals` | igualdad numérica entre 100 y 599 |

Cada regla tiene una condición; las reglas se evalúan por separado y una línea puede coincidir con varias (una coincidencia por pareja línea-regla).

## Errores

- Regla inválida: se informa y no se inicia el análisis.
- Línea de log inválida: se cuenta y se continúa. Línea vacía: se cuenta aparte y se omite.
- Archivo inaccesible: se detiene con un mensaje claro.

## Casos mínimos

Tokens y posiciones; cadena sin cerrar; error de sintaxis; ID duplicado; campo u operador no admitido; estado fuera de rango; log incompleto y línea vacía; `contains` con y sin coincidencia; `nocase`; igualdad de método y estado; múltiples coincidencias; archivo inaccesible; reporte con contadores exactos.
