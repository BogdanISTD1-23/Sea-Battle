import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.Timer;
import javax.swing.text.Document;

public class TempFileBufferModel {
  private static final String DEFAULT_BASENAME = "stylepad_autosave";
  private static final String SAVED_FILES_SUBDIR = "stylepad_saved";

  private File storageDirectory;
  private File hiddenTempFile;
  private File previousTempFile;
  private String currentContent;
  private Timer autoSaveTimer;
  private boolean isDirty;

  public TempFileBufferModel() {
    currentContent = "";
    isDirty = false;

    updateStorageLocation("untitled", false);
  }

  private void updateStorageLocation(String documentName, boolean isSavedFile) {
    // Save current content to old file before switching
    if (hiddenTempFile != null && isDirty) {
      saveToHiddenFile();
    }
    
    // Clean up previous temp file from last switch (if any)
    if (previousTempFile != null && !previousTempFile.equals(hiddenTempFile)) {
      cleanupOldTempFile(previousTempFile);
      previousTempFile = null;
    }
    
    // Always use temp directory, but create subdirectory for saved files
    File tempDir = new File(System.getProperty("java.io.tmpdir"));
    if (tempDir == null || !tempDir.exists() || !tempDir.canWrite()) {
      System.err.println("No writable temp directory available for autosave buffer.");
      previousTempFile = hiddenTempFile;
      hiddenTempFile = null;
      return;
    }

    File targetDirectory;
    if (isSavedFile) {
      // For saved files, use a subdirectory in temp
      targetDirectory = new File(tempDir, SAVED_FILES_SUBDIR);
      if (!targetDirectory.exists()) {
        if (!targetDirectory.mkdirs()) {
          System.err.println("Failed to create subdirectory for saved files autosave.");
          targetDirectory = tempDir;
        }
      }
    } else {
      // For unsaved files, use temp root
      targetDirectory = tempDir;
    }

    if (!targetDirectory.equals(storageDirectory)) {
      storageDirectory = targetDirectory;
    }

    String safeName = sanitizeName(documentName);
    String fileName = "." + DEFAULT_BASENAME + "_" + safeName + ".tmp";
    File newTempFile = new File(storageDirectory, fileName);
    
    // Mark current file as previous if switching to a different file
    if (hiddenTempFile != null && !newTempFile.equals(hiddenTempFile)) {
      previousTempFile = hiddenTempFile;
    }
    
    hiddenTempFile = newTempFile;

    try {
      // Ensure parent directory exists
      if (hiddenTempFile.getParentFile() != null && !hiddenTempFile.getParentFile().exists()) {
        hiddenTempFile.getParentFile().mkdirs();
      }
      if (!hiddenTempFile.exists()) {
        hiddenTempFile.createNewFile();
      }
    } catch (IOException e) {
      System.err.println("Error initializing hidden buffer file: " + e.getMessage());
      hiddenTempFile = null;
    }
  }
  
  private void cleanupOldTempFile(File oldFile) {
    if (oldFile != null && oldFile.exists()) {
      try {
        oldFile.delete();
      } catch (Exception e) {
        System.err.println("Error deleting old temp file: " + e.getMessage());
      }
    }
  }

  private String sanitizeName(String name) {
    if (name == null || name.isBlank()) {
      return "document";
    }
    return name.replaceAll("[^a-zA-Z0-9._-]", "_");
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

    try (FileOutputStream fos = new FileOutputStream(hiddenTempFile, false);
         OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
         PrintWriter printWriter = new PrintWriter(writer)) {
      printWriter.print(currentContent);
      printWriter.flush();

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

  public void useDirectoryForDocument(File documentFile) {
    if (documentFile != null) {
      // For saved files, store in temp/saved subdirectory with the file name
      updateStorageLocation(documentFile.getName(), true);
    } else {
      // For unsaved files, use "untitled" as the name in temp root
      updateStorageLocation("untitled", false);
    }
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
    // Clean up previous temp file on shutdown
    if (previousTempFile != null && !previousTempFile.equals(hiddenTempFile)) {
      cleanupOldTempFile(previousTempFile);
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
