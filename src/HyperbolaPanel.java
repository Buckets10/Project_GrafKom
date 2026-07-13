import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/**
 * HYPERBOLA — Parametric Equations (from PPT):
 *   x = xc + a · sec(θ)
 *   y = yc + b · tan(θ)
 *   Right branch: θ ∈ (-π/2, π/2)
 *   Left branch:  θ ∈ (π/2, 3π/2)
 *
 * Asymptotes: y = ±(b/a)·x
 */
public class HyperbolaPanel extends JPanel {

    private final HyperbolaCanvas canvas;
    private final SliderPanel[]   sliders;

    public HyperbolaPanel() {
        setBackground(new Color(13, 27, 52));
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        canvas = new HyperbolaCanvas();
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

        JLabel title = new JLabel("Hyperbola Parameters");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        outer.add(title);

        outer.add(makeFormulaBox(
            "x = xc + a · sec(θ)",
            "y = yc + b · tan(θ)",
            "Right: θ ∈ (-π/2, π/2)",
            "Left:  θ ∈ (π/2, 3π/2)",
            "Eccentricity: e > 1",
            "Asymptotes: y = ±(b/a)·x"
        ));
        outer.add(Box.createVerticalStrut(8));

        sliders[0] = new SliderPanel("a",  "Semi-transverse axis", 10, 150, 30, 10.0);
        sliders[1] = new SliderPanel("b",  "Semi-conjugate axis",  10, 150, 20, 10.0);
        sliders[2] = new SliderPanel("xc", "Center X", -50, 50, 0, 10.0);
        sliders[3] = new SliderPanel("Δθ", "Step (radians)", 1, 50, 3, 100.0);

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
            lbl.setFont(new Font("Monospaced", Font.PLAIN, 10));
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
            "• a = semi-sumbu transversal: jarak pusat ke puncak<br>" +
            "• b = semi-sumbu konjugasi: mengontrol lebar pembukaan<br>" +
            "• Garis asimtot: y = ±(b/a)·x<br>" +
            "• sec(θ) & tan(θ) → titik-titik mendekati asimtot<br>" +
            "• θ dijauhi dari ±π/2 agar sec/tan tidak tak terhingga" +
            "</span></html>"
        );
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        box.add(lbl);
        return box;
    }

    // ── Inner canvas ─────────────────────────────────────────────────────────
    private class HyperbolaCanvas extends ConicCanvas {
        private double a = 3, b = 2, xc = 0, step = 0.03;
        private double yc = 0;

        void refresh(double a, double b, double xc, double step) {
            this.a = a; this.b = b; this.xc = xc; this.step = step;
            repaint();
        }

        @Override
        protected void drawCurve(Graphics2D g2) {
            // === ALGORITHM from PPT ===
            // sec(θ) = 1/cos(θ),  tan(θ) = sin(θ)/cos(θ)
            // We avoid θ too close to ±π/2 (epsilon guard)

            double eps = 0.05; // stay eps away from singularity

            // RIGHT branch: θ ∈ (-π/2 + eps, π/2 - eps)
            List<Point2D.Double> rightPts = new ArrayList<>();
            for (double t = -Math.PI/2 + eps; t <= Math.PI/2 - eps; t += step) {
                double cosT = Math.cos(t);
                if (Math.abs(cosT) < 1e-9) continue;
                double x = xc + a / cosT;               // a · sec(θ)
                double y = yc + b * Math.tan(t);         // b · tan(θ)
                rightPts.add(new Point2D.Double(x, y));
            }

            // LEFT branch: θ ∈ (π/2 + eps, 3π/2 - eps)
            List<Point2D.Double> leftPts = new ArrayList<>();
            for (double t = Math.PI/2 + eps; t <= 3*Math.PI/2 - eps; t += step) {
                double cosT = Math.cos(t);
                if (Math.abs(cosT) < 1e-9) continue;
                double x = xc + a / cosT;
                double y = yc + b * Math.tan(t);
                leftPts.add(new Point2D.Double(x, y));
            }

            // Draw asymptotes: y = ±(b/a)·x
            drawAsymptotes(g2);

            // Draw both branches
            drawPoints(g2, rightPts, new Color(255, 120, 80),  POINT_COLOR, true);
            drawPoints(g2, leftPts,  new Color(255, 120, 80),  POINT_COLOR, true);

            // Center point
            int cx = toPixelX(xc), cy = toPixelY(yc);
            g2.setColor(new Color(255, 80, 80));
            g2.fillOval(cx - 5, cy - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString("(xc,yc)", cx + 6, cy - 4);

            // Vertices at (xc ± a, yc)
            int v1x = toPixelX(xc + a), v2x = toPixelX(xc - a);
            g2.setColor(new Color(0, 255, 200));
            g2.fillOval(v1x - 4, cy - 4, 8, 8);
            g2.fillOval(v2x - 4, cy - 4, 8, 8);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.drawString("V+", v1x + 4, cy - 6);
            g2.drawString("V-", v2x - 16, cy - 6);

            // Foci: c = sqrt(a² + b²)
            double c = Math.sqrt(a * a + b * b);
            int f1x = toPixelX(xc + c), f2x = toPixelX(xc - c);
            g2.setColor(new Color(255, 140, 0));
            g2.fillOval(f1x - 4, cy - 4, 8, 8);
            g2.fillOval(f2x - 4, cy - 4, 8, 8);
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.drawString("F+", f1x + 4, cy - 6);
            g2.drawString("F-", f2x - 16, cy - 6);
        }

        private void drawAsymptotes(Graphics2D g2) {
            // y = (b/a) · (x - xc) + yc
            double slope = b / a;
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[]{6, 6}, 0));
            g2.setColor(ASYMPTOTE_COLOR);

            // Two asymptote lines across the whole canvas
            double xLeft  = (0 - originX) / scale + xc;
            double xRight = (getWidth() - originX) / scale + xc;

            // Asymptote 1: +slope
            int y1L = toPixelY(slope * (xLeft  - xc) + yc);
            int y1R = toPixelY(slope * (xRight - xc) + yc);
            g2.drawLine(0, y1L, getWidth(), y1R);

            // Asymptote 2: -slope
            int y2L = toPixelY(-slope * (xLeft  - xc) + yc);
            int y2R = toPixelY(-slope * (xRight - xc) + yc);
            g2.drawLine(0, y2L, getWidth(), y2R);

            // Labels
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(new Font("Monospaced", Font.ITALIC, 9));
            g2.drawString(String.format("y = +%.2f·x", slope), 10, y1L + 12);
            g2.drawString(String.format("y = -%.2f·x", slope), 10, y2L - 4);
        }

        @Override
        protected void drawParameterInfo(Graphics2D g2) {
            int px = 12, py = 20;
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.setColor(new Color(8, 18, 40, 200));
            g2.fillRoundRect(px - 4, py - 14, 280, 114, 6, 6);
            g2.setColor(new Color(0, 168, 232));
            g2.drawRoundRect(px - 4, py - 14, 280, 114, 6, 6);

            g2.setColor(new Color(255, 120, 80));
            g2.drawString("HYPERBOLA — Parametric", px, py);
            g2.setColor(Color.WHITE);
            g2.drawString(String.format("a  = %.2f (semi-transverse)", a), px, py + 16);
            g2.drawString(String.format("b  = %.2f (semi-conjugate)",  b), px, py + 30);
            g2.drawString(String.format("xc = %.2f", xc),                 px, py + 44);
            g2.drawString(String.format("yc = %.2f", yc),                 px, py + 58);
            g2.drawString(String.format("Δθ = %.3f rad", step),           px, py + 72);
            double e = Math.sqrt(1 + (b * b) / (a * a));
            g2.setColor(new Color(0, 168, 232));
            g2.drawString(String.format("e  = %.3f  (e > 1 ✓)", e),       px, py + 86);
            double slope = b / a;
            g2.setColor(ASYMPTOTE_COLOR);
            g2.drawString(String.format("Asym: y = ±%.2f·x", slope),      px, py + 100);
        }
    }
}
