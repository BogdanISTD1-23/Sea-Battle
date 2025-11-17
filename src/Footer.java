import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;

public class Footer extends JPanel {
  // Supress "has no definition of serialVersionUID" warning
  private static final long serialVersionUID = 1L;

  private JLabel statusLabel;
  private JLabel fileNameLabel;
  private JLabel cursorLabel;
  private JLabel lengthLabel;
  private JComboBox<String> zoomCombo;

  private JTextPane textPane;

  public Footer(JTextPane textPane) {
    this.textPane = textPane;

    setLayout(new BorderLayout());
    setBackground(Color.LIGHT_GRAY);
    setBorder(BorderFactory.createEtchedBorder());

    Font footerFont = new Font("Arial", Font.PLAIN, 12);

    statusLabel = createLabel("Status: Ready", footerFont);
    fileNameLabel = createLabel("File: New Document", footerFont);
    cursorLabel = createLabel("Line: 1, Column: 1", footerFont);
    lengthLabel = createLabel("Length: 0 chars", footerFont);

    JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
    leftPanel.setBackground(Color.LIGHT_GRAY);
    leftPanel.add(statusLabel);
    leftPanel.add(fileNameLabel);
    leftPanel.add(cursorLabel);
    leftPanel.add(lengthLabel);

    JLabel zoomLabel = new JLabel("Zoom:");
    zoomLabel.setFont(footerFont);

    String[] zoomOptions = { "25%", "50%", "75%", "100%", "125%", "150%", "200%" };
    zoomCombo = new JComboBox<>(zoomOptions);
    zoomCombo.setEditable(true);
    zoomCombo.setSelectedItem("100%");
    zoomCombo.setFont(footerFont);
    zoomCombo.setPreferredSize(new Dimension(60, 22));
    zoomCombo.setMaximumSize(new Dimension(60, 22));
    zoomCombo.setMinimumSize(new Dimension(60, 22));

    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
    rightPanel.setBackground(Color.LIGHT_GRAY);
    rightPanel.add(zoomLabel);
    rightPanel.add(zoomCombo);

    add(leftPanel, BorderLayout.WEST);
    add(rightPanel, BorderLayout.EAST);

    setupZoomActionListeners();
  }

  public void setFileNameLabel(String name) {
    SwingUtilities.invokeLater(() -> fileNameLabel.setText("File: " + name));
  }

  private void applyZoom(float newSize) {
    if (newSize < 8)
      newSize = 8;
    if (newSize > 200)
      newSize = 200;

    Font newFont = textPane.getFont().deriveFont(newSize);
    SwingUtilities.invokeLater(() -> textPane.setFont(newFont));

    // baseFontSize = newSize;
    updateZoomComboExact(newSize);
  }

  private void setupZoomActionListeners() {
    zoomCombo.addActionListener(evt -> {
      Object sel = zoomCombo.getSelectedItem();
      if (sel != null) {
        String s = sel.toString().trim();
        s = s.replace("%", "");
        try {
          int percent = Integer.parseInt(s);
          if (percent > 0 && percent <= 200) {
            float newSize = 35 * percent / 100f;
            applyZoom(newSize);
          }
        } catch (NumberFormatException ignored) {
        }
      }
    });

    textPane.addMouseWheelListener(e -> {
      if (e.isControlDown()) {
        int notches = e.getWheelRotation();
        float currentSize = textPane.getFont().getSize2D();
        float newSize = currentSize - notches * 2;
        applyZoom(newSize);
      }
    });
  }

  private void updateZoomComboExact(float newSize) {
    int percent = Math.round(newSize / 35f * 100);
    zoomCombo.setSelectedItem(percent + "%");
  }

  public void updateLength() {
    int length = textPane.getText().length();
    SwingUtilities.invokeLater(() -> {
      lengthLabel.setText("Length: " + length + " chars");
    });
  }

  public void setStatus(FooterStatus status) {
    SwingUtilities.invokeLater(() -> {
      statusLabel.setText("Status: " + status.getText());
    });
  }

  public void setCursorPosition(int line, int column) {
    SwingUtilities.invokeLater(() -> {
      cursorLabel.setText("Line: " + line + ", Column: " + column);
    });
  }

  public void toggleVisibility() {
    setVisible(!isVisible());
  }

  private JLabel createLabel(String text, Font font) {
    JLabel label = new JLabel(text);
    label.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    label.setFont(font);
    return label;
  }
}
