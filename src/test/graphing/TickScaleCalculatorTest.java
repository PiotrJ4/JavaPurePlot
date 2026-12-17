package graphing.test;

import graphing.scale.TickRange;
import graphing.scale.TickScaleCalculator;

/**
 * TickScaleCalculator tests, anchored on the brief's section 7 walkthrough
 * (data 3.7 .. 450.1 must produce ticks 0, 50, ..., 500) plus all
 * acceptance-criteria edge cases.
 */
public class TickScaleCalculatorTest implements TestSuite {

    public String name() { return "TickScaleCalculator"; }

    public void run(Assertions a) {
        // ---- brief section 7 walkthrough ---------------------------------
        TickRange r = TickScaleCalculator.computeNiceTicks(3.7, 450.1, 8, 5);
        a.check("walkthrough: niceStep 50", Math.abs(r.getMajorStep() - 50.0) < 1e-9);
        a.check("walkthrough: niceMin 0", Math.abs(r.getNiceMin()) < 1e-9);
        a.check("walkthrough: niceMax 500", Math.abs(r.getNiceMax() - 500.0) < 1e-9);
        double[] majors = r.getMajorTicks();
        a.check("walkthrough: 11 major ticks", majors.length == 11);
        a.check("walkthrough: majors[0] == 0", Math.abs(majors[0]) < 1e-9);
        a.check("walkthrough: majors[10] == 500", Math.abs(majors[majors.length - 1] - 500.0) < 1e-9);
        a.check("walkthrough: label of 250", r.formatLabel(250.0).equals("250"));
        double[] minors = r.getMinorTicks();
        a.check("walkthrough: 40 minor ticks (10 intervals x 4)", minors.length == 40);
        a.check("walkthrough: first minor is 10", Math.abs(minors[0] - 10.0) < 1e-9);
        a.check("walkthrough: last minor is 490", Math.abs(minors[minors.length - 1] - 490.0) < 1e-9);

        // ---- acceptance-criteria edge cases -------------------------------
        TickRange single = TickScaleCalculator.computeNiceTicks(5.0, 5.0, 8, 5);
        a.check("single point: padded to real span", single.span() > 0);
        a.check("single point: contains the value", single.contains(5.0));

        TickRange zero = TickScaleCalculator.computeNiceTicks(0.0, 0.0, 8, 5);
        a.check("zero data: padded to real span", zero.span() > 0);
        a.check("zero data: contains 0", zero.contains(0.0));

        TickRange negative = TickScaleCalculator.computeNiceTicks(-97.3, -3.7, 8, 5);
        a.check("negative range: covers data", negative.getNiceMin() <= -97.3
                && negative.getNiceMax() >= -3.7);
        a.check("negative range: nice bounds", Math.abs(negative.getNiceMin() + 100.0) < 1e-9
                && Math.abs(negative.getNiceMax()) < 1e-9);

        // ---- robustness ------------------------------------------------------
        TickRange swapped = TickScaleCalculator.computeNiceTicks(450.1, 3.7, 8, 5);
        a.check("swapped args tolerated", swapped.getNiceMin() == r.getNiceMin()
                && swapped.getNiceMax() == r.getNiceMax());

        TickRange nan = TickScaleCalculator.computeNiceTicks(Double.NaN,
                Double.POSITIVE_INFINITY, 8, 5);
        a.check("NaN/Inf fallback range", !Double.isNaN(nan.getNiceMin())
                && !Double.isNaN(nan.getNiceMax()) && nan.span() > 0);

        TickRange small = TickScaleCalculator.computeNiceTicks(0.012, 0.089, 8, 5);
        a.check("small steps get decimals", small.getDecimals() >= 1);
        a.check("small label uses dot separator", small.formatLabel(small.getNiceMax()).indexOf(',') < 0);

        a.check("minus zero formatted as 0", r.formatLabel(-0.0).equals("0"));
        a.check("span helper", Math.abs(r.span() - 500.0) < 1e-9);

        // ---- instance configuration -------------------------------------------
        TickScaleCalculator c = new TickScaleCalculator().setTargetTicks(5);
        TickRange t5 = c.computeNiceTicks(0.0, 10.0);
        a.check("target ticks honoured (10/5 -> step 2)", Math.abs(t5.getMajorStep() - 2.0) < 1e-9);

        a.checkThrows("targetTicks < 2 rejected", IllegalArgumentException.class, new Runnable() {
            public void run() { new TickScaleCalculator().setTargetTicks(0); }
        });
        a.checkThrows("minorDivisions < 1 rejected", IllegalArgumentException.class, new Runnable() {
            public void run() { new TickScaleCalculator().setMinorDivisions(0); }
        });
    }
}
