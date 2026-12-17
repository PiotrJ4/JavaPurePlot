package graphing.data;

/**
 * Immutable storage for one plotted series (project brief, section 2).
 *
 * <p>Data immutability principle: the constructor copies the supplied
 * arrays, so callers may freely modify their originals afterwards ("addXY
 * copies arrays - original arrays can be freely modified"). The getters
 * hand out defensive copies as well, making the DataSet fully isolated.</p>
 *
 * <p>Each DataSet tracks its own min/max in both dimensions, ignoring NaN
 * and infinite values (MATLAB-style), so PlotXY can compute the union of
 * all dataset ranges for auto-scaling.</p>
 *
 * <p>Owner: OMEGA-01 (Phase 1).</p>
 */
public final class DataSet {

    private final double[] x;
    private final double[] y;
    private final String styleCode;

    private boolean hasXRange = false;
    private boolean hasYRange = false;
    private double minX = Double.POSITIVE_INFINITY;
    private double maxX = Double.NEGATIVE_INFINITY;
    private double minY = Double.POSITIVE_INFINITY;
    private double maxY = Double.NEGATIVE_INFINITY;

    /**
     * Validates and defensively copies the supplied arrays.
     *
     * @throws IllegalArgumentException if either array is null or their
     *         lengths differ
     */
    public DataSet(double[] xValues, double[] yValues, String styleCode) {
        if (xValues == null || yValues == null) {
            throw new IllegalArgumentException("x and y arrays must not be null");
        }
        if (xValues.length != yValues.length) {
            throw new IllegalArgumentException("x and y arrays must have the same length ("
                    + xValues.length + " vs " + yValues.length + ")");
        }
        this.x = xValues.clone();
        this.y = yValues.clone();
        this.styleCode = styleCode;
        computeRange();
    }

    private void computeRange() {
        for (int i = 0; i < x.length; i++) {
            double xv = x[i];
            if (isFinite(xv)) {
                if (xv < minX) minX = xv;
                if (xv > maxX) maxX = xv;
                hasXRange = true;
            }
            double yv = y[i];
            if (isFinite(yv)) {
                if (yv < minY) minY = yv;
                if (yv > maxY) maxY = yv;
                hasYRange = true;
            }
        }
    }

    private static boolean isFinite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }

    public int size() { return x.length; }

    public double getX(int index) { return x[index]; }
    public double getY(int index) { return y[index]; }

    /** Defensive copy of the stored x values. */
    public double[] getXValues() { return x.clone(); }

    /** Defensive copy of the stored y values. */
    public double[] getYValues() { return y.clone(); }

    /** The raw style code ("r-", "bo", ...); parsed by PlotXY's StyleParser. */
    public String getStyleCode() { return styleCode; }

    /** True if at least one finite x value exists. */
    public boolean hasXRange() { return hasXRange; }

    /** True if at least one finite y value exists. */
    public boolean hasYRange() { return hasYRange; }

    /** Smallest finite x value; POSITIVE_INFINITY when the DataSet has none. */
    public double getMinX() { return minX; }
    public double getMaxX() { return maxX; }
    public double getMinY() { return minY; }
    public double getMaxY() { return maxY; }
}
