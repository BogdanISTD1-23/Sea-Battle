import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import javax.swing.text.Document;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.BadLocationException;

public class OpenDocumentModel {

  public Document openFile(File file) {
    BufferedReader in = null;

    try {
      in = new BufferedReader(new FileReader(file));
      
      // Read text from file
      StringBuilder text = new StringBuilder();
      String line;
      while ((line = in.readLine()) != null) {
        if (text.length() > 0) {
          text.append("\n");
        }
        text.append(line);
      }
      
      // Create new DefaultStyledDocument with text (compatible with JTextPane)
      DefaultStyledDocument document = new DefaultStyledDocument();
      document.insertString(0, text.toString(), null);
      
      return document;
    } catch (IOException ioe) {
      System.out.println("Error reading file: " + ioe);
      return null;
    } catch (BadLocationException ble) {
      System.out.println("Error creating document: " + ble);
      return null;
    } finally {
      if (in != null) {
        try {
          in.close();
        } catch (IOException ioe) {
          System.out.println("Error closing file: " + ioe);
        }
      }
    }
  }

}
