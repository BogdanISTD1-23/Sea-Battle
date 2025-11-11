public class PrintDocumentAction implements Action {
  private Viewer viewer;

  public PrintDocumentAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.PrintDocument;
  }

  public void execute() {
    viewer.paste();
  }
}
