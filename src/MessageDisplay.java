import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class MessageDisplay {

  private static final int MESSAGE_TIMEOUT_MS = 3000;
  private static final int MESSAGE_BORDER = 5;

  private final JLabel messageLabel;
  private Timer messageTimer;

  public MessageDisplay(JLabel messageLabel) {
    this.messageLabel = messageLabel;
  }

  public void showMessage(String message) {
    if (messageLabel == null) {
      return;
    }
    SwingUtilities.invokeLater(() -> {
      updateMessageLabel(message);
      stopExistingTimer();
      messageTimer = createMessageTimer();
      messageTimer.start();
    });
  }

  private void updateMessageLabel(String message) {
    messageLabel.setForeground(Color.RED);
    messageLabel.setText(message);
  }

  private void stopExistingTimer() {
    if (messageTimer != null && messageTimer.isRunning()) {
      messageTimer.stop();
    }
  }

  private Timer createMessageTimer() {
    Timer timer = new Timer(MESSAGE_TIMEOUT_MS, e -> {
      clearMessageLabel();
      messageTimer.stop();
    });
    timer.setRepeats(false);
    return timer;
  }

  private void clearMessageLabel() {
    messageLabel.setText(" ");
  }

  public static JLabel createMessageLabel() {
    JLabel label = new JLabel(" ");
    label.setForeground(Color.RED);
    label.setBorder(BorderFactory.createEmptyBorder(MESSAGE_BORDER, 0, MESSAGE_BORDER, 0));
    return label;
  }
}
