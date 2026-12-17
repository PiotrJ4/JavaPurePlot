package graphing.style;

import java.awt.Color;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Parses MATLAB-style format codes ("r-", "bo", "c-s", "k:", ...) into
 * immutable {@link Style} objects (project brief, section 6).
 *
 * <p>Parsing rules (see README "Style codes" for the full table):</p>
 * <ul>
 *   <li>Token order is free: "bo--", "o--b" and "--bo" are equivalent.
 *       Two-character line tokens ("--", "-.") bind before single characters.</li>
 *   <li>First color token wins; later color tokens are ignored.</li>
 *   <li>First marker token wins; later marker tokens are ignored
 *       (brief example "bs^" = blue square markers, first marker wins).</li>
 *   <li>No line token present:
 *       <ul>
 *         <li>no marker token at all      -&gt; SOLID line ("r", "r-")</li>
 *         <li>exactly one marker token    -&gt; no line, scatter ("go", "m+", "y*")</li>
 *         <li>two or more marker tokens   -&gt; SOLID line (brief section 6
 *             documents "bs^" as "blue solid line with square markers")</li>
 *       </ul></li>
 *   <li>Unknown characters are skipped leniently; empty or null input falls
 *       back to the sensible default (blue solid line).</li>
 * </ul>
 *
 * <p>Color letters follow the MATLAB convention (r=red, g=green, b=blue,
 * k=black, w=white, c=cyan, m=magenta, y=yellow), matching every usage
 * example in the brief. See README "Spec reconciliations" for why the brief's
 * section 6 color table (r/g swap) is not followed literally.</p>
 *
 * <p>Owner: OMEGA-04 (Phase 2).</p>
 */
public final class StyleParser {

    private static final Map<Character, Color> COLORS = new HashMap<Character, Color>();
    private static final Map<Character, Style.Marker> MARKERS = new HashMap<Character, Style.Marker>();
    private static final Map<String, Style.LineType> LINE_TOKENS_TWO = new HashMap<String, Style.LineType>();
    private static final Map<Character, Style.LineType> LINE_TOKENS_ONE = new HashMap<Character, Style.LineType>();

    static {
        // MATLAB color letters; RGB values slightly tuned for readability on white.
        COLORS.put('r', new Color(228, 26, 28));    // red
        COLORS.put('g', new Color(0, 148, 60));     // green
        COLORS.put('b', new Color(0, 84, 211));     // blue
        COLORS.put('k', new Color(0, 0, 0));       // black
        COLORS.put('w', new Color(255, 255, 255)); // white
        COLORS.put('c', new Color(0, 158, 186));    // cyan
        COLORS.put('m', new Color(213, 0, 143));    // magenta
        COLORS.put('y', new Color(200, 145, 0));    // yellow (darkened: pure yellow is near-invisible on white)

        LINE_TOKENS_TWO.put("--", Style.LineType.DASHED);
        LINE_TOKENS_TWO.put("-.", Style.LineType.DASH_DOT);
        LINE_TOKENS_ONE.put(Character.valueOf('-'), Style.LineType.SOLID);
        LINE_TOKENS_ONE.put(Character.valueOf(':'), Style.LineType.DOTTED);

        MARKERS.put(Character.valueOf('o'), Style.Marker.CIRCLE);
        MARKERS.put(Character.valueOf('s'), Style.Marker.SQUARE);
        MARKERS.put(Character.valueOf('^'), Style.Marker.TRIANGLE);
        MARKERS.put(Character.valueOf('+'), Style.Marker.PLUS);
        MARKERS.put(Character.valueOf('*'), Style.Marker.STAR);
        MARKERS.put(Character.valueOf('d'), Style.Marker.DIAMOND);
        MARKERS.put(Character.valueOf('x'), Style.Marker.XMARK);
    }

    public StyleParser() { }

    /** Unmodifiable color lookup table (used by tests and demos). */
    public static Map<Character, Color> colorTable() {
        return Collections.unmodifiableMap(COLORS);
    }

    /** Resolves a single color letter; unknown letters map to blue. */
    public static Color colorFor(char code) {
        Color c = COLORS.get(Character.valueOf(Character.toLowerCase(code)));
        return (c == null) ? Color.BLUE : c;
    }

    /** Resolves a single marker letter; unknown letters map to no marker. */
    public static Style.Marker markerFor(char code) {
        Style.Marker m = MARKERS.get(Character.valueOf(Character.toLowerCase(code)));
        return (m == null) ? Style.Marker.NONE : m;
    }

    /**
     * Parses a style code. Never returns null and never throws:
     * unusable input degrades to the sensible default (blue solid line),
     * per the XChart lesson "sensible defaults" recorded in the brief.
     */
    public Style parse(String code) {
        if (code == null) {
            return Style.defaultStyle();
        }
        String s = code.trim().toLowerCase(Locale.ROOT);

        Color color = null;          // first color token wins
        Style.LineType line = null;   // explicit line token wins
        Style.Marker marker = null;   // first marker token wins
        int markerTokens = 0;

        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);

            // Two-character line tokens bind first: "--" (dashed), "-." (dash-dot)
            if (c == '-' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                if (next == '-' || next == '.') {
                    Style.LineType lt = LINE_TOKENS_TWO.get(s.substring(i, i + 2));
                    if (lt != null && line == null) {
                        line = lt;
                    }
                    i += 2;
                    continue;
                }
            }

            Style.LineType ltOne = LINE_TOKENS_ONE.get(Character.valueOf(c));
            if (ltOne != null) {
                if (line == null) {
                    line = ltOne;
                }
                i++;
                continue;
            }

            Color col = COLORS.get(Character.valueOf(c));
            if (col != null) {
                if (color == null) {
                    color = col;
                }
                i++;
                continue;
            }

            Style.Marker m = MARKERS.get(Character.valueOf(c));
            if (m != null) {
                markerTokens++;
                if (marker == null) {
                    marker = m; // first marker wins (brief: "bs^" -> square)
                }
                i++;
                continue;
            }

            i++; // unknown character: skip leniently
        }

        if (color == null) {
            color = Color.BLUE;
        }
        if (marker == null) {
            marker = Style.Marker.NONE;
        }
        if (line == null) {
            // Scatter when exactly one marker token was present ("go", "m+", "y*");
            // solid line when none ("r") or when several were stacked ("bs^").
            line = (markerTokens == 1) ? Style.LineType.NONE : Style.LineType.SOLID;
        }
        return new Style(color, line, marker, 1.6f, 5.0f);
    }
}
