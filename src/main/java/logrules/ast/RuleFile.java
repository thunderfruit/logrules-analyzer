package logrules.ast;

import java.util.List;

/** The parsed rule file. */
public record RuleFile(List<Rule> rules) {
}
