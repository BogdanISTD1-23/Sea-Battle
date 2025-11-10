import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.text.Document;

public class Controller implements ActionListener {

  private Viewer viewer;
  private SaveDocumentModel saveDocumentModel;
  private OpenDocumentModel openDocumentModel;

  public Controller(Viewer viewer) {
    this.viewer = viewer;
    saveDocumentModel = new SaveDocumentModel();
    openDocumentModel = new OpenDocumentModel();
  }

  public void actionPerformed(ActionEvent event) {
    String command = event.getActionCommand();

    if(command.equals(ActionCommands.NEW_DOCUMENT)) {
      boolean flag = viewer.showNewDocumentDialog();
      if(flag) {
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
      } else {
        viewer.clearDocument();
      }

    } else if(command.equals(ActionCommands.OPEN_DOCUMENT)) {

      File file = viewer.showFileDialog("Open");

      if(file != null) {
        Document dataFromFile = openDocumentModel.openFile(file);
        if(dataFromFile != null) {
          viewer.update(dataFromFile);
          viewer.setCurrentFile(file);
          viewer.markSaved();
        }
      }
    } else if(command.equals(ActionCommands.SAVE_DOCUMENT)) {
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
    } else if(command.equals(ActionCommands.SAVE_DOCUMENT_AS)) {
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
    } else if(command.equals(ActionCommands.CUT)) {
      viewer.cut();
    } else if(command.equals(ActionCommands.COPY)) {
      viewer.copy();
    } else if(command.equals(ActionCommands.PASTE)) {
      viewer.paste();
    } else if(command.equals(ActionCommands.SELECT_ALL)) {
      viewer.selectAll();
    } else if(command.equals(ActionCommands.EXIT)) {
    } else if(command.equals("Find") || command.equals("Find_more")) {
      viewer.showFindDialog();
    } else if(command.equals("Replace")){
      viewer.showReplaceDialog();
    } else if(command.equals("Exit")) {
      viewer.requestExit();
    } else if(command.equals(ActionCommands.TIMESTAMP)) {
      viewer.appendTimestamp();
    } else if(command.equals(ActionCommands.PRINT_DOCUMENT)) {
      viewer.printDocument();
    } else if (command.equals(ActionCommands.WORD_WRAP)) {
      JCheckBoxMenuItem item = (JCheckBoxMenuItem) event.getSource();
      viewer.setWordWrap(item.isSelected());
    } else if (command.equals(ActionCommands.TEXT_COLOR)) {
      viewer.showTextColorDialog();
    } else if (command.equals(ActionCommands.VIEW_HELP)) {
      viewer.showViewHelpDialog();
    }
  }

}
