public class ShowTextColorDialogAction implements Action {
  private Viewer viewer;

  public ShowTextColorDialogAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.TextColor;
  }

  public void execute() {
    viewer.showTextColorDialog();
  }
}
