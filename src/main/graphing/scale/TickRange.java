package graphing.scale;

/**
 * Immutable description of a computed "nice" tick range.
 *
 * <p>Instances are produced by {@link TickScaleCalculator} and consumed by
 * the axes (tick marks and labels), the grid (line placement) and the margin
 * calculator (tick label width measurement).</p>
 *
 * <p>Project: Java Graphing Library (zero external dependencies).
 * Owner: OMEGA-11 (project brief, section 3, Phase 2).</p>
 */
public final class TickRange {

    private final double niceMin;
    private final double niceMax;
    private final double majorStep;
    private final double minorStep;
    private final double[] majorTicks;
    private final double[] minorTicks;
    private final int decimals;

    /**
     * @param majorTicks ascending, includes niceMin and niceMax
     * @param minorTicks strictly interior to the major intervals
     * @param decimals   decimal places needed to print values of this step
     */
    public TickRange(double niceMin, double niceMax,
                     double majorStep, double minorStep,
                     double[] majorTicks, double[] minorTicks,
                     int decimals) {
        this.niceMin = niceMin;
        this.niceMax = niceMax;
        this.majorStep = majorStep;
        this.minorStep = minorStep;
        this.majorTicks = majorTicks.clone();
        this.minorTicks = minorTicks.clone();
        this.decimals = decimals;
    }

    public double getNiceMin() { return niceMin; }
    public double getNiceMax() { return niceMax; }
    public double getMajorStep() { return majorStep; }
    public double getMinorStep() { return minorStep; }
    public double[] getMajorTicks() { return majorTicks.clone(); }
    public double[] getMinorTicks() { return minorTicks.clone(); }
    public int getDecimals() { return decimals; }

    /** Total span: niceMax - niceMin (always &gt; 0 by construction). */
    public double span() { return niceMax - niceMin; }

    public boolean contains(double value) {
        return value >= niceMin && value <= niceMax;
    }

    /**
     * Formats a tick value for display, respecting the step's decimal
     * precision. Uses {@code Locale.ROOT} so the decimal separator is always
     * '.', independent of the platform locale. Negative zero is normalized.
     */
    public String formatLabel(double value) {
        double v = (value == 0.0) ? 0.0 : value; // collapse -0.0 to 0.0
        if (decimals <= 0) {
            return String.format(java.util.Locale.ROOT, "%.0f", v);
        }
        return String.format(java.util.Locale.ROOT, "%." + decimals + "f", v);
    }

    @Override
    public String toString() {
        return "TickRange[" + formatLabel(niceMin) + " .. " + formatLabel(niceMax)
                + ", step=" + majorStep + ", minorStep=" + minorStep + "]";
    }
}
