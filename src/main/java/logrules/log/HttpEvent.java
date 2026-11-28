package logrules.log;

/** One valid log line: its number, the request method, the URI as logged and the status code. */
public record HttpEvent(int lineNumber, String method, String uri, int status) {
}
