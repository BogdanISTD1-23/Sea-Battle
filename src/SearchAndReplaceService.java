import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.BadLocationException;
import javax.swing.text.JTextComponent;

public class SearchAndReplaceService {

  private final JFrame parentFrame;
  private final JTextComponent textComponent;

  private JDialog findDialog;
  private JDialog replaceDialog;

  private String lastQuery = "";
  private boolean caseSensitive = false;
  private boolean wholeWords = false;
  private int lastPosition = 0;

  public SearchAndReplaceService(JFrame parentFrame, JTextComponent textComponent) {
    this.parentFrame = parentFrame;
    this.textComponent = textComponent;
  }

  public void showFindDialog() {
    if (findDialog == null) {
      findDialog = buildFindDialog();
    }
    findDialog.setVisible(true);
  }

  public void showReplaceDialog() {
    if (replaceDialog == null) {
      replaceDialog = buildReplaceDialog();
    }
    replaceDialog.setVisible(true);
  }
