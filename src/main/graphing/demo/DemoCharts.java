package graphing.demo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.JPanel;

import graphing.PlotXY;

/**
 * Factory methods for the demo charts, used by both the GUI demo
 * ({@link DemoApp}) and the headless PNG renderer ({@link HeadlessDemo}).
 *
 * <p>All demo data is generated deterministically (no random seed drift),
 * so renders are reproducible.</p>
 */
public final class DemoCharts {

    private DemoCharts() { }

    /** Line style showcase: r-, b--, k:, m-., c-s plus a scatter overlay. */
    public static PlotXY lineStylesDemo() {
        int n = 161;
        double[] x = new double[n];
        double[] sinA = new double[n];
        double[] cosA = new double[n];
        double[] sinB = new double[n];
        double[] cosB = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = i * (4.0 * Math.PI / (n - 1));
            sinA[i] = Math.sin(x[i]) + 3.4;
            cosA[i] = Math.cos(x[i]) + 1.2;
            sinB[i] = Math.sin(2.0 * x[i]) * 0.8;
            cosB[i] = Math.cos(2.0 * x[i]) * 0.8 - 1.2;
        }
        int m = 33;
        double[] xs = new double[m];
        double[] ys = new double[m];
        for (int i = 0; i < m; i++) {
            xs[i] = i * (4.0 * Math.PI / (m - 1));
            ys[i] = Math.sin(xs[i]) * 0.5 - 3.4;
        }

        PlotXY plot = new PlotXY();
        plot.setTitle("MATLAB-style format codes");
        plot.setXLabel("x (radians)");
        plot.setYLabel("y = f(x)");
        plot.addXY(x, sinA, "r-");
        plot.addXY(x, cosA, "b--");
        plot.addXY(x, sinB, "k:");
        plot.addXY(x, cosB, "m-.");
        plot.addXY(xs, ys, "c-s");
        return plot;
    }

    /** Marker showcase: o s ^ + * d x on separate scatter clusters. */
    public static PlotXY markersDemo() {
        String[] styles = { "ro", "gs", "b^", "c+", "m*", "yd", "kx" };
        PlotXY plot = new PlotXY();
        plot.setTitle("Marker zoo: o s ^ + * d x");
        plot.setXLabel("feature index");
        plot.setYLabel("cluster offset");
        for (int s = 0; s < styles.length; s++) {
            double center = 3.0 - s;
            double phase = s * 0.7;
            int n = 25;
            double[] x = new double[n];
            double[] y = new double[n];
            for (int i = 0; i < n; i++) {
                x[i] = 0.5 + i * 0.42;
                y[i] = center + Math.sin(i * 0.9 + phase) * 0.35 + Math.cos(i * 1.7 + phase) * 0.12;
            }
            plot.addXY(x, y, styles[s]);
        }
        return plot;
    }

    /** Multiple datasets with grid, a zero-crossing HLine and a labelled VLine. */
    public static PlotXY multiDatasetDemo() {
        int n = 200;
        double[] x = new double[n];
        double[] osc = new double[n];
        double[] envUp = new double[n];
        double[] envDown = new double[n];
        double[] samples = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = i * (10.0 / (n - 1));
            double env = Math.exp(-0.35 * x[i]);
            osc[i] = env * Math.sin(3.0 * x[i]) * 3.0;
            envUp[i] = env * 3.0;
            envDown[i] = -env * 3.0;
            samples[i] = osc[i] + Math.sin(i * 12.9898) * 0.18; // deterministic jitter
        }
        PlotXY plot = new PlotXY();
        plot.setTitle("Damped oscillation: grid + reference lines");
        plot.setXLabel("time (s)");
        plot.setYLabel("amplitude");
        plot.addXY(x, osc, "r-");
        plot.addXY(x, envUp, "k:");
        plot.addXY(x, envDown, "k:");
        plot.addXY(x, samples, "go");
        plot.addHLine(0.0);
        plot.addVLine(Math.PI / 3.0, new Color(90, 90, 160));
        plot.getHLines().get(0).setLabel("zero");
        plot.getVLines().get(0).setLabel("first peak");
        return plot;
    }

    /** Replays the brief's section 7 walkthrough: ticks 0..500, step 50. */
    public static PlotXY walkthroughDemo() {
        double[] vals = { 3.7, 15.2, 42.8, 97.3, 450.1 };
        PlotXY plot = new PlotXY();
        plot.setTitle("Nice-number walkthrough (brief 7): ticks 0..500 step 50");
        plot.setXLabel("input value");
        plot.setYLabel("output value");
        plot.addXY(vals, vals, "ro");
        plot.addXY(vals, vals, "b--");
        return plot;
    }

    /** Acceptance-criteria edge cases: single point, zero data, negative range. */
    public static JPanel edgeCasesDemo() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 8));
        panel.setBackground(new Color(250, 250, 250));

        PlotXY single = new PlotXY();
        single.setTitle("Single point");
        single.setXLabel("x");
        single.setYLabel("y");
        single.addXY(new double[] { 5.0 }, new double[] { 7.0 }, "bs");
        single.setPreferredSize(new Dimension(340, 320));

        PlotXY empty = new PlotXY();
        empty.setTitle("Zero data (auto 0..1)");
        empty.setXLabel("x");
        empty.setYLabel("y");
        empty.setPreferredSize(new Dimension(340, 320));

        PlotXY negative = new PlotXY();
        negative.setTitle("Negative range");
        negative.setXLabel("x");
        negative.setYLabel("y");
        int n = 80;
        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = -10.0 + i * (8.0 / (n - 1));
            y[i] = -Math.abs(Math.sin(x[i])) * 8.0 - 1.0;
        }
        negative.addXY(x, y, "m-");
        negative.addHLine(0.0);
        negative.setPreferredSize(new Dimension(340, 320));

        panel.add(single);
        panel.add(empty);
        panel.add(negative);
        return panel;
    }
}
