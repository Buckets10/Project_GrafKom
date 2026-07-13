import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Parametric Generation of Conic Curves - Computer Graphics");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        // Dark background color matching PPT theme
        getContentPane().setBackground(new Color(13, 27, 52));

        // Header panel
        JPanel headerPanel = createHeaderPanel();

        // Tabbed pane for 4 curves
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(18, 35, 65));
        tabbedPane.setForeground(Color.WHITE);
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));

        // Add tabs for each curve
        tabbedPane.addTab("⬤  Circle", new CirclePanel());
        tabbedPane.addTab("⬭  Ellipse", new EllipsePanel());
        tabbedPane.addTab("∪  Parabola", new ParabolaPanel());
        tabbedPane.addTab("⋈  Hyperbola", new HyperbolaPanel());

        // Style tabs
        tabbedPane.setBackgroundAt(0, new Color(0, 168, 232));
        tabbedPane.setBackgroundAt(1, new Color(0, 168, 232));
        tabbedPane.setBackgroundAt(2, new Color(0, 168, 232));
        tabbedPane.setBackgroundAt(3, new Color(0, 168, 232));

        // Main layout
        setLayout(new BorderLayout(0, 0));
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        // Info bar at bottom
        JPanel infoBar = createInfoBar();
        add(infoBar, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(10, 20, 45));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Parametric Generation of Conic Curves");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Computer Graphics — Semester 4  |  Implementation of Parametric Representation Algorithms");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(0, 168, 232));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setBackground(new Color(10, 20, 45));
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        // Formula summary on the right
        JLabel formulaLabel = new JLabel(
            "<html><div style='text-align:right;color:#00A8E8;font-size:10px;'>" +
            "Circle: x = xc + r·cos(θ) | y = yc + r·sin(θ)<br>" +
            "Ellipse: x = xc + a·cos(θ) | y = yc + b·sin(θ)<br>" +
            "Parabola: x = xp + a·t² | y = yp + 2·a·t<br>" +
            "Hyperbola: x = xc + a·sec(θ) | y = yc + b·tan(θ)" +
            "</div></html>"
        );
        formulaLabel.setFont(new Font("Monospaced", Font.PLAIN, 10));
        header.add(formulaLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel createInfoBar() {
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        info.setBackground(new Color(10, 20, 45));
        info.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0, 168, 232)));

        String[] hints = {
            "💡 Use sliders to change parameters interactively",
            "📐 Coordinate axes shown in canvas",
            "🔵 Points plotted using parametric equations from PPT"
        };

        for (String hint : hints) {
            JLabel lbl = new JLabel(hint);
            lbl.setForeground(new Color(150, 180, 210));
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
            info.add(lbl);
        }

        return info;
    }
}
