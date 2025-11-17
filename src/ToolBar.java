import javax.swing.JButton;
import javax.swing.JToolBar;

public class ToolBar extends JToolBar {
  // Supress "has no definition of serialVersionUID" warning
  private static final long serialVersionUID = 1L;

  public ToolBar(Controller controller, IconsLoader iconsLoader) {
    JButton newButton = new JButton(iconsLoader.getImageIconByName("new.png"));
    newButton.setToolTipText("New Document");
    newButton.setActionCommand(ActionCommand.NewDocument.name());
    newButton.addActionListener(controller);
    add(newButton);

    JButton openButton = new JButton(iconsLoader.getImageIconByName("open.png"));
    openButton.setToolTipText("Open File");
    openButton.setActionCommand(ActionCommand.OpenDocument.name());
    openButton.addActionListener(controller);
    add(openButton);

    JButton saveButton = new JButton(iconsLoader.getImageIconByName("save.png"));
    saveButton.setToolTipText("Save File");
    saveButton.setActionCommand(ActionCommand.SaveDocument.name());
    saveButton.addActionListener(controller);
    add(saveButton);

    JButton printButton = new JButton(iconsLoader.getImageIconByName("print.png"));
    printButton.setToolTipText("Print Document");
    printButton.setActionCommand(ActionCommand.PrintDocument.name());
    printButton.addActionListener(controller);
    add(printButton);

    addSeparator();

    JButton cutButton = new JButton(iconsLoader.getImageIconByName("cut.png"));
    cutButton.setToolTipText("Cut");
    cutButton.setActionCommand(ActionCommand.Cut.name());
    cutButton.addActionListener(controller);
    add(cutButton);

    JButton copyButton = new JButton(iconsLoader.getImageIconByName("copy.png"));
    copyButton.setToolTipText("Copy");
    copyButton.setActionCommand(ActionCommand.Copy.name());
    copyButton.addActionListener(controller);
    add(copyButton);

    JButton pasteButton = new JButton(iconsLoader.getImageIconByName("past.png"));
    pasteButton.setToolTipText("Paste");
    pasteButton.setActionCommand(ActionCommand.Paste.name());
    pasteButton.addActionListener(controller);
    add(pasteButton);
  }
}
