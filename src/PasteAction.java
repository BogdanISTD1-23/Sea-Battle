public class PasteAction implements Action {
  public static final ActionCommand actionCommand = ActionCommand.Paste;
  private Viewer viewer;

  public PasteAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return actionCommand;
  }

  public void execute() {
    viewer.paste();
  }
}
