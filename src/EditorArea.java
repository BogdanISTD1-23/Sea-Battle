import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.undo.UndoManager;

public class EditorArea extends JScrollPane {
  private JTextPane textPane;
  private UndoManager undoManager;

  public EditorArea(Controller controller, IconsLoader iconsLoader) {
    super();
    textPane = createTextPane(controller, iconsLoader);
    setViewportView(textPane);
  }

  public JTextPane getTextPane() {
    return textPane;
  }

  private JTextPane createTextPane(Controller controller, IconsLoader iconsLoader) {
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

    return textPane;
  }
}
