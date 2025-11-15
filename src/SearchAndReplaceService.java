import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;



public class SearchAndReplaceService {

  private final JFrame parentFrame;
  private final JTextComponent textComponent;

  private JDialog findDialog;
  private JDialog replaceDialog;

  private JLabel findMessageLabel;
  private JLabel replaceMessageLabel;

  private String lastQuery;
  private boolean caseSensitive;
  private boolean wholeWords;
  private int lastPosition;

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
      replaceDialog.addWindowListener(new WindowAdapter() {
        public void windowClosing(WindowEvent e) {
          textComponent.requestFocusInWindow();
        }

        public void windowClosed(WindowEvent e) {
          textComponent.requestFocusInWindow();
        }
      });
    }
    replaceDialog.setVisible(true);
  }

  public boolean findNext() {
    if (lastQuery == null || lastQuery.isEmpty()) {
      return false;
    }
    return findNextInternal();
  }

  private JDialog buildFindDialog() {
    JDialog dialog = createBaseDialog("Find", 420, 210);
    JPanel content = createContentPanel();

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
      if (!findNextInternal()) {
        showNotFoundInFind();
      }
    });

    findPrev.addActionListener(e -> {
      if (queryField.getText().isEmpty()) {
        return;
      }
      updateOptions(queryField, caseBox, wholeBox);
      if (!findPrevious()) {
        showNotFoundInFind();
      }
    });

    queryField.addActionListener(e -> {
      if (queryField.getText().isEmpty()) {
        return;
      }
      updateOptions(queryField, caseBox, wholeBox);
      if (!findFirst()) {
        showNotFoundInFind();
      }
    });

    close.addActionListener(e -> dialog.setVisible(false));

    setupF3KeyBinding(dialog, () -> {
      if (queryField.getText().isEmpty()) {
        return;
      }
      updateOptions(queryField, caseBox, wholeBox);
      if (!findNextInternal()) {
        showNotFoundInFind();
      }
    });

    JPanel north = new JPanel(new BorderLayout(6, 6));
    north.add(new JLabel("Find:"), BorderLayout.WEST);
    north.add(queryField, BorderLayout.CENTER);

    findMessageLabel = createMessageLabel();

    JPanel options = createOptionsPanel(caseBox, wholeBox);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    buttons.add(findNext);
    buttons.add(findPrev);
    buttons.add(close);

    JPanel centerPanel = createCenterPanel(findMessageLabel, options);

    content.add(north, BorderLayout.NORTH);
    content.add(centerPanel, BorderLayout.CENTER);
    content.add(buttons, BorderLayout.SOUTH);

    dialog.add(content);
    return dialog;
  }

  private void updateOptions(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox) {
    lastQuery = queryField.getText();
    caseSensitive = caseBox.isSelected();
    wholeWords = wholeBox.isSelected();
    lastPosition = getStartPosition();
  }

  private int getStartPosition() {
    if (textComponent.getSelectedText() != null) {
      return textComponent.getSelectionEnd();
    } else {
      return textComponent.getCaretPosition();
    }
  }

  private boolean findFirst() {
    if (lastQuery == null) {
      return false;
    }
    lastPosition = 0;
    return findNextInternal();
  }

  private boolean findNextInternal() {
    if (lastQuery == null) {
      return false;
    }
    int start = Math.max(lastPosition, 0);
    int index = findFrom(start);
    if (index < 0 && start > 0) {
      index = findFrom(0);
    }
    if (index >= 0) {
      select(index, lastQuery.length());
      updateLastPosition(index);
      return true;
    }
    return false;
  }

  private void updateLastPosition(int index) {
    lastPosition = index + lastQuery.length();
  }

  private boolean findPrevious() {
    if (lastQuery == null) {
      return false;
    }
    int caret = getCaretPosition();

    String document = getDocumentSource();
    String query = getProcessedQuery();

    int found = findAllBeforeCaret(document, query, caret);

    if (found >= 0) {
      select(found, lastQuery.length());
      updateLastPosition(found);
      return true;
    }

    found = findLastInDocument(document, query);
    if (found >= 0) {
      select(found, lastQuery.length());
      updateLastPosition(found);
      return true;
    }
    return false;
  }

  private int getCaretPosition() {
    int caret = textComponent.getSelectionStart();
    if (caret < 0) {
      caret = textComponent.getCaretPosition();
    }
    return caret;
  }

  private int findAllBeforeCaret(String document, String query, int caret) {
    int found = -1;
    int pos = 0;
    int maxIterations = document.length();
    int iterations = 0;

    while (iterations < maxIterations) {
      pos = indexOf(document, query, pos);
      if (pos == -1 || pos >= caret) {
        break;
      }
      found = pos;
      pos++;
      iterations++;
    }
    return found;
  }

  private int findLastInDocument(String document, String query) {
    int found = -1;
    int pos = 0;
    int maxIterations = document.length();
    int iterations = 0;

    while (iterations < maxIterations) {
      pos = indexOf(document, query, pos);
      if (pos == -1) {
        break;
      }
      found = pos;
      pos++;
      iterations++;
    }
    return found;
  }

  private JDialog buildReplaceDialog() {
    JDialog dialog = createBaseDialog("Replace", 420, 210);
    JPanel content = createContentPanel();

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
      if (!findNextInternal()) {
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
      showMessage(replaceMessageLabel, "Replaced");
      findNextInternal();
    });

    replaceAll.addActionListener(e -> {
      if (findField.getText().isEmpty()) {
        return;
      }
      updateOptions(findField, caseBox, wholeBox);
      int count = replaceAll(replaceField.getText());
      showMessage(replaceMessageLabel, "Replaced " + count + " occurrence(s)");
      findField.setText("");
      replaceField.setText("");
    });

    close.addActionListener(e -> {
      dialog.setVisible(false);
      SwingUtilities.invokeLater(() -> {
        textComponent.requestFocusInWindow();
      });
    });

    setupF3KeyBinding(dialog, () -> {
      if (findField.getText().isEmpty()) {
        return;
      }
      updateOptions(findField, caseBox, wholeBox);
      if (!findNextInternal()) {
        showNotFound();
      }
    });

    JPanel fields = new JPanel(new GridLayout(2, 2, 6, 6));
    fields.add(new JLabel("Find:"));
    fields.add(findField);
    fields.add(new JLabel("Replace with:"));
    fields.add(replaceField);

    replaceMessageLabel = createMessageLabel();

    JPanel options = createOptionsPanel(caseBox, wholeBox);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    buttons.add(findNext);
    buttons.add(replace);
    buttons.add(replaceAll);
    buttons.add(close);

    JPanel centerPanel = createCenterPanel(replaceMessageLabel, options);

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
      if (isWordCharacter(before)) {
        return false;
      }
    }
    if (index + length < document.length()) {
      char after = document.charAt(index + length);
      if (isWordCharacter(after)) {
        return false;
      }
    }
    return true;
  }

  private boolean isWordCharacter(char ch) {
    return Character.isLetterOrDigit(ch) || ch == '_';
  }
  private void select(int start, int length) {
    focusTextComponent();
    setSelectionRange(start, length);
  }

  private void focusTextComponent() {
    textComponent.requestFocus();
  }

  private void setSelectionRange(int start, int length) {
    textComponent.setCaretPosition(start);
    textComponent.moveCaretPosition(start + length);
  }
  private void replaceSelection(String replacement) {
    if (replacement == null) {
      replacement = "";
    }
    if (textComponent.getSelectedText() == null) {
      return;
    }
    try {
      int[] bounds = getSelectionBounds();
      performTextReplacement(bounds[0], bounds[1], replacement);
    } catch (BadLocationException e) {
      showError("Cannot replace text: " + e.getMessage());
    }
  }

  private int[] getSelectionBounds() {
    return new int[]{textComponent.getSelectionStart(), textComponent.getSelectionEnd()};
  }

  private void performTextReplacement(int start, int end, String replacement) throws BadLocationException {
    removeText(start, end);
    insertText(start, replacement);
    setCaretAfterReplacement(start, replacement);
  }

  private void removeText(int start, int end) throws BadLocationException {
    textComponent.getDocument().remove(start, end - start);
  }

  private void insertText(int start, String replacement) throws BadLocationException {
    textComponent.getDocument().insertString(start, replacement, null);
  }

  private void setCaretAfterReplacement(int start, String replacement) {
    textComponent.setCaretPosition(start + replacement.length());
  }

  private int replaceAll(String replacement) {
    if (lastQuery == null || lastQuery.isEmpty()) {
      return 0;
    }
    String document = textComponent.getText();
    String processedDoc = getProcessedDocument(document);
    String query = getProcessedQuery();

    StringBuilder result = new StringBuilder(document);
    int count = performReplacement(processedDoc, query, result, replacement);
    if (count > 0) {
      updateTextComponent(result);
    }
    return count;
  }

  private String getProcessedDocument(String document) {
    return caseSensitive ? document : document.toLowerCase();
  }

  private int performReplacement(String processedDoc, String query, StringBuilder result, String replacement) {
    int count = 0;
    int offset = 0;
    int maxIterations = result.length();
    int iterations = 0;

    while (iterations < maxIterations) {
      int index = indexOf(processedDoc, query, offset);
      if (index < 0) {
        break;
      }
      performSingleReplacement(result, index, replacement);
      processedDoc = updateProcessedDocument(result);
      offset = index + replacement.length();
      count++;
      iterations++;
    }
    return count;
  }

  private void performSingleReplacement(StringBuilder result, int index, String replacement) {
    result.replace(index, index + lastQuery.length(), replacement);
  }

  private String updateProcessedDocument(StringBuilder result) {
    return caseSensitive ? result.toString() : result.toString().toLowerCase();
  }

  private void updateTextComponent(StringBuilder result) {
    textComponent.setText(result.toString());
  }
  private String getDocumentSource() {
    String text = textComponent.getText();
    return caseSensitive ? text : text.toLowerCase();
  }

  private String getProcessedQuery() {
    if (lastQuery == null) {
      return "";
    }
    return caseSensitive ? lastQuery : lastQuery.toLowerCase();
  }
  private void showNotFound() {
    showMessage(replaceMessageLabel, "Text not found");
  }

  private void showNotFoundInFind() {
    showMessage(findMessageLabel, "Text not found");
  }

  private void showError(String message) {
    showMessage(replaceMessageLabel, "Error: " + message);
  }

  private JLabel createMessageLabel() {
    JLabel label = new JLabel(" ");
    label.setForeground(Color.RED);
    label.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
    return label;
  }

  private JPanel createOptionsPanel(JCheckBox caseBox, JCheckBox wholeBox) {
    JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    options.add(caseBox);
    options.add(wholeBox);
    return options;
  }

  private JPanel createCenterPanel(JLabel messageLabel, JPanel options) {
    JPanel centerPanel = new JPanel(new BorderLayout(0, 5));
    centerPanel.add(messageLabel, BorderLayout.NORTH);
    centerPanel.add(options, BorderLayout.CENTER);
    return centerPanel;
  }

  private void showMessage(JLabel messageLabel, String message) {
    if (messageLabel == null) {
      return;
    }

    SwingUtilities.invokeLater(() -> {
      updateMessageLabel(messageLabel, message);
      stopExistingTimer();
      messageTimer = createMessageTimer(messageLabel);
      messageTimer.start();
    });
  }

  private void updateMessageLabel(JLabel messageLabel, String message) {
    messageLabel.setForeground(Color.RED);
    messageLabel.setText(message);
  }

  private void stopExistingTimer() {
    if (messageTimer != null && messageTimer.isRunning()) {
      messageTimer.stop();
    }
  }

  private Timer createMessageTimer(JLabel messageLabel) {
    Timer timer = new Timer(3000, e -> {
      clearMessageLabel(messageLabel);
      messageTimer.stop();
    });
    timer.setRepeats(false);
    return timer;
  }

  private void clearMessageLabel(JLabel messageLabel) {
    messageLabel.setText(" ");
  }

  private JDialog createBaseDialog(String title, int width, int height) {
    JDialog dialog = new JDialog(parentFrame, title, true);
    dialog.setSize(width, height);
    dialog.setResizable(false);
    dialog.setLocationRelativeTo(parentFrame);
    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    return dialog;
  }

  private JPanel createContentPanel() {
    JPanel content = new JPanel(new BorderLayout(8, 8));
    content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    return content;
  }

  private void setupF3KeyBinding(JDialog dialog, Runnable action) {
    InputMap inputMap = dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
    ActionMap actionMap = dialog.getRootPane().getActionMap();

    KeyStroke f3Key = KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0);
    inputMap.put(f3Key, "findNextAction");

    actionMap.put("findNextAction", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        action.run();
      }
    });
  }
}
