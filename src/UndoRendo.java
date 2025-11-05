import java.swing.event.UndoableEditEvent;
import javax.swing.event.UndoableEditListener;
import javax.swing.text.JTextComponent;
import javax.swing.undo.UndoManager;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class UndoRendo {
  private UndoRendo undoRendo;
  private JTextComponent textComponent;

  public UndoRendo(JTextComponent textComponent) {
    this.textComponent = textComponent;
    this.undoRendo = new UndoRendo();

    textComponent.getDocument().addUndoableEditListener(
      new UndoableEditListener() {
        public void undoableEditHappened(UndoableEditEvent e) {
          undoManager.addEdit(e.getEdit());
        }
      }
    );

    setupKeyBindings();
  }

  private void setupKeyBindings() {

  }
}
