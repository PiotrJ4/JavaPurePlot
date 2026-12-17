package graphing.utils;

/**
 * Shared layout constants used by the axes, the margin calculator and the
 * label renderer, so that reserved space and label placement can never
 * drift apart.
 *
 * <p>Shared across all components (brief section 3, "shared drawing
 * helpers").</p>
 */
public final class LayoutConstants {

    private LayoutConstants() { }

    /** Blank space between the panel edge and any text block (px). */
    public static final int PADDING = 8;

    /** Gap between two text blocks, e.g. tick labels vs. axis label (px). */
    public static final int GAP = 4;

    /** Gap between a tick mark and its numeric label (px). */
    public static final int TICK_LABEL_GAP = 3;
}
