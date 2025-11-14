import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.Timer;
import javax.swing.text.Document;

public class TempFileBufferModel {
  private static final String DEFAULT_BASENAME = "stylepad_autosave";

  private File storageDirectory;
  private File hiddenTempFile;
  private String currentContent;
  private Timer autoSaveTimer;
  private boolean isDirty;

  public TempFileBufferModel() {
    currentContent = "";
    isDirty = false;

    File safeTempDir = new File(System.getProperty("java.io.tmpdir"));
    updateStorageLocation(safeTempDir, "untitled");

    startAutoSaveTimer();
  }

  private void updateStorageLocation(File preferredDirectory, String documentName) {
    File targetDirectory = determineWritableDirectory(preferredDirectory);
    if (targetDirectory == null) {
      System.err.println("No writable directory available for autosave buffer.");
      hiddenTempFile = null;
      return;
    }

    if (!targetDirectory.equals(storageDirectory)) {
      storageDirectory = targetDirectory;
    }

    String safeName = sanitizeName(documentName);
    String fileName = "." + DEFAULT_BASENAME + "_" + safeName + ".tmp";
    hiddenTempFile = new File(storageDirectory, fileName);

    try {
      if (!hiddenTempFile.exists()) {
        hiddenTempFile.createNewFile();
      }
      // makeFileHidden(hiddenTempFile);
      loadFromHiddenFile();
    } catch (IOException e) {
      System.err.println("Error initializing hidden buffer file: " + e.getMessage());
      hiddenTempFile = null;
    }
  }

  private File determineWritableDirectory(File preferredDirectory) {
    if (preferredDirectory != null && preferredDirectory.canWrite()) {
      return preferredDirectory;
    }

    File userHome = new File(System.getProperty("user.home"));
    if (userHome.exists() && userHome.canWrite()) {
      return userHome;
    }

    File tempDir = new File(System.getProperty("java.io.tmpdir"));
    if (tempDir.exists() && tempDir.canWrite()) {
      return tempDir;
    }

    return null;
  }

  private String sanitizeName(String name) {
    if (name == null || name.isBlank()) {
      return "document";
    }
    return name.replaceAll("[^a-zA-Z0-9._-]", "_");
  }

  // private void makeFileHidden(File file) {
  //   try {
  //     String os = System.getProperty("os.name").toLowerCase();
  //     if (os.contains("win")) {
  //       Files.setAttribute(file.toPath(), "dos:hidden", true);
  //     }
  //   } catch (Exception e) {
  //     System.err.println("Could not make file hidden: " + e.getMessage());
  //   }
  // }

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
      writer.flush();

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

  public void useDirectoryForDocument(File documentFile) {
    if (documentFile != null) {
      updateStorageLocation(documentFile.getParentFile(), documentFile.getName());
    } else {
      updateStorageLocation(null, "untitled");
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
