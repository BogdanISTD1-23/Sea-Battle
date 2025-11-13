import java.io.File;

import javax.swing.text.Document;

public class SaveDocumentAction implements Action {
  private SaveDocumentModel saveDocumentModel;
  private TempFileBufferModel tempFileBufferModel;
  private Viewer viewer;

  public SaveDocumentAction(Viewer viewer, SaveDocumentModel saveDocumentModel, TempFileBufferModel tempFileBufferModel) {
    this.viewer = viewer;
    this.saveDocumentModel = saveDocumentModel;
    this.tempFileBufferModel = tempFileBufferModel;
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
      boolean result = tempFileBufferModel.saveFromBuffer(file, contentDocument, saveDocumentModel);
      viewer.showResultSaveDocumentIntoModel(result);
      if(result) {
        viewer.setCurrentFile(file);
        viewer.markSaved();
      }
    }
  }
}
