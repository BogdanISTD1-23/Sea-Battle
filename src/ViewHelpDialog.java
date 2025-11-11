import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JTabbedPane;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;

public class ViewHelpDialog {
  private JDialog viewHelpDialog;
  private JFrame parentFrame;

  public ViewHelpDialog(JFrame parentFrame) {
    this.parentFrame = parentFrame;
  }

  public void showViewHelpDialog() {
    if (viewHelpDialog == null) {
      viewHelpDialog = createViewHelpDialog();
    }

    viewHelpDialog.setLocationRelativeTo(parentFrame);
    viewHelpDialog.setVisible(true);
  }

  private JDialog createViewHelpDialog() {
    JDialog dialog = new JDialog(parentFrame, "View Help", true);
    dialog.setLayout(new BorderLayout(10, 10));
    dialog.setResizable(false);

    JTabbedPane tabbedPane = createTabbedPane();

    JPanel buttonPanel = createButtonPanel();

    dialog.add(tabbedPane, BorderLayout.CENTER);
    dialog.add(buttonPanel, BorderLayout.SOUTH);
    dialog.pack();
    dialog.setSize(600, 400);
    return dialog;
  }

  private JTabbedPane createTabbedPane() {
    JTabbedPane tabbedPane = new JTabbedPane();

    tabbedPane.addTab("File", createCommandsPanelFile());
    tabbedPane.addTab("Edit", createCommandsPanelEdit());
    tabbedPane.addTab("View", createCommandsPanelView());
    tabbedPane.addTab("Format", createCommandsPanelFormat());
    tabbedPane.addTab("Help", createCommandsPanelHelp());

    return tabbedPane;
  }

  private JPanel createCommandsPanelFile() {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(0, 1, 5, 5));
    panel.add(createInfoLabel("NEW_DOCUMENT: Create a new document (Ctrl + N)"));
    panel.add(createInfoLabel("OPEN_DOCUMENT: Open an existing file (Ctrl + O)"));
    panel.add(createInfoLabel("SAVE_DOCUMENT: Save the current document (Ctrl + S)"));
    panel.add(createInfoLabel("SAVE_DOCUMENT_AS: Save the current document as a new file"));
    panel.add(createInfoLabel("PRINT_DOCUMENT: Print the document (Ctrl + P)"));
    panel.add(createInfoLabel("OPEN_IMAGE: Open an image file (Ctrl + I)"));
    panel.add(createInfoLabel("TEST_DOCUMENT: Run test on document (Ctrl + T)"));
    panel.add(createInfoLabel("EXIT: Exit the program"));
    return panel;
  }

  private JPanel createCommandsPanelEdit() {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(0, 1, 5, 5));
    panel.add(createInfoLabel("UNDO: Undo the last action (Ctrl + Z)"));
    panel.add(createInfoLabel("REDO: Redo the last undone action (Ctrl + Y)"));
    panel.add(createInfoLabel("CUT: Cut selected text (Ctrl + X)"));
    panel.add(createInfoLabel("COPY: Copy selected text (Ctrl + C)"));
    panel.add(createInfoLabel("PASTE: Paste from clipboard (Ctrl + V)"));
    panel.add(createInfoLabel("CLEAR: Clear all text (Ctrl + D)"));
    panel.add(createInfoLabel("SELECT_ALL: Select all text (Ctrl + A)"));
    panel.add(createInfoLabel("TIMESTAMP: Insert current date and time (F5)"));
    return panel;
  }

  private JPanel createCommandsPanelView() {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(0, 1, 5, 5));
    panel.add(createInfoLabel("STATUS_BAR: Show or hide the status bar (Ctrl + Shift + V)"));
    panel.add(createInfoLabel("VIEW_HELP: Open help window (Ctrl + Shift + H)"));
    panel.add(createInfoLabel("ABOUT: Show information about the program (Ctrl + Shift + A)"));
    return panel;
  }

  private JPanel createCommandsPanelFormat() {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(0, 1, 5, 5));
    panel.add(createInfoLabel("FONT: Change font (Ctrl + Shift + F)"));
    panel.add(createInfoLabel("TEXT_COLOR: Change text color (Ctrl + Shift + T)"));
    panel.add(createInfoLabel("WORD_WRAP: Toggle word wrap on/off"));
    return panel;
  }

  private JPanel createCommandsPanelHelp() {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(0, 1, 5, 5));
    panel.add(createInfoLabel("VIEW_HELP: Open help window (Ctrl + Shift + H)"));
    panel.add(createInfoLabel("ABOUT: Show information about the program (Ctrl + Shift + A)"));
    return panel;
  }

  private JLabel createInfoLabel(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("SansSerif", Font.PLAIN, 13));
    label.setOpaque(true);
    label.setBackground(new Color(248, 248, 248));
    label.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
    return label;
  }

  private JPanel createButtonPanel() {
    JPanel panel = new JPanel();
    JButton okButton = new JButton("OK");
    JButton cancelButton = new JButton("Cancel");

    okButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        viewHelpDialog.setVisible(false);
      }
    });

    cancelButton.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        viewHelpDialog.setVisible(false);
      }
    });

    panel.add(okButton);
    panel.add(cancelButton);
    return panel;
  }
}
