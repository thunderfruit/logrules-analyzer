# LogRules

[Español](README.es.md)

An analyzer of HTTP access logs with its own rule language, in Java (JFlex + CUP). It reads a rules file and an access log and reports which lines match each rule. Matches are textual: they do not confirm an attack.

**Status:** course project (Formal Languages and Automata) with a reduced scope. It works and has tests; it is not a production security tool. The interface and `docs/` are in Spanish.

## Screenshot

**Swing interface after analyzing the sample log**

![Swing interface after analyzing the sample log](docs/img/app.png)

## How it works

```
rules ──► Lexer (JFlex) ──► Parser (CUP, LALR) ──► AST ──► Semantic check ─┐
                                                                           ├─► Engine ──► Report
log ─────────────────────► LogReader (fixed format) ──► events ────────────┘
```

- **Lexer and parser** (`spec/rules.flex`, `spec/rules.cup`): LALR grammar without conflicts.
- **Semantic check:** unique IDs and valid combinations of field, operator and value.
- **LogReader:** fixed Apache combined format. Malformed lines are reported and do not stop the run.
- **Engine:** evaluates each rule independently against each valid line.

## Rule language

```
rule <id>: <field> <operator> <value> [nocase] msg "<text>";
```

| Field    | Operator   | Value                   | `nocase` |
|----------|------------|-------------------------|----------|
| `uri`    | `contains` | quoted string           | allowed |
| `method` | `equals`   | `GET` or `POST`         | no |
| `status` | `equals`   | number from 100 to 599  | no |

## Usage

Requires Java 17 (the Maven wrapper is included).

```bash
./build.sh           # regenerate lexer and parser from spec/, compile and test
./mvnw verify        # same without regenerating (generated code is committed)
java -cp "target/classes:lib/java_cup-runtime.jar" logrules.Main data/samples/example.rules data/samples/access.log
```

Exit codes: `0` success, `1` invalid rules, `2` wrong usage or unreadable file.

Graphical interface:

```bash
./mvnw -q compile
java -cp "target/classes:lib/java_cup-runtime.jar" logrules.ui.LogRulesApp
```

## Structure

- `spec/`: grammar and lexer source, the only files to edit; `./generate.sh` regenerates the Java code.
- `src/main/java/logrules/`: `lexer`, `parser`, `ast`, `semantic`, `log`, `engine`, `report` and `Main`.
- `data/samples/`: sample rules and log.
- `docs/`: scope, requirements, architecture, language and log format, test plan and limitations.

## License

[MIT](LICENSE). Libraries in `lib/` keep their own licenses.
