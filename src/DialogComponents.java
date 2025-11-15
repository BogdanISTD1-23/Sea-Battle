import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

public class DialogComponents {

  private static final int BORDER_GAP = 6;
  private static final int PADDING = 10;
  private static final int TEXT_FIELD_COLUMNS = 20;
  private static final int DIALOG_WIDTH = 420;
  private static final int DIALOG_HEIGHT = 210;

  public static JDialog createBaseDialog(JFrame parentFrame, String title) {
    JDialog dialog = new JDialog(parentFrame, title, true);
    dialog.setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
    dialog.setResizable(false);
    dialog.setLocationRelativeTo(parentFrame);
    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    return dialog;
  }

  public static JPanel createContentPanel() {
    JPanel content = new JPanel(new BorderLayout(BORDER_GAP, BORDER_GAP));
    content.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    return content;
  }

  public static JTextField createTextField() {
    return new JTextField(TEXT_FIELD_COLUMNS);
  }

  public static JCheckBox createCaseSensitiveCheckBox() {
    return new JCheckBox("Match case");
  }

  public static JCheckBox createWholeWordCheckBox() {
    return new JCheckBox("Whole word");
  }

  public static JCheckBox createWholeWordsCheckBox() {
    return new JCheckBox("Whole words");
  }

  public static JButton createCloseButton(JDialog dialog) {
    JButton button = new JButton("Close");
    button.addActionListener(e -> dialog.setVisible(false));
    return button;
  }

  public static JButton createCloseButtonWithFocusReturn(JDialog dialog, JTextComponent textComponent) {
    JButton button = new JButton("Close");
    button.addActionListener(e -> {
      dialog.setVisible(false);
      SwingUtilities.invokeLater(() -> textComponent.requestFocusInWindow());
    });
    return button;
  }

  public static JPanel createFindNorthPanel(JTextField queryField) {
    JPanel panel = new JPanel(new BorderLayout(BORDER_GAP, BORDER_GAP));
    panel.add(new JLabel("Find:"), BorderLayout.WEST);
    panel.add(queryField, BorderLayout.CENTER);
    return panel;
  }

  public static JPanel createReplaceFieldsPanel(JTextField findField, JTextField replaceField) {
    JPanel panel = new JPanel(new GridLayout(2, 2, BORDER_GAP, BORDER_GAP));
    panel.add(new JLabel("Find:"));
    panel.add(findField);
    panel.add(new JLabel("Replace with:"));
    panel.add(replaceField);
    return panel;
  }

  public static JPanel createButtonsPanel(JButton... buttons) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, BORDER_GAP, 0));
    for (JButton button : buttons) {
      panel.add(button);
    }
    return panel;
  }

  public static JPanel createOptionsPanel(JCheckBox caseBox, JCheckBox wholeBox) {
    JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, BORDER_GAP, 0));
    options.add(caseBox);
    options.add(wholeBox);
    return options;
  }

  public static JPanel createCenterPanel(JLabel messageLabel, JPanel options) {
    JPanel centerPanel = new JPanel(new BorderLayout(0, BORDER_GAP));
    centerPanel.add(messageLabel, BorderLayout.NORTH);
    centerPanel.add(options, BorderLayout.CENTER);
    return centerPanel;
  }
}
