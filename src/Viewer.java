import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Dimension;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.undo.UndoManager;
import javax.swing.JComboBox;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.text.Document;
import javax.swing.JTextPane;

public class Viewer {
  private JTextPane textPane;
  private JFileChooser fileChooser;

  private JFrame frame;
  private File currentFile;
  private TempFileBufferModel tempFileBufferModel;
  private boolean modified;
  private SearchAndReplaceService searchService;
  private Footer footer;

  private UndoManager undoManager;

  private FontDialog fontDialog;
  private TextColorDialog textColorDialog;
  private ViewHelpDialog viewHelpDialog;
  private SaveDocumentModel saveDocumentModel;
  private JPanel footerPanel;
  private IconsLoader iconsLoader;

  public Viewer() {
    iconsLoader = new IconsLoader();
    tempFileBufferModel = new TempFileBufferModel();
    Controller controller = new Controller(this);
    saveDocumentModel = new SaveDocumentModel();
    createGUI(controller);
  }

  private void createGUI(Controller controller) {
    JScrollPane editorArea = createEditorArea(controller);

    frame = new JFrame("Stylepad MVC Pattern");

    fontDialog = new FontDialog(frame, textPane);
    textColorDialog = new TextColorDialog(frame, textPane);
    viewHelpDialog = new ViewHelpDialog(frame);
    searchService = new SearchAndReplaceService(frame, textPane);

    ToolBar toolBar = new ToolBar(controller, iconsLoader);
    MenuBar menuBar = new MenuBar(controller, iconsLoader, undoManager, textPane, fontDialog);
    footer = new Footer(textPane);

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
    });
  }

  public void toggleStatusBar() {
    if (footerPanel != null) {
      footerPanel.setVisible(!footerPanel.isVisible());
    }
  }

  private JScrollPane createEditorArea(Controller controller) {
    String text = "Create your document here...";
    Font fontTextArea = new Font("Arial", Font.PLAIN, 22);
    Color colorTextArea = Color.BLACK;
    textPane = new JTextPane();
    textPane.setText(text);
    textPane.setFont(fontTextArea);
    textPane.setForeground(colorTextArea);

    undoManager = new UndoManager();
    textPane.getDocument().addUndoableEditListener(undoManager);

    JPopupMenu popupMenu = new ContextMenu(controller, iconsLoader);
    textPane.setComponentPopupMenu(popupMenu);
    textPane.addMouseListener(new MouseAdapter() {
      public void mousePressed(MouseEvent e) {
        if (e.isPopupTrigger()) {
          popupMenu.show(e.getComponent(), e.getX(), e.getY());
        }
      }

      public void mouseReleased(MouseEvent e) {
        if (e.isPopupTrigger()) {
          popupMenu.show(e.getComponent(), e.getX(), e.getY());
        }
      }
    });
    JScrollPane scrollPane = new JScrollPane(textPane);
    return scrollPane;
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
    if (document != null) {
      try {
        int length = document.getLength();
        String text = document.getText(0, length);
        textPane.setText(text);
        tempFileBufferModel.initializeFromFile(text);
        modified = false;
        markSaved();
      } catch (javax.swing.text.BadLocationException e) {
        System.out.println("Error updating document: " + e);
      }
    }
  }

  public String contentTextArea() {
    return textPane.getText();
  }

  public Document contentTextPane() {
    return textPane.getDocument();
  }

  public void clearDocument() {
    textPane.setText("");
    tempFileBufferModel.resetBuffer();
    modified = false;
    setCurrentFile(null);
  }

  public void setStatus(String status) {
    footer.setStatus(status);
  }

  public void showResultSaveDocumentIntoModel(boolean result) {
    if (result) {
      setStatus("Saved successfully");
    } else {
      setStatus("Save failed");
      javax.swing.JOptionPane.showMessageDialog(frame,
          "Failed to save document",
          "Save Error",
          javax.swing.JOptionPane.ERROR_MESSAGE);
    }
  }

  public File getCurrentFile() {
    return currentFile;
  }

  public void setCurrentFile(File file) {
    this.currentFile = file;
    if (file != null) {
      footer.setFileNameLabel(file.getName());
    } else {
      footer.setFileNameLabel("New Document");
    }
  }

  public boolean hasUnsavedChanges() {
    return modified;
  }

  public TempFileBufferModel getTempFileBufferModel() {
    return tempFileBufferModel;
  }

  public void cut() {
    textPane.cut();
  }

  public void copy() {
    textPane.copy();
  }

  public void paste() {
    textPane.paste();
  }

  public void selectAll() {
    textPane.selectAll();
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

  public Color getCurrentTextColor() {
    return textPane.getForeground();
  }

  private void addListeners() {

    textPane.getDocument().addDocumentListener(new DocumentListener() {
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
        String currentText = textPane.getText();
        tempFileBufferModel.updateBuffer(currentText);
        modified = true;
        setStatus("Modified");
      }
    });

    textPane.addCaretListener(event -> {
      int caretPos = event.getDot();
      try {
        String text = textPane.getDocument().getText(0, caretPos);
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
    setStatus("Saved");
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

    if (option == JOptionPane.YES_OPTION) {
      File current = currentFile;
      if (current == null) {
        current = showFileDialog("Save");
      }

      if (current == null) {
        return false;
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
    return true;
  }
  private void exitApp() {
    if (frame != null)
      frame.dispose();
    System.exit(0);
  }


  public void requestExit() {
    handleExit();
  }

  public void appendTimestamp() {
    String text = textPane.getText();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String timestamp = LocalDateTime.now().format(formatter);
    textPane.setText(text + timestamp);
  }

  public void showPrintError(String message) {
    JOptionPane.showMessageDialog(frame,
        "Error printing document: " + message,
        "Print Error",
        JOptionPane.ERROR_MESSAGE);
  }

  public Font getCurrentFont() {
    return textPane.getFont();
  }

  public void showUnsupportedOperationPopup() {
    JOptionPane.showMessageDialog(frame, "Unsupported operation", "Warning", JOptionPane.WARNING_MESSAGE);
  }
}
