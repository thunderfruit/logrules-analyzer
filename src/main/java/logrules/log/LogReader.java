package logrules.log;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import logrules.ast.Diagnostic;

/**
 * Strict reader for one fixed variant of Apache combined (RFS-04):
 * {@code IP ident user [date] "METHOD URI PROTOCOL" status size "referer" "user-agent"}.
 * Empty lines are counted and skipped; any other line that does not match is reported and skipped.
 */
public final class LogReader {
    private static final Pattern LINE = Pattern.compile(
            "^(\\S+) \\S+ \\S+ \\[[^\\]]+\\] \"([A-Z]+) (\\S+) HTTP/\\d(?:\\.\\d)?\" (\\d{3}) (\\d+|-) \"[^\"]*\" \"[^\"]*\"$");

    private LogReader() {
    }

    public static LogReadResult read(String text) {
        List<HttpEvent> events = new ArrayList<>();
        List<Diagnostic> malformed = new ArrayList<>();
        int empty = 0;
        String[] lines = text.split("\r?\n", -1);
        int count = lines.length - (text.endsWith("\n") ? 1 : 0);
        for (int i = 0; i < count; i++) {
            String line = lines[i];
            if (line.isBlank()) {
                empty++;
                continue;
            }
            Matcher m = LINE.matcher(line);
            if (m.matches()) {
                events.add(new HttpEvent(i + 1, m.group(2), m.group(3), Integer.parseInt(m.group(4))));
            } else {
                malformed.add(new Diagnostic(i + 1, 1, "line does not match the fixed Apache combined format"));
            }
        }
        return new LogReadResult(events, malformed, empty);
    }
}
