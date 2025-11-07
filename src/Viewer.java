import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.GraphicsEnvironment;
import java.awt.Dimension;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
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
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.undo.UndoManager;
import javax.swing.JDialog;
import javax.swing.JComboBox;
import javax.swing.SwingConstants;


public class Viewer {
  private JTextArea textArea;
  private JFileChooser fileChooser;

  private JLabel statusLabel;
  private JLabel fileNameLabel;
  private JLabel cursorLabel;
  private JLabel lengthLabel;

  private JFrame frame;
  private File currentFile;
  private String inMemoryBuffer = "";
  private boolean modified = false;

  private UndoManager undoManager;

  private JDialog fontDialog;

  public Viewer() {
    Controller controller = new Controller(this);
    createGUI(controller);
  }

  private void createGUI(Controller controller) {
    JMenuBar menuBar = createJMenuBar(controller);
    JScrollPane editorArea = createEditorArea(controller);
    JToolBar toolBar = createToolBar(controller);  // ← создать тулбар

    frame = new JFrame("Stylepad MVC Pattern");
    frame.setSize(800, 800);
    frame.setLocation(500, 150);
    frame.setLayout(new BorderLayout());
    frame.setJMenuBar(menuBar);
    frame.add(toolBar, BorderLayout.NORTH);
    frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    frame.add(editorArea, BorderLayout.CENTER);  // ← исправить: editorArea, а не scrollPane
    frame.add(createFooter(), BorderLayout.SOUTH);
    addListeners();
    frame.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        handleExit();
      }
    });
    frame.setVisible(true);
}

  private JMenuBar createJMenuBar(Controller controller) {

    JMenu fileMenu = createFileMenu(controller);
    JMenu editMenu = createEditMenu(controller);
    JMenu formatMenu = createFormatMenu(controller);
    JMenu viewMenu = createViewMenu(controller);
    JMenu helpMenu = createHelpMenu(controller);

    JMenuBar menuBar = new JMenuBar();
    menuBar.add(fileMenu);
    menuBar.add(editMenu);
    menuBar.add(formatMenu);
    menuBar.add(viewMenu);
    menuBar.add(helpMenu);
    return menuBar;
  }

  private JMenu createFileMenu(Controller controller) {

    JMenuItem newDocument = new JMenuItem("New", new ImageIcon("images/new.gif"));
    newDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
    newDocument.addActionListener(controller);
    newDocument.setActionCommand("NEW_DOCUMENT");

    JMenuItem openDocument = new JMenuItem("Open ...", new ImageIcon("images/open.gif"));
    openDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
    openDocument.addActionListener(controller);
    openDocument.setActionCommand("OPEN_DOCUMENT");
    JMenuItem saveDocument = new JMenuItem("Save", new ImageIcon("images/save.gif"));
    saveDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
    saveDocument.addActionListener(controller);
    saveDocument.setActionCommand("SAVE_DOCUMENT");

    JMenuItem saveAsDocument = new JMenuItem("Save As ...", new ImageIcon("images/save_as.gif"));
    saveAsDocument.addActionListener(controller);
    saveAsDocument.setActionCommand("SAVE_AS_DOCUMENT");

    JMenuItem printDocument = new JMenuItem("Print ...", new ImageIcon("images/print.gif"));
    printDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
    printDocument.addActionListener(controller);
    printDocument.setActionCommand("PRINT_DOCUMENT");

    JMenuItem imageDocument = new JMenuItem("Open Image", new ImageIcon("images/wordSpace.gif"));
    imageDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.CTRL_MASK));
    imageDocument.addActionListener(controller);
    imageDocument.setActionCommand("Open_Image");

    JMenuItem closeProgram = new JMenuItem("Exit");
    closeProgram.addActionListener(controller);
    closeProgram.setActionCommand("Exit");

    JMenuItem testDocument = new JMenuItem("Test Document", new ImageIcon("images/duke_test.png"));
    testDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.CTRL_MASK));
    testDocument.addActionListener(controller);
    testDocument.setActionCommand("Test_Document");


    JMenu fileMenu = new JMenu("File");
    fileMenu.setMnemonic('F');
    fileMenu.add(newDocument);
    fileMenu.add(openDocument);
    fileMenu.add(saveDocument);
    fileMenu.add(saveAsDocument);
    fileMenu.add(new JSeparator());
    fileMenu.add(imageDocument);
    fileMenu.add(new JSeparator());
    fileMenu.add(printDocument);
    fileMenu.add(new JSeparator());
    fileMenu.add(closeProgram);
    fileMenu.add(new JSeparator());
    fileMenu.add(testDocument);

    return fileMenu;
  }

  private JMenu createEditMenu(Controller controller) {
    JMenuItem undoJMenuItem = new JMenuItem("Undo", new ImageIcon("images/undo.gif"));
    undoJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
    undoJMenuItem.addActionListener((event) -> undo());
    undoJMenuItem.setActionCommand("Undo");

    JMenuItem redoJMenuItem = new JMenuItem("Redo", new ImageIcon("images/redo.gif"));
    redoJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, ActionEvent.CTRL_MASK));
    redoJMenuItem.addActionListener((event) -> redo());
    redoJMenuItem.setActionCommand("Redo");

    JMenuItem cutJMenuItem = new JMenuItem("Cut", new ImageIcon("images/cut.gif"));
    cutJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
    cutJMenuItem.addActionListener(controller);
    cutJMenuItem.setActionCommand("Cut");

    JMenuItem copyJMenuItem = new JMenuItem("Copy", new ImageIcon("images/copy.gif"));
    copyJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
    copyJMenuItem.addActionListener(controller);
    copyJMenuItem.setActionCommand("Copy");

    JMenuItem pasteJMenuItem = new JMenuItem("Paste", new ImageIcon("images/past.gif"));
    pasteJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
    pasteJMenuItem.addActionListener(controller);
    pasteJMenuItem.setActionCommand("Paste");

    JMenuItem deleteJMenuItem = new JMenuItem("Clear", new ImageIcon("images/delit.gif"));
    deleteJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.CTRL_MASK));
    deleteJMenuItem.addActionListener(controller);
    deleteJMenuItem.setActionCommand("Clear");

    JMenuItem findJMenuItem = new JMenuItem("Find", new ImageIcon("images/find.gif"));
    findJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
    findJMenuItem.addActionListener(controller);
    findJMenuItem.setActionCommand("Find");

    JMenuItem findMoreJMenuItem = new JMenuItem("Find more...");
    findMoreJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0));
    findMoreJMenuItem.addActionListener(controller);
    findMoreJMenuItem.setActionCommand("Find_more");

    JMenuItem goJMenuItem = new JMenuItem("Go", new ImageIcon("images/go.gif"));
    goJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, ActionEvent.CTRL_MASK));
    goJMenuItem.addActionListener(controller);
    goJMenuItem.setActionCommand("Go");

    JMenuItem markerAllJMenuItem = new JMenuItem("Select all", new ImageIcon("images/marker.gif"));
    markerAllJMenuItem.setAccelerator(KeyStroke.getKeyStroke(65, ActionEvent.CTRL_MASK));
    markerAllJMenuItem.addActionListener(controller);
    markerAllJMenuItem.setActionCommand("MarkerAll");

    JMenuItem timeJMenuItem = new JMenuItem("Time and date", new ImageIcon("images/time.gif"));
    timeJMenuItem.setAccelerator(KeyStroke.getKeyStroke(116, 0));
    timeJMenuItem.addActionListener(controller);
    timeJMenuItem.setActionCommand("Time_and_date");

    JMenu editMenu = new JMenu("Edit");
    editMenu.add(undoJMenuItem);
    editMenu.add(redoJMenuItem);
    editMenu.setMnemonic('E');
    editMenu.add(cutJMenuItem);
    editMenu.add(copyJMenuItem);
    editMenu.add(pasteJMenuItem);
    editMenu.add(deleteJMenuItem);
    editMenu.add(new JSeparator());
    editMenu.add(findJMenuItem);
    editMenu.add(findMoreJMenuItem);
    editMenu.add(goJMenuItem);
    editMenu.add(new JSeparator());
    editMenu.add(markerAllJMenuItem);
    editMenu.add(timeJMenuItem);

    return editMenu;

  }

  private JMenu createFormatMenu(Controller controller) {
    JMenuItem fontJMenuItem = new JMenuItem("Font", new ImageIcon("images/cut.gif"));
    fontJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.SHIFT_MASK));
    fontJMenuItem.addActionListener(controller);
    fontJMenuItem.setActionCommand("Font");

    JMenuItem textColorJMenuItem = new JMenuItem("Text Color", new ImageIcon("images/copy.gif"));
    textColorJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.SHIFT_MASK));
    textColorJMenuItem.addActionListener(controller);
    textColorJMenuItem.setActionCommand("Text Color");

    JMenu formatMenu = new JMenu("Format");
    formatMenu.setMnemonic('F');
    formatMenu.add(fontJMenuItem);
    formatMenu.add(textColorJMenuItem);

    return formatMenu;
  }

  public void showFontDialog() {
    int x = frame.getX();
    int y = frame.getY();

    if (fontDialog == null) {
      fontDialog = new JDialog(frame, "Font", true);
      fontDialog.setLayout(new BorderLayout(10, 10));
      fontDialog.setSize(500, 500);
      fontDialog.setResizable(false);

      JPanel selectionPanel = new JPanel(new GridLayout(3, 2, 10, 10));

      selectionPanel.add(new JLabel("Font:"));
      GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
      String[] fontNames = ge.getAvailableFontFamilyNames();
      JComboBox<String> fontComboBox = new JComboBox<>(fontNames);
      selectionPanel.add(fontComboBox);

      selectionPanel.add(new JLabel("Style:"));
      String[] styles = {"Plain", "Bold", "Italic", "Bold Italic"};
      JComboBox<String> styleComboBox = new JComboBox<>(styles);
      selectionPanel.add(styleComboBox);

      selectionPanel.add(new JLabel("Size:"));
      Integer[] sizes = new Integer[20];
      for (int i = 0; i < sizes.length; i++) {
        sizes[i] = 8 + i * 2;
      }
      JComboBox<Integer> sizeComboBox = new JComboBox<>(sizes);
      sizeComboBox.setEditable(true);
      selectionPanel.add(sizeComboBox);

      fontDialog.add(selectionPanel, BorderLayout.NORTH);

      JLabel previewLabel = new JLabel("Sample Text", SwingConstants.CENTER);
      previewLabel.setPreferredSize(new Dimension(300, 100));
      fontDialog.add(previewLabel, BorderLayout.CENTER);

      JPanel buttonPanel = new JPanel();
      JButton buttonOk = new JButton("OK");
      JButton buttonCancel = new JButton("Cancel");
      buttonPanel.add(buttonOk);
      buttonPanel.add(buttonCancel);
      fontDialog.add(buttonPanel, BorderLayout.SOUTH);

      java.awt.event.ActionListener updatePreview = (event) -> {
        String fontName = (String) fontComboBox.getSelectedItem();
        int style = styleComboBox.getSelectedIndex();
        int size = parseFontSize(sizeComboBox.getEditor().getItem());
        Font font = new Font(fontName, style, size);
        previewLabel.setFont(font);
      };

      fontComboBox.addActionListener(updatePreview);
      styleComboBox.addActionListener(updatePreview);
      sizeComboBox.addActionListener(updatePreview);

      buttonOk.addActionListener((event) -> {
        String fontName = (String) fontComboBox.getSelectedItem();
        int style = styleComboBox.getSelectedIndex();
        int size = parseFontSize(sizeComboBox.getEditor().getItem());
        Font font = new Font(fontName, style, size);
        textArea.setFont(font);
        fontDialog.setVisible(false);
      });

      buttonCancel.addActionListener((event) -> fontDialog.setVisible(false));

      Font currentFont = textArea.getFont();
      fontComboBox.setSelectedItem(currentFont.getFamily());
      styleComboBox.setSelectedIndex(currentFont.getStyle());
      sizeComboBox.setSelectedItem(currentFont.getSize());
      previewLabel.setFont(currentFont);
    }

    fontDialog.setLocation(x + 50, y + 50);
    fontDialog.setVisible(true);
  }

  private int parseFontSize(Object sizeInput) {
    int defaultFontSize = 12;
    try {
      if (sizeInput instanceof Integer) {
        return (Integer) sizeInput;
      }
      return Integer.parseInt(sizeInput.toString().trim());
    } catch (NumberFormatException e) {
      return defaultFontSize;
    }
  }

  private JMenu createViewMenu(Controller controller) {
    JMenuItem viewJMenuItem = new JMenuItem("Status Bar", new ImageIcon("images/cut.gif"));
    viewJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.SHIFT_MASK));
    viewJMenuItem.addActionListener(controller);
    viewJMenuItem.setActionCommand("Status Bar");


    JMenu colorSubMenu = new JMenu("Color");

    JMenuItem lightColor = new JMenuItem("Light");
    lightColor.addActionListener(e -> {
    textArea.setBackground(Color.WHITE);
    textArea.setForeground(Color.BLACK);
    });

    JMenuItem darkColor = new JMenuItem("Dark");
    darkColor.addActionListener(e -> {
    textArea.setBackground(Color.DARK_GRAY);
    textArea.setForeground(Color.WHITE);
    });

    JMenuItem blueColor = new JMenuItem("Blue");
    blueColor.addActionListener(e -> {
    textArea.setBackground(Color.BLUE);
    textArea.setForeground(Color.WHITE);
    });

    JMenuItem redColor = new JMenuItem("Red");
    redColor.addActionListener(e -> {
    textArea.setBackground(Color.RED);
    textArea.setForeground(Color.WHITE);
    });

    colorSubMenu.add(lightColor);
    colorSubMenu.add(darkColor);
    colorSubMenu.add(blueColor);
    colorSubMenu.add(redColor);


    JMenu viewMenu = new JMenu("View");
    viewMenu.setMnemonic('V');
    viewMenu.add(viewJMenuItem);
    viewMenu.add(new JSeparator());
    viewMenu.add(colorSubMenu);

    return viewMenu;
  }

  private JMenu createHelpMenu(Controller controller) {
    JMenuItem viewHelpJMenuItem = new JMenuItem("View Help", new ImageIcon("images/cut.gif"));
    viewHelpJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.SHIFT_MASK));
    viewHelpJMenuItem.addActionListener(controller);
    viewHelpJMenuItem.setActionCommand("Font");

    JMenuItem aboutJMenuItem = new JMenuItem("About", new ImageIcon("images/copy.gif"));
    aboutJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.SHIFT_MASK));
    aboutJMenuItem.addActionListener(controller);
    aboutJMenuItem.setActionCommand("Text Color");

    JMenu helpMenu = new JMenu("Help");
    helpMenu.setMnemonic('H');
    helpMenu.add(viewHelpJMenuItem);
    helpMenu.add(aboutJMenuItem);

    return helpMenu;
  }

  private JPopupMenu createContextMenu(Controller controller) {
    JPopupMenu popup = new JPopupMenu();

    JMenuItem cut = new JMenuItem("Cut", new ImageIcon("images/cut.gif"));
    cut.addActionListener(controller);
    cut.setActionCommand("Cut");
    popup.add(cut);

    JMenuItem copy = new JMenuItem("Copy", new ImageIcon("images/copy.gif"));
    copy.addActionListener(controller);
    copy.setActionCommand("Copy");
    popup.add(copy);

    JMenuItem paste = new JMenuItem("Paste", new ImageIcon("images/past.gif"));
    paste.addActionListener(controller);
    paste.setActionCommand("Paste");
    popup.add(paste);

    popup.add(new JSeparator());

    JMenuItem selectAll = new JMenuItem("Select all", new ImageIcon("images/marker.gif"));
    selectAll.addActionListener(controller);
    selectAll.setActionCommand("MarkerAll");
    popup.add(selectAll);

    return popup;
  }

  private JPanel createFooter() {
    JPanel footerPanel  = new JPanel(new GridLayout(1, 4));

    statusLabel = new JLabel("Status: Ready");
    fileNameLabel = new JLabel("File: New Document");
    cursorLabel = new JLabel("Line: 1, Column: 1");
    lengthLabel = new JLabel("Length: 0 chars");

    statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    fileNameLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    cursorLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    lengthLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

    footerPanel.add(statusLabel);
    footerPanel.add(fileNameLabel);
    footerPanel.add(cursorLabel);
    footerPanel.add(lengthLabel);

    footerPanel.setBackground(Color.LIGHT_GRAY);
    footerPanel.setBorder(BorderFactory.createEtchedBorder());

    return footerPanel;
}

  private JToolBar createToolBar(Controller controller) {
      JToolBar toolBar = new JToolBar();


      JButton newButton = new JButton(new ImageIcon("images/new.gif"));
      newButton.setToolTipText("New Document");
      newButton.setActionCommand("NEW_DOCUMENT"); // совпадает с меню
      newButton.addActionListener(controller);
      toolBar.add(newButton);


      JButton openButton = new JButton(new ImageIcon("images/open.gif"));
      openButton.setToolTipText("Open File");
      openButton.setActionCommand("OPEN_DOCUMENT"); // совпадает с меню
      openButton.addActionListener(controller);
      toolBar.add(openButton);


      JButton saveButton = new JButton(new ImageIcon("images/save.gif"));
      saveButton.setToolTipText("Save File");
      saveButton.setActionCommand("SAVE_DOCUMENT"); // совпадает с меню
      saveButton.addActionListener(controller);
      toolBar.add(saveButton);


      JButton printButton = new JButton(new ImageIcon("images/print.gif"));
      printButton.setToolTipText("Print Document");
      printButton.setActionCommand("PRINT_DOCUMENT"); // совпадает с меню
      printButton.addActionListener(controller);
      toolBar.add(printButton);


      toolBar.addSeparator();


      JButton cutButton = new JButton(new ImageIcon("images/cut.gif"));
      cutButton.setToolTipText("Cut");
      cutButton.setActionCommand("CUT");
      cutButton.addActionListener(controller);
      toolBar.add(cutButton);


      JButton copyButton = new JButton(new ImageIcon("images/copy.gif"));
      copyButton.setToolTipText("Copy");
      copyButton.setActionCommand("COPY");
      copyButton.addActionListener(controller);
      toolBar.add(copyButton);


      JButton pasteButton = new JButton(new ImageIcon("images/past.gif"));
      pasteButton.setToolTipText("Paste");
      pasteButton.setActionCommand("PASTE");
      pasteButton.addActionListener(controller);
      toolBar.add(pasteButton);

      return toolBar;
  }

  public JScrollPane createEditorArea(Controller controller) {
    String text = "Create your document here...";
    Font fontTextArea = new Font("Bernard MT Condensed", Font.PLAIN, 35);
    Color colorTextArea = Color.BLACK;
    textArea = new JTextArea(text);
    textArea.setFont(fontTextArea);
    textArea.setForeground(colorTextArea);

    undoManager = new UndoManager();
    textArea.getDocument().addUndoableEditListener(undoManager);

    // context menu
    JPopupMenu popupMenu = createContextMenu(controller);
    textArea.setComponentPopupMenu(popupMenu);
    textArea.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        if (e.isPopupTrigger()) {
          popupMenu.show(e.getComponent(), e.getX(), e.getY());
        }
      }
      @Override
      public void mouseReleased(MouseEvent e) {
        if (e.isPopupTrigger()) {
          popupMenu.show(e.getComponent(), e.getX(), e.getY());
        }
      }
    });
    JScrollPane scrollPane = new JScrollPane(textArea);
    return scrollPane;
  }

  public boolean canUndo() {
    return undoManager.canUndo();
  }

  public void undo() {
    if (canUndo()) {
      undoManager.undo();
    }
  }

  public boolean canRedo() {
    return undoManager.canRedo();
  }

  public void redo() {
    if (canRedo()) {
      undoManager.redo();
    }
  }

  public File showFileDialog(String status) {

    if(fileChooser == null) {
      fileChooser = new JFileChooser();
    }
    int returnValue = -1;

    if(status.equals("Open")) {
      returnValue = fileChooser.showOpenDialog(null);
    } else if(status.equals("Save")) {
      returnValue = fileChooser.showSaveDialog(null);
    }

    if (returnValue == JFileChooser.APPROVE_OPTION) {
      File file = fileChooser.getSelectedFile();
      return file;
    }
    return null;
  }

  public boolean showNewDocumentDialog() {
    String[] options = {"Yes", "No", "Cancel"};

    int answer = JOptionPane.showOptionDialog(null,
    "Would you like to save "
    + "into file?",
    "New Document",
    JOptionPane.YES_NO_CANCEL_OPTION,
    JOptionPane.QUESTION_MESSAGE,
    null,
    options,
    options[2]);

    if(answer == 0) {
      return true;
    } else if(answer == 1) {
      textArea.setText("");
    }
    return false;
  }

  public void update(String text) {
    textArea.setText(text);
    inMemoryBuffer = text;
    modified = false;
    markSaved();
  }

  public String contentTextArea() {
    return textArea.getText();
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

  public String getInMemoryBuffer() {
    return inMemoryBuffer;
  }

  public void cut() {
    textArea.cut();
  }

  public void copy() {
    textArea.copy();
  }

  public void paste() {
    textArea.paste();
  }

  public void selectAll() {
    textArea.selectAll();
  }

  public void updateTextColor(Color color) {
    if (color != null) {
      textArea.setForeground(color);
    }
  }

  public Color getCurrentTextColor() {
    return textArea.getForeground();
  }

  private void addListeners() {

    textArea.getDocument().addDocumentListener(new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) {
            onDocumentChanged();
        }
        @Override
        public void removeUpdate(DocumentEvent e) {
            onDocumentChanged();
        }
        @Override
        public void changedUpdate(DocumentEvent e) {
            onDocumentChanged();
        }
        private void onDocumentChanged() {
            updateLength();
            inMemoryBuffer = textArea.getText();
            modified = true;
            setStatus("Modified");
        }
    });

    textArea.addCaretListener(event -> {
        int caretPos = event.getDot();
        try {
            int line = textArea.getLineOfOffset(caretPos) + 1;
            int column = caretPos - textArea.getLineStartOffset(line - 1) + 1;
            setCursorPosition(line, column);
        } catch (BadLocationException ex) {
            setCursorPosition(1, 1);
        }
    });
}

  private void updateLength() {
      int length = textArea.getText().length();
      SwingUtilities.invokeLater(() ->
          lengthLabel.setText("Length: " + length + " chars")
      );
  }

  private void setStatus(String text) {
      SwingUtilities.invokeLater(() ->
          statusLabel.setText("Status: " + text)
      );
  }

  private void setCursorPosition(int line, int column) {
      SwingUtilities.invokeLater(() ->
          cursorLabel.setText("Line: " + line + ", Column: " + column)
      );
  }

  public void markSaved() {
      setStatus("Saved");
      modified = false;
  }

  private void setFileNameLabel(String name) {
    SwingUtilities.invokeLater(() ->
      fileNameLabel.setText("File: " + name)
    );
  }

  private void handleExit() {
    if (hasUnsavedChanges()) {
      File fileToSave = currentFile;
      if (fileToSave == null) {
        fileToSave = showFileDialog("Save");
      }
      if (fileToSave != null) {
        boolean ok = writeToFile(fileToSave, inMemoryBuffer);
        if (ok) {
          setCurrentFile(fileToSave);
          markSaved();
        }
      }
    }
    if (frame != null) {
      frame.dispose();
    }
    System.exit(0);
  }

  private boolean writeToFile(File file, String text) {
    java.io.PrintWriter out = null;
    try {
      out = new java.io.PrintWriter(new java.io.FileWriter(file));
      out.println(text);
      out.flush();
      return true;
    } catch (java.io.IOException ioe) {
      System.out.println(ioe);
      return false;
    } finally {
      if (out != null) {
        out.close();
      }
    }
  }

  public void requestExit() {
    handleExit();
  }
}
