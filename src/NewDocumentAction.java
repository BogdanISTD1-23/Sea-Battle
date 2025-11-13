public class NewDocumentAction implements Action {
  private Viewer viewer;

  public NewDocumentAction(Viewer viewer, SaveDocumentModel saveDocumentModel) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.NewDocument;
  }

  public void execute() {
    boolean flag = viewer.handleExit();
    if (flag) {
      viewer.clearDocument();
      viewer.setCurrentFile(null);
      viewer.markSaved();
    }
  }
}
