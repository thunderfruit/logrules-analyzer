package logrules.ast;

/** An error found while reading rules or logs. Positions are 1-based. */
public record Diagnostic(int line, int column, String message) {
    @Override
    public String toString() {
        return line + ":" + column + ": " + message;
    }
}
