import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.JLabel;
import javax.swing.filechooser.FileNameExtensionFilter;


public class Viewer {
  private JFileChooser fileChooser;

  private EditorArea editorArea;
  private JFrame frame;
  private File currentFile;
  private TempFileBufferModel tempFileBufferModel;
  private boolean modified;
  private SearchAndReplaceService searchService;
  private Footer footer;

  private FontDialog fontDialog;
  private TextColorDialog textColorDialog;
  private ViewHelpDialog viewHelpDialog;
  private SaveDocumentModel saveDocumentModel;
  private IconsLoader iconsLoader;
  private DocumentExtractor documentExtractor;
  private UndoRedoManager undoRedoManager;

  public Viewer() {
    iconsLoader = new IconsLoader();
    tempFileBufferModel = new TempFileBufferModel();
    Controller controller = new Controller(this);
    saveDocumentModel = new SaveDocumentModel();
    createGUI(controller);
    documentExtractor = new DocumentExtractor(editorArea.getTextPane());
  }

  private void createGUI(Controller controller) {
    frame = new JFrame("Stylepad MVC Pattern");

    Image logoImage = iconsLoader.getImageByName("logo.png");
    if (logoImage != null) {
      frame.setIconImage(logoImage);
    }

    UndoRedoManager undoManager = new UndoRedoManager();

    editorArea = new EditorArea(controller, iconsLoader, undoManager);
    fontDialog = new FontDialog(frame, editorArea.getTextPane());
    textColorDialog = new TextColorDialog(frame, editorArea.getTextPane());
    viewHelpDialog = new ViewHelpDialog(frame);
    searchService = new SearchAndReplaceService(frame, editorArea.getTextPane());

    ToolBar toolBar = new ToolBar(controller, iconsLoader);
    MenuBar menuBar = new MenuBar(controller, iconsLoader, undoManager, editorArea.getTextPane(), fontDialog);
    footer = new Footer(editorArea.getTextPane());

    frame.setSize(800, 800);
    frame.setLocation(500, 150);
    frame.setJMenuBar(menuBar);
    frame.add(toolBar, BorderLayout.NORTH);
    frame.add(editorArea, BorderLayout.CENTER);
    frame.add(footer, BorderLayout.SOUTH);
    addListeners();
    setupOnCloseOperation();
    frame.setVisible(true);
  }

  private void setupOnCloseOperation() {
    frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    frame.addWindowListener(new WindowAdapter() {
      public void windowClosing(WindowEvent e) {
        if (handleExit()) {
          exitApp();
        }
      }

      public void windowDeactivated(WindowEvent e) {
        if (tempFileBufferModel != null) {
          tempFileBufferModel.saveOnWindowDeactivated();
        }
      }

      public void windowIconified(WindowEvent e) {
        if (tempFileBufferModel != null) {
          tempFileBufferModel.forceSave();
        }
      }
    });
  }

  public void toggleStatusBar() {
    if (footer != null) {
      footer.toggleVisibility();
    }
  }

  public File showFileDialog(String status) {
    if (fileChooser == null) {
      fileChooser = new JFileChooser();
    }
    int returnValue = -1;

    if (status.equals("Open")) {
      returnValue = fileChooser.showOpenDialog(null);
    } else if (status.equals("Save")) {
      returnValue = fileChooser.showSaveDialog(null);
    }

    if (returnValue == JFileChooser.APPROVE_OPTION) {
      File file = fileChooser.getSelectedFile();
      return file;
    }
    return null;
  }

  public void update(Document document) {
    if (document == null) {
      return;
    }
    try {
      int length = document.getLength();
      String text = document.getText(0, length);
      editorArea.getTextPane().setText(text);
      tempFileBufferModel.initializeFromFile(text);
      modified = false;
      markSaved();
    } catch (BadLocationException e) {
      System.out.println("Error updating document: " + e);
    }
  }

  public String contentTextArea() {
    return editorArea.getTextPane().getText();
  }

  public Document contentTextPane() {
    return editorArea.getTextPane().getDocument();
  }

  public void clearDocument() {
    editorArea.getTextPane().setText("");
    tempFileBufferModel.resetBuffer();
    modified = false;
    setCurrentFile(null);
  }

  public void setStatus(FooterStatus status) {
    footer.setStatus(status);
  }

  public void showResultSaveDocumentIntoModel(boolean result) {
    if (result) {
      setStatus(FooterStatus.Saved);
    } else {
      setStatus(FooterStatus.SaveFailed);
      JOptionPane.showMessageDialog(
        frame,
        "Failed to save document",
        "Save Error",
        JOptionPane.ERROR_MESSAGE);
    }
  }

  public File getCurrentFile() {
    return currentFile;
  }

  public void setCurrentFile(File file) {
    this.currentFile = file;
    if (tempFileBufferModel != null) {
      tempFileBufferModel.useDirectoryForDocument(file);
      tempFileBufferModel.updateBuffer(contentTextArea());
      tempFileBufferModel.forceSave();
    }
    String fileName = file != null ? file.getName() : "New Document";
    footer.setFileNameLabel(fileName);
  }

  public boolean hasUnsavedChanges() {
    return modified;
  }

  public TempFileBufferModel getTempFileBufferModel() {
    return tempFileBufferModel;
  }

  public void cut() {
    editorArea.getTextPane().cut();
  }

  public void copy() {
    editorArea.getTextPane().copy();
  }

  public void paste() {
    editorArea.getTextPane().paste();
  }

  public void selectAll() {
    editorArea.getTextPane().selectAll();
  }

  public void showTextColorDialog() {
    if (textColorDialog != null) {
      textColorDialog.showColorDialog();
    }
  }

  public void showViewHelpDialog() {
    viewHelpDialog.showViewHelpDialog();
  }

  public void showFindDialog() {
    if (searchService != null) {
      searchService.showFindDialog();
    }
  }

  public void showReplaceDialog() {
    if (searchService != null) {
      searchService.showReplaceDialog();
    }
  }

  public boolean findNext() {
  if (searchService != null) {
    return searchService.findNext();
  }
  return false;
}

  public Color getCurrentTextColor() {
    return editorArea.getTextPane().getForeground();
  }

  private void addListeners() {
    editorArea.getTextPane().getDocument().addUndoableEditListener(undoRedoManager);
    editorArea.getTextPane().getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) {
        onDocumentChanged();
      }

      public void removeUpdate(DocumentEvent e) {
        onDocumentChanged();
      }

      public void changedUpdate(DocumentEvent e) {
        onDocumentChanged();
      }

      private void onDocumentChanged() {
        footer.updateLength();
        String currentText = editorArea.getTextPane().getText();
        tempFileBufferModel.updateBuffer(currentText);
        modified = true;
        setStatus(FooterStatus.Modified);
      }
    });

    editorArea.getTextPane().addCaretListener(event -> {
      int caretPos = event.getDot();
      try {
        String text = editorArea.getTextPane().getDocument().getText(0, caretPos);
        int line = text.split("\n", -1).length;
        int lastNewline = text.lastIndexOf('\n');
        int column = caretPos - lastNewline;
        footer.setCursorPosition(line, column);
      } catch (BadLocationException ex) {
        footer.setCursorPosition(1, 1);
      }
    });
  }

  public void markSaved() {
    setStatus(FooterStatus.Saved);
    modified = false;
  }

  public boolean handleExit() {
    if (!hasUnsavedChanges()) {
      return true;
    }

    int option = JOptionPane.showConfirmDialog(frame,
                 "You have unsaved changes. Do you want to save before exiting?",
                 "Unsaved Changes",
                 JOptionPane.YES_NO_CANCEL_OPTION,
                 JOptionPane.WARNING_MESSAGE);

    if (option == JOptionPane.CANCEL_OPTION) {
      return false;
    }

    if (option != JOptionPane.YES_OPTION) {
      return true;
    }

    File current = currentFile;
    if (current == null) {
      current = showFileDialog("Save");
      if (current == null) {
        return false;
      }
    }

    Document contentDocument = contentTextPane();
    boolean ok = tempFileBufferModel.saveFromBuffer(current, contentDocument, saveDocumentModel);
    if (ok) {
      setCurrentFile(current);
      markSaved();
      return true;
    } else {
      JOptionPane.showMessageDialog(frame,
                                    "Failed to save document. Exit cancelled.",
                                    "Save Error",
                                    JOptionPane.ERROR_MESSAGE);
      return false;
    }
  }

  private void exitApp() {
    if (tempFileBufferModel != null) {
      tempFileBufferModel.shutdown();
    }
    if (frame != null)
      frame.dispose();
    System.exit(0);
  }

  public void requestExit() {
    if (handleExit()) {
      exitApp();
    }
  }

  public void appendText(String text) {
    editorArea.getTextPane().setText(editorArea.getTextPane().getText() + text);
  }

  public void showPrintError(String message) {
    JOptionPane.showMessageDialog(frame,
                                  "Error printing document: " + message,
                                  "Print Error",
                                  JOptionPane.ERROR_MESSAGE);
  }

  public Font getCurrentFont() {
    return editorArea.getTextPane().getFont();
  }

  public void showUnsupportedOperationPopup() {
    JOptionPane.showMessageDialog(frame, "Unsupported operation", "Warning", JOptionPane.WARNING_MESSAGE);
  }


  public File selectImageFile() {
    JFileChooser fileChooser = getFileChooser();
    int result = fileChooser.showOpenDialog(frame);
    if (result == JFileChooser.APPROVE_OPTION) {
      return fileChooser.getSelectedFile();
    }
    return null;
  }

  private JFileChooser getFileChooser() {
    if (fileChooser == null) {
      fileChooser = new JFileChooser();
      FileNameExtensionFilter imageFilter = new FileNameExtensionFilter(
        "Imagines (JPG, PNG, GIF, BMP)", "jpg", "jpeg", "png", "gif", "bmp");
      fileChooser.setFileFilter(imageFilter);
      fileChooser.setDialogTitle("Выберите изображение");
      fileChooser.setAcceptAllFileFilterUsed(false);
    }
    return fileChooser;
  }

  public void insertImageToEditor(JLabel imageLabel) {
    if (editorArea != null) {
      editorArea.insertComponentToTextPane(imageLabel);
    } else {
      System.err.println("Editor area is not initialized.");
    }
  }

  public java.util.List<Image> getAllImagesFromTextPane() {
    if (documentExtractor == null) {
      return new java.util.ArrayList<>();
    }
    return documentExtractor.getAllImages();
  }

  public java.util.List<DocumentElement> getDocumentElements() {
    if (documentExtractor == null) {
      return new java.util.ArrayList<>();
    }
    return documentExtractor.getDocumentElements();
  }


}
