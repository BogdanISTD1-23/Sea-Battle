import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AppendTimestampAction implements Action {
  private Viewer viewer;

  public AppendTimestampAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Timestamp;
  }

  public void execute() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String timestamp = LocalDateTime.now().format(formatter);
    viewer.appendText(timestamp);
  }
}
