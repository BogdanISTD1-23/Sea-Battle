import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.HashMap;

public class Controller implements ActionListener {

  private Viewer viewer;
  private SaveDocumentModel saveDocumentModel;
  private OpenDocumentModel openDocumentModel;
  private Map<ActionCommand, Action> commandToAction;
  private Action defaultAction;

  public Controller(Viewer viewer) {
    this.viewer = viewer;
    saveDocumentModel = new SaveDocumentModel();
    openDocumentModel = new OpenDocumentModel();
    
    setupActions();
  }

  private void setupActions() {
    commandToAction = new HashMap<>();
    Action[] actions = {
        new NewDocumentAction(viewer, saveDocumentModel),
        new OpenDocumentAction(viewer, openDocumentModel),
        new SaveDocumentAction(viewer, saveDocumentModel),
        new SaveDocumentAsAction(viewer, saveDocumentModel),
        new CutAction(viewer),
        new CopyAction(viewer),
        new PasteAction(viewer),
        new SelectAllAction(viewer),
        new ShowFindDialogAction(viewer),
        new ShowReplaceDialogAction(viewer),
        new RequestExitAction(viewer),
        new AppendTimestampAction(viewer),
        new PrintDocumentAction(viewer),
        new WordWrapAction(viewer),
        new ShowTextColorDialogAction(viewer),
        new ShowViewHelpDialogAction(viewer)
    };

    for (Action action : actions) {
      commandToAction.put(action.getActionCommand(), action);
    }

    defaultAction = new ShowUnsupportedOperationPopupAction(viewer);
  }

  private Action getActionByCommand(ActionCommand command) {
    return commandToAction.getOrDefault(command, defaultAction);
  }

  public void actionPerformed(ActionEvent event) {
    ActionCommand command = ActionCommand.valueOf(event.getActionCommand());
    Action action = getActionByCommand(command);
    action.execute();
  }
}
