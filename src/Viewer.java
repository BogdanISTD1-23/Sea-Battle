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
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.undo.UndoManager;
import javax.swing.JComboBox;
import javax.swing.JCheckBoxMenuItem;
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
  private String inMemoryBuffer;
  private boolean modified = false;
  private SearchAndReplaceService searchService;

  private UndoManager undoManager;

  private FontDialog fontDialog;
  private TextColorDialog textColorDialog;
  private ViewHelpDialog viewHelpDialog;
  private SaveDocumentModel saveDocumentModel;
  private JPanel footerPanel;

  public Viewer() {
    Controller controller = new Controller(this);
    saveDocumentModel = new SaveDocumentModel();
    createGUI(controller);
    inMemoryBuffer = "";
  }

  private void createGUI(Controller controller) {
    JMenuBar menuBar = createJMenuBar(controller);
    JScrollPane editorArea = createEditorArea(controller);
    JToolBar toolBar = createToolBar(controller);

    frame = new JFrame("Stylepad MVC Pattern");

    fontDialog = new FontDialog(frame, textPane);
    textColorDialog = new TextColorDialog(frame, textPane);
    viewHelpDialog = new ViewHelpDialog(frame);
    searchService = new SearchAndReplaceService(frame, textPane);

    frame.setSize(800, 800);
    frame.setLocation(500, 150);
    frame.setJMenuBar(menuBar);
    frame.add(toolBar, BorderLayout.NORTH);
    frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    frame.add(editorArea, BorderLayout.CENTER);
    frame.add(createFooter(), BorderLayout.SOUTH);
    addListeners();
    frame.addWindowListener(new WindowAdapter() {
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
    newDocument.setActionCommand(ActionCommand.NewDocument.name());

    JMenuItem openDocument = new JMenuItem("Open ...", new ImageIcon("images/open.gif"));
    openDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
    openDocument.addActionListener(controller);
    openDocument.setActionCommand(ActionCommand.OpenDocument.name());

    JMenuItem saveDocument = new JMenuItem("Save", new ImageIcon("images/save.gif"));
    saveDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
    saveDocument.addActionListener(controller);
    saveDocument.setActionCommand(ActionCommand.SaveDocument.name());

    JMenuItem saveAsDocument = new JMenuItem("Save As ...", new ImageIcon("images/save_as.gif"));
    saveAsDocument.addActionListener(controller);
    saveAsDocument.setActionCommand(ActionCommand.SaveDocumentAs.name());

    JMenuItem printDocument = new JMenuItem("Print ...", new ImageIcon("images/print.gif"));
    printDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
    printDocument.addActionListener(controller);
    printDocument.setActionCommand(ActionCommand.PrintDocument.name());

    JMenuItem imageDocument = new JMenuItem("Open Image", new ImageIcon("images/wordSpace.gif"));
    imageDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.CTRL_MASK));
    imageDocument.addActionListener(controller);
    imageDocument.setActionCommand(ActionCommand.OpenImage.name());

    JMenuItem closeProgram = new JMenuItem("Exit");
    closeProgram.addActionListener(controller);
    closeProgram.setActionCommand(ActionCommand.Exit.name());

    JMenuItem testDocument = new JMenuItem("Test Document", new ImageIcon("images/duke_test.png"));
    testDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.CTRL_MASK));
    testDocument.addActionListener(controller);
    testDocument.setActionCommand(ActionCommand.TestDocument.name());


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
    undoJMenuItem.setActionCommand(ActionCommand.Undo.name());

    JMenuItem redoJMenuItem = new JMenuItem("Redo", new ImageIcon("images/redo.gif"));
    redoJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, ActionEvent.CTRL_MASK));
    redoJMenuItem.addActionListener((event) -> redo());
    redoJMenuItem.setActionCommand(ActionCommand.Redo.name());

    JMenuItem cutJMenuItem = new JMenuItem("Cut", new ImageIcon("images/cut.gif"));
    cutJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
    cutJMenuItem.addActionListener(controller);
    cutJMenuItem.setActionCommand(ActionCommand.Cut.name());

    JMenuItem copyJMenuItem = new JMenuItem("Copy", new ImageIcon("images/copy.gif"));
    copyJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
    copyJMenuItem.addActionListener(controller);
    copyJMenuItem.setActionCommand(ActionCommand.Copy.name());

    JMenuItem pasteJMenuItem = new JMenuItem("Paste", new ImageIcon("images/past.gif"));
    pasteJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
    pasteJMenuItem.addActionListener(controller);
    pasteJMenuItem.setActionCommand(ActionCommand.Paste.name());

    JMenuItem deleteJMenuItem = new JMenuItem("Clear", new ImageIcon("images/delit.gif"));
    deleteJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.CTRL_MASK));
    deleteJMenuItem.addActionListener(controller);
    deleteJMenuItem.setActionCommand(ActionCommand.Clear.name());

    JMenuItem findJMenuItem = new JMenuItem("Find", new ImageIcon("images/find.gif"));
    findJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
    findJMenuItem.addActionListener(controller);
    findJMenuItem.setActionCommand(ActionCommand.Find.name());

    JMenuItem findMoreJMenuItem = new JMenuItem("Find more...");
    findMoreJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0));
    findMoreJMenuItem.addActionListener(controller);
    findMoreJMenuItem.setActionCommand(ActionCommand.FindMore.name());

    JMenuItem replaceJMenuItem = new JMenuItem("Replace...", new ImageIcon("images/find.gif"));
    replaceJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.CTRL_MASK));
    replaceJMenuItem.addActionListener(controller);
    replaceJMenuItem.setActionCommand(ActionCommand.Replace.name());

    JMenuItem goJMenuItem = new JMenuItem("Go", new ImageIcon("images/go.gif"));
    goJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, ActionEvent.CTRL_MASK));
    goJMenuItem.addActionListener(controller);
    goJMenuItem.setActionCommand(ActionCommand.Go.name());

    JMenuItem markerAllJMenuItem = new JMenuItem("Select all", new ImageIcon("images/marker.gif"));
    markerAllJMenuItem.setAccelerator(KeyStroke.getKeyStroke(65, ActionEvent.CTRL_MASK));
    markerAllJMenuItem.addActionListener(controller);
    markerAllJMenuItem.setActionCommand(ActionCommand.SelectAll.name());

    JMenuItem timeJMenuItem = new JMenuItem("Time and date", new ImageIcon("images/time.gif"));
    timeJMenuItem.setAccelerator(KeyStroke.getKeyStroke(116, 0));
    timeJMenuItem.addActionListener(controller);
    timeJMenuItem.setActionCommand(ActionCommand.Timestamp.name());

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
    editMenu.add(replaceJMenuItem);
    editMenu.add(goJMenuItem);
    editMenu.add(new JSeparator());
    editMenu.add(markerAllJMenuItem);
    editMenu.add(timeJMenuItem);

    return editMenu;
  }

  private JMenu createFormatMenu(Controller controller) {
    JMenuItem fontJMenuItem = new JMenuItem("Font", new ImageIcon("images/font.gif"));
    fontJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    fontJMenuItem.addActionListener(event -> fontDialog.showFontDialog());
    fontJMenuItem.setActionCommand(ActionCommand.Font.name());

    JMenuItem textColorJMenuItem = new JMenuItem("Text Color", new ImageIcon("images/color.gif"));
    textColorJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    textColorJMenuItem.addActionListener(controller);
    textColorJMenuItem.setActionCommand(ActionCommand.TextColor.name());

    JMenu align = new JMenu("Align");
    JMenuItem alignLeft = new JMenuItem("Left");
    alignLeft.addActionListener(event -> alignText(StyleConstants.ALIGN_LEFT));

    JMenuItem alignCenter = new JMenuItem("Center");
    alignCenter.addActionListener(event -> alignText(StyleConstants.ALIGN_CENTER));

    JMenuItem alignRight = new JMenuItem("Right");
    alignRight.addActionListener(event -> alignText(StyleConstants.ALIGN_RIGHT));

    align.add(alignLeft);
    align.add(alignCenter);
    align.add(alignRight);

    JCheckBoxMenuItem wrapItem = new JCheckBoxMenuItem("Word Wrap");
    wrapItem.setSelected(true);
    wrapItem.addActionListener(controller);
    wrapItem.setActionCommand(ActionCommand.WordWrap.name());

    JMenu formatMenu = new JMenu("Format");
    formatMenu.setMnemonic('F');
    formatMenu.add(fontJMenuItem);
    formatMenu.add(textColorJMenuItem);
    formatMenu.add(align);
    formatMenu.add(new JSeparator());
    formatMenu.add(wrapItem);

    return formatMenu;
  }

  private JMenu createViewMenu(Controller controller) {
    JMenuItem viewJMenuItem = new JMenuItem("Status Bar", new ImageIcon("images/status_bar.gif"));
    viewJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    viewJMenuItem.addActionListener(controller);
    viewJMenuItem.setActionCommand(ActionCommand.StatusBar.name());

    JMenu colorSubMenu = new JMenu("Color");

    JMenuItem lightColor = new JMenuItem("Light");
    lightColor.addActionListener(e -> {
      textPane.setBackground(Color.WHITE);
      textPane.setForeground(Color.BLACK);
    });

    JMenuItem darkColor = new JMenuItem("Dark");
    darkColor.addActionListener(e -> {
      textPane.setBackground(Color.DARK_GRAY);
      textPane.setForeground(Color.WHITE);
    });

    JMenuItem blueColor = new JMenuItem("Blue");
    blueColor.addActionListener(e -> {
      textPane.setBackground(Color.BLUE);
      textPane.setForeground(Color.WHITE);
    });

    JMenuItem redColor = new JMenuItem("Red");
    redColor.addActionListener(e -> {
      textPane.setBackground(Color.RED);
      textPane.setForeground(Color.WHITE);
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
    JMenuItem viewHelpJMenuItem = new JMenuItem("View Help", new ImageIcon("images/help.gif"));
    viewHelpJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    viewHelpJMenuItem.addActionListener(controller);
    viewHelpJMenuItem.setActionCommand(ActionCommand.ViewHelp.name());

    JMenuItem aboutJMenuItem = new JMenuItem("About", new ImageIcon("images/about.gif"));
    aboutJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    aboutJMenuItem.addActionListener(controller);
    aboutJMenuItem.setActionCommand(ActionCommand.About.name());
    aboutJMenuItem.addActionListener(e -> JOptionPane.showMessageDialog(
                                       frame,
                                       "Stylepad MVC Pattern\nVersion 1.0\nA lightweight text editor demonstrating the MVC pattern.",
                                       "About",
                                       JOptionPane.INFORMATION_MESSAGE
                                     ));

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
    cut.setActionCommand(ActionCommand.Cut.name());
    popup.add(cut);

    JMenuItem copy = new JMenuItem("Copy", new ImageIcon("images/copy.gif"));
    copy.addActionListener(controller);
    copy.setActionCommand(ActionCommand.Copy.name());
    popup.add(copy);

    JMenuItem paste = new JMenuItem("Paste", new ImageIcon("images/past.gif"));
    paste.addActionListener(controller);
    paste.setActionCommand(ActionCommand.Paste.name());
    popup.add(paste);

    popup.add(new JSeparator());

    JMenuItem selectAll = new JMenuItem("Select all", new ImageIcon("images/marker.gif"));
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

    String[] zoomOptions = {"25%", "50%", "75%", "100%", "125%", "150%", "200%"};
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


    JButton newButton = new JButton(new ImageIcon("images/new.gif"));
    newButton.setToolTipText("New Document");
    newButton.setActionCommand(ActionCommand.NewDocument.name());
    newButton.addActionListener(controller);
    toolBar.add(newButton);


    JButton openButton = new JButton(new ImageIcon("images/open.gif"));
    openButton.setToolTipText("Open File");
    openButton.setActionCommand(ActionCommand.OpenDocument.name());
    openButton.addActionListener(controller);
    toolBar.add(openButton);


    JButton saveButton = new JButton(new ImageIcon("images/save.gif"));
    saveButton.setToolTipText("Save File");
    saveButton.setActionCommand(ActionCommand.SaveDocument.name());
    saveButton.addActionListener(controller);
    toolBar.add(saveButton);


    JButton printButton = new JButton(new ImageIcon("images/print.gif"));
    printButton.setToolTipText("Print Document");
    printButton.setActionCommand(ActionCommand.PrintDocument.name());
    printButton.addActionListener(controller);
    toolBar.add(printButton);


    toolBar.addSeparator();


    JButton cutButton = new JButton(new ImageIcon("images/cut.gif"));
    cutButton.setToolTipText("Cut");
    cutButton.setActionCommand(ActionCommand.Cut.name());
    cutButton.addActionListener(controller);
    toolBar.add(cutButton);


    JButton copyButton = new JButton(new ImageIcon("images/copy.gif"));
    copyButton.setToolTipText("Copy");
    copyButton.setActionCommand(ActionCommand.Copy.name());
    copyButton.addActionListener(controller);
    toolBar.add(copyButton);


    JButton pasteButton = new JButton(new ImageIcon("images/past.gif"));
    pasteButton.setToolTipText("Paste");
    pasteButton.setActionCommand(ActionCommand.Paste.name());
    pasteButton.addActionListener(controller);
    toolBar.add(pasteButton);

    return toolBar;
  }

  public JScrollPane createEditorArea(Controller controller) {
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

  public void setWordWrap(boolean enabled) {
    // This method is kept for compatibility but JTextPane wraps text by default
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

    if (answer == 0) {
      return true;
    } else if (answer == 1) {
      textPane.setText("");
    }
    return false;
  }

  public void update(String text) {
    textPane.setText(text);
    inMemoryBuffer = text;
    modified = false;
    markSaved();
  }

  public void update(Document document) {
    if (document != null) {
      try {
        int length = document.getLength();
        String text = document.getText(0, length);
        textPane.setText(text);
        inMemoryBuffer = text;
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
    inMemoryBuffer = "";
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

  public String getInMemoryBuffer() {
    return inMemoryBuffer;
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

  private void alignText(int alignment) {
    SimpleAttributeSet attrs = new SimpleAttributeSet();
    javax.swing.text.StyleConstants.setAlignment(attrs, alignment);
    textPane.getStyledDocument().setParagraphAttributes(
        textPane.getSelectionStart(),
        textPane.getSelectionEnd() - textPane.getSelectionStart(),
        attrs,
        false
    );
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

  public void updateTextColor(Color color) {
    if (color != null) {
      textPane.setForeground(color);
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
        inMemoryBuffer = textPane.getText();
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
        } catch (NumberFormatException ignored) {}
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
    if (newSize < 8) newSize = 8;
    if (newSize > 200) newSize = 200;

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
    SwingUtilities.invokeLater(() ->
                               lengthLabel.setText("Length: " + length + " chars")
                              );
  }

  public void setStatus(String text) {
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
      if (!hasUnsavedChanges()) {
          exitApp();
      } else {
          int option = JOptionPane.showConfirmDialog(frame,
              "Do you want to save changes before exiting?",
              "Exit Confirmation",
              JOptionPane.YES_NO_CANCEL_OPTION,
              JOptionPane.QUESTION_MESSAGE
          );

          if (option == JOptionPane.CANCEL_OPTION) return;
          else if (option == JOptionPane.YES_OPTION) {
              File fileToSave = currentFile;
              if (fileToSave == null) fileToSave = showFileDialog("Save");
              if (fileToSave != null) {
                  Document contentDocument = contentTextPane();
                  boolean ok = contentDocument != null && saveDocumentModel.saveToFile(fileToSave, contentDocument);
                  if (!ok) ok = writeToFile(fileToSave, inMemoryBuffer);
                  if (ok) {
                      setCurrentFile(fileToSave);
                      markSaved();
                      exitApp();
                  }
              }
          } else if (option == JOptionPane.NO_OPTION) {
              exitApp();
          }
      }
  }

  private void exitApp() {
      if (frame != null) frame.dispose();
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
