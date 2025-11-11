public class CutAction implements Action {
  private Viewer viewer;

  public CutAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Cut;
  }

  public void execute() {
    viewer.cut();
  }
}
