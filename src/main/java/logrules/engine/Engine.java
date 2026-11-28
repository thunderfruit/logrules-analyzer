package logrules.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import logrules.ast.Rule;
import logrules.log.HttpEvent;

/** Evaluates every rule independently against every event (RFS-05): one Match per (line, rule) pair. */
public final class Engine {
    private Engine() {
    }

    public static List<Match> evaluate(List<Rule> rules, List<HttpEvent> events) {
        List<Match> matches = new ArrayList<>();
        for (HttpEvent e : events) {
            for (Rule r : rules) {
                if (matches(r, e)) {
                    matches.add(new Match(e.lineNumber(), r.id(), r.field(), r.message()));
                }
            }
        }
        return matches;
    }

    static boolean matches(Rule r, HttpEvent e) {
        String v = r.value().text();
        return switch (r.field()) {
            case "uri" -> r.nocase() ? e.uri().toLowerCase(Locale.ROOT).contains(v.toLowerCase(Locale.ROOT)) : e.uri().contains(v);
            case "method" -> e.method().equals(v);
            case "status" -> e.status() == Integer.parseInt(v);
            default -> false;
        };
    }
}
