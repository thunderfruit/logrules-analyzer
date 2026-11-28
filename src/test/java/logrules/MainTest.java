package logrules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String... args) {
        return Main.run(args, new PrintStream(out), new PrintStream(err));
    }

    @Test
    @DisplayName("UT-CLI-001 wrong arguments give usage and exit code 2")
    void usage() {
        assertEquals(2, run("only-one"));
        assertTrue(err.toString().contains("Usage"));
    }

    @Test
    @DisplayName("UT-CLI-002 inaccessible file stops with a clear message")
    void inaccessible() {
        assertEquals(2, run("/no/such/rules", "/no/such/log"));
        assertTrue(err.toString().startsWith("Cannot read file"));
    }

    @Test
    @DisplayName("UT-CLI-003 invalid rules stop before the analysis (exit code 1, nothing on stdout)")
    void invalidRules(@TempDir Path dir) throws Exception {
        Path rules = Files.writeString(dir.resolve("r.rules"), "rule R1: host equals \"a\" msg \"m\";");
        Path log = Files.writeString(dir.resolve("a.log"), "");
        assertEquals(1, run(rules.toString(), log.toString()));
        assertTrue(err.toString().contains("not allowed"));
        assertEquals("", out.toString());
    }
}
