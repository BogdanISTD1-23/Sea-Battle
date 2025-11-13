import java.io.File;
import javax.swing.text.Document;

public class OpenDocumentAction implements Action {
  private Viewer viewer;
  private OpenDocumentModel openDocumentModel;

  public OpenDocumentAction(Viewer viewer, OpenDocumentModel openDocumentModel) {
    this.viewer = viewer;
    this.openDocumentModel = openDocumentModel;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.OpenDocument;
  }

  public void execute() {
    boolean flag = viewer.handleExit();
    if (flag) {
      File file = viewer.showFileDialog("Open");
      if (file == null) {
        return;
      }
      Document dataFromFile = openDocumentModel.openFile(file);
      if (dataFromFile == null) {
        return;
      }
      viewer.update(dataFromFile);
      viewer.setCurrentFile(file);
      viewer.markSaved();
    }
  }
}
