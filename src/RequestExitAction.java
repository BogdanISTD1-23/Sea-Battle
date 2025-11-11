import javax.swing.*;



public class RequestExitAction implements Action {
  private Viewer viewer;

  public RequestExitAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.Exit;
  }



  public void execute() {

    viewer.requestExit();


  }
}
