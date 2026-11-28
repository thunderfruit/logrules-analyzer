# 01. Alcance (versión reducida v2.0)

Fecha: 2026-11-03. Fuente: `WAF-Lite_Estructura_Simplificada.pdf` (nombre original del plan).

## Qué es

Programa de consola en Java que lee un archivo de reglas, verifica que estén bien escritas, analiza un archivo de logs HTTP y muestra coincidencias explicables. Cadena de compilación pequeña: lexer (JFlex), parser (CUP), AST y validación semántica. LogRules no es un firewall: no bloquea tráfico ni certifica ataques.

## Se mantiene

| Elemento | Límite |
| --- | --- |
| Lexer JFlex y parser CUP para reglas | un solo parser, cero conflictos CUP |
| AST pequeño y validación básica | ID duplicado, campo/operador/valor inválidos |
| Lector de logs | una variante fija de Apache combined, lector Java estricto (sin segundo lexer) |
| Comparaciones | `uri contains`, `method equals`, `status equals` |
| Salida | coincidencias por línea y regla, y resumen de totales |
| Datos | muestras manuales con resultado esperado |

## Se corta (respecto a la versión completa)

- Gramática y verificación SQL, huellas de tokens, anomalías entre reglas.
- Varios formatos de log, parámetros POST, cuerpos HTTP, decodificación URL, extracción de parámetros.
- IP/CIDR, puertos, regex del usuario, AND/OR, condiciones anidadas, precedencia.
- Puntaje acumulado, veredicto de bloqueo, perfil de tráfico aprendido, lista blanca.
- CSIC 2010, baselines (libinjection, ModSecurity), dashboard, meta de 10 000 líneas/s, cobertura mínima de 70 %.
- Captura en vivo, base de datos, servidor web, aprendizaje automático, ejecución de payloads.

## Objetivos verificables

1. Reconocer los tokens con línea y columna.
2. Construir el AST y señalar errores sintácticos.
3. Rechazar reglas con ID duplicado, campo u operador no permitido o valor incompatible.
4. Evaluar reglas sobre un lote manual y producir exactamente las coincidencias esperadas.
5. Explicar en la demo qué aporta cada etapa de la cadena de compilación.

## Regla de contención

"union select" solo produce una coincidencia textual, nunca una detección confirmada de SQLi. No se agregan extensiones antes de terminar y probar el recorrido principal. Si el equipo se retrasa se renegocia el alcance con evidencia, no se agrega trabajo.
