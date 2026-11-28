package logrules.report;

import java.util.List;
import logrules.ast.Diagnostic;
import logrules.engine.Match;

/** Plain-text console report: one line per match, then the totals (RFS-06). */
public final class Report {
    private Report() {
    }

    public static String format(List<Match> matches, List<Diagnostic> malformed, RunSummary s) {
        StringBuilder sb = new StringBuilder();
        for (Diagnostic d : malformed) {
            sb.append("malformed line ").append(d.line()).append(": ").append(d.message()).append('\n');
        }
        for (Match m : matches) {
            sb.append(String.format("line %d  rule %s  field %s  %s%n", m.line(), m.ruleId(), m.field(), m.message()));
        }
        sb.append("--- summary ---\n");
        sb.append("valid lines: ").append(s.validLines()).append('\n');
        sb.append("malformed lines: ").append(s.malformedLines()).append('\n');
        sb.append("empty lines: ").append(s.emptyLines()).append('\n');
        sb.append("matches: ").append(s.matches()).append('\n');
        return sb.toString();
    }
}
