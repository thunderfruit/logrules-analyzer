package logrules.log;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LogReaderTest {
    private static final String OK = "10.0.0.1 - - [03/Nov/2026:10:00:01 -0500] \"GET /a?b=1 HTTP/1.1\" 200 12 \"-\" \"Mozilla\"";

    @Test
    @DisplayName("UT-LOG-001 extracts method, URI and status")
    void extractsFields() {
        LogReadResult r = LogReader.read(OK + "\n");
        assertEquals(new HttpEvent(1, "GET", "/a?b=1", 200), r.events().get(0));
    }

    @Test
    @DisplayName("UT-LOG-002 malformed and empty lines are counted and skipped")
    void malformedAndEmpty() {
        LogReadResult r = LogReader.read(OK + "\n\nincomplete line\n" + OK.replace("200 12", "- 12") + "\n" + OK);
        assertEquals(2, r.events().size());
        assertEquals(1, r.emptyLines());
        assertEquals(2, r.malformed().size());
        assertEquals(3, r.malformed().get(0).line());
        assertEquals(5, r.events().get(1).lineNumber());
    }

    @Test
    @DisplayName("UT-LOG-003 size may be a dash and CRLF endings are accepted")
    void dashSizeAndCrlf() {
        LogReadResult r = LogReader.read(OK.replace("200 12", "304 -") + "\r\n");
        assertEquals(304, r.events().get(0).status());
        assertEquals(0, r.malformed().size());
    }
}
