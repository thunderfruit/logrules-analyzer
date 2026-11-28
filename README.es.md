# LogRules (alcance reducido v2.0)

[English](README.md)

Analizador de registros HTTP con un lenguaje de reglas, en Java (JFlex + CUP). Proyecto del curso de Lenguajes Formales y Autómatas. Alcance y límites en `docs/01-scope.md`.

Lee un archivo de reglas y un log de acceso, y reporta qué líneas cumplen cada regla. Las coincidencias son textuales: no confirman ningún ataque.

**Estado:** proyecto de curso con alcance reducido; funciona y tiene pruebas, no es una herramienta de seguridad para producción.

## Captura

**Interfaz Swing tras analizar el log de ejemplo**

![Interfaz Swing tras analizar el log de ejemplo](docs/img/app.png)

## Cómo funciona

```
reglas ──► Lexer (JFlex) ──► Parser (CUP, LALR) ──► AST ──► Chequeo semántico ─┐
                                                                               ├─► Motor ──► Reporte
log ─────────────────────► LogReader (formato fijo) ──► eventos ───────────────┘
```

- **Lexer y parser** (`spec/rules.flex`, `spec/rules.cup`): gramática LALR sin conflictos.
- **Chequeo semántico**: IDs únicos y combinaciones válidas de campo, operador y valor.
- **LogReader**: formato Apache combined fijo. Las líneas mal formadas se reportan y no detienen la ejecución.
- **Motor**: evalúa cada regla por separado contra cada línea válida.

## Lenguaje de reglas

```
rule <id>: <campo> <operador> <valor> [nocase] msg "<texto>";
```

| Campo    | Operador   | Valor                    | `nocase` |
|----------|------------|--------------------------|----------|
| `uri`    | `contains` | cadena entre comillas    | permitido |
| `method` | `equals`   | `GET` o `POST`           | no |
| `status` | `equals`   | número de 100 a 599      | no |

Ejemplo (`data/samples/example.rules`):

```
rule R2: uri contains "../" msg "Textual match: path traversal";
rule R4: status equals 404 msg "Not found";
```

## Uso

Requiere Java 17 (se incluye el wrapper de Maven).

```bash
./build.sh           # regenera lexer y parser desde spec/, compila y corre las pruebas
./mvnw verify        # lo mismo sin regenerar (el código generado está en el repositorio)
java -cp "target/classes:lib/java_cup-runtime.jar" logrules.Main data/samples/example.rules data/samples/access.log
```

Salida con los ejemplos:

```
malformed line 7: line does not match the fixed Apache combined format
line 2  rule R1  field uri  Textual match: union select (as logged, URL-encoded)
...
--- summary ---
valid lines: 6
malformed lines: 1
empty lines: 1
matches: 6
```

Códigos de salida: `0` correcto, `1` reglas inválidas, `2` uso incorrecto o archivo ilegible.

## Interfaz gráfica (Swing)

```bash
./mvnw -q compile
java -cp "target/classes:lib/java_cup-runtime.jar" logrules.ui.LogRulesApp
```

Se abre desde la raíz del proyecto y carga los archivos de `data/samples/`. En IntelliJ basta ejecutar `logrules.ui.LogRulesApp`. Los botones 1 y 2 abren otros archivos; el 3 analiza. Las tarjetas de regla filtran el log, y las cajas de "Cómo lo hizo" muestran cada etapa. Una maqueta HTML del diseño está en `ui/mockup.html`.

## Estructura

- `spec/`: fuente de la gramática y el lexer. Es lo único que se edita; `./generate.sh` regenera `RulesLexer`, `RulesParser` y `RulesSym`.
- `src/main/java/logrules/`: paquetes `lexer`, `parser`, `ast`, `semantic`, `log`, `engine`, `report` y `Main`.
- `data/samples/`: reglas y log de ejemplo.
- `docs/`: alcance, requisitos, arquitectura, lenguaje y formato de log, plan de pruebas y limitaciones.

## Licencia

[MIT](LICENSE). Las librerías de `lib/` conservan sus propias licencias.
