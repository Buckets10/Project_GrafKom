import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Base canvas panel providing a Cartesian coordinate system.
 * All curve panels extend this class.
 */
public abstract class ConicCanvas extends JPanel {

    protected static final Color BG_COLOR        = new Color(13, 27, 52);
    protected static final Color AXIS_COLOR      = new Color(80, 110, 160);
    protected static final Color GRID_COLOR      = new Color(25, 45, 80);
    protected static final Color TICK_COLOR      = new Color(100, 130, 170);
    protected static final Color LABEL_COLOR     = new Color(150, 180, 210);
    protected static final Color CURVE_COLOR     = new Color(0, 200, 255);
    protected static final Color POINT_COLOR     = new Color(255, 220, 0);
    protected static final Color ASYMPTOTE_COLOR = new Color(255, 100, 100);

    // Cartesian scale: pixels per unit
    protected double scale = 40.0;

    // Pixel coordinate of the Cartesian origin
    protected int originX, originY;

    public ConicCanvas() {
        setBackground(BG_COLOR);
        setPreferredSize(new Dimension(550, 480));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Recompute origin every repaint (panel may be resized)
        originX = getWidth()  / 2;
        originY = getHeight() / 2;

        drawGrid(g2);
        drawAxes(g2);
        drawCurve(g2);
        drawParameterInfo(g2);
    }

    // ── Grid ────────────────────────────────────────────────────────────────
    private void drawGrid(Graphics2D g2) {
        g2.setStroke(new BasicStroke(0.5f));
        g2.setColor(GRID_COLOR);

        int step = (int) scale;
        // Vertical lines
        for (int px = originX % step; px < getWidth(); px += step) {
            g2.drawLine(px, 0, px, getHeight());
        }
        // Horizontal lines
        for (int py = originY % step; py < getHeight(); py += step) {
            g2.drawLine(0, py, getWidth(), py);
        }
    }

    // ── Axes ────────────────────────────────────────────────────────────────
    private void drawAxes(Graphics2D g2) {
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(AXIS_COLOR);

        // X axis
        g2.drawLine(0, originY, getWidth(), originY);
        // Y axis
        g2.drawLine(originX, 0, originX, getHeight());

        // Arrow heads
        g2.fillPolygon(
            new int[]{getWidth()-1, getWidth()-10, getWidth()-10},
            new int[]{originY,       originY-5,     originY+5}, 3
        );
        g2.fillPolygon(
            new int[]{originX,    originX-5,  originX+5},
            new int[]{0,          10,          10}, 3
        );

        // Axis labels
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(LABEL_COLOR);
        g2.drawString("X", getWidth()-14, originY - 8);
        g2.drawString("Y", originX + 8,  14);
        g2.drawString("O", originX + 4,  originY + 14);

        // Tick marks and numbers
        g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(TICK_COLOR);

        int step = (int) scale;
        // X ticks
        for (int px = originX + step; px < getWidth() - 10; px += step) {
            int unit = (px - originX) / step;
            g2.drawLine(px, originY - 3, px, originY + 3);
            g2.setColor(LABEL_COLOR);
            g2.drawString(String.valueOf(unit), px - 4, originY + 14);
            g2.setColor(TICK_COLOR);
        }
        for (int px = originX - step; px > 5; px -= step) {
            int unit = (px - originX) / step;
            g2.drawLine(px, originY - 3, px, originY + 3);
            g2.setColor(LABEL_COLOR);
            g2.drawString(String.valueOf(unit), px - 6, originY + 14);
            g2.setColor(TICK_COLOR);
        }
        // Y ticks
        for (int py = originY - step; py > 5; py -= step) {
            int unit = (originY - py) / step;
            g2.drawLine(originX - 3, py, originX + 3, py);
            g2.setColor(LABEL_COLOR);
            g2.drawString(String.valueOf(unit), originX - 18, py + 4);
            g2.setColor(TICK_COLOR);
        }
        for (int py = originY + step; py < getHeight() - 5; py += step) {
            int unit = (originY - py) / step;
            g2.drawLine(originX - 3, py, originX + 3, py);
            g2.setColor(LABEL_COLOR);
            g2.drawString(String.valueOf(unit), originX - 22, py + 4);
            g2.setColor(TICK_COLOR);
        }
    }

    // ── Coordinate conversion ────────────────────────────────────────────────
    /** Convert Cartesian x → pixel x */
    protected int toPixelX(double cx) {
        return (int) Math.round(originX + cx * scale);
    }

    /** Convert Cartesian y → pixel y (Y-axis flipped for screen) */
    protected int toPixelY(double cy) {
        return (int) Math.round(originY - cy * scale);
    }

    // ── Draw a list of Cartesian points as a connected polyline + dots ───────
    protected void drawPoints(Graphics2D g2, List<Point2D.Double> pts, Color curveColor, Color dotColor) {
        drawPoints(g2, pts, curveColor, dotColor, false);
    }

    protected void drawPoints(Graphics2D g2, List<Point2D.Double> pts, Color curveColor, Color dotColor, boolean showLabels) {
        if (pts.isEmpty()) return;

        // Draw connecting lines
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(curveColor);
        for (int i = 1; i < pts.size(); i++) {
            Point2D.Double p0 = pts.get(i - 1);
            Point2D.Double p1 = pts.get(i);
            g2.drawLine(toPixelX(p0.x), toPixelY(p0.y),
                        toPixelX(p1.x), toPixelY(p1.y));
        }

        // Draw individual points
        g2.setColor(dotColor);
        for (Point2D.Double p : pts) {
            int px = toPixelX(p.x);
            int py = toPixelY(p.y);
            g2.fillOval(px - 2, py - 2, 5, 5);
        }

        // Draw coordinate labels on each point
        if (showLabels) {
            Font labelFont = new Font("Monospaced", Font.PLAIN, 8);
            g2.setFont(labelFont);
            FontMetrics fm = g2.getFontMetrics();

            for (Point2D.Double p : pts) {
                int px = toPixelX(p.x);
                int py = toPixelY(p.y);
                String labelX = String.format("x=%.1f", p.x);
                String labelY = String.format("y=%.1f", p.y);
                int lw = Math.max(fm.stringWidth(labelX), fm.stringWidth(labelY));
                int lh = fm.getHeight();

                // Smart offset: push label away from canvas edges
                int offX = 5;
                int offY = -5;
                if (px + offX + lw > getWidth() - 4)     offX = -(lw + 4);
                if (py + offY - fm.getAscent() - lh < 4) offY = fm.getAscent() + lh + 5;

                // Background box for readability
                g2.setColor(new Color(8, 18, 40, 180));
                g2.fillRoundRect(px + offX - 1, py + offY - fm.getAscent() - lh - 1,
                                 lw + 4, lh * 2 + 2, 3, 3);

                // Label text
                g2.setColor(new Color(255, 240, 130));
                g2.drawString(labelX, px + offX, py + offY - lh);
                g2.drawString(labelY, px + offX, py + offY);
            }
        }
    }

    // ── Subclasses implement these ───────────────────────────────────────────
    protected abstract void drawCurve(Graphics2D g2);
    protected abstract void drawParameterInfo(Graphics2D g2);
}
