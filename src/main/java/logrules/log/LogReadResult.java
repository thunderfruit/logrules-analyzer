package logrules.log;

import java.util.List;
import logrules.ast.Diagnostic;

/** Events read from a log plus counters of malformed and empty lines (RFS-04). */
public record LogReadResult(List<HttpEvent> events, List<Diagnostic> malformed, int emptyLines) {
}
