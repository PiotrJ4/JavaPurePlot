package graphing.utils;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

import graphing.style.Style;

/**
 * Shared drawing helpers used across all renderers (project brief,
 * section 3: "DrawingUtils - shared drawing helpers").
 */
public final class DrawingUtils {

    private DrawingUtils() { }

    /**
     * Anti-aliasing and quality hints (brief: "RenderingHints in
     * paintComponent", section 5; defensive graphics via g2.create() /
     * dispose() is practiced by every caller).
     */
    public static void applyQualityHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /** True if the value can be plotted (not NaN and not infinite). */
    public static boolean isPlottable(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }

    /**
     * Draws one marker centered at (px, py). Fill markers (o, s, ^, d) are
     * filled with the series color; stroke markers (+, *, x) use round-capped
     * strokes so they stay smooth under anti-aliasing.
     */
    public static void drawMarker(Graphics2D g2, Style.Marker marker,
                                  double px, double py, double radius, Color color) {
        if (marker == Style.Marker.NONE) {
            return;
        }
        int x = (int) Math.round(px);
        int y = (int) Math.round(py);
        int r = (int) Math.round(radius);
        if (r < 1) {
            r = 1;
        }
        g2.setColor(color);
        switch (marker) {
            case CIRCLE:
                g2.fillOval(x - r, y - r, 2 * r, 2 * r);
                break;
            case SQUARE:
                g2.fillRect(x - r, y - r, 2 * r, 2 * r);
                break;
            case TRIANGLE: {
                Polygon p = new Polygon();
                p.addPoint(x, y - r);
                p.addPoint(x - r, y + r);
                p.addPoint(x + r, y + r);
                g2.fillPolygon(p);
                break;
            }
            case DIAMOND: {
                Polygon p = new Polygon();
                p.addPoint(x, y - r);
                p.addPoint(x - r, y);
                p.addPoint(x, y + r);
                p.addPoint(x + r, y);
                g2.fillPolygon(p);
                break;
            }
            case PLUS:
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x - r, y, x + r, y);
                g2.drawLine(x, y - r, x, y + r);
                break;
            case XMARK:
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x - r, y - r, x + r, y + r);
                g2.drawLine(x - r, y + r, x + r, y - r);
                break;
            case STAR:
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x - r, y, x + r, y);
                g2.drawLine(x, y - r, x, y + r);
                g2.drawLine(x - r, y - r, x + r, y + r);
                g2.drawLine(x - r, y + r, x + r, y - r);
                break;
            default:
                break;
        }
    }
}
