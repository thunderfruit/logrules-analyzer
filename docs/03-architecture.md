# 03. Arquitectura

## 1. Pipeline

```
rules file --> RulesLexer (JFlex) --> RulesParser (CUP) --> AST --> SemanticChecker --+
                                                                                       +--> Engine --> Report (console)
log file   --> LogReader (strict Java reader) --> HttpEvent list ----------------------+
```

Si las reglas son inválidas (léxico, sintaxis o semántica) se informan y el análisis no empieza (código de salida 1). Si el archivo no se puede leer, el programa se detiene con un mensaje (código 2).

## 2. Módulos y dueños

| Paquete | Responsabilidad | Dueño |
| --- | --- | --- |
| `logrules.lexer` (`spec/rules.flex`) | Tokens de reglas con línea y columna; errores léxicos sin detener el análisis | P1 |
| `logrules.log` | `LogReader`: formato fijo de log, cuenta líneas erróneas y vacías | P1 |
| `logrules.parser` (`spec/rules.cup`) | Gramática LALR, AST, errores con tokens esperados | P2 |
| `logrules.ast` | `Rule`, `Value`, `RuleFile`, `Diagnostic` (solo datos) | P2 |
| `logrules.semantic` | `SemanticChecker`: ID duplicado, campo/operador/valor | P3 |
| `logrules.engine` | `Engine`: evalúa cada regla contra cada evento | P3 |
| `logrules.report` y `Main` | Reporte de consola, contadores, build y CI | P4 |

## 3. Contratos

| Contrato | Datos |
| --- | --- |
| Token (símbolo CUP) | tipo, valor, línea (`left`) y columna (`right`), 1-based; EOF distinto de error léxico |
| `Rule` | ID, campo, operador, `Value` (STRING, NUMBER o IDENT), `nocase`, mensaje, posición del ID |
| `Diagnostic` | línea, columna, mensaje |
| `HttpEvent` | número de línea, método, URI tal como está en el log, estado entero |
| `Match` | línea, ID de regla, campo, mensaje |
| `RunSummary` | líneas válidas, erróneas, vacías, coincidencias |

Cambiar un contrato exige actualizar este documento en el mismo cambio.

## 4. Decisiones (ADR)

- **ADR-01, Maven con wrapper:** una orden construye y prueba (`./build.sh` o `./mvnw verify`). El código generado se versiona para que `./mvnw verify` funcione sin JFlex ni CUP instalados.
- **ADR-02, JFlex + CUP (LALR):** el curso lo pide; cero conflictos (`cup -expect 0` en `generate.sh`).
- **ADR-03, análisis offline por lotes:** sin captura en vivo ni bloqueo.
- **ADR-04, lector de log en Java:** un formato fijo se lee mejor con una expresión regular estricta que con un segundo lexer; se evita una gramática más.
- **ADR-05, una condición por regla, sin puntaje:** reduce la gramática a una producción principal y hace cada alerta explicable.
- **Retirado respecto a la versión completa:** gramática SQL, huellas, perfil de tráfico, puntaje y veredicto, formatos múltiples.
