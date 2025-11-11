import java.io.File;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.FileWriter;
import javax.swing.text.Document;
import javax.swing.text.BadLocationException;

public class SaveDocumentModel {

  public boolean saveToFile(File file, Document content) {
    PrintWriter out = null;

    try {
      // Extract text from Document
      String text = content.getText(0, content.getLength());
      
      // Save text to file
      out = new PrintWriter(new FileWriter(file));
      out.print(text);
      out.flush();
      
      return true;
    } catch (BadLocationException ble) {
      System.out.println("Error reading document: " + ble);
      return false;
    } catch (IOException ioe) {
      System.out.println("Error saving file: " + ioe);
      return false;
    } finally {
      if (out != null) {
        out.close();
      }
    }
  }
}
