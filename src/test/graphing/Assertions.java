package graphing.test;

/**
 * Zero-dependency assertion helpers. Failures are printed as single lines
 * (suite :: label [+ expected/actual]); successes stay silent so test
 * output stays readable.
 */
public final class Assertions {

    private final String suite;
    private int passed = 0;
    private int failed = 0;

    public Assertions(String suite) {
        this.suite = suite;
    }

    public void check(String label, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("  [FAIL] " + suite + " :: " + label);
        }
    }

    public void checkEquals(String label, Object expected, Object actual) {
        boolean ok = (expected == null) ? actual == null : expected.equals(actual);
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("  [FAIL] " + suite + " :: " + label
                    + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    public void checkClose(String label, double expected, double actual, double epsilon) {
        boolean ok = Math.abs(expected - actual) <= epsilon;
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("  [FAIL] " + suite + " :: " + label
                    + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    /** Expects the runnable to throw an instance of the given type. */
    public void checkThrows(String label, final Class<? extends Throwable> type, final Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("  [FAIL] " + suite + " :: " + label + " (no exception thrown)");
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                passed++;
            } else {
                failed++;
                System.out.println("  [FAIL] " + suite + " :: " + label
                        + " (wrong exception type: " + t + ")");
            }
        }
    }

    public int getPassed() { return passed; }
    public int getFailed() { return failed; }
}
