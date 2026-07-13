import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PARABOLA — Parametric Equations (from PPT):
 *   x = xp + a · t²
 *   y = yp + 2 · a · t
 *   t ∈ [t1, t2]   (open curve, linear parameter)
 *   (xp, yp) = vertex
 *   a = focus parameter
 */
public class ParabolaPanel extends JPanel {

    private final ParabolaCanvas canvas;
    private final SliderPanel[]  sliders;

    public ParabolaPanel() {
        setBackground(new Color(13, 27, 52));
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        canvas = new ParabolaCanvas();
        sliders = new SliderPanel[6];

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

        JLabel title = new JLabel("Parabola Parameters");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        outer.add(title);

        outer.add(makeFormulaBox(
            "x = xp + a · t²",
            "y = yp + 2 · a · t",
            "t ∈ [t1, t2]",
            "Eccentricity: e = 1",
            "(xp, yp) = Vertex,  a = focus"
        ));
        outer.add(Box.createVerticalStrut(8));

        sliders[0] = new SliderPanel("a",   "Focus parameter",  1, 50,  10, 10.0);
        sliders[1] = new SliderPanel("xp",  "Vertex X",        -50, 50,  0, 10.0);
        sliders[2] = new SliderPanel("yp",  "Vertex Y",        -50, 50,  0, 10.0);
        sliders[3] = new SliderPanel("t1",  "t start",         -100,-10,-50, 10.0);
        sliders[4] = new SliderPanel("t2",  "t end",            10, 100,  50, 10.0);
        sliders[5] = new SliderPanel("Δt",  "Step (parameter)",  1, 100,   5, 100.0);

        for (SliderPanel sp : sliders) {
            outer.add(sp);
            outer.add(Box.createVerticalStrut(4));
            sp.addChangeListener(e -> {
                canvas.refresh(sliders[0].getValue(), sliders[1].getValue(),
                               sliders[2].getValue(), sliders[3].getValue(),
                               sliders[4].getValue(), sliders[5].getValue());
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
            "• a mengontrol lebar pembukaan kurva<br>" +
            "• a kecil → kurva sempit,  a besar → kurva lebar<br>" +
            "• (xp,yp) adalah titik puncak (vertex) kurva<br>" +
            "• Rentang t menentukan panjang kurva yang dirender<br>" +
            "• Parameter t bersifat linear (bukan angular)<br>" +
            "• Δt kecil → kurva halus, banyak titik<br>" +
            "• Δt besar → kurva tampak poligon (segmen kasar)" +
            "</span></html>"
        );
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        box.add(lbl);
        return box;
    }

    // ── Inner canvas ─────────────────────────────────────────────────────────
    private class ParabolaCanvas extends ConicCanvas {
        private double a = 1, xp = 0, yp = 0, t1 = -5, t2 = 5, step = 0.05;

        void refresh(double a, double xp, double yp, double t1, double t2, double step) {
            this.a = a; this.xp = xp; this.yp = yp;
            this.t1 = t1; this.t2 = t2; this.step = step;
            repaint();
        }

        @Override
        protected void drawCurve(Graphics2D g2) {
            List<Point2D.Double> pts = new ArrayList<>();

            // === ALGORITHM from PPT ===
            // Initialization: define vertex (xp,yp), focus a, parameter range [t1,t2]
            // Iteration: t from t1 to t2 with step (adjustable via Δt slider)
            // Calculation: x = xp + a·t²,   y = yp + 2·a·t
            // Rendering: connect consecutive points

            for (double t = t1; t <= t2 + step / 2; t += step) {
                double x = xp + a * t * t;
                double y = yp + 2 * a * t;
                pts.add(new Point2D.Double(x, y));
            }

            // Draw vertex
            int vpx = toPixelX(xp), vpy = toPixelY(yp);
            g2.setColor(new Color(255, 80, 80));
            g2.fillOval(vpx - 5, vpy - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString("Vertex (xp,yp)", vpx + 7, vpy + 4);

            // Draw axis of symmetry (horizontal line through vertex)
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[]{4, 4}, 0));
            g2.setColor(new Color(0, 168, 232, 120));
            g2.drawLine(0, vpy, getWidth(), vpy);
            g2.setColor(new Color(0, 168, 232, 180));
            g2.setFont(new Font("SansSerif", Font.ITALIC, 9));
            g2.drawString("Axis of Symmetry", vpx + 10, vpy - 6);

            // Draw focus point: F = (xp + a, yp)  [for x = xp + a·t²]
            int fpx = toPixelX(xp + 1.0 / (4 * a));
            g2.setColor(new Color(255, 140, 0));
            g2.fillOval(fpx - 4, vpy - 4, 8, 8);
            g2.setColor(new Color(255, 140, 0));
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.drawString("F", fpx + 4, vpy - 4);

            drawPoints(g2, pts, new Color(100, 255, 150), POINT_COLOR, true);
        }

        @Override
        protected void drawParameterInfo(Graphics2D g2) {
            int px = 12, py = 20;
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.setColor(new Color(8, 18, 40, 200));
            g2.fillRoundRect(px - 4, py - 14, 260, 114, 6, 6);
            g2.setColor(new Color(0, 168, 232));
            g2.drawRoundRect(px - 4, py - 14, 260, 114, 6, 6);

            g2.setColor(new Color(100, 255, 150));
            g2.drawString("PARABOLA — Parametric", px, py);
            g2.setColor(Color.WHITE);
            g2.drawString(String.format("a  = %.2f (focus param)", a), px, py + 16);
            g2.drawString(String.format("xp = %.2f (vertex X)",   xp), px, py + 30);
            g2.drawString(String.format("yp = %.2f (vertex Y)",   yp), px, py + 44);
            g2.drawString(String.format("t1 = %.2f", t1),             px, py + 58);
            g2.drawString(String.format("t2 = %.2f", t2),             px, py + 72);
            g2.drawString(String.format("Δt = %.3f", step),           px, py + 86);
            g2.setColor(new Color(0, 168, 232));
            int n = (int)((t2 - t1) / step) + 1;
            g2.drawString("Points: " + n, px + 140, py + 100);
        }
    }
}
