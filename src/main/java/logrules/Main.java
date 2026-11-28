package logrules;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import logrules.ast.Diagnostic;
import logrules.engine.Engine;
import logrules.engine.Match;
import logrules.log.LogReadResult;
import logrules.log.LogReader;
import logrules.parser.RuleParser;
import logrules.report.Report;
import logrules.report.RunSummary;
import logrules.semantic.SemanticChecker;

/** Command-line entry point: {@code logrules RULES_FILE LOG_FILE}. Exit code 0 ok, 1 invalid rules, 2 usage or unreadable file. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length != 2) {
            err.println("Usage: logrules RULES_FILE LOG_FILE");
            return 2;
        }
        String rulesText;
        String logText;
        try {
            rulesText = Files.readString(Path.of(args[0]));
            logText = Files.readString(Path.of(args[1]));
        } catch (IOException e) {
            err.println("Cannot read file: " + e.getMessage());
            return 2;
        }
        RuleParser.Result parsed = RuleParser.parse(rulesText);
        List<Diagnostic> errors = parsed.ok() ? SemanticChecker.check(parsed.ast()) : parsed.errors();
        if (!errors.isEmpty()) {
            errors.forEach(d -> err.println("rule error " + d));
            return 1;
        }
        LogReadResult log = LogReader.read(logText);
        List<Match> matches = Engine.evaluate(parsed.ast().rules(), log.events());
        out.print(Report.format(matches, log.malformed(),
                new RunSummary(log.events().size(), log.malformed().size(), log.emptyLines(), matches.size())));
        return 0;
    }
}
