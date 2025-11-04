import javax.swing.JFrame;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JToolBar;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Color;
import javax.swing.KeyStroke;
import javax.swing.ImageIcon;
import java.awt.event.KeyEvent;
import java.awt.event.ActionEvent;
import javax.swing.JSeparator;

public class View {
  private JTextArea textArea;

  public View() {
    Controller controller = new Controller(this);
    createGUI(controller);
  }

  private void createGUI(Controller controller) {
    JMenuBar menuBar = createJMenuBar(controller);

    Font fontTextArea = new Font("Bernard MT Condensed", Font.PLAIN, 35);
    Color colorTextArea = Color.BLACK;

    textArea = new JTextArea("Center");
    textArea.setFont(fontTextArea);
    textArea.setForeground(colorTextArea);

    JToolBar toolBar = createToolBar(controller);
    JScrollPane scrollPane = new JScrollPane(textArea);

  JFrame frame = new JFrame("Stylepad MVC Pattern");
    frame.setSize(800, 800);
    frame.setLocation(500, 150);
    frame.setLayout(new BorderLayout());
    frame.setJMenuBar(menuBar);
    frame.add(toolBar, BorderLayout.NORTH);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.add(scrollPane, BorderLayout.CENTER);
    frame.setVisible(true);
  }

  private JMenuBar createJMenuBar(Controller controller) {
    JMenu fileMenu = createFileMenu(controller);
    JMenuBar menuBar = new JMenuBar();
    menuBar.add(fileMenu);
    return menuBar;
  }

  private JMenu createFileMenu(Controller controller) {
    JMenuItem newDocument = new JMenuItem("New");
    newDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
    newDocument.addActionListener(controller);
    newDocument.setActionCommand("NEW_DOCUMENT");

    JMenuItem openDocument = new JMenuItem("Open");
    openDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
    openDocument.addActionListener(controller);
    openDocument.setActionCommand("OPEN_DOCUMENT");

    JMenuItem saveDocument = new JMenuItem("Save");
    saveDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
    saveDocument.addActionListener(controller);
    saveDocument.setActionCommand("SAVE_DOCUMENT");

    JMenuItem saveDocumentAs = new JMenuItem("Save as");
    saveDocumentAs.addActionListener(controller);
    saveDocumentAs.setActionCommand("SAVE_DOCUMENT_AS");

    JMenuItem printDocument = new JMenuItem("Print");
    printDocument.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
    printDocument.addActionListener(controller);
    printDocument.setActionCommand("PRINT_DOCUMENT");

    JMenuItem openImage = new JMenuItem("Open Image");
    openImage.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, ActionEvent.CTRL_MASK));
    openImage.addActionListener(controller);
    openImage.setActionCommand("OPEN_IMAGE");

    JMenuItem quit = new JMenuItem("Quit");
    quit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK));
    quit.addActionListener(controller);
    quit.setActionCommand("QUIT");

    JMenu menu = new JMenu("File");
    menu.setMnemonic('F');
    menu.add(newDocument);
    menu.add(openDocument);
    menu.add(saveDocument);
    menu.add(saveDocumentAs);
    menu.add(new JSeparator());
    menu.add(printDocument);
    menu.add(new JSeparator());
    menu.add(openImage);
    menu.add(new JSeparator());
    menu.add(quit);
    return menu;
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



  public void update(String text) {
    textArea.setText(text);
  }
}
