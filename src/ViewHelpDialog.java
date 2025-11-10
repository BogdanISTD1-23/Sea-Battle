import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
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

    JPanel buttonPanel = createButtonPanel();
    dialog.add(buttonPanel, BorderLayout.SOUTH);
    dialog.pack();
    dialog.setSize(600, 400);
    return dialog;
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
