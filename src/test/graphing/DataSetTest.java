package graphing.test;

import graphing.PlotXY;
import graphing.data.DataSet;

/**
 * DataSet tests: defensive copies in both directions, min/max tracking
 * with NaN/Inf handling, validation, and the PlotXY-level data-management
 * API (addXY/delete/clear).
 */
public class DataSetTest implements TestSuite {

    public String name() { return "DataSet"; }

    public void run(Assertions a) {
        double[] x = { 1.0, 2.0, 3.0 };
        double[] y = { 10.0, -4.0, 7.5 };
        DataSet ds = new DataSet(x, y, "r-");

        // ---- data immutability (brief: "addXY copies arrays") --------------
        x[0] = 99.0;
        y[0] = -99.0;
        a.checkClose("constructor copies x", 1.0, ds.getX(0), 1e-12);
        a.checkClose("constructor copies y", 10.0, ds.getY(0), 1e-12);

        double[] gx = ds.getXValues();
        gx[1] = -1000.0;
        a.checkClose("getXValues returns a copy", 2.0, ds.getX(1), 1e-12);

        a.check("size", ds.size() == 3);
        a.check("style code kept", "r-".equals(ds.getStyleCode()));

        // ---- min/max tracking ---------------------------------------------
        a.checkClose("minX", 1.0, ds.getMinX(), 1e-12);
        a.checkClose("maxX", 3.0, ds.getMaxX(), 1e-12);
        a.checkClose("minY", -4.0, ds.getMinY(), 1e-12);
        a.checkClose("maxY", 10.0, ds.getMaxY(), 1e-12);
        a.check("hasXRange", ds.hasXRange());
        a.check("hasYRange", ds.hasYRange());

        // ---- NaN/Inf ignored for ranges (MATLAB-style) -----------------------
        DataSet nan = new DataSet(
                new double[] { 1.0, Double.NaN, 3.0, Double.POSITIVE_INFINITY },
                new double[] { Double.NaN, 2.0, Double.NaN, 8.0 },
                "b-");
        a.checkClose("NaN-safe minX", 1.0, nan.getMinX(), 1e-12);
        a.checkClose("NaN-safe maxX", 3.0, nan.getMaxX(), 1e-12);
        a.checkClose("NaN-safe minY", 2.0, nan.getMinY(), 1e-12);
        a.checkClose("NaN-safe maxY", 8.0, nan.getMaxY(), 1e-12);

        DataSet empty = new DataSet(new double[0], new double[0], "k:");
        a.check("empty dataset: size 0", empty.size() == 0);
        a.check("empty dataset: no x range", !empty.hasXRange());
        a.check("empty dataset: no y range", !empty.hasYRange());

        // ---- validation -------------------------------------------------------
        a.checkThrows("mismatched lengths rejected", IllegalArgumentException.class, new Runnable() {
            public void run() { new DataSet(new double[] { 1.0 }, new double[] { 1.0, 2.0 }, "r-"); }
        });
        a.checkThrows("null x rejected", IllegalArgumentException.class, new Runnable() {
            public void run() { new DataSet(null, new double[] { 1.0 }, "r-"); }
        });

        // ---- PlotXY data management ---------------------------------------------
        PlotXY plot = new PlotXY();
        int i0 = plot.addXY(new double[] { 1.0 }, new double[] { 1.0 }, "r-");
        int i1 = plot.addXY(new double[] { 2.0 }, new double[] { 2.0 }, "b--");
        a.check("addXY returns indices", i0 == 0 && i1 == 1);
        a.check("dataSets listed", plot.getDataSetCount() == 2);

        plot.delete(0);
        a.check("delete shifts remaining", plot.getDataSet(0).getStyleCode().equals("b--"));
        a.checkThrows("delete out of bounds", IndexOutOfBoundsException.class, new Runnable() {
            public void run() { new PlotXY().delete(0); }
        });

        plot.clear();
        a.check("clear removes datasets", plot.getDataSetCount() == 0);
        plot.addHLine(0.0);
        a.check("clear keeps reference lines", plot.getHLines().size() == 1);
        plot.clearAll();
        a.check("clearAll removes reference lines too", plot.getHLines().size() == 0);
    }
}
