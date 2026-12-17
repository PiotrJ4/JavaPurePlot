package graphing.test;

import java.util.Arrays;
import java.util.List;

/**
 * Zero-dependency test runner.
 *
 * <p>The brief requires component tests (section 11) while the project
 * mandates zero external dependencies, so the team ships this small harness
 * instead of JUnit: plain {@code java}, no classpath beyond the compiled
 * project, exit code 0 = all green, 1 = at least one failure (CI friendly).</p>
 */
public final class TestRunner {

    public static void main(String[] args) {
        List<TestSuite> suites = Arrays.asList(
                new StyleParserTest(),
                new TickScaleCalculatorTest(),
                new DataSetTest(),
                new AxisScaleTest(),
                new PlotPaintTest());

        int totalPassed = 0;
        int totalFailed = 0;
        for (TestSuite suite : suites) {
            Assertions a = new Assertions(suite.name());
            long t0 = System.nanoTime();
            suite.run(a);
            long ms = (System.nanoTime() - t0) / 1000000L;
            System.out.printf("%-26s %3d passed, %d failed (%d ms)%n",
                    suite.name(), Integer.valueOf(a.getPassed()),
                    Integer.valueOf(a.getFailed()), Long.valueOf(ms));
            totalPassed += a.getPassed();
            totalFailed += a.getFailed();
        }
        System.out.println("--------------------------------------------------------");
        System.out.println("TOTAL: " + totalPassed + " passed, " + totalFailed + " failed");
        System.exit(totalFailed == 0 ? 0 : 1);
    }
}
