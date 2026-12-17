package graphing.style;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Stroke;

/**
 * Immutable rendering parameters produced by {@link StyleParser} from a
 * MATLAB-style code such as {@code "r-"}, {@code "bo"} or {@code "c-s"}.
 *
 * <p>Holds the resolved color, line style, marker shape, line width and
 * marker size, and knows how to build the matching AWT stroke.</p>
 *
 * <p>Owner: OMEGA-04 (project brief, section 3, Phase 2).</p>
 */
public final class Style {

    /** Line styles encodable in a style code. NONE means "markers only" (scatter). */
    public enum LineType { SOLID, DASHED, DOTTED, DASH_DOT, NONE }

    /** Marker shapes encodable in a style code. */
    public enum Marker { NONE, CIRCLE, SQUARE, TRIANGLE, PLUS, STAR, DIAMOND, XMARK }

    private final Color color;
    private final LineType lineType;
    private final Marker marker;
    private final float lineWidth;
    private final float markerSize;

    public Style(Color color, LineType lineType, Marker marker,
                 float lineWidth, float markerSize) {
        if (color == null) throw new IllegalArgumentException("color must not be null");
        if (lineType == null) throw new IllegalArgumentException("lineType must not be null");
        if (marker == null) throw new IllegalArgumentException("marker must not be null");
        this.color = color;
        this.lineType = lineType;
        this.marker = marker;
        this.lineWidth = Math.max(0.25f, lineWidth);
        this.markerSize = Math.max(1.0f, markerSize);
    }

    /** Sensible default when no usable style code is given (blue solid line). */
    public static Style defaultStyle() {
        return new Style(Color.BLUE, LineType.SOLID, Marker.NONE, 1.6f, 5.0f);
    }

    public Color getColor() { return color; }
    public LineType getLineType() { return lineType; }
    public Marker getMarker() { return marker; }
    public float getLineWidth() { return lineWidth; }
    public float getMarkerSize() { return markerSize; }

    public boolean drawsLine() { return lineType != LineType.NONE; }
    public boolean drawsMarkers() { return marker != Marker.NONE; }

    /** Creates the AWT stroke matching this line style. */
    public Stroke createStroke() {
        switch (lineType) {
            case DASHED:
                return new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10f, new float[] { 9f, 6f }, 0f);
            case DOTTED:
                return new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10f, new float[] { 1.6f, 4.6f }, 0f);
            case DASH_DOT:
                return new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10f, new float[] { 9f, 5f, 1.6f, 5f }, 0f);
            case SOLID:
            case NONE:
            default:
                return new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        }
    }

    @Override
    public String toString() {
        return "Style[color=" + color + ", line=" + lineType + ", marker=" + marker + "]";
    }
}
