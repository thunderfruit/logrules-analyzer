package logrules.ast;

/** One rule: a single condition (field, operator, value, optional nocase) and a message. Position of the ID. */
public record Rule(String id, String field, String operator, Value value, boolean nocase, String message,
                   int line, int column) {
}
