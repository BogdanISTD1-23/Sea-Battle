import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.Timer;
import javax.swing.text.BadLocationException;
import javax.swing.text.JTextComponent;

public class SearchAndReplaceService {

  private final JFrame parentFrame;
  private final JTextComponent textComponent;

  private JDialog findDialog;
  private JDialog replaceDialog;

  private JLabel replaceMessageLabel;

  private String lastQuery = "";
  private boolean caseSensitive = false;
  private boolean wholeWords = false;
  private int lastPosition = 0;

  private Timer messageTimer;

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

  private JDialog buildFindDialog() {
    JDialog dialog = new JDialog(parentFrame, "Find", false);
    dialog.setSize(380, 160);
    dialog.setLocationRelativeTo(parentFrame);

    JPanel content = new JPanel(new BorderLayout(8, 8));
    content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JTextField queryField = new JTextField(20);
    JCheckBox caseBox = new JCheckBox("Match case");
    JCheckBox wholeBox = new JCheckBox("Whole word");

    JButton findNext = new JButton("Find Next");
    JButton findPrev = new JButton("Find Previous");
    JButton close = new JButton("Close");

    findNext.addActionListener(e -> {
      if (queryField.getText().isEmpty()) {
        return;
      }
      updateOptions(queryField, caseBox, wholeBox);
      if (!findNext()) {
        showNotFound(dialog);
      }
    });

    findPrev.addActionListener(e -> {
      if (queryField.getText().isEmpty()) {
        return;
      }
      updateOptions(queryField, caseBox, wholeBox);
      if (!findPrevious()) {
        showNotFound(dialog);
      }
    });

    queryField.addActionListener(e -> {
      if (queryField.getText().isEmpty()) {
        return;
      }
      updateOptions(queryField, caseBox, wholeBox);
      if (!findFirst()) {
        showNotFound(dialog);
      }
    });

    close.addActionListener(e -> dialog.setVisible(false));

    JPanel north = new JPanel(new BorderLayout(6, 6));
    north.add(new JLabel("Find:"), BorderLayout.WEST);
    north.add(queryField, BorderLayout.CENTER);

    JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    options.add(caseBox);
    options.add(wholeBox);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    buttons.add(findNext);
    buttons.add(findPrev);
    buttons.add(close);

    content.add(north, BorderLayout.NORTH);
    content.add(options, BorderLayout.CENTER);
    content.add(buttons, BorderLayout.SOUTH);

    dialog.add(content);
    return dialog;
  }

  private void updateOptions(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox) {
    lastQuery = queryField.getText();
    caseSensitive = caseBox.isSelected();
    wholeWords = wholeBox.isSelected();
    if (textComponent.getSelectedText() != null) {
      lastPosition = textComponent.getSelectionEnd();
    } else {
      lastPosition = textComponent.getCaretPosition();
    }
  }

  private boolean findFirst() {
    lastPosition = 0;
    return findNext();
  }

  private boolean findNext() {
    int start = Math.max(lastPosition, 0);
    int index = findFrom(start);
    if (index < 0 && start > 0) {
      index = findFrom(0);
    }
    if (index >= 0) {
      select(index, lastQuery.length());
      lastPosition = index + lastQuery.length();
      return true;
    }
    return false;
  }

  private boolean findPrevious() {
    int caret = textComponent.getSelectionStart();
    if (caret < 0) {
      caret = textComponent.getCaretPosition();
    }

    String document = getDocumentSource();
    String query = getProcessedQuery();

    int found = -1;
    int pos = 0;
    while (true) {
      pos = indexOf(document, query, pos);
      if (pos == -1 || pos >= caret) {
        break;
      }
      found = pos;
      pos++;
    }

    if (found >= 0) {
      select(found, lastQuery.length());
      lastPosition = found;
      return true;
    }

    pos = 0;
    while (true) {
      pos = indexOf(document, query, pos);
      if (pos == -1) {
        break;
      }
      found = pos;
      pos++;
    }
    if (found >= 0) {
      select(found, lastQuery.length());
      lastPosition = found;
      return true;
    }
    return false;
  }

  private JDialog buildReplaceDialog() {
    JDialog dialog = new JDialog(parentFrame, "Replace", false);
    dialog.setSize(420, 210);
    dialog.setLocationRelativeTo(parentFrame);

    JPanel content = new JPanel(new BorderLayout(8, 8));
    content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JTextField findField = new JTextField(20);
    JTextField replaceField = new JTextField(20);
    JCheckBox caseBox = new JCheckBox("Match case");
    JCheckBox wholeBox = new JCheckBox("Whole words");

    JButton findNext = new JButton("Find Next");
    JButton replace = new JButton("Replace");
    JButton replaceAll = new JButton("Replace All");
    JButton close = new JButton("Close");

    findNext.addActionListener(e -> {
      if (findField.getText().isEmpty()) {
        return;
      }
      updateOptions(findField, caseBox, wholeBox);
      if (!findFirst()) {
        showNotFound();
      }
    });

    replace.addActionListener(e -> {
      if (textComponent.getSelectedText() == null) {
        updateOptions(findField, caseBox, wholeBox);
        if (!findFirst()) {
          showNotFound();
          return;
        }
      }
      replaceSelection(replaceField.getText());
      showMessageInDialog("Replaced");
      if (!findNext()) {
      }
    });

    replaceAll.addActionListener(e -> {
      if (findField.getText().isEmpty()) {
        return;
      }
      updateOptions(findField, caseBox, wholeBox);
      int count = replaceAll(replaceField.getText());
      showMessageInDialog("Replaced " + count + " occurrence(s)");
      findField.setText("");
      replaceField.setText("");
    });

    close.addActionListener(e -> dialog.setVisible(false));

    JPanel fields = new JPanel(new GridLayout(2, 2, 6, 6));
    fields.add(new JLabel("Find:"));
    fields.add(findField);
    fields.add(new JLabel("Replace with:"));
    fields.add(replaceField);

    replaceMessageLabel = new JLabel(" ");
    replaceMessageLabel.setForeground(Color.RED);
    replaceMessageLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

    JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    options.add(caseBox);
    options.add(wholeBox);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    buttons.add(findNext);
    buttons.add(replace);
    buttons.add(replaceAll);
    buttons.add(close);

    JPanel centerPanel = new JPanel(new BorderLayout(0, 5));
    centerPanel.add(replaceMessageLabel, BorderLayout.NORTH);
    centerPanel.add(options, BorderLayout.CENTER);

    content.add(fields, BorderLayout.NORTH);
    content.add(centerPanel, BorderLayout.CENTER);
    content.add(buttons, BorderLayout.SOUTH);

    dialog.add(content);
    return dialog;
  }

  private int findFrom(int start) {
    if (lastQuery == null || lastQuery.isEmpty()) {
      return -1;
    }
    String document = getDocumentSource();
    String query = getProcessedQuery();
    return indexOf(document, query, start);
  }

  private int indexOf(String document, String query, int start) {
    int index = document.indexOf(query, start);
    while (index >= 0) {
      if (!wholeWords || isWholeWord(document, index, query.length())) {
        return index;
      }
      index = document.indexOf(query, index + 1);
    }
    return -1;
  }
  private boolean isWholeWord(String document, int index, int length) {
    if (index > 0) {
      char before = document.charAt(index - 1);
      if (Character.isLetterOrDigit(before) || before == '_') {
        return false;
      }
    }
    if (index + length < document.length()) {
      char after = document.charAt(index + length);
      if (Character.isLetterOrDigit(after) || after == '_') {
        return false;
      }
    }
    return true;
  }
  private void select(int start, int length) {
    textComponent.requestFocus();
    textComponent.setCaretPosition(start);
    textComponent.moveCaretPosition(start + length);
  }
  private void replaceSelection(String replacement) {
    if (replacement == null) {
      replacement = "";
    }
    try {
      if (textComponent.getSelectedText() == null) {
        return;
      }
      int start = textComponent.getSelectionStart();
      int end = textComponent.getSelectionEnd();
      textComponent.getDocument().remove(start, end - start);
      textComponent.getDocument().insertString(start, replacement, null);
      textComponent.setCaretPosition(start + replacement.length());
    } catch (BadLocationException e) {
      showError("Cannot replace text: " + e.getMessage());
    }
  }

  private int replaceAll(String replacement) {
    if (lastQuery == null || lastQuery.isEmpty()) {
      return 0;
    }
    String document = textComponent.getText();
    String processedDoc = caseSensitive ? document : document.toLowerCase();
    String query = getProcessedQuery();

    StringBuilder result = new StringBuilder(document);
    int count = 0;
    int offset = 0;

    while (true) {
      int index = indexOf(processedDoc, query, offset);
      if (index < 0) {
        break;
      }
      result.replace(index, index + lastQuery.length(), replacement);
      processedDoc = caseSensitive ? result.toString() : result.toString().toLowerCase();
      offset = index + replacement.length();
      count++;
    }

    if (count > 0) {
      textComponent.setText(result.toString());
    }
    return count;
  }
  private String getDocumentSource() {
    String text = textComponent.getText();
    return caseSensitive ? text : text.toLowerCase();
  }

  private String getProcessedQuery() {
    return caseSensitive ? lastQuery : lastQuery.toLowerCase();
  }
  private void showNotFound() {
    showMessageInDialog("Text not found");
  }

  private void showNotFound(JDialog dialog) {
    javax.swing.JOptionPane.showMessageDialog(dialog, "Text not found");
  }

  private void showError(String message) {
    showMessageInDialog("Error: " + message);
  }

  private void showMessageInDialog(String message) {
    if (replaceMessageLabel == null) {
      return;
    }

    SwingUtilities.invokeLater(() -> {
      replaceMessageLabel.setForeground(Color.RED);
      replaceMessageLabel.setText(message);

      messageTimer = new Timer(3000, e -> {
        replaceMessageLabel.setText(" ");
        messageTimer.stop();
      });
      messageTimer.setRepeats(false);
      messageTimer.start();
    });
  }
}
