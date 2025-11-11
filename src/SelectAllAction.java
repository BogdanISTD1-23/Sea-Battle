public class SelectAllAction implements Action {
  private Viewer viewer;

  public SelectAllAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.SelectAll;
  }

  public void execute() {
    viewer.selectAll();
  }
}
