import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JSeparator;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.undo.UndoManager;

public class MenuBar extends JMenuBar {
  // Supress "has no definition of serialVersionUID" warning
  private static final long serialVersionUID = 1L;

  private IconsLoader iconsLoader;
  private UndoManager undoManager;
  private JTextPane textPane;
  private FontDialog fontDialog;

  public MenuBar(Controller controller, IconsLoader iconsLoader, UndoManager undoManager, JTextPane textPane, FontDialog fontDialog) {
    this.iconsLoader = iconsLoader;
    this.undoManager = undoManager;
    this.textPane = textPane;
    this.fontDialog = fontDialog;

    JMenu fileMenu = createFileMenu(controller);
    JMenu editMenu = createEditMenu(controller);
    JMenu formatMenu = createFormatMenu(controller);
    JMenu viewMenu = createViewMenu(controller);
    JMenu helpMenu = createHelpMenu(controller);

    add(fileMenu);
    add(editMenu);
    add(formatMenu);
    add(viewMenu);
    add(helpMenu);

    setBorder(new EmptyBorder(0, 6, 0, 6));
  }

  public void undo() {
    if (undoManager.canUndo()) {
      undoManager.undo();
    }
  }

  public void redo() {
    if (undoManager.canRedo()) {
      undoManager.redo();
    }
  }

  private JMenu createFileMenu(Controller controller) {
    JMenuItem newDocument = new JMenuItem("New", iconsLoader.getImageIconByName("new.png"));
    newDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
    newDocument.addActionListener(controller);
    newDocument.setActionCommand(ActionCommand.NewDocument.name());

    JMenuItem openDocument = new JMenuItem("Open ...", iconsLoader.getImageIconByName("open.png"));
    openDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
    openDocument.addActionListener(controller);
    openDocument.setActionCommand(ActionCommand.OpenDocument.name());

    JMenuItem saveDocument = new JMenuItem("Save", iconsLoader.getImageIconByName("save.png"));
    saveDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
    saveDocument.addActionListener(controller);
    saveDocument.setActionCommand(ActionCommand.SaveDocument.name());

    JMenuItem saveAsDocument = new JMenuItem("Save As ...", iconsLoader.getImageIconByName("save_as.png"));
    saveAsDocument.addActionListener(controller);
    saveAsDocument.setActionCommand(ActionCommand.SaveDocumentAs.name());

    JMenuItem printDocument = new JMenuItem("Print ...", iconsLoader.getImageIconByName("print.png"));
    printDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
    printDocument.addActionListener(controller);
    printDocument.setActionCommand(ActionCommand.PrintDocument.name());

    JMenuItem imageDocument = new JMenuItem("Open Image", iconsLoader.getImageIconByName("wordSpace.png"));
    imageDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.CTRL_MASK));
    imageDocument.addActionListener(controller);
    imageDocument.setActionCommand(ActionCommand.OpenImage.name());

    JMenuItem closeProgram = new JMenuItem("Exit", iconsLoader.getImageIconByName("exit.png"));
    closeProgram.addActionListener(controller);
    closeProgram.setActionCommand(ActionCommand.Exit.name());

    JMenuItem testDocument = new JMenuItem("Test Document", iconsLoader.getImageIconByName("duke_test.png"));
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
    JMenuItem undoJMenuItem = new JMenuItem("Undo", iconsLoader.getImageIconByName("undo.png"));
    undoJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
    undoJMenuItem.addActionListener((event) -> undo());
    undoJMenuItem.setActionCommand(ActionCommand.Undo.name());

    JMenuItem redoJMenuItem = new JMenuItem("Redo", iconsLoader.getImageIconByName("redo.png"));
    redoJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    redoJMenuItem.addActionListener((event) -> redo());
    redoJMenuItem.setActionCommand(ActionCommand.Redo.name());

    JMenuItem cutJMenuItem = new JMenuItem("Cut", iconsLoader.getImageIconByName("cut.png"));
    cutJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
    cutJMenuItem.addActionListener(controller);
    cutJMenuItem.setActionCommand(ActionCommand.Cut.name());

    JMenuItem copyJMenuItem = new JMenuItem("Copy", iconsLoader.getImageIconByName("copy.png"));
    copyJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
    copyJMenuItem.addActionListener(controller);
    copyJMenuItem.setActionCommand(ActionCommand.Copy.name());

    JMenuItem pasteJMenuItem = new JMenuItem("Paste", iconsLoader.getImageIconByName("past.png"));
    pasteJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
    pasteJMenuItem.addActionListener(controller);
    pasteJMenuItem.setActionCommand(ActionCommand.Paste.name());

    JMenuItem deleteJMenuItem = new JMenuItem("Clear", iconsLoader.getImageIconByName("delit.png"));
    deleteJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.CTRL_MASK));
    deleteJMenuItem.addActionListener(controller);
    deleteJMenuItem.setActionCommand(ActionCommand.Clear.name());

    JMenuItem findJMenuItem = new JMenuItem("Find", iconsLoader.getImageIconByName("find.png"));
    findJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
    findJMenuItem.addActionListener(controller);
    findJMenuItem.setActionCommand(ActionCommand.Find.name());

    JMenuItem findMoreJMenuItem = new JMenuItem("Find more...", iconsLoader.getImageIconByName("findeMore.png"));
    findMoreJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0));
    findMoreJMenuItem.addActionListener(controller);
    findMoreJMenuItem.setActionCommand(ActionCommand.FindMore.name());

    JMenuItem replaceJMenuItem = new JMenuItem("Replace...", iconsLoader.getImageIconByName("find.png"));
    replaceJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.CTRL_MASK));
    replaceJMenuItem.addActionListener(controller);
    replaceJMenuItem.setActionCommand(ActionCommand.Replace.name());

    JMenuItem goJMenuItem = new JMenuItem("Go", iconsLoader.getImageIconByName("go.png"));
    goJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_G, ActionEvent.CTRL_MASK));
    goJMenuItem.addActionListener(controller);
    goJMenuItem.setActionCommand(ActionCommand.Go.name());

    JMenuItem markerAllJMenuItem = new JMenuItem("Select all", iconsLoader.getImageIconByName("marker.png"));
    markerAllJMenuItem.setAccelerator(KeyStroke.getKeyStroke(65, ActionEvent.CTRL_MASK));
    markerAllJMenuItem.addActionListener(controller);
    markerAllJMenuItem.setActionCommand(ActionCommand.SelectAll.name());

    JMenuItem timeJMenuItem = new JMenuItem("Time and date", iconsLoader.getImageIconByName("time.png"));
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
  private void alignText(int alignment) {
    SimpleAttributeSet attrs = new SimpleAttributeSet();
    javax.swing.text.StyleConstants.setAlignment(attrs, alignment);
    textPane.getStyledDocument().setParagraphAttributes(
        textPane.getSelectionStart(),
        textPane.getSelectionEnd() - textPane.getSelectionStart(),
        attrs,
        false);
  }

  private JMenu createFormatMenu(Controller controller) {
    JMenuItem fontJMenuItem = new JMenuItem("Font", iconsLoader.getImageIconByName("font.png"));
    fontJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    fontJMenuItem.addActionListener(event -> fontDialog.showFontDialog());
    fontJMenuItem.setActionCommand(ActionCommand.Font.name());

    JMenuItem textColorJMenuItem = new JMenuItem("Text Color", iconsLoader.getImageIconByName("color.png"));
    textColorJMenuItem
        .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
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

    JMenu formatMenu = new JMenu("Format");
    formatMenu.setMnemonic('F');
    formatMenu.add(fontJMenuItem);
    formatMenu.add(textColorJMenuItem);
    formatMenu.add(align);

    return formatMenu;
  }

  private JMenu createViewMenu(Controller controller) {
    JMenuItem viewJMenuItem = new JMenuItem("Status Bar", iconsLoader.getImageIconByName("status_bar.png"));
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
    JMenuItem viewHelpJMenuItem = new JMenuItem("View Help", iconsLoader.getImageIconByName("help.png"));
    viewHelpJMenuItem
        .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    viewHelpJMenuItem.addActionListener(controller);
    viewHelpJMenuItem.setActionCommand(ActionCommand.ViewHelp.name());

    JMenuItem aboutJMenuItem = new JMenuItem("About", iconsLoader.getImageIconByName("about.png"));
    aboutJMenuItem
        .setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
    aboutJMenuItem.addActionListener(e -> JOptionPane.showMessageDialog(
        null,
        "Stylepad MVC Pattern\nVersion 1.0\nA lightweight text editor demonstrating the MVC pattern.",
        "About",
        JOptionPane.INFORMATION_MESSAGE));

    JMenu helpMenu = new JMenu("Help");
    helpMenu.setMnemonic('H');
    helpMenu.add(viewHelpJMenuItem);
    helpMenu.add(aboutJMenuItem);

    return helpMenu;
  }

}
