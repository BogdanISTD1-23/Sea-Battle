import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Dimension;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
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
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.JTextPane;

public class Viewer {
  private JTextPane textPane;
  private JFileChooser fileChooser;

  private JLabel statusLabel;
  private JLabel fileNameLabel;
  private JLabel cursorLabel;
  private JLabel lengthLabel;
  private JComboBox<String> zoomCombo;

  private JFrame frame;
  private File currentFile;
  private TempFileBufferModel tempFileBufferModel;
  private boolean modified;
  private SearchAndReplaceService searchService;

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
    JToolBar toolBar = createToolBar(controller);

    frame = new JFrame("Stylepad MVC Pattern");

    fontDialog = new FontDialog(frame, textPane);
    textColorDialog = new TextColorDialog(frame, textPane);
    viewHelpDialog = new ViewHelpDialog(frame);
    searchService = new SearchAndReplaceService(frame, textPane);

    JMenuBar menuBar = new MenuBar(controller, iconsLoader, undoManager, textPane, fontDialog);

    frame.setSize(800, 800);
    frame.setLocation(500, 150);
    frame.setJMenuBar(menuBar);
    frame.add(toolBar, BorderLayout.NORTH);
    frame.add(editorArea, BorderLayout.CENTER);
    frame.add(createFooter(), BorderLayout.SOUTH);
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

  private JPopupMenu createContextMenu(Controller controller) {
    JPopupMenu popup = new JPopupMenu();

    JMenuItem cut = new JMenuItem("Cut", iconsLoader.getImageIconByName("cut.png"));
    cut.addActionListener(controller);
    cut.setActionCommand(ActionCommand.Cut.name());
    popup.add(cut);

    JMenuItem copy = new JMenuItem("Copy", iconsLoader.getImageIconByName("copy.png"));
    copy.addActionListener(controller);
    copy.setActionCommand(ActionCommand.Copy.name());
    popup.add(copy);

    JMenuItem paste = new JMenuItem("Paste", iconsLoader.getImageIconByName("past.png"));
    paste.addActionListener(controller);
    paste.setActionCommand(ActionCommand.Paste.name());
    popup.add(paste);

    popup.add(new JSeparator());

    JMenuItem selectAll = new JMenuItem("Select all", iconsLoader.getImageIconByName("marker.png"));
    selectAll.addActionListener(controller);
    selectAll.setActionCommand(ActionCommand.SelectAll.name());
    popup.add(selectAll);

    return popup;
  }

  private JPanel createFooter() {
    footerPanel = new JPanel(new BorderLayout());
    footerPanel.setBackground(Color.LIGHT_GRAY);
    footerPanel.setBorder(BorderFactory.createEtchedBorder());

    Font footerFont = new Font("Arial", Font.PLAIN, 12);

    statusLabel = createLabel("Status: Ready", footerFont);
    fileNameLabel = createLabel("File: New Document", footerFont);
    cursorLabel = createLabel("Line: 1, Column: 1", footerFont);
    lengthLabel = createLabel("Length: 0 chars", footerFont);

    JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
    leftPanel.setBackground(Color.LIGHT_GRAY);
    leftPanel.add(statusLabel);
    leftPanel.add(fileNameLabel);
    leftPanel.add(cursorLabel);
    leftPanel.add(lengthLabel);

    JLabel zoomLabel = new JLabel("Zoom:");
    zoomLabel.setFont(footerFont);

    String[] zoomOptions = { "25%", "50%", "75%", "100%", "125%", "150%", "200%" };
    zoomCombo = new JComboBox<>(zoomOptions);
    zoomCombo.setEditable(true);
    zoomCombo.setSelectedItem("100%");
    zoomCombo.setFont(footerFont);
    zoomCombo.setPreferredSize(new Dimension(60, 22));
    zoomCombo.setMaximumSize(new Dimension(60, 22));
    zoomCombo.setMinimumSize(new Dimension(60, 22));

    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
    rightPanel.setBackground(Color.LIGHT_GRAY);
    rightPanel.add(zoomLabel);
    rightPanel.add(zoomCombo);

    footerPanel.add(leftPanel, BorderLayout.WEST);
    footerPanel.add(rightPanel, BorderLayout.EAST);

    return footerPanel;
  }

  public void toggleStatusBar() {
    if (footerPanel != null) {
      footerPanel.setVisible(!footerPanel.isVisible());
    }
  }

  private JLabel createLabel(String text, Font font) {
    JLabel label = new JLabel(text);
    label.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    label.setFont(font);
    return label;
  }

  private JToolBar createToolBar(Controller controller) {
    JToolBar toolBar = new JToolBar();

    JButton newButton = new JButton(iconsLoader.getImageIconByName("new.png"));
    newButton.setToolTipText("New Document");
    newButton.setActionCommand(ActionCommand.NewDocument.name());
    newButton.addActionListener(controller);
    toolBar.add(newButton);

    JButton openButton = new JButton(iconsLoader.getImageIconByName("open.png"));
    openButton.setToolTipText("Open File");
    openButton.setActionCommand(ActionCommand.OpenDocument.name());
    openButton.addActionListener(controller);
    toolBar.add(openButton);

    JButton saveButton = new JButton(iconsLoader.getImageIconByName("save.png"));
    saveButton.setToolTipText("Save File");
    saveButton.setActionCommand(ActionCommand.SaveDocument.name());
    saveButton.addActionListener(controller);
    toolBar.add(saveButton);

    JButton printButton = new JButton(iconsLoader.getImageIconByName("print.png"));
    printButton.setToolTipText("Print Document");
    printButton.setActionCommand(ActionCommand.PrintDocument.name());
    printButton.addActionListener(controller);
    toolBar.add(printButton);

    toolBar.addSeparator();

    JButton cutButton = new JButton(iconsLoader.getImageIconByName("cut.png"));
    cutButton.setToolTipText("Cut");
    cutButton.setActionCommand(ActionCommand.Cut.name());
    cutButton.addActionListener(controller);
    toolBar.add(cutButton);

    JButton copyButton = new JButton(iconsLoader.getImageIconByName("copy.png"));
    copyButton.setToolTipText("Copy");
    copyButton.setActionCommand(ActionCommand.Copy.name());
    copyButton.addActionListener(controller);
    toolBar.add(copyButton);

    JButton pasteButton = new JButton(iconsLoader.getImageIconByName("past.png"));
    pasteButton.setToolTipText("Paste");
    pasteButton.setActionCommand(ActionCommand.Paste.name());
    pasteButton.addActionListener(controller);
    toolBar.add(pasteButton);

    return toolBar;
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

    JPopupMenu popupMenu = createContextMenu(controller);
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
      setFileNameLabel(file.getName());
    } else {
      setFileNameLabel("New Document");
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
        updateLength();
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
        setCursorPosition(line, column);
      } catch (BadLocationException ex) {
        setCursorPosition(1, 1);
      }
    });

    zoomCombo.addActionListener(evt -> {
      Object sel = zoomCombo.getSelectedItem();
      if (sel != null) {
        String s = sel.toString().trim();
        s = s.replace("%", "");
        try {
          int percent = Integer.parseInt(s);
          if (percent > 0 && percent <= 200) {
            float newSize = 35 * percent / 100f;
            applyZoom(newSize);
          }
        } catch (NumberFormatException ignored) {
        }
      }
    });

    textPane.addMouseWheelListener(e -> {
      if (e.isControlDown()) {
        int notches = e.getWheelRotation();
        float currentSize = textPane.getFont().getSize2D();
        float newSize = currentSize - notches * 2;
        applyZoom(newSize);
      }
    });

  }

  private void applyZoom(float newSize) {
    if (newSize < 8)
      newSize = 8;
    if (newSize > 200)
      newSize = 200;

    Font newFont = textPane.getFont().deriveFont(newSize);
    SwingUtilities.invokeLater(() -> textPane.setFont(newFont));

    // baseFontSize = newSize;
    updateZoomComboExact(newSize);
  }

  private void updateZoomComboExact(float newSize) {
    int percent = Math.round(newSize / 35f * 100);
    zoomCombo.setSelectedItem(percent + "%");
  }

  private void updateLength() {
    int length = textPane.getText().length();
    SwingUtilities.invokeLater(() -> {
      lengthLabel.setText("Length: " + length + " chars");
    });
  }

  public void setStatus(String text) {
    SwingUtilities.invokeLater(() -> {
      statusLabel.setText("Status: " + text);
    });
  }

  private void setCursorPosition(int line, int column) {
    SwingUtilities.invokeLater(() -> {
      cursorLabel.setText("Line: " + line + ", Column: " + column);
    });
  }

  public void markSaved() {
    setStatus("Saved");
    modified = false;
  }

  private void setFileNameLabel(String name) {
    SwingUtilities.invokeLater(() -> fileNameLabel.setText("File: " + name));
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
