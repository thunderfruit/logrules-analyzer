package logrules.report;

/** Counters of a run (RFS-06). */
public record RunSummary(int validLines, int malformedLines, int emptyLines, int matches) {
}
