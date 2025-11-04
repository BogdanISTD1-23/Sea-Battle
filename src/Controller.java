import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Controller implements ActionListener {
  private View view;

  public Controller(View view) {
    this.view = view;
  }

  public void actionPerformed(ActionEvent event) {
    String command = event.getActionCommand();
    System.out.println("Event: " + command);

    view.update(command);
  }
}
