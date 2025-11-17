import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;

public class ContextMenu extends JPopupMenu {
  // Supress "has no definition of serialVersionUID" warning
  private static final long serialVersionUID = 1L;

  public ContextMenu(Controller controller, IconsLoader iconsLoader) {
    JMenuItem cut = new JMenuItem("Cut", iconsLoader.getImageIconByName("cut.png"));
    cut.addActionListener(controller);
    cut.setActionCommand(ActionCommand.Cut.name());
    add(cut);

    JMenuItem copy = new JMenuItem("Copy", iconsLoader.getImageIconByName("copy.png"));
    copy.addActionListener(controller);
    copy.setActionCommand(ActionCommand.Copy.name());
    add(copy);

    JMenuItem paste = new JMenuItem("Paste", iconsLoader.getImageIconByName("past.png"));
    paste.addActionListener(controller);
    paste.setActionCommand(ActionCommand.Paste.name());
    add(paste);

    add(new JSeparator());

    JMenuItem selectAll = new JMenuItem("Select all", iconsLoader.getImageIconByName("marker.png"));
    selectAll.addActionListener(controller);
    selectAll.setActionCommand(ActionCommand.SelectAll.name());
    add(selectAll);
  }
}
