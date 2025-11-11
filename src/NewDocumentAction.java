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
    boolean newDocumentConfirmed = viewer.showNewDocumentDialog();
    if (!newDocumentConfirmed) {
      viewer.clearDocument();
      return;
    }
    File file = viewer.showFileDialog("Save");
    if (file == null) {
      return;
    }
    Document contentDocument = viewer.contentTextPane();
    if (contentDocument == null) {
      return;
    }
    boolean isSaved = saveDocumentModel.saveToFile(file, contentDocument);
    viewer.showResultSaveDocumentIntoModel(isSaved);
    if (!isSaved) {
      return;
    }
    viewer.setCurrentFile(file);
    viewer.markSaved();
  }
}
