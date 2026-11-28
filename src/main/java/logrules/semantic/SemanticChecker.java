package logrules.semantic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import logrules.ast.Diagnostic;
import logrules.ast.Rule;
import logrules.ast.RuleFile;
import logrules.ast.Value;

/** Basic validation of a parsed rule file (RFS-03): unique IDs and allowed field/operator/value combinations. */
public final class SemanticChecker {
    private SemanticChecker() {
    }

    public static List<Diagnostic> check(RuleFile file) {
        List<Diagnostic> errors = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (Rule r : file.rules()) {
            if (!ids.add(r.id())) {
                errors.add(new Diagnostic(r.line(), r.column(), "duplicate rule ID " + r.id()));
            }
            checkCondition(r, errors);
        }
        return errors;
    }

    private static void checkCondition(Rule r, List<Diagnostic> errors) {
        String expectedOp = switch (r.field()) {
            case "uri" -> "contains";
            case "method", "status" -> "equals";
            default -> null;
        };
        if (expectedOp == null) {
            errors.add(new Diagnostic(r.line(), r.column(), r.id() + ": field '" + r.field() + "' is not allowed (uri, method, status)"));
            return;
        }
        if (!r.operator().equals(expectedOp)) {
            errors.add(new Diagnostic(r.line(), r.column(), r.id() + ": operator '" + r.operator() + "' is not allowed for " + r.field() + " (use " + expectedOp + ")"));
            return;
        }
        if (r.nocase() && !r.field().equals("uri")) {
            errors.add(new Diagnostic(r.line(), r.column(), r.id() + ": nocase is only allowed with uri contains"));
        }
        Value v = r.value();
        switch (r.field()) {
            case "uri" -> {
                if (v.kind() != Value.Kind.STRING || v.text().isEmpty()) {
                    errors.add(new Diagnostic(r.line(), r.column(), r.id() + ": uri needs a non-empty quoted string"));
                }
            }
            case "method" -> {
                if (v.kind() != Value.Kind.IDENT || !(v.text().equals("GET") || v.text().equals("POST"))) {
                    errors.add(new Diagnostic(r.line(), r.column(), r.id() + ": method must be GET or POST"));
                }
            }
            default -> {
                if (v.kind() != Value.Kind.NUMBER || v.text().length() > 3 || Integer.parseInt(v.text()) < 100 || Integer.parseInt(v.text()) > 599) {
                    errors.add(new Diagnostic(r.line(), r.column(), r.id() + ": status must be a number between 100 and 599"));
                }
            }
        }
    }
}
