public class WordWrapAction implements Action {
  private Viewer viewer;

  public WordWrapAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.WordWrap;
  }

  public void execute() {
    viewer.setWordWrap(false);
  }
}
