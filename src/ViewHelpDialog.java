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
    tabbedPane.addTab("Format", createCommandsPanelFormat());
    tabbedPane.addTab("View", createCommandsPanelView());
    tabbedPane.addTab("Help", createCommandsPanelHelp());

    return tabbedPane;
  }

  private JPanel createCommandsPanelFile() {
      JPanel panel = new JPanel();
      panel.setLayout(new GridLayout(0, 1, 5, 5));
      panel.add(createInfoLabel("New: Create a new document (Ctrl + N)"));
      panel.add(createInfoLabel("Open: Open an existing file (Ctrl + O)"));
      panel.add(createInfoLabel("Save: Save the current document (Ctrl + S)"));
      panel.add(createInfoLabel("Save As: Save the current document as a new file"));
      panel.add(createInfoLabel("Open Image: Open an image file (Ctrl + I)"));
      panel.add(createInfoLabel("Print: Print the document (Ctrl + P)"));
      panel.add(createInfoLabel("Exit: Exit the program"));
      panel.add(createInfoLabel("Test Document: Run a test on the document (Ctrl + T)"));
      return panel;
  }

  private JPanel createCommandsPanelEdit() {
      JPanel panel = new JPanel();
      panel.setLayout(new GridLayout(0, 1, 5, 5));
      panel.add(createInfoLabel("Undo: Undo the last action (Ctrl + Z)"));
      panel.add(createInfoLabel("Redo: Redo the last undone action (Ctrl + Y)"));
      panel.add(createInfoLabel("Cut: Cut the selected text (Ctrl + X)"));
      panel.add(createInfoLabel("Copy: Copy the selected text (Ctrl + C)"));
      panel.add(createInfoLabel("Paste: Paste from the clipboard (Ctrl + V)"));
      panel.add(createInfoLabel("Clear: Clear all text (Ctrl + D)"));
      panel.add(createInfoLabel("Find: Find content in document (Ctrl + F)"));
      panel.add(createInfoLabel("Replace: Replace content in document (Ctrl + H)"));
      panel.add(createInfoLabel("Select All: Select all text (Ctrl + A)"));
      panel.add(createInfoLabel("Timestamp: Insert the current date and time (F5)"));
      return panel;
  }

  private JPanel createCommandsPanelFormat() {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(0, 1, 5, 5));
    panel.add(createInfoLabel("Font: Change the font of the document (Ctrl + Shift + F)"));
    panel.add(createInfoLabel("Text Color: Change the text color (Ctrl + Shift + T)"));
    panel.add(createInfoLabel("Align: Toggle align: Left, Center, Right"));
    return panel;
  }

  private JPanel createCommandsPanelView() {
      JPanel panel = new JPanel();
      panel.setLayout(new GridLayout(0, 1, 5, 5));
      panel.add(createInfoLabel("Status Bar: Toggle the visibility of the status bar (Ctrl + Shift + V)"));
      return panel;
  }

  private JPanel createCommandsPanelHelp() {
      JPanel panel = new JPanel();
      panel.setLayout(new GridLayout(0, 1, 5, 5));
      panel.add(createInfoLabel("View Help: Open the help window (Ctrl + Shift + H)"));
      panel.add(createInfoLabel("About: Show information about the program (Ctrl + Shift + A)"));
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
