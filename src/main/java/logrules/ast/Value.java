package logrules.ast;

/** The value of a rule condition: a quoted string, a number or a bare word such as GET. */
public record Value(Kind kind, String text) {
    public enum Kind { STRING, NUMBER, IDENT }
}
