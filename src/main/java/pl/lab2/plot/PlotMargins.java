package pl.lab2.plot;

import javax.swing.JComponent;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;

/**
 * Klasa wyznaczająca marginesy zewnętrzne wykresu oraz wewnętrzny obszar rysowania danych.
 * <p>
 * Uwzględnia miejsce na tytuł wykresu, opisy osi X i Y, wartości liczbowe podziałki,
 * długość kresek podziałki oraz dodatkowy odstęp od krawędzi komponentu.
 *
 * @author <a href="https://github.com/PiotrJ4">PiotrJ4</a> (jp58606)
 */
public class PlotMargins {

    private static final FontRenderContext DEFAULT_FRC = new FontRenderContext(null, true, true);

    private Font titleFont = new Font("SansSerif", Font.BOLD, 16);
    private Font axisLabelFont = new Font("SansSerif", Font.PLAIN, 13);
    private Font tickFont = new Font("SansSerif", Font.PLAIN, 11);

    private String title = "";
    private String xLabel = "";
    private String yLabel = "";

    private String sampleXTick = "10.0";
    private String sampleYTick = "-10.0";

    private int tickLength = 15;
    private int gap = 6;
    private Insets padding = new Insets(10, 10, 10, 10);

    /**
     * Tworzy kalkulator marginesów z domyślnymi ustawieniami.
     */
    public PlotMargins() {
    }

    /**
     * Oblicza marginesy wykresu ({@code top}, {@code left}, {@code bottom}, {@code right}) w pikselach.
     *
     * @param g kontekst graficzny używany do pomiaru czcionek (może być {@code null})
     * @return obiekt {@link Insets} reprezentujący marginesy wokół pola rysowania wykresu
     */
    public Insets calculateMargins(Graphics g) {
        FontRenderContext frc = (g instanceof Graphics2D g2d)
                ? g2d.getFontRenderContext()
                : DEFAULT_FRC;

        int xTickWidth = measureTextWidth(tickFont, sampleXTick, frc);
        int xTickHeight = measureTextHeight(tickFont, sampleXTick, frc);
        int yTickWidth = measureTextWidth(tickFont, sampleYTick, frc);
        int yTickHeight = measureTextHeight(tickFont, sampleYTick, frc);

        int top = yTickHeight / 2;
        if (!title.isBlank()) {
            top = Math.max(top, measureTextHeight(titleFont, title, frc) + 2 * gap);
        }

        int bottom = tickLength + gap + xTickHeight;
        if (!xLabel.isBlank()) {
            bottom += gap + measureTextHeight(axisLabelFont, xLabel, frc);
        }

        int left = tickLength + gap + yTickWidth;
        if (!yLabel.isBlank()) {
            left += gap + measureTextHeight(axisLabelFont, yLabel, frc);
        }

        int right = xTickWidth / 2;

        return new Insets(
                top + padding.top,
                left + padding.left,
                bottom + padding.bottom,
                right + padding.right
        );
    }

    /**
     * Oblicza prostokątny obszar rysowania danych wewnątrz zadanych wymiarów okna lub panelu.
     *
     * @param width  szerokość panelu w pikselach
     * @param height wysokość panelu w pikselach
     * @param g      kontekst graficzny używany do pomiaru czcionek (może być {@code null})
     * @return prostokąt {@link Rectangle} wyznaczający pole kreślenia wykresu
     */
    public Rectangle calculatePlotArea(int width, int height, Graphics g) {
        Insets m = calculateMargins(g);
        int plotWidth = Math.max(0, width - m.left - m.right);
        int plotHeight = Math.max(0, height - m.top - m.bottom);
        return new Rectangle(m.left, m.top, plotWidth, plotHeight);
    }

    /**
     * Oblicza obszar rysowania danych bezpośrednio dla komponentu Swing z uwzględnieniem jego obramowania.
     *
     * @param component komponent Swing, na którym rysowany jest wykres
     * @param g         kontekst graficzny z metody rysującej (może być {@code null})
     * @return prostokąt {@link Rectangle} wyznaczający pole kreślenia wykresu
     */
    public Rectangle calculatePlotArea(JComponent component, Graphics g) {
        Insets m = calculateMargins(g);
        Insets border = component.getInsets();

        int left = m.left + border.left;
        int top = m.top + border.top;
        int right = m.right + border.right;
        int bottom = m.bottom + border.bottom;

        int plotWidth = Math.max(0, component.getWidth() - left - right);
        int plotHeight = Math.max(0, component.getHeight() - top - bottom);
        return new Rectangle(left, top, plotWidth, plotHeight);
    }

    /**
     * Ustawia tytuł wykresu uwzględniany przy obliczaniu górnego marginesu.
     *
     * @param title tekst tytułu (lub pusty ciąg, jeśli brak tytułu)
     */
    public void setTitle(String title) {
        this.title = (title != null) ? title : "";
    }

    /**
     * Ustawia podpisy osi X oraz Y uwzględniane przy obliczaniu dolnego i lewego marginesu.
     *
     * @param xLabel podpis osi poziomej X
     * @param yLabel podpis osi pionowej Y
     */
    public void setAxisLabels(String xLabel, String yLabel) {
        this.xLabel = (xLabel != null) ? xLabel : "";
        this.yLabel = (yLabel != null) ? yLabel : "";
    }

    /**
     * Ustawia przykładowe (najdłuższe spodziewane) etykiety wartości podziałki dla osi X i Y.
     *
     * @param sampleXTick przykładowy tekst wartości na osi X, np. {@code "100.0"}
     * @param sampleYTick przykładowy tekst wartości na osi Y, np. {@code "-100.0"}
     */
    public void setSampleTicks(String sampleXTick, String sampleYTick) {
        this.sampleXTick = (sampleXTick != null) ? sampleXTick : "";
        this.sampleYTick = (sampleYTick != null) ? sampleYTick : "";
    }

    /**
     * Ustawia jednakowy dodatkowy odstęp od wszystkich krawędzi wykresu.
     *
     * @param paddingPx odstęp w pikselach (wartości ujemne są zastępowane zerem)
     */
    public void setPadding(int paddingPx) {
        int safe = Math.max(0, paddingPx);
        this.padding = new Insets(safe, safe, safe, safe);
    }

    /**
     * Ustawia długość kreski głównej podziałki osi w pikselach.
     *
     * @param tickLength długość znacznika osi w pikselach
     */
    public void setTickLength(int tickLength) {
        this.tickLength = Math.max(0, tickLength);
    }

    /**
     * Ustawia czcionki używane do wyznaczania rozmiaru tytułu, podpisów osi i podziałki.
     *
     * @param titleFont     czcionka tytułu wykresu
     * @param axisLabelFont czcionka podpisów osi X i Y
     * @param tickFont      czcionka wartości liczbowych podziałki
     */
    public void setFonts(Font titleFont, Font axisLabelFont, Font tickFont) {
        if (titleFont != null) {
            this.titleFont = titleFont;
        }
        if (axisLabelFont != null) {
            this.axisLabelFont = axisLabelFont;
        }
        if (tickFont != null) {
            this.tickFont = tickFont;
        }
    }

    private static int measureTextWidth(Font font, String text, FontRenderContext frc) {
        if (font == null || text == null || text.isBlank()) {
            return 0;
        }
        return (int) Math.ceil(font.getStringBounds(text, frc).getWidth());
    }

    private static int measureTextHeight(Font font, String text, FontRenderContext frc) {
        if (font == null || text == null || text.isBlank()) {
            return 0;
        }
        LineMetrics metrics = font.getLineMetrics(text, frc);
        return (int) Math.ceil(metrics.getAscent() + metrics.getDescent());
    }
}
