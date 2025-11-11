import java.io.File;
import javax.swing.text.Document;

public class NewDocumentAction implements Action {
  private Viewer viewer;
  private SaveDocumentModel saveDocumentModel;

  public NewDocumentAction(Viewer viewer, SaveDocumentModel saveDocumentModel) {
    this.viewer = viewer;
    this.saveDocumentModel = saveDocumentModel;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.NewDocument;
  }

  public void execute() {
    boolean flag = viewer.showNewDocumentDialog();
    if (flag) {
      File file = viewer.showFileDialog("Save");
      if (file != null) {
        Document contentDocument = viewer.contentTextPane();
        if (contentDocument != null) {
          boolean result = saveDocumentModel.saveToFile(file, contentDocument);
          viewer.showResultSaveDocumentIntoModel(result);
          if (result) {
            viewer.setCurrentFile(file);
            viewer.markSaved();
          }
        }
      }
    } else {
      viewer.clearDocument();
    }
  }
}
