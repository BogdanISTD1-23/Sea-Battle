import javax.swing.Timer;
import javax.swing.undo.CompoundEdit;
import javax.swing.undo.UndoManager;
import javax.swing.event.UndoableEditEvent;

public class UndoRedoManager extends UndoManager {
  // Supress "has no definition of serialVersionUID" warning
  private static final long serialVersionUID = 1L;

  private Timer groupTimer;
  private CompoundEdit compoundEdit;
  private final int groupDelayMs;

  public UndoRedoManager(int groupDelayMs) {
    this.groupDelayMs = groupDelayMs;
    initTimer();
  }

  public UndoRedoManager() {
    this(500);
  }

  private void initTimer() {
    groupTimer = new Timer(groupDelayMs, e -> finishGroup());
    groupTimer.setRepeats(false);
  }

  public synchronized void undoableEditHappened(UndoableEditEvent e) {
    if (compoundEdit == null) {
      compoundEdit = new CompoundEdit();
    }

    compoundEdit.addEdit(e.getEdit());
    groupTimer.restart();
  }

  private void finishGroup() {
    if (compoundEdit != null) {
      compoundEdit.end();
      super.addEdit(compoundEdit);
      compoundEdit = null;
    }
  }

  public void flushEdits() {
    if (groupTimer != null) {
      groupTimer.stop();
    }
    finishGroup();
  }

  public synchronized void undo() {
    flushEdits();
    if (canUndo()) {
      super.undo();
    }
  }

  public synchronized void redo() {
    flushEdits();
    if (canRedo()) {
      super.redo();
    }
  }

  public synchronized void discardAllEdits() {
    if (groupTimer != null) {
      groupTimer.stop();
    }
    compoundEdit = null;
    super.discardAllEdits();
  }
}