package graphing.scale;

import java.util.ArrayList;
import java.util.List;

/**
 * "Nice number" tick interval computation (project brief, section 7).
 *
 * <p>Algorithm:</p>
 * <pre>
 * 1. range     = max - min
 * 2. roughStep = range / targetTicks          (targetTicks ~ 5-10, default 8)
 * 3. round roughStep to a nice power:
 *        e  = floor(log10(roughStep))
 *        f  = roughStep / 10^e
 *        f &lt; 1.5 -&gt; 1, 1.5 &lt;= f &lt; 3 -&gt; 2, 3 &lt;= f &lt; 7 -&gt; 5, f &gt;= 7 -&gt; 10
 *        niceStep = chosen * 10^e
 * 4. niceMin = floor(min / niceStep) * niceStep
 *    niceMax = ceil (max / niceStep) * niceStep
 * 5. major ticks every niceStep, minor ticks every niceStep / minorDivisions
 * </pre>
 *
 * <p>Example (brief section 7): data 3.7 .. 450.1 with 8 target ticks gives
 * niceStep = 50, range 0 .. 500, majors 0, 50, ..., 500.</p>
 *
 * <p>Edge cases handled (acceptance criteria): zero data, a single point
 * (padded range), inverted arguments, NaN/Infinite values (fallback range).</p>
 *
 * <p>Owner: OMEGA-11 (Phase 2).</p>
 */
public final class TickScaleCalculator {

    /** Default number of major tick intervals aimed for (brief: "numTicks ~ 5-10"). */
    public static final int DEFAULT_TARGET_TICKS = 8;

    /** Default minor subdivisions per major interval (brief: "typically 5 or 10"). */
    public static final int DEFAULT_MINOR_DIVISIONS = 5;

    private int targetTicks = DEFAULT_TARGET_TICKS;
    private int minorDivisions = DEFAULT_MINOR_DIVISIONS;

    public TickScaleCalculator() { }

    public TickScaleCalculator setTargetTicks(int targetTicks) {
        if (targetTicks < 2) {
            throw new IllegalArgumentException("targetTicks must be >= 2, got " + targetTicks);
        }
        this.targetTicks = targetTicks;
        return this;
    }

    public TickScaleCalculator setMinorDivisions(int minorDivisions) {
        if (minorDivisions < 1) {
            throw new IllegalArgumentException("minorDivisions must be >= 1, got " + minorDivisions);
        }
        this.minorDivisions = minorDivisions;
        return this;
    }

    public int getTargetTicks() { return targetTicks; }
    public int getMinorDivisions() { return minorDivisions; }

    /** Computes a nice tick range using this calculator's settings. */
    public TickRange computeNiceTicks(double min, double max) {
        return computeNiceTicks(min, max, targetTicks, minorDivisions);
    }

    /**
     * Core "nice number" algorithm (also usable statically). Always returns
     * a usable, finite range that contains the requested data interval.
     */
    public static TickRange computeNiceTicks(double min, double max,
                                             int targetTicks, int minorDivisions) {
        // --- sanitize ---------------------------------------------------
        if (!isFinite(min) || !isFinite(max)) {
            min = 0.0;
            max = 1.0;
        }
        if (min > max) { // tolerate swapped arguments
            double tmp = min; min = max; max = tmp;
        }

        double range = max - min;
        if (!isFinite(range) || range < 1e-12) {
            // Degenerate range (empty plot or a single point): pad symmetrically.
            double pad = Math.max(Math.abs(min) * 0.5, 1.0);
            min -= pad;
            max += pad;
            range = max - min;
        }

        // --- 1-2: rough step ---------------------------------------------
        double roughStep = range / Math.max(2, targetTicks);
        if (roughStep <= 0.0 || !isFinite(roughStep)) {
            roughStep = 1.0; // paranoia; cannot happen after sanitizing
        }

        // --- 3: round to a nice power --------------------------------------
        double exponent = Math.floor(Math.log10(roughStep));
        double pow10 = Math.pow(10.0, exponent);
        double fraction = roughStep / pow10;
        double niceStep;
        if (fraction < 1.5) {
            niceStep = 1.0;
        } else if (fraction < 3.0) {
            niceStep = 2.0;
        } else if (fraction < 7.0) {
            niceStep = 5.0;
        } else {
            niceStep = 10.0;
        }
        niceStep *= pow10;

        // --- 4: snap bounds outward ----------------------------------------
        double niceMin = Math.floor(min / niceStep) * niceStep;
        double niceMax = Math.ceil(max / niceStep) * niceStep;
        if (niceMax <= niceMin) {
            niceMax = niceMin + niceStep; // paranoia guard
        }
        if (niceMin == 0.0) {
            niceMin = 0.0; // collapse a possible -0.0
        }

        // --- 5: major ticks (integer stepping: no FP accumulation drift) ----
        int steps = (int) Math.round((niceMax - niceMin) / niceStep);
        if (steps < 1) {
            steps = 1;
        }
        double[] majors = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            majors[i] = niceMin + i * niceStep;
        }

        // --- 6: minor ticks, strictly inside each major interval -----------
        int divisions = Math.max(1, minorDivisions);
        double minorStep = niceStep / divisions;
        List<Double> minorList = new ArrayList<Double>();
        for (int i = 0; i < steps; i++) {
            for (int j = 1; j < divisions; j++) {
                minorList.add(Double.valueOf(majors[i] + j * minorStep));
            }
        }
        double[] minors = new double[minorList.size()];
        for (int i = 0; i < minors.length; i++) {
            minors[i] = minorList.get(i).doubleValue();
        }

        // --- decimals needed to print this step exactly ---------------------
        int decimals = 0;
        double ds = Math.log10(niceStep);
        if (ds < 0.0 && ds > -9.0) {
            decimals = (int) Math.ceil(-ds);
        }

        return new TickRange(niceMin, niceMax, niceStep, minorStep, majors, minors, decimals);
    }

    private static boolean isFinite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }
}
