import java.io.File;

import javax.swing.text.Document;

public class SaveDocumentAction implements Action {
  private SaveDocumentModel saveDocumentModel;
  private Viewer viewer;

  public SaveDocumentAction(Viewer viewer, SaveDocumentModel saveDocumentModel) {
    this.viewer = viewer;
    this.saveDocumentModel = saveDocumentModel;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.SaveDocument;
  }

  public void execute() {
    File file = viewer.getCurrentFile();
    if(file == null) {
      file = viewer.showFileDialog("Save");
    }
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
