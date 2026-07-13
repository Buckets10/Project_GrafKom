import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CIRCLE — Parametric Equations (from PPT):
 *   x = xc + r · cos(θ)
 *   y = yc + r · sin(θ)
 *   θ ∈ [0, 2π]
 */
public class CirclePanel extends JPanel {

    private double r    = 3.0;   // radius
    private double xc   = 0.0;   // center x
    private double yc   = 0.0;   // center y
    private double step = 0.05;  // θ step (delta)

    private final CircleCanvas canvas;

    // Sliders
    private final SliderPanel sliderR;
    private final SliderPanel sliderXc;
    private final SliderPanel sliderYc;
    private final SliderPanel sliderStep;

    public CirclePanel() {
        setBackground(new Color(13, 27, 52));
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        canvas = new CircleCanvas();

        // ── Control panel ───────────────────────────────────────────────────
        JPanel controls = buildControls();

        // Layout: canvas left, controls right
        add(canvas,   BorderLayout.CENTER);
        add(controls, BorderLayout.EAST);

        // Sliders
        sliderR    = findSlider(controls, 0);
        sliderXc   = findSlider(controls, 1);
        sliderYc   = findSlider(controls, 2);
        sliderStep = findSlider(controls, 3);
    }

    // Helper — we wire sliders inside buildControls
    private SliderPanel[] sliders;

    private JPanel buildControls() {
        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setBackground(new Color(18, 35, 65));
        outer.setPreferredSize(new Dimension(280, 0));
        outer.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        // Title
        JLabel title = new JLabel("Circle Parameters");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        outer.add(title);

        // Equation box
        outer.add(makeFormulaBox(
            "x = xc + r · cos(θ)",
            "y = yc + r · sin(θ)",
            "θ ∈ [0, 2π]",
            "Eccentricity: e = 0"
        ));
        outer.add(Box.createVerticalStrut(8));

        sliders = new SliderPanel[]{
            new SliderPanel("r",  "Radius",   10, 150, 30, 10.0),
            new SliderPanel("xc", "Center X", -50, 50,  0, 10.0),
            new SliderPanel("yc", "Center Y", -50, 50,  0, 10.0),
            new SliderPanel("Δθ", "Step (radians)", 1, 100, 5, 100.0)
        };

        for (SliderPanel sp : sliders) {
            outer.add(sp);
            outer.add(Box.createVerticalStrut(4));
            sp.addChangeListener(e -> {
                r    = sliders[0].getValue();
                xc   = sliders[1].getValue();
                yc   = sliders[2].getValue();
                step = sliders[3].getValue();
                canvas.refresh(r, xc, yc, step);
            });
        }

        // Analysis label
        outer.add(Box.createVerticalStrut(10));
        outer.add(makeAnalysisBox());
        outer.add(Box.createVerticalGlue());

        return outer;
    }

    private SliderPanel findSlider(JPanel p, int idx) {
        return sliders[idx];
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
            "• Δθ kecil → kurva halus, komputasi lebih berat<br>" +
            "• Δθ besar → kurva tampak poligon (khas saat Δθ ≥ 0.5 rad)<br>" +
            "• Circle special case Ellipse: saat a = b = r<br>" +
            "• r mengontrol jarak titik dari pusat (xc, yc)" +
            "</span></html>"
        );
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        box.add(lbl);
        return box;
    }

    // ── Inner canvas ─────────────────────────────────────────────────────────
    private class CircleCanvas extends ConicCanvas {

        private double r = 3, xc = 0, yc = 0, step = 0.05;

        void refresh(double r, double xc, double yc, double step) {
            this.r = r; this.xc = xc; this.yc = yc; this.step = step;
            repaint();
        }

        @Override
        protected void drawCurve(Graphics2D g2) {
            List<Point2D.Double> pts = new ArrayList<>();

            // === ALGORITHM from PPT ===
            // Initialization: define center (xc,yc), radius r, θ range [0, 2π]
            // Iteration: θ from 0 to 2π with step
            // Calculation: x = xc + r·cos(θ),  y = yc + r·sin(θ)
            // Rendering: connect consecutive points

            for (double theta = 0; theta <= 2 * Math.PI + step / 2; theta += step) {
                double x = xc + r * Math.cos(theta);
                double y = yc + r * Math.sin(theta);
                pts.add(new Point2D.Double(x, y));
            }

            // Draw center point
            g2.setColor(new Color(255, 80, 80));
            int cx = toPixelX(xc), cy = toPixelY(yc);
            g2.fillOval(cx - 5, cy - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString("(xc,yc)", cx + 6, cy - 4);

            // Draw radius line
            if (!pts.isEmpty()) {
                Point2D.Double first = pts.get(0);
                g2.setColor(new Color(255, 200, 0, 120));
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0, new float[]{4, 4}, 0));
                g2.drawLine(cx, cy, toPixelX(first.x), toPixelY(first.y));
                g2.setColor(new Color(255, 200, 0));
                g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                g2.drawString(String.format("r=%.1f", r),
                        cx + (int)((toPixelX(first.x)-cx)/2) + 5,
                        cy + (int)((toPixelY(first.y)-cy)/2));
            }

            drawPoints(g2, pts, CURVE_COLOR, POINT_COLOR, true);
        }

        @Override
        protected void drawParameterInfo(Graphics2D g2) {
            int px = 12, py = 20;
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));

            // Box
            g2.setColor(new Color(8, 18, 40, 200));
            g2.fillRoundRect(px - 4, py - 14, 240, 82, 6, 6);
            g2.setColor(new Color(0, 168, 232));
            g2.drawRoundRect(px - 4, py - 14, 240, 82, 6, 6);

            g2.setColor(new Color(0, 200, 255));
            g2.drawString("CIRCLE — Parametric", px, py);
            g2.setColor(Color.WHITE);
            g2.drawString(String.format("r  = %.2f", r),      px, py + 16);
            g2.drawString(String.format("xc = %.2f", xc),     px, py + 30);
            g2.drawString(String.format("yc = %.2f", yc),     px, py + 44);
            g2.drawString(String.format("Δθ = %.3f rad", step), px, py + 58);
            g2.setColor(new Color(0, 168, 232));
            int n = (int)(2 * Math.PI / step) + 1;
            g2.drawString("Points: " + n, px + 130, py + 58);
        }
    }
}
