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
import java.awt.Color;
import javax.swing.JColorChooser;

public class Controller implements ActionListener {

  private Viewer viewer;

  public Controller(Viewer viewer) {
    this.viewer = viewer;
  }

  public void actionPerformed(ActionEvent event) {
    String command = event.getActionCommand();

    if(command.equals("NEW_DOCUMENT")) {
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

    } else if(command.equals("OPEN_DOCUMENT")) {
      File file = viewer.showFileDialog("Open");
      if(file != null) {
        String contentFile = openFile(file);
        if(contentFile != null) {
          viewer.update(contentFile);
          viewer.setCurrentFile(file);
          viewer.markSaved();
        }
      }
    } else if(command.equals("SAVE_DOCUMENT")) {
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
    } else if(command.equals("SAVE_AS_DOCUMENT")) {
      File file = viewer.showFileDialog("Save");
      if(file != null) {
        String text = viewer.contentTextArea();
        boolean savedFlag = saveToFile(file, text);
        if(savedFlag) {
          viewer.setCurrentFile(file);
          viewer.markSaved();
        }
      }
    } else if(command.equalsIgnoreCase("Cut")) {
      viewer.cut();
    } else if(command.equalsIgnoreCase("Copy")) {
      viewer.copy();
    } else if(command.equalsIgnoreCase("Paste")) {
      viewer.paste();
    } else if(command.equalsIgnoreCase("MarkerAll")) {
      viewer.selectAll();
    } else if(command.equals("Exit")) {
      viewer.requestExit();
    } else if(command.equals("Font")) {
      viewer.showFontDialog();
    }

    if (command.equals("Text Color")) {
        Color newColor = JColorChooser.showDialog(
            null,
            "Choose Text Color",
            viewer.getCurrentTextColor()
        );

        if (newColor != null) {
            viewer.updateTextColor(newColor);
        }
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
