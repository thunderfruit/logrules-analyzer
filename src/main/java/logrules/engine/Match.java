package logrules.engine;

/** A rule that matched a log line, with the field compared and the rule message. */
public record Match(int line, String ruleId, String field, String message) {
}
