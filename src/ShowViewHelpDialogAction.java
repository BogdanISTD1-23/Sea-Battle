public class ShowViewHelpDialogAction implements Action {
  private Viewer viewer;

  public ShowViewHelpDialogAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.ViewHelp;
  }

  public void execute() {
    viewer.showViewHelpDialog();
  }
}
