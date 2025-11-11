public class ShowFindDialogAction implements Action {
  private Viewer viewer;

  public ShowFindDialogAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Find;
  }

  public void execute() {
    viewer.showFindDialog();
  }
}
