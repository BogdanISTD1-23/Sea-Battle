public class FindNextAction implements Action {
  private Viewer viewer;

  public FindNextAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.FindMore;
  }

  public void execute() {
    if (!viewer.findNext()) {
      viewer.showFindDialog();
    }
  }
}
