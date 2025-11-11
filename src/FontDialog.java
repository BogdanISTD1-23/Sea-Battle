import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.text.JTextComponent;
import javax.swing.SwingConstants;

public class FontDialog {
  private JFrame parent;
  private JTextComponent textComponent;
  private JDialog fontDialog;

  public FontDialog(JFrame parent, JTextArea textArea) {
    this.parent = parent;
    this.textComponent = textArea;
  }

  public FontDialog(JFrame parent, javax.swing.JTextPane textPane) {
    this.parent = parent;
    this.textComponent = textPane;
  }

  public void showFontDialog() {
    if (fontDialog == null) {
      fontDialog = createFontDialog();
    }
    int x = parent.getX() + 50;
    int y = parent.getY() + 50;
    fontDialog.setLocation(x, y);
    fontDialog.setVisible(true);
  }

  private JDialog createFontDialog() {
    JDialog dialog = new JDialog(parent, "Font", true);
    dialog.setLayout(new BorderLayout(10, 10));
    dialog.setSize(500, 500);
    dialog.setResizable(false);

    JComboBox<String> fontComboBox = createFontComboBox();
    JComboBox<String> styleComboBox = createStyleComboBox();
    JComboBox<Integer> sizeComboBox = createSizeComboBox();

    JLabel previewLabel = createPreviewLabel();

    JPanel selectionPanel = createSelectionPanel(fontComboBox, styleComboBox, sizeComboBox);
    JPanel buttonPanel = createButtonPanel(fontComboBox, styleComboBox, sizeComboBox, previewLabel);

    dialog.add(selectionPanel, BorderLayout.NORTH);
    dialog.add(previewLabel, BorderLayout.CENTER);
    dialog.add(buttonPanel, BorderLayout.SOUTH);

    setInitialFontState(fontComboBox, styleComboBox, sizeComboBox, previewLabel);
    addPreviewListeners(fontComboBox, styleComboBox, sizeComboBox, previewLabel);

    return dialog;
  }

  private JPanel createSelectionPanel(JComboBox<String> fontComboBox,
                                      JComboBox<String> styleComboBox,
                                      JComboBox<Integer> sizeComboBox) {
    JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

    panel.add(new JLabel("Font:"));
    panel.add(fontComboBox);

    panel.add(new JLabel("Style:"));
    panel.add(styleComboBox);

    panel.add(new JLabel("Size:"));
    panel.add(sizeComboBox);

    return panel;
  }

  private JComboBox<String> createFontComboBox() {
    String[] fontNames = GraphicsEnvironment
                          .getLocalGraphicsEnvironment()
                          .getAvailableFontFamilyNames();
    return new JComboBox<>(fontNames);
  }

  private JComboBox<String> createStyleComboBox() {
    return new JComboBox<>(FontConstants.FONT_STYLES);
  }

  private JComboBox<Integer> createSizeComboBox() {
    Integer[] sizes = new Integer[FontConstants.FONT_SIZES_COUNT];
    for (int i = 0; i < sizes.length; i++) {
      sizes[i] = FontConstants.MIN_FONT_SIZE + i * FontConstants.FONT_SIZE_STEP;
    }

    JComboBox<Integer> comboBox = new JComboBox<>(sizes);
    comboBox.setEditable(true);
    return comboBox;
  }

  private JLabel createPreviewLabel() {
    JLabel label = new JLabel("Hello World", SwingConstants.CENTER);
    label.setPreferredSize(new Dimension(300, 100));
    return label;
  }

  private JPanel createButtonPanel(JComboBox<String> fontComboBox,
                                   JComboBox<String> styleComboBox,
                                   JComboBox<Integer> sizeComboBox,
                                   JLabel previewLabel) {
    JPanel panel = new JPanel();
    JButton okButton = new JButton("OK");
    JButton cancelButton = new JButton("Cancel");

    okButton.addActionListener(e -> {
      setSelectedFont(fontComboBox, styleComboBox, sizeComboBox);
      fontDialog.setVisible(false);
    });
    cancelButton.addActionListener(e -> {
      fontDialog.setVisible(false);
    });

    panel.add(okButton);
    panel.add(cancelButton);
    return panel;
  }

  private void setInitialFontState(JComboBox<String> fontComboBox,
                                   JComboBox<String> styleComboBox,
                                   JComboBox<Integer> sizeComboBox,
                                   JLabel previewLabel) {
    Font currentFont = textComponent.getFont();
    fontComboBox.setSelectedItem(currentFont.getFamily());
    styleComboBox.setSelectedIndex(currentFont.getStyle());
    sizeComboBox.setSelectedItem(currentFont.getSize());
    previewLabel.setFont(currentFont);
  }

  private void addPreviewListeners(JComboBox<String> fontComboBox,
                                   JComboBox<String> styleComboBox,
                                   JComboBox<Integer> sizeComboBox,
                                   JLabel previewLabel) {
    ActionListener updatePreview = e -> {
      String fontName = (String) fontComboBox.getSelectedItem();
      int style = styleComboBox.getSelectedIndex();
      int size = parseFontSize(sizeComboBox.getEditor().getItem());
      Font font = new Font(fontName, style, size);
      previewLabel.setFont(font);
    };

    fontComboBox.addActionListener(updatePreview);
    styleComboBox.addActionListener(updatePreview);
    sizeComboBox.addActionListener(updatePreview);
  }

  private void setSelectedFont(JComboBox<String> fontComboBox,
                               JComboBox<String> styleComboBox,
                               JComboBox<Integer> sizeComboBox) {
    String fontName = (String) fontComboBox.getSelectedItem();
    int style = styleComboBox.getSelectedIndex();
    int size = parseFontSize(sizeComboBox.getEditor().getItem());

    Font font = new Font(fontName, style, size);
    textComponent.setFont(font);
  }

  private static int parseFontSize(Object sizeInput) {
    try {
      if (sizeInput instanceof Integer) {
        return (Integer) sizeInput;
      }
      return Integer.parseInt(sizeInput.toString().trim());
    } catch (NumberFormatException e) {
      return FontConstants.DEFAULT_FONT_SIZE;
    }
  }
}
