package graphing.test;

import java.awt.Color;

import graphing.style.Style;
import graphing.style.StyleParser;

/**
 * StyleParser tests: every example code from the brief's section 6, token
 * order independence, first-wins rules, and the documented fallbacks.
 */
public class StyleParserTest implements TestSuite {

    public String name() { return "StyleParser"; }

    public void run(Assertions a) {
        StyleParser p = new StyleParser();

        // ---- brief section 6, full example table ----------------------
        Style r = p.parse("r-");
        a.check("r- red", r.getColor().equals(StyleParser.colorFor('r')));
        a.check("r- solid", r.getLineType() == Style.LineType.SOLID);
        a.check("r- no marker", r.getMarker() == Style.Marker.NONE);
        a.check("r- draws line, no markers", r.drawsLine() && !r.drawsMarkers());

        Style bo = p.parse("bo--");
        a.check("bo-- blue", bo.getColor().equals(StyleParser.colorFor('b')));
        a.check("bo-- dashed", bo.getLineType() == Style.LineType.DASHED);
        a.check("bo-- circles", bo.getMarker() == Style.Marker.CIRCLE);

        Style go = p.parse("go");
        a.check("go green", go.getColor().equals(StyleParser.colorFor('g')));
        a.check("go scatter (no line)", go.getLineType() == Style.LineType.NONE);
        a.check("go circle markers", go.getMarker() == Style.Marker.CIRCLE);
        a.check("go is scatter", !go.drawsLine() && go.drawsMarkers());

        Style bs = p.parse("bs^"); // brief: "blue solid line with square markers"
        a.check("bs^ blue", bs.getColor().equals(StyleParser.colorFor('b')));
        a.check("bs^ solid line", bs.getLineType() == Style.LineType.SOLID);
        a.check("bs^ square markers (first wins)", bs.getMarker() == Style.Marker.SQUARE);

        Style k = p.parse("k:");
        a.check("k: black", k.getColor().equals(StyleParser.colorFor('k')));
        a.check("k: dotted", k.getLineType() == Style.LineType.DOTTED);
        a.check("k: no marker", k.getMarker() == Style.Marker.NONE);

        Style mp = p.parse("m+ ");
        a.check("m+ magenta", mp.getColor().equals(StyleParser.colorFor('m')));
        a.check("m+ plus scatter", mp.getMarker() == Style.Marker.PLUS
                && mp.getLineType() == Style.LineType.NONE);

        Style cs = p.parse("c-s");
        a.check("c-s cyan", cs.getColor().equals(StyleParser.colorFor('c')));
        a.check("c-s solid", cs.getLineType() == Style.LineType.SOLID);
        a.check("c-s squares", cs.getMarker() == Style.Marker.SQUARE);

        Style yst = p.parse("y*");
        a.check("y* yellow", yst.getColor().equals(StyleParser.colorFor('y')));
        a.check("y* star scatter", yst.getMarker() == Style.Marker.STAR
                && yst.getLineType() == Style.LineType.NONE);

        // ---- token order independence ------------------------------------
        Style o1 = p.parse("bo--");
        Style o2 = p.parse("o--b");
        Style o3 = p.parse("--bo");
        a.check("order independence (o--b)", o1.getColor().equals(o2.getColor())
                && o1.getLineType() == o2.getLineType()
                && o1.getMarker() == o2.getMarker());
        a.check("order independence (--bo)", o1.getColor().equals(o3.getColor())
                && o1.getLineType() == o3.getLineType()
                && o1.getMarker() == o3.getMarker());

        // ---- defaults and leniency ---------------------------------------
        Style empty = p.parse("");
        a.check("empty -> default blue", empty.getColor().equals(Color.BLUE));
        a.check("empty -> solid line", empty.getLineType() == Style.LineType.SOLID);
        a.check("empty -> no marker", empty.getMarker() == Style.Marker.NONE);

        Style nullCode = p.parse(null);
        a.check("null -> default", nullCode.getColor().equals(Color.BLUE)
                && nullCode.getLineType() == Style.LineType.SOLID);

        Style colorOnly = p.parse("r");
        a.check("color only -> solid line", colorOnly.getLineType() == Style.LineType.SOLID
                && colorOnly.getMarker() == Style.Marker.NONE);

        Style unknown = p.parse("r z");
        a.check("unknown chars skipped", unknown.getColor().equals(StyleParser.colorFor('r'))
                && unknown.getLineType() == Style.LineType.SOLID
                && unknown.getMarker() == Style.Marker.NONE);

        // ---- first-wins rules ----------------------------------------------
        Style multiMarker = p.parse("so");
        a.check("first marker wins (so -> square)", multiMarker.getMarker() == Style.Marker.SQUARE);
        a.check("stacked markers -> solid line", multiMarker.getLineType() == Style.LineType.SOLID);

        Style multiColor = p.parse("rb-");
        a.check("first color wins (rb -> red)", multiColor.getColor().equals(StyleParser.colorFor('r')));

        // ---- helpers ---------------------------------------------------------
        a.check("colorFor unknown -> blue", StyleParser.colorFor('q').equals(Color.BLUE));
        a.check("markerFor unknown -> none", StyleParser.markerFor('q') == Style.Marker.NONE);
        a.check("color lookup table exposed", StyleParser.colorTable().containsKey(Character.valueOf('k')));
    }
}
