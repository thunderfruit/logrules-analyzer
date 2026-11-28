# 04. Lenguaje de reglas y formato de log

## 1. Tokens

| Token | Lexema | Ejemplo |
| --- | --- | --- |
| `RULE` | `rule` | `rule` |
| `NOCASE` | `nocase` | `nocase` |
| `MSG` | `msg` | `msg` |
| `COLON`, `SEMI` | `:` `;` | |
| `IDENT` | `[a-zA-Z_][a-zA-Z0-9_]*` | `R1`, `uri`, `contains`, `GET` |
| `NUMBER` | `[0-9]+` | `404` |
| `STRING` | comillas dobles, escape con `\` | `"union%20select"` |

Comentarios con `#` hasta el fin de línea; espacios y saltos se ignoran. Un carácter ilegal o una cadena sin cerrar se informa con `línea:columna` y el análisis léxico continúa.

## 2. Gramática (EBNF)

```
rule_file = { rule } ;
rule      = "rule" IDENT ":" IDENT IDENT value [ "nocase" ] "msg" STRING ";" ;
value     = STRING | NUMBER | IDENT ;
```

Campo y operador son `IDENT`; la semántica los valida (así el error dice "campo no permitido" en lugar de un error de sintaxis). La gramática LALR tiene **0 conflictos**.

## 3. Reglas semánticas

| Campo | Operador | Valor | Notas |
| --- | --- | --- | --- |
| `uri` | `contains` | `STRING` no vacío | `nocase` permitido solo aquí |
| `method` | `equals` | `GET` o `POST` | |
| `status` | `equals` | `NUMBER` de 100 a 599 | |

Además, el ID debe ser único. Ejemplo:

```
rule R1: uri contains "union%20select" nocase msg "Textual match: union select";
```

## 4. Formato fijo del log (variante de Apache combined)

```
IP ident user [fecha] "MÉTODO URI HTTP/x.y" estado tamaño "referer" "user-agent"
```

- `tamaño` es un número o `-`. El método va en mayúsculas.
- Se obtienen método, URI y estado (entero). La URI se compara **tal como está registrada**: no hay decodificación URL, por eso una regla debe escribir `union%20select` si el log guarda la URI codificada.
- Línea vacía: se cuenta aparte y se omite. Línea que no coincide: se informa con su número y se continúa.
- No se promete compatibilidad con otros formatos de Apache ni de Nginx.

## 5. Salida

```
malformed line N: <causa>
line N  rule ID  field CAMPO  MENSAJE
--- summary ---
valid lines / malformed lines / empty lines / matches
```

Primero se listan las líneas erróneas, luego las coincidencias en orden de línea y de regla.

## 6. Registro de conflictos de CUP

Sin conflictos desde la primera generación (2026-11-03). Cada conflicto futuro se anota aquí con su solución.
