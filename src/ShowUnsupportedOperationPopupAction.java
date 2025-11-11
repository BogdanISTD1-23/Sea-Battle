public class ShowUnsupportedOperationPopupAction implements Action {
  private Viewer viewer;

  public ShowUnsupportedOperationPopupAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Unsupported;
  }

  public void execute() {
    viewer.showUnsupportedOperationPopup();
  }
}
