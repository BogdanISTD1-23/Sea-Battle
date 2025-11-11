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
    ActionCommand command = ActionCommand.valueOf(event.getActionCommand());

    if(command.equals(ActionCommand.NewDocument)) {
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

    } else if(command.equals(ActionCommand.OpenDocument)) {

      File file = viewer.showFileDialog("Open");

      if(file != null) {
        Document dataFromFile = openDocumentModel.openFile(file);
        if(dataFromFile != null) {
          viewer.update(dataFromFile);
          viewer.setCurrentFile(file);
          viewer.markSaved();
        }
      }
    } else if(command.equals(ActionCommand.SaveDocument)) {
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
    } else if(command.equals(ActionCommand.SaveDocumentAs)) {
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
    } else if(command.equals(ActionCommand.Cut)) {
      viewer.cut();
    } else if(command.equals(ActionCommand.Copy)) {
      viewer.copy();
    } else if(command.equals(ActionCommand.Paste)) {
      viewer.paste();
    } else if(command.equals(ActionCommand.SelectAll)) {
      viewer.selectAll();
    } else if(command.equals(ActionCommand.Find) || command.equals(ActionCommand.FindMore)) {
      viewer.showFindDialog();
    } else if(command.equals(ActionCommand.Replace)){
      viewer.showReplaceDialog();
    } else if(command.equals(ActionCommand.Exit)) {
      viewer.requestExit();
    } else if(command.equals(ActionCommand.Timestamp)) {
      viewer.appendTimestamp();
    } else if(command.equals(ActionCommand.PrintDocument)) {
      viewer.printDocument();
    } else if (command.equals(ActionCommand.WordWrap)) {
      JCheckBoxMenuItem item = (JCheckBoxMenuItem) event.getSource();
      viewer.setWordWrap(item.isSelected());
    } else if (command.equals(ActionCommand.TextColor)) {
      viewer.showTextColorDialog();
    } else if (command.equals(ActionCommand.ViewHelp)) {
      viewer.showViewHelpDialog();
    }
  }

}
