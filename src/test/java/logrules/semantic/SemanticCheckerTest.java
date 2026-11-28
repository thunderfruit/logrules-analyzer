package logrules.semantic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import logrules.ast.Diagnostic;
import logrules.parser.RuleParser;

class SemanticCheckerTest {
    private static List<Diagnostic> check(String rules) {
        return SemanticChecker.check(RuleParser.parse(rules).ast());
    }

    @Test
    @DisplayName("UT-SEM-001 valid rules have no errors")
    void valid() {
        assertTrue(check("rule R1: uri contains \"a\" msg \"m\"; rule R2: method equals GET msg \"m\"; rule R3: status equals 599 msg \"m\";").isEmpty());
    }

    @Test
    @DisplayName("UT-SEM-002 duplicate ID")
    void duplicateId() {
        List<Diagnostic> e = check("rule R1: status equals 200 msg \"m\";\nrule R1: status equals 404 msg \"m\";");
        assertEquals(1, e.size());
        assertEquals("2:6: duplicate rule ID R1", e.get(0).toString());
    }

    @Test
    @DisplayName("UT-SEM-003 field, operator and value combinations")
    void invalidCombinations() {
        assertEquals(1, check("rule R1: host equals \"a\" msg \"m\";").size());
        assertEquals(1, check("rule R1: uri equals \"a\" msg \"m\";").size());
        assertEquals(1, check("rule R1: status contains 200 msg \"m\";").size());
        assertEquals(1, check("rule R1: method equals DELETE msg \"m\";").size());
        assertEquals(1, check("rule R1: uri contains 5 msg \"m\";").size());
        assertEquals(1, check("rule R1: uri contains \"\" msg \"m\";").size());
    }

    @Test
    @DisplayName("UT-SEM-004 status range and nocase scope")
    void statusAndNocase() {
        assertEquals(1, check("rule R1: status equals 99 msg \"m\";").size());
        assertEquals(1, check("rule R1: status equals 600 msg \"m\";").size());
        assertEquals(1, check("rule R1: status equals 12345 msg \"m\";").size());
        assertEquals(1, check("rule R1: status equals 200 nocase msg \"m\";").size());
    }
}
