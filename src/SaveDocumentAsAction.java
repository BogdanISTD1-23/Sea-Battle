import java.io.File;
import javax.swing.text.Document;

public class SaveDocumentAsAction implements Action {
  private Viewer viewer;
  private SaveDocumentModel saveDocumentModel;
  private TempFileBufferModel tempFileBufferModel;

  public SaveDocumentAsAction(Viewer viewer, SaveDocumentModel saveDocumentModel, TempFileBufferModel tempFileBufferModel) {
    this.viewer = viewer;
    this.saveDocumentModel = saveDocumentModel;
    this.tempFileBufferModel = tempFileBufferModel;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.SaveDocumentAs;
  }

  public void execute() {
    File file = viewer.showFileDialog("Save");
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
