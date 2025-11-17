import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import javax.swing.undo.UndoManager;

public class EditorArea extends JScrollPane {
  // Supress "has no definition of serialVersionUID" warning
  private static final long serialVersionUID = 1L;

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

    setupKeyBindings(controller);

    return textPane;
  }

  private void setupKeyBindings(Controller controller) {
    InputMap inputMap = textPane.getInputMap(JComponent.WHEN_FOCUSED);
    ActionMap actionMap = textPane.getActionMap();

    KeyStroke ctrlH = KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.CTRL_MASK);

    Object oldAction = inputMap.get(ctrlH);
    if (oldAction != null) {
      inputMap.remove(ctrlH);
    }
    inputMap.put(ctrlH, "replaceAction");
    actionMap.put("replaceAction", new AbstractAction() {
      public void actionPerformed(ActionEvent e) {
        controller.actionPerformed(new ActionEvent(textPane, ActionEvent.ACTION_PERFORMED,
            ActionCommand.Replace.name()));
      }
    });
  }

  public void insertComponentToTextPane(JComponent component) {
    if (component != null) {
      textPane.insertComponent(component);
    }
  }
}
