package graphing.test;

import java.awt.Rectangle;

import graphing.PlotXY;
import graphing.export.ExportHandler;
import graphing.scale.TickRange;

/**
 * Axis scaling tests: the data-to-pixel formulas from the brief's section 5,
 * including the mandatory Y inversion, round trips through pixelToData and
 * the manual range overrides.
 */
public class AxisScaleTest implements TestSuite {

    public String name() { return "AxisScale"; }

    public void run(Assertions a) {
        PlotXY plot = new PlotXY();
        double[] x = { -2.0, -1.0, 0.0, 1.0, 2.0 };
        double[] y = { -4.0, 1.0, 0.0, 1.0, 4.0 };
        plot.addXY(x, y, "r-");

        // force a (headless) paint so geometry + ranges are computed
        ExportHandler.capture(plot, 600, 400);

        Rectangle area = plot.getPlotArea();
        a.check("plot area computed", area.width > 100 && area.height > 100);

        TickRange xr = plot.getCurrentXRange();
        TickRange yr = plot.getCurrentYRange();
        a.check("x range covers data", xr.getNiceMin() <= -2.0 && xr.getNiceMax() >= 2.0);
        a.check("y range covers data", yr.getNiceMin() <= -4.0 && yr.getNiceMax() >= 4.0);

        // ---- brief section 5 formulas ------------------------------------
        a.checkClose("xScale(min) at left edge", area.x,
                plot.getXAxis().scale(xr.getNiceMin()), 0.51);
        a.checkClose("xScale(max) at right edge", area.x + area.width,
                plot.getXAxis().scale(xr.getNiceMax()), 0.51);
        a.checkClose("yScale(max) at TOP edge (Y inversion)", area.y,
                plot.getYAxis().scale(yr.getNiceMax()), 0.51);
        a.checkClose("yScale(min) at bottom edge", area.y + area.height,
                plot.getYAxis().scale(yr.getNiceMin()), 0.51);

        a.check("x grows to the right", plot.getXAxis().scale(1.0) > plot.getXAxis().scale(0.0));
        a.check("y inversion: bigger data -> smaller pixel",
                plot.getYAxis().scale(4.0) < plot.getYAxis().scale(0.0));

        // ---- round trips ----------------------------------------------------
        double midX = (xr.getNiceMin() + xr.getNiceMax()) / 2.0;
        a.checkClose("x pixelToData round trip", midX,
                plot.getXAxis().pixelToData(plot.getXAxis().scale(midX)), 1e-6);
        double midY = (yr.getNiceMin() + yr.getNiceMax()) / 2.0;
        a.checkClose("y pixelToData round trip", midY,
                plot.getYAxis().pixelToData(plot.getYAxis().scale(midY)), 1e-6);

        // ---- manual range overrides -------------------------------------------
        plot.setXLim(0.0, 10.0);
        plot.setYLim(-5.0, 5.0);
        ExportHandler.capture(plot, 600, 400);
        TickRange xr2 = plot.getCurrentXRange();
        TickRange yr2 = plot.getCurrentYRange();
        a.check("manual x limits respected (and nice-ticked)",
                xr2.getNiceMin() >= -1e-9 && xr2.getNiceMax() <= 10.0 + 1e-9);
        a.check("manual y limits respected (and nice-ticked)",
                yr2.getNiceMin() >= -5.0 - 1e-9 && yr2.getNiceMax() <= 5.0 + 1e-9);
        a.check("override disables auto-scale", !plot.isAutoScaleX() && !plot.isAutoScaleY());

        plot.clearXLim();
        plot.clearYLim();
        a.check("clear returns to auto-scale", plot.isAutoScaleX() && plot.isAutoScaleY());

        a.checkThrows("setXLim(min>max) rejected", IllegalArgumentException.class, new Runnable() {
            public void run() { new PlotXY().setXLim(5.0, 1.0); }
        });

        // ---- tick direction conventions -----------------------------------------
        a.check("x ticks point outward (+1)", plot.getXAxis().getTickDirection() == 1);
        a.check("y ticks point outward (-1)", plot.getYAxis().getTickDirection() == -1);
    }
}
