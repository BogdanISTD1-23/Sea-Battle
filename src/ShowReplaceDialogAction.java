public class ShowReplaceDialogAction implements Action {
  private Viewer viewer;

  public ShowReplaceDialogAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Replace;
  }

  public void execute() {
    viewer.showReplaceDialog();
  }
}
