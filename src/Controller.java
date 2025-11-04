import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.Optional;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class Controller implements ActionListener {

  private View view;
  private String temp;

  public Controller(View view) {
    this.view = view;
    temp = "";
  }

  public void actionPerformed(ActionEvent event) {
    String command = event.getActionCommand();

    if(command.equals("New_Document")) {
      temp = "New_Document";
    } else if(command.equals("Open_Document")) {

      Optional<File> fileOptional = view.showFileDialog();

      if(fileOptional.isPresent()) {
        File file = fileOptional.get();
        String contentFile = openFile(file);
        if(contentFile != null) {
          temp = contentFile;
        } else {
          return;
        }
      } else {
        return;
      }
    } else {
      temp = "Not_Command";
    }
    view.update(temp);
    temp = "";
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
    }
    finally {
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
}
