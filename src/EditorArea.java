import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;
import javax.swing.undo.UndoManager;
import javax.swing.JComponent;

public class EditorArea extends JScrollPane {
  private JTextPane textPane;

  public EditorArea(Controller controller, IconsLoader iconsLoader, UndoManager undoManager) {
    super();
    textPane = createTextPane(controller, iconsLoader, undoManager);
    setViewportView(textPane);
    setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(5, 10, 5, 10),
                BorderFactory.createLineBorder(Color.BLACK, 2, true)));
  }

  public JTextPane getTextPane() {
    return textPane;
  }

  private JTextPane createTextPane(Controller controller, IconsLoader iconsLoader, UndoManager undoManager) {
    String text = "Create your document here...";
    Font fontTextArea = new Font("Arial", Font.PLAIN, 22);
    Color colorTextArea = Color.BLACK;

    textPane = new JTextPane();
    textPane.setText(text);
    textPane.setFont(fontTextArea);
    textPane.setForeground(colorTextArea);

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


  public void insertComponentToTextPane(JComponent component) {
    if (component != null) {
      textPane.insertComponent(component);
    }
  }
}
