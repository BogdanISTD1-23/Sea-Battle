import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.HashMap;

public class Controller implements ActionListener {

  private Viewer viewer;
  private SaveDocumentModel saveDocumentModel;
  private OpenDocumentModel openDocumentModel;
  private Map<ActionCommand, Action> actionsRegistry;
  private Action defaultAction;

  public Controller(Viewer viewer) {
    this.viewer = viewer;
    saveDocumentModel = new SaveDocumentModel();
    openDocumentModel = new OpenDocumentModel();

    setupActions();
  }

  private void setupActions() {
    actionsRegistry = new HashMap<>();
    
    registerAction(new NewDocumentAction(viewer, saveDocumentModel));
    registerAction(new OpenDocumentAction(viewer, openDocumentModel));
    registerAction(new SaveDocumentAction(viewer, saveDocumentModel));
    registerAction(new SaveDocumentAsAction(viewer, saveDocumentModel));
    registerAction(new CutAction(viewer));
    registerAction(new CopyAction(viewer));
    registerAction(new PasteAction(viewer));
    registerAction(new SelectAllAction(viewer));
    registerAction(new ShowFindDialogAction(viewer));
    registerAction(new ShowReplaceDialogAction(viewer));
    registerAction(new RequestExitAction(viewer));
    registerAction(new AppendTimestampAction(viewer));
    registerAction(new PrintDocumentAction(viewer));
    registerAction(new WordWrapAction(viewer));
    registerAction(new ShowTextColorDialogAction(viewer));
    registerAction(new ShowViewHelpDialogAction(viewer));
    registerAction(new ToggleStatusBarAction(viewer));

    defaultAction = new ShowUnsupportedOperationPopupAction(viewer);
  }

  private void registerAction(Action action) {
    actionsRegistry.put(action.getActionCommand(), action);
  }

  private Action getActionByCommand(ActionCommand command) {
    return actionsRegistry.getOrDefault(command, defaultAction);
  }

  public void actionPerformed(ActionEvent event) {
    ActionCommand command = ActionCommand.valueOf(event.getActionCommand());
    Action action = getActionByCommand(command);
    action.execute();
  }
}
