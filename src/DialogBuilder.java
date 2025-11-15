import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.text.JTextComponent;

public class DialogBuilder {

  private static final String ACTION_FIND_NEXT = "findNextAction";
  private static final String MESSAGE_TEXT_NOT_FOUND = "Text not found";
  private static final String MESSAGE_REPLACED = "Replaced";
  private static final String MESSAGE_ERROR_PREFIX = "Error: ";

  private final JFrame parentFrame;
  private final SearchEngine searchEngine;
  private final JTextComponent textComponent;

  public DialogBuilder(JFrame parentFrame, SearchEngine searchEngine, JTextComponent textComponent) {
    this.parentFrame = parentFrame;
    this.searchEngine = searchEngine;
    this.textComponent = textComponent;
  }

  public JDialog buildFindDialog() {
    JDialog dialog = DialogComponents.createBaseDialog(parentFrame, "Find");
    JPanel content = DialogComponents.createContentPanel();

    JTextField queryField = DialogComponents.createTextField();
    JCheckBox caseBox = DialogComponents.createCaseSensitiveCheckBox();
    JCheckBox wholeBox = DialogComponents.createWholeWordCheckBox();

    JLabel messageLabel = MessageDisplay.createMessageLabel();
    MessageDisplay messageDisplay = new MessageDisplay(messageLabel);

    JButton findNextBtn = createFindNextButton(queryField, caseBox, wholeBox, messageDisplay);
    JButton findPrevBtn = createFindPreviousButton(queryField, caseBox, wholeBox, messageDisplay);
    JButton closeBtn = DialogComponents.createCloseButton(dialog);

    queryField.addActionListener(e -> performFindFirst(queryField, caseBox, wholeBox, messageDisplay));
    setupF3KeyBinding(dialog, () -> performFindNext(queryField, caseBox, wholeBox, messageDisplay));

    JPanel north = DialogComponents.createFindNorthPanel(queryField);
    JPanel options = DialogComponents.createOptionsPanel(caseBox, wholeBox);
    JPanel buttons = DialogComponents.createButtonsPanel(findNextBtn, findPrevBtn, closeBtn);
    JPanel centerPanel = DialogComponents.createCenterPanel(messageLabel, options);

    content.add(north, BorderLayout.NORTH);
    content.add(centerPanel, BorderLayout.CENTER);
    content.add(buttons, BorderLayout.SOUTH);

    dialog.add(content);
    return dialog;
  }

  public JDialog buildReplaceDialog() {
    JDialog dialog = DialogComponents.createBaseDialog(parentFrame, "Replace");
    JPanel content = DialogComponents.createContentPanel();

    JTextField findField = DialogComponents.createTextField();
    JTextField replaceField = DialogComponents.createTextField();
    JCheckBox caseBox = DialogComponents.createCaseSensitiveCheckBox();
    JCheckBox wholeBox = DialogComponents.createWholeWordsCheckBox();

    JLabel messageLabel = MessageDisplay.createMessageLabel();
    MessageDisplay messageDisplay = new MessageDisplay(messageLabel);

    JButton findNextBtn = createFindNextButton(findField, caseBox, wholeBox, messageDisplay);
    JButton replaceBtn = createReplaceButton(findField, replaceField, caseBox, wholeBox, messageDisplay);
    JButton replaceAllBtn = createReplaceAllButton(findField, replaceField, caseBox, wholeBox, messageDisplay);
    JButton closeBtn = DialogComponents.createCloseButtonWithFocusReturn(dialog, textComponent);

    setupF3KeyBinding(dialog, () -> performFindNext(findField, caseBox, wholeBox, messageDisplay));
    addFocusReturnListener(dialog);

    JPanel fields = DialogComponents.createReplaceFieldsPanel(findField, replaceField);
    JPanel options = DialogComponents.createOptionsPanel(caseBox, wholeBox);
    JPanel buttons = DialogComponents.createButtonsPanel(findNextBtn, replaceBtn, replaceAllBtn, closeBtn);
    JPanel centerPanel = DialogComponents.createCenterPanel(messageLabel, options);

    content.add(fields, BorderLayout.NORTH);
    content.add(centerPanel, BorderLayout.CENTER);
    content.add(buttons, BorderLayout.SOUTH);

    dialog.add(content);
    return dialog;
  }

  private JButton createFindNextButton(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox,
                                      MessageDisplay messageDisplay) {
    JButton button = new JButton("Find Next");
    button.addActionListener(e -> performFindNext(queryField, caseBox, wholeBox, messageDisplay));
    return button;
  }

  private JButton createFindPreviousButton(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox,
                                          MessageDisplay messageDisplay) {
    JButton button = new JButton("Find Previous");
    button.addActionListener(e -> performFindPrevious(queryField, caseBox, wholeBox, messageDisplay));
    return button;
  }

  private JButton createReplaceButton(JTextField findField, JTextField replaceField,
                                     JCheckBox caseBox, JCheckBox wholeBox, MessageDisplay messageDisplay) {
    JButton button = new JButton("Replace");
    button.addActionListener(e -> performReplace(findField, replaceField, caseBox, wholeBox, messageDisplay));
    return button;
  }

  private JButton createReplaceAllButton(JTextField findField, JTextField replaceField,
                                        JCheckBox caseBox, JCheckBox wholeBox, MessageDisplay messageDisplay) {
    JButton button = new JButton("Replace All");
    button.addActionListener(e -> performReplaceAll(findField, replaceField, caseBox, wholeBox, messageDisplay));
    return button;
  }

  private void performFindNext(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox,
                               MessageDisplay messageDisplay) {
    if (queryField.getText().isEmpty()) {
      return;
    }
    updateOptions(queryField, caseBox, wholeBox);
    if (!searchEngine.findNext()) {
      messageDisplay.showMessage(MESSAGE_TEXT_NOT_FOUND);
    }
  }

  private void performFindPrevious(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox,
                                  MessageDisplay messageDisplay) {
    if (queryField.getText().isEmpty()) {
      return;
    }
    updateOptions(queryField, caseBox, wholeBox);
    if (!searchEngine.findPrevious()) {
      messageDisplay.showMessage(MESSAGE_TEXT_NOT_FOUND);
    }
  }

  private void performFindFirst(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox,
                               MessageDisplay messageDisplay) {
    if (queryField.getText().isEmpty()) {
      return;
    }
    updateOptions(queryField, caseBox, wholeBox);
    if (!searchEngine.findFirst()) {
      messageDisplay.showMessage(MESSAGE_TEXT_NOT_FOUND);
    }
  }

  private void performReplace(JTextField findField, JTextField replaceField,
                             JCheckBox caseBox, JCheckBox wholeBox, MessageDisplay messageDisplay) {
    if (textComponent.getSelectedText() == null) {
      updateOptions(findField, caseBox, wholeBox);
      if (!searchEngine.findFirst()) {
        messageDisplay.showMessage(MESSAGE_TEXT_NOT_FOUND);
        return;
      }
    }
    try {
      searchEngine.replaceSelection(replaceField.getText());
      messageDisplay.showMessage(MESSAGE_REPLACED);
      searchEngine.findNext();
    } catch (Exception e) {
      messageDisplay.showMessage(MESSAGE_ERROR_PREFIX + "Cannot replace text: " + e.getMessage());
    }
  }

    private void performReplaceAll(JTextField findField, JTextField replaceField,
                                  JCheckBox caseBox, JCheckBox wholeBox, MessageDisplay messageDisplay) {
      if (findField.getText().isEmpty()) {
        return;
      }
      updateOptions(findField, caseBox, wholeBox);
      int count = searchEngine.replaceAll(replaceField.getText());
      messageDisplay.showMessage(MESSAGE_REPLACED + " " + count + " occurrence(s)");
      findField.setText("");
      replaceField.setText("");
    }

    private void updateOptions(JTextField queryField, JCheckBox caseBox, JCheckBox wholeBox) {
      searchEngine.updateSearchOptions(queryField.getText(), caseBox.isSelected(), wholeBox.isSelected());
    }

    private void addFocusReturnListener(JDialog dialog) {
      dialog.addWindowListener(new WindowAdapter() {
        // @Override
        public void windowClosing(WindowEvent e) {
          textComponent.requestFocusInWindow();
        }

        // @Override
        public void windowClosed(WindowEvent e) {
          textComponent.requestFocusInWindow();
        }
      });
    }

    private void setupF3KeyBinding(JDialog dialog, Runnable action) {
      InputMap inputMap = dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
      ActionMap actionMap = dialog.getRootPane().getActionMap();

      KeyStroke f3Key = KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0);
      inputMap.put(f3Key, ACTION_FIND_NEXT);

      actionMap.put(ACTION_FIND_NEXT, new AbstractAction() {
        // @Override
        public void actionPerformed(ActionEvent e) {
          action.run();
        }
      });
    }
  }
