package logrules.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import logrules.Main;

/** The sample batch must produce exactly data/samples/expected-report.txt, twice (repeatable). */
class IntegrationIT {
    private static String run() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int code = Main.run(new String[] {"data/samples/example.rules", "data/samples/access.log"}, new PrintStream(out), System.err);
        assertEquals(0, code);
        return out.toString();
    }

    @Test
    @DisplayName("IT-001 / ST-003 the sample batch gives the exact expected report and is repeatable")
    void sampleBatch() throws Exception {
        String expected = Files.readString(Path.of("data/samples/expected-report.txt"));
        assertEquals(expected, run());
        assertEquals(expected, run());
    }
}
