import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JCheckBoxMenuItem;

public class Controller implements ActionListener {

  private Viewer viewer;

  public Controller(Viewer viewer) {
    this.viewer = viewer;
  }

  public void actionPerformed(ActionEvent event) {
    String command = event.getActionCommand();

    if(command.equals(ActionCommands.NEW_DOCUMENT)) {
      boolean flag = viewer.showNewDocumentDialog();
      if(flag) {
        File file = viewer.showFileDialog("Save");
        if(file != null) {
          String text = viewer.contentTextArea();
          boolean savedFlag = saveToFile(file, text);
          if(savedFlag) {
            System.out.println();
          } else {
            System.out.println();
          }
        }
      }

    } else if(command.equals(ActionCommands.OPEN_DOCUMENT)) {
      File file = viewer.showFileDialog("Open");
      if(file != null) {
        String contentFile = openFile(file);
        if(contentFile != null) {
          viewer.update(contentFile);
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
        String text = viewer.contentTextArea();
        boolean savedFlag = saveToFile(file, text);
        if(savedFlag) {
          viewer.setCurrentFile(file);
          viewer.markSaved();
        }
      }
    } else if(command.equals(ActionCommands.SAVE_DOCUMENT_AS)) {
      File file = viewer.showFileDialog("Save");
      if(file != null) {
        String text = viewer.contentTextArea();
        boolean savedFlag = saveToFile(file, text);
        if(savedFlag) {
          viewer.setCurrentFile(file);
          viewer.markSaved();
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
    }


    if (command.equals(ActionCommands.TEXT_COLOR)) {
        viewer.showTextColorDialog();
    }
  }

  private String openFile(File file) {

    BufferedReader in = null;

    try {
      in = new BufferedReader(new FileReader(file));

      List<String> list = new ArrayList<>();

      String line;
      while ((line = in.readLine()) != null) {
        list.add(line);
      }
      String content = String.join("\n", list);
      return content;
    } catch (IOException ioe) {
      System.out.println(ioe);
    } finally {
      if (in != null) {
        try {
          in.close();
        } catch (IOException ioe) {
          System.out.println(ioe);
        }
      }
    }
    return null;
  }

  private boolean saveToFile(File file, String text) {

    PrintWriter out = null;

    try {
      out = new PrintWriter(new FileWriter(file));
      out.println(text);
      out.flush();
      return true;
    } catch (IOException ioe) {
      System.out.println(ioe);
      return false;
    } finally {
      if (out != null) {
        out.close();
      }
    }
  }
}
