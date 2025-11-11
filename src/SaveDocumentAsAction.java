import java.io.File;
import javax.swing.text.Document;

public class SaveDocumentAsAction implements Action {
  private Viewer viewer;
  private SaveDocumentModel saveDocumentModel;

  public SaveDocumentAsAction(Viewer viewer, SaveDocumentModel saveDocumentModel) {
    this.viewer = viewer;
    this.saveDocumentModel = saveDocumentModel;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.SaveDocumentAs;
  }

  public void execute() {
    File file = viewer.showFileDialog("Save");
    if(file != null) {
      Document contentDocument = viewer.contentTextPane();
      if(contentDocument != null) {
        boolean result = saveDocumentModel.saveToFile(file, contentDocument);
        viewer.showResultSaveDocumentIntoModel(result);
        if(result) {
          viewer.setCurrentFile(file);
          viewer.markSaved();
        }
      }
    }
  }
}
