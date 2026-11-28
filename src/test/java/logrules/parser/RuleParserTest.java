package logrules.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import logrules.ast.Rule;

class RuleParserTest {
    @Test
    @DisplayName("UT-PAR-001 valid rules produce the AST")
    void validRules() {
        RuleParser.Result r = RuleParser.parse("rule R1: uri contains \"a\" nocase msg \"m\";\nrule R2: status equals 404 msg \"n\";");
        assertTrue(r.ok());
        Rule first = r.ast().rules().get(0);
        assertEquals("R1", first.id());
        assertEquals("uri", first.field());
        assertEquals("contains", first.operator());
        assertEquals("a", first.value().text());
        assertTrue(first.nocase());
        assertEquals("m", first.message());
        assertFalse(r.ast().rules().get(1).nocase());
    }

    @Test
    @DisplayName("UT-PAR-002 syntax error reports line, column and expected tokens")
    void syntaxError() {
        RuleParser.Result r = RuleParser.parse("rule R1: uri contains \"a\" msg\n \"m\" nocase;");
        assertFalse(r.ok());
        assertEquals("2:6: syntax error: found NOCASE, expected one of: SEMI", r.errors().get(0).toString());
    }

    @Test
    @DisplayName("UT-PAR-005 syntax error at end of file is placed at the last token")
    void errorAtEndOfFile() {
        RuleParser.Result r = RuleParser.parse("rule R1: status equals 404\nmsg \"m\"");
        assertEquals(2, r.errors().get(0).line());
        assertTrue(r.errors().get(0).message().contains("found end of file"));
    }

    @Test
    @DisplayName("UT-PAR-003 missing msg is a syntax error")
    void missingMessage() {
        assertFalse(RuleParser.parse("rule R1: uri contains \"a\";").ok());
    }

    @Test
    @DisplayName("UT-PAR-004 empty file parses to no rules")
    void emptyFile() {
        RuleParser.Result r = RuleParser.parse("# nothing\n");
        assertTrue(r.ok());
        assertEquals(0, r.ast().rules().size());
    }
}
