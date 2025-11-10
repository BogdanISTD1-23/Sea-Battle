import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Font;
import javax.swing.colorchooser.AbstractColorChooserPanel;
import javax.swing.event.ChangeListener;
import javax.swing.event.ChangeEvent;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.JColorChooser;
import javax.swing.JTextArea;
import javax.swing.text.JTextComponent;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;

public class TextColorDialog {
  private JFrame parentFrame;
  private JTextComponent textComponent;
  private JDialog colorDialog;
  private JColorChooser colorchooser;
  private JLabel previewLabel;

  public TextColorDialog(JFrame parentFrame, JTextArea textArea) {
    this.parentFrame = parentFrame;
    this.textComponent = textArea;
  }

  public TextColorDialog(JFrame parentFrame, javax.swing.JTextPane textPane) {
    this.parentFrame = parentFrame;
    this.textComponent = textPane;
  }

  public void showColorDialog() {
    if (colorDialog == null) {
      colorDialog = createColorDialog();
    }

    Color currentColor = textComponent.getForeground();
    colorchooser.setColor(currentColor);
    previewLabel.setForeground(currentColor);

    colorDialog.setLocationRelativeTo(parentFrame);
    colorDialog.setVisible(true);
  }

  private JDialog createColorDialog() {
    JDialog dialog = new JDialog(parentFrame, "Text Color", true);
    dialog.setLayout(new BorderLayout(10, 10));
    dialog.setResizable(false);

    previewLabel = createPreviewLabel();
    colorchooser = createColorChooser();

    JPanel previewPanel = new JPanel(new BorderLayout());
    previewPanel.add(previewLabel, BorderLayout.CENTER);
    previewPanel.setBorder(BorderFactory.createTitledBorder("Preview"));

    JPanel buttonPanel = createButtonPanel();

    dialog.add(previewPanel, BorderLayout.NORTH);
    dialog.add(colorchooser, BorderLayout.CENTER);
    dialog.add(buttonPanel, BorderLayout.SOUTH);

    addPreviewListeners();
    dialog.pack();
    return dialog;
  }

  private JColorChooser createColorChooser() {
    JColorChooser chooser = new JColorChooser(textComponent.getForeground());
    chooser.setBorder(BorderFactory.createTitledBorder("Choose text color"));
    chooser.setPreviewPanel(new JPanel());

    AbstractColorChooserPanel[] panels = chooser.getChooserPanels();

    for (AbstractColorChooserPanel panel : panels) {
      String displayName = panel.getDisplayName();
      if (displayName.equals("HSV") ||
        displayName.equals("HSL") ||
        displayName.equals("CMYK")) {
        chooser.removeChooserPanel(panel);
      }
    }
    return chooser;
  }

  private JLabel createPreviewLabel() {
    JLabel label = new JLabel("Text Color Preview", SwingConstants.CENTER);
    label.setPreferredSize(new Dimension(500, 100));
    label.setForeground(textComponent.getForeground());
    label.setBackground(Color.WHITE);
    label.setOpaque(true);
    label.setFont(new Font("SansSerif", Font.BOLD, 30));
    return label;
  }

  private JPanel createButtonPanel() {
    JPanel panel = new JPanel();
    JButton okButton = new JButton("OK");
    JButton cancelButton = new JButton("Cancel");

    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        setSelectedColor();
        colorDialog.setVisible(false);
      }
    });

    cancelButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        colorDialog.setVisible(false);
      }
    });

    panel.add(okButton);
    panel.add(cancelButton);
    return panel;
  }

  private void addPreviewListeners() {
    colorchooser.getSelectionModel().addChangeListener(new ChangeListener() {
      public void stateChanged(ChangeEvent e) {
        Color newColor = colorchooser.getColor();
        previewLabel.setForeground(newColor);
      }
    });
  }

  private void setSelectedColor() {
    Color finalColor = colorchooser.getColor();
    textComponent.setForeground(finalColor);
  }
}
