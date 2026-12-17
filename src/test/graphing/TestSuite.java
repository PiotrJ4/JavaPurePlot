package graphing.test;

/**
 * Minimal zero-dependency test suite contract (see TestRunner for why the
 * project ships its own harness instead of JUnit).
 */
public interface TestSuite {

    /** Short display name, e.g. "StyleParser". */
    String name();

    /** Runs all checks of the suite against the given assertion helper. */
    void run(Assertions a);
}
