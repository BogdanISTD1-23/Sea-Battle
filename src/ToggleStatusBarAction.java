public class ToggleStatusBarAction implements Action {
  private Viewer viewer;

  public ToggleStatusBarAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.StatusBar;
  }

  public void execute() {
    viewer.toggleStatusBar();
  }
}