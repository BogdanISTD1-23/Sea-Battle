public class AppendTimestampAction implements Action {
  private Viewer viewer;

  public AppendTimestampAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Timestamp;
  }

  public void execute() {
    viewer.appendTimestamp();
  }
}
