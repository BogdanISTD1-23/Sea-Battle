import java.awt.event.ActionListener;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JButton;
import java.awt.event.ActionEvent;
import javax.swing.JFrame;

public class View implements ActionListener {
  private JLabel labelView;

  public View() {
    Controller controller = new Controller(this);
    Font font = new Font("Bernard MT Condensed", Font.PLAIN, 35);

    JFrame frame = new JFrame("Stylepad");
    frame.setSize(800, 500);
    frame.setLayout(null);
    frame.setVisible(true);
  }

  public void update(String text) {
    labelView.setText(text);
  }

  public void actionPerformed(ActionEvent event) {
    String command = event.getActionCommand();
    labelView.setText("This");
  }
}
