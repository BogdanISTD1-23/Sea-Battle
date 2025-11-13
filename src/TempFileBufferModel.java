import java.io.PrintWriter;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.Timer;
import javax.swing.text.Document;

public class TempFileBufferModel {
  private File hiddenTempFile;
  private String currentContent;
  private Timer autoSaveTimer;
  private boolean isDirty;

  public TempFileBufferModel() {
    currentContent = "";
    isDirty = false;
    initializeHiddenFile();
    startAutoSaveTimer();
  }

  private void initializeHiddenFile() {
    try {
      String tempDir = System.getProperty("java.io.tmpdir");
      String fileName = ".stylepad_autosave_" + System.getProperty("user.name") + ".tmp";
      hiddenTempFile = new File(tempDir, fileName);
      
      if (!hiddenTempFile.exists()) {
        hiddenTempFile.createNewFile();
      }
      
      makeFileHidden(hiddenTempFile);
      
      loadFromHiddenFile();
    } catch (IOException e) {
      System.err.println("Error initializing hidden temp file: " + e.getMessage());
      hiddenTempFile = null;
    }
  }

  private void makeFileHidden(File file) {
    try {
      String os = System.getProperty("os.name").toLowerCase();
      if (os.contains("win")) {
        Files.setAttribute(file.toPath(), "dos:hidden", true);
      } else {
        File hiddenFile = new File(file.getParent(), "." + file.getName());
        if (!hiddenFile.exists() && file.exists()) {
          file.renameTo(hiddenFile);
          hiddenTempFile = hiddenFile;
        }
      }
    } catch (Exception e) {
      System.err.println("Could not make file hidden: " + e.getMessage());
    }
  }

  private void loadFromHiddenFile() {
    if (hiddenTempFile == null || !hiddenTempFile.exists()) {
      currentContent = "";
      return;
    }
    
    try (BufferedReader reader = new BufferedReader(
        new FileReader(hiddenTempFile, StandardCharsets.UTF_8))) {
      StringBuilder content = new StringBuilder();
      String line;
      while ((line = reader.readLine()) != null) {
        if (content.length() > 0) {
          content.append("\n");
        }
        content.append(line);
      }
      currentContent = content.toString();
      isDirty = false;
    } catch (IOException e) {
      System.err.println("Error loading from hidden file: " + e.getMessage());
      currentContent = "";
    }
  }

  private void saveToHiddenFile() {
    if (hiddenTempFile == null || !isDirty) {
      return;
    }
    
    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(hiddenTempFile, false);
         java.io.OutputStreamWriter writer = new java.io.OutputStreamWriter(fos, StandardCharsets.UTF_8);
         PrintWriter printWriter = new PrintWriter(writer)) {
      printWriter.print(currentContent);
      printWriter.flush();
      writer.flush();
      fos.getFD().sync();
      
      isDirty = false;
    } catch (IOException e) {
      System.err.println("Error saving to hidden file: " + e.getMessage());
    }
  }
  
  public void forceSave() {
    if (isDirty) {
      saveToHiddenFile();
    }
  }

  private void startAutoSaveTimer() {
    autoSaveTimer = new Timer(10000, e -> {
      if (isDirty) {
        saveToHiddenFile();
      }
    });
    autoSaveTimer.setRepeats(true);
    autoSaveTimer.start();
  }
  
  public void saveOnWindowDeactivated() {
    forceSave();
  }

  public void updateBuffer(String text) {
    currentContent = text;
    isDirty = true;
  }

  public String getBufferContent() {
    return currentContent;
  }

  public String getSyncedContent() {
    if (hiddenTempFile != null && hiddenTempFile.exists()) {
      loadFromHiddenFile();
    }
    return currentContent;
  }

  public boolean isSynced() {
    return !isDirty;
  }

  public void syncBuffer() {
    saveToHiddenFile();
  }

  public void resetBuffer() {
    currentContent = "";
    isDirty = true;
    saveToHiddenFile();
  }

  public void initializeFromFile(String fileContent) {
    updateBuffer(fileContent);
    syncBuffer();
  }

  public File getHiddenTempFile() {
    return hiddenTempFile;
  }

  public void shutdown() {
    if (autoSaveTimer != null) {
      autoSaveTimer.stop();
    }
    if (isDirty) {
      saveToHiddenFile();
    }
  }

  public boolean saveFromBuffer(File file, Document contentDocument, SaveDocumentModel saveDocumentModel) {
    try {
      if (contentDocument != null) {
        boolean ok = saveDocumentModel.saveToFile(file, contentDocument);
        if (ok) {
          return true;
        }
      }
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

