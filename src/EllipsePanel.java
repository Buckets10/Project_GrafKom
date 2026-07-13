import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ELLIPSE — Parametric Equations (from PPT):
 *   x = xc + a · cos(θ)
 *   y = yc + b · sin(θ)
 *   θ ∈ [0, 2π]
 *   Note: if a = b → circle
 */
public class EllipsePanel extends JPanel {

    private final EllipseCanvas canvas;
    private final SliderPanel[] sliders;

    public EllipsePanel() {
        setBackground(new Color(13, 27, 52));
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        canvas = new EllipseCanvas();
        sliders = new SliderPanel[4];

        JPanel controls = buildControls();
        add(canvas,   BorderLayout.CENTER);
        add(controls, BorderLayout.EAST);
    }

    private JPanel buildControls() {
        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setBackground(new Color(18, 35, 65));
        outer.setPreferredSize(new Dimension(280, 0));
        outer.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JLabel title = new JLabel("Ellipse Parameters");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        outer.add(title);

        outer.add(makeFormulaBox(
            "x = xc + a · cos(θ)",
            "y = yc + b · sin(θ)",
            "θ ∈ [0, 2π]",
            "Eccentricity: 0 < e < 1",
            "If a = b  →  becomes Circle"
        ));
        outer.add(Box.createVerticalStrut(8));

        sliders[0] = new SliderPanel("a",  "Semi-axis X (horizontal)", 10, 200, 50, 10.0);
        sliders[1] = new SliderPanel("b",  "Semi-axis Y (vertical)",   10, 200, 30, 10.0);
        sliders[2] = new SliderPanel("xc", "Center X", -50, 50, 0, 10.0);
        sliders[3] = new SliderPanel("Δθ", "Step (radians)", 1, 100, 5, 100.0);

        for (SliderPanel sp : sliders) {
            outer.add(sp);
            outer.add(Box.createVerticalStrut(4));
            sp.addChangeListener(e -> {
                canvas.refresh(sliders[0].getValue(), sliders[1].getValue(),
                               sliders[2].getValue(), sliders[3].getValue());
            });
        }

        outer.add(Box.createVerticalStrut(10));
        outer.add(makeAnalysisBox());
        outer.add(Box.createVerticalGlue());
        return outer;
    }

    private JPanel makeFormulaBox(String... lines) {
        JPanel box = new JPanel(new GridLayout(lines.length, 1, 0, 2));
        box.setBackground(new Color(8, 18, 40));
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 168, 232), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        for (String l : lines) {
            JLabel lbl = new JLabel(l);
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("Monospaced", Font.PLAIN, 11));
            box.add(lbl);
        }
        return box;
    }

    private JPanel makeAnalysisBox() {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(new Color(8, 18, 40));
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 180, 0), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        JLabel lbl = new JLabel(
            "<html><b style='color:#FFAA00'>Analysis:</b><br>" +
            "<span style='color:#CCDDEE;font-size:9px'>" +
            "• a mengontrol lebar horizontal kurva<br>" +
            "• b mengontrol tinggi vertikal kurva<br>" +
            "• Saat a = b, elips berubah jadi lingkaran<br>" +
            "• Δθ kecil → kurva halus, banyak titik<br>" +
            "• Δθ besar (≥0.5 rad) → tampak sebagai poligon" +
            "</span></html>"
        );
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        box.add(lbl);
        return box;
    }

    // ── Inner canvas ─────────────────────────────────────────────────────────
    private class EllipseCanvas extends ConicCanvas {
        private double a = 5, b = 3, xc = 0, step = 0.05;
        private double yc = 0;

        void refresh(double a, double b, double xc, double step) {
            this.a = a; this.b = b; this.xc = xc; this.step = step;
            repaint();
        }

        @Override
        protected void drawCurve(Graphics2D g2) {
            List<Point2D.Double> pts = new ArrayList<>();

            // === ALGORITHM from PPT ===
            // Initialization: define (xc, yc), semi-axes a (horizontal), b (vertical)
            // Iteration: θ from 0 to 2π with step
            // Calculation: x = xc + a·cos(θ),  y = yc + b·sin(θ)
            // Rendering: connect consecutive points

            for (double theta = 0; theta <= 2 * Math.PI + step / 2; theta += step) {
                double x = xc + a * Math.cos(theta);
                double y = yc + b * Math.sin(theta);
                pts.add(new Point2D.Double(x, y));
            }

            // Draw center
            g2.setColor(new Color(255, 80, 80));
            int cx = toPixelX(xc), cy = toPixelY(yc);
            g2.fillOval(cx - 5, cy - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString("(xc,yc)", cx + 6, cy - 4);

            // Draw semi-axis indicators
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[]{4, 4}, 0));
            // Horizontal axis (a)
            g2.setColor(new Color(255, 200, 0, 150));
            g2.drawLine(cx, cy, toPixelX(xc + a), cy);
            g2.setColor(new Color(255, 200, 0));
            g2.setFont(new Font("Monospaced", Font.BOLD, 10));
            g2.drawString(String.format("a=%.1f", a), cx + (int)(a * scale / 2) - 10, cy - 6);
            // Vertical axis (b)
            g2.setColor(new Color(100, 255, 100, 150));
            g2.drawLine(cx, cy, cx, toPixelY(yc + b));
            g2.setColor(new Color(100, 255, 100));
            g2.drawString(String.format("b=%.1f", b), cx + 6, cy - (int)(b * scale / 2));

            // Foci: c = sqrt(a²-b²) if a>b
            if (a > b) {
                double c = Math.sqrt(a * a - b * b);
                g2.setColor(new Color(255, 140, 0));
                g2.fillOval(toPixelX(xc + c) - 4, cy - 4, 8, 8);
                g2.fillOval(toPixelX(xc - c) - 4, cy - 4, 8, 8);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
                g2.drawString("F1", toPixelX(xc - c) - 4, cy - 6);
                g2.drawString("F2", toPixelX(xc + c) - 4, cy - 6);
            }

            drawPoints(g2, pts, CURVE_COLOR, POINT_COLOR, true);
        }

        @Override
        protected void drawParameterInfo(Graphics2D g2) {
            int px = 12, py = 20;
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.setColor(new Color(8, 18, 40, 200));
            g2.fillRoundRect(px - 4, py - 14, 260, 98, 6, 6);
            g2.setColor(new Color(0, 168, 232));
            g2.drawRoundRect(px - 4, py - 14, 260, 98, 6, 6);

            g2.setColor(new Color(0, 200, 255));
            g2.drawString("ELLIPSE — Parametric", px, py);
            g2.setColor(Color.WHITE);
            g2.drawString(String.format("a  = %.2f (horizontal)", a), px, py + 16);
            g2.drawString(String.format("b  = %.2f (vertical)",   b), px, py + 30);
            g2.drawString(String.format("xc = %.2f", xc),            px, py + 44);
            g2.drawString(String.format("yc = %.2f", yc),            px, py + 58);
            g2.drawString(String.format("Δθ = %.3f rad", step),      px, py + 72);

            double e = a > b ? Math.sqrt(1 - (b*b)/(a*a)) : Math.sqrt(1 - (a*a)/(b*b));
            g2.setColor(new Color(0, 168, 232));
            g2.drawString(String.format("e  = %.3f", e), px, py + 86);
        }
    }
}
