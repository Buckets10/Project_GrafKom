import javax.swing.*;
import javax.swing.event.ChangeListener;
import java.awt.*;

/**
 * A labeled slider component styled to match the dark theme.
 */
public class SliderPanel extends JPanel {

    private final JSlider slider;
    private final JLabel  valueLabel;
    private final double  scale;   // divide raw int by this to get real value
    private final String  paramSymbol;

    /**
     * @param symbol      parameter symbol, e.g. "r", "a", "θ-step"
     * @param description short description
     * @param min         raw integer minimum  (value = min/scale)
     * @param max         raw integer maximum
     * @param initial     raw integer initial value
     * @param scale       divisor to convert int → double
     */
    public SliderPanel(String symbol, String description,
                       int min, int max, int initial, double scale) {
        this.scale       = scale;
        this.paramSymbol = symbol;

        setBackground(new Color(18, 35, 65));
        setLayout(new BorderLayout(5, 2));
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        // Label row
        JPanel labelRow = new JPanel(new BorderLayout());
        labelRow.setBackground(new Color(18, 35, 65));

        JLabel nameLabel = new JLabel(symbol + " — " + description);
        nameLabel.setForeground(new Color(0, 168, 232));
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 11));

        valueLabel = new JLabel(formatValue(initial));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        labelRow.add(nameLabel,  BorderLayout.WEST);
        labelRow.add(valueLabel, BorderLayout.EAST);

        // Slider
        slider = new JSlider(min, max, initial);
        slider.setBackground(new Color(18, 35, 65));
        slider.setForeground(new Color(0, 168, 232));

        add(labelRow, BorderLayout.NORTH);
        add(slider,   BorderLayout.CENTER);

        // Update value label on change
        slider.addChangeListener(e -> valueLabel.setText(formatValue(slider.getValue())));
    }

    private String formatValue(int raw) {
        double v = raw / scale;
        if (scale == 1.0) return String.valueOf(raw);
        return String.format("%.2f", v);
    }

    public double getValue() {
        return slider.getValue() / scale;
    }

    public void addChangeListener(ChangeListener l) {
        slider.addChangeListener(l);
    }
}
