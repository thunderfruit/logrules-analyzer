package logrules.lexer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import logrules.parser.RulesSym;

class RulesLexerTest {
    private static List<java_cup.runtime.Symbol> lex(RulesLexer l) throws Exception {
        List<java_cup.runtime.Symbol> out = new ArrayList<>();
        for (java_cup.runtime.Symbol s = l.next_token(); s.sym != RulesSym.EOF; s = l.next_token()) {
            out.add(s);
        }
        return out;
    }

    @Test
    @DisplayName("UT-LEX-001 tokens and positions")
    void tokensAndPositions() throws Exception {
        RulesLexer l = new RulesLexer(new StringReader("rule R1: status equals 404\nmsg \"x\";"));
        List<java_cup.runtime.Symbol> t = lex(l);
        assertEquals(9, t.size());
        assertEquals(RulesSym.RULE, t.get(0).sym);
        assertEquals(RulesSym.NUMBER, t.get(5).sym);
        assertEquals(1, t.get(5).left);
        assertEquals(24, t.get(5).right);
        assertEquals(RulesSym.MSG, t.get(6).sym);
        assertEquals(2, t.get(6).left);
        assertEquals(1, t.get(6).right);
        assertEquals(0, l.errors.size());
    }

    @Test
    @DisplayName("UT-LEX-002 unterminated string and illegal character are reported with position")
    void lexicalErrors() throws Exception {
        RulesLexer l = new RulesLexer(new StringReader("rule R1: uri contains \"abc\n@"));
        lex(l);
        assertEquals("1:23: unterminated string", l.errors.get(0).toString());
        assertEquals("2:1: illegal character '@'", l.errors.get(1).toString());
    }

    @Test
    @DisplayName("UT-LEX-003 comments and escapes")
    void commentsAndEscapes() throws Exception {
        RulesLexer l = new RulesLexer(new StringReader("# note\n\"a\\\"b\""));
        List<java_cup.runtime.Symbol> t = lex(l);
        assertEquals(1, t.size());
        assertEquals("a\"b", t.get(0).value);
    }
}
