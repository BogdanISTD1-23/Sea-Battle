public class CopyAction implements Action {
  private Viewer viewer;

  public CopyAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Copy;
  }

  public void execute() {
    viewer.copy();
  }
}
