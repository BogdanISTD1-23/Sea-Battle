import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.swing.text.Document;

public class TempFileBufferModel {
  private ByteArrayOutputStream tempFileBuffer;
  // RAM version for synchronization
  private String lastSyncedContent;  
  private boolean isSynced;

  public TempFileBufferModel() {
    tempFileBuffer = new ByteArrayOutputStream();
    lastSyncedContent = "";
    isSynced = false;
  }

  //Updates the buffer and creates a RAM version of the file for synchronization
  public void updateBuffer(String text) {
    // Update the buffer
    tempFileBuffer.reset();
    try {
      OutputStreamWriter writer = new OutputStreamWriter(tempFileBuffer, StandardCharsets.UTF_8);
      writer.write(text);
      writer.flush();
    } catch (IOException e) {
      tempFileBuffer.reset();
      byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
      tempFileBuffer.write(bytes, 0, bytes.length);
    }
    
    // Synchronization: update the RAM version of the file
    lastSyncedContent = text;
    isSynced = true;
  }

  //Gets the buffer content (current state)
  public String getBufferContent() {
    return new String(tempFileBuffer.toByteArray(), StandardCharsets.UTF_8);
  }

  //Gets the synchronized RAM version of the file
  public String getSyncedContent() {
    return lastSyncedContent;
  }

  //Checks if the buffer is synchronized with the RAM version
  public boolean isSynced() {
    return isSynced && getBufferContent().equals(lastSyncedContent);
  }

  //Synchronizes the buffer with the RAM version (forced synchronization)
  public void syncBuffer() {
    lastSyncedContent = getBufferContent();
    isSynced = true;
  }

  //Resets the buffer and RAM version
   
  public void resetBuffer() {
    tempFileBuffer.reset();
    lastSyncedContent = "";
    isSynced = false;
  }

  // Initializes the RAM version of the file (when opening a file)
  public void initializeFromFile(String fileContent) {
    updateBuffer(fileContent);
    // Mark as synchronized
    syncBuffer();
  }

  public boolean saveFromBuffer(File file, Document contentDocument, SaveDocumentModel saveDocumentModel) {
    try {
      // Try to save using SaveDocumentModel first
      if (contentDocument != null) {
        boolean ok = saveDocumentModel.saveToFile(file, contentDocument);
        if (ok) {
          return true;
        }
      }
      // Fallback: save directly from temp buffer
      String content = getBufferContent();
      try (PrintWriter out = new PrintWriter(new java.io.FileWriter(file, StandardCharsets.UTF_8))) {
        out.print(content);
        out.flush();
        return true;
      }
    } catch (IOException ioe) {
      System.out.println("Error saving file: " + ioe);
      return false;
    }
  }
}

