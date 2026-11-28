package logrules.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import logrules.log.HttpEvent;
import logrules.parser.RuleParser;

class EngineTest {
    private static List<Match> run(String rules, HttpEvent... events) {
        return Engine.evaluate(RuleParser.parse(rules).ast().rules(), List.of(events));
    }

    @Test
    @DisplayName("UT-ENG-001 contains with and without match, case sensitivity and nocase")
    void contains() {
        HttpEvent e = new HttpEvent(1, "GET", "/x?q=UNION SELECT", 200);
        assertTrue(run("rule R1: uri contains \"union select\" msg \"m\";", e).isEmpty());
        assertEquals(1, run("rule R1: uri contains \"union select\" nocase msg \"m\";", e).size());
        assertEquals(1, run("rule R1: uri contains \"UNION\" msg \"m\";", e).size());
        assertTrue(run("rule R1: uri contains \"../\" msg \"m\";", e).isEmpty());
    }

    @Test
    @DisplayName("UT-ENG-002 method and status equality")
    void equality() {
        HttpEvent e = new HttpEvent(7, "POST", "/", 404);
        assertEquals(1, run("rule R1: method equals POST msg \"m\";", e).size());
        assertTrue(run("rule R1: method equals GET msg \"m\";", e).isEmpty());
        assertEquals(1, run("rule R1: status equals 404 msg \"m\";", e).size());
        assertTrue(run("rule R1: status equals 200 msg \"m\";", e).isEmpty());
    }

    @Test
    @DisplayName("UT-ENG-003 one match per (line, rule) pair, in line order")
    void multipleMatches() {
        List<Match> m = run("rule R1: method equals GET msg \"a\"; rule R2: status equals 404 msg \"b\";",
                new HttpEvent(1, "GET", "/", 404), new HttpEvent(2, "GET", "/", 200));
        assertEquals(List.of(new Match(1, "R1", "method", "a"), new Match(1, "R2", "status", "b"), new Match(2, "R1", "method", "a")), m);
    }
}
