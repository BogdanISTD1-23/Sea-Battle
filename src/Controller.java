import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.EnumMap;

public class Controller implements ActionListener {

  private Viewer viewer;
  private SaveDocumentModel saveDocumentModel;
  private OpenDocumentModel openDocumentModel;
  private TempFileBufferModel tempFileBufferModel;
  private EnumMap<ActionCommand, Action> actionsRegistry;
  private EditorImageHandler editorImageHandler;

  public Controller(Viewer viewer) {
    this.viewer = viewer;
    saveDocumentModel = new SaveDocumentModel();
    openDocumentModel = new OpenDocumentModel();
    tempFileBufferModel = viewer.getTempFileBufferModel();
    editorImageHandler = new EditorImageHandler(viewer);
    setupActions();
  }

  private void setupActions() {
    actionsRegistry = new EnumMap<>(ActionCommand.class);

    registerAction(new NewDocumentAction(viewer, saveDocumentModel));
    registerAction(new OpenDocumentAction(viewer, openDocumentModel));
    registerAction(new SaveDocumentAction(viewer, saveDocumentModel, tempFileBufferModel));
    registerAction(new SaveDocumentAsAction(viewer, saveDocumentModel, tempFileBufferModel));
    registerAction(new CutAction(viewer));
    registerAction(new CopyAction(viewer));
    registerAction(new PasteAction(viewer));
    registerAction(new SelectAllAction(viewer));
    registerAction(new ShowFindDialogAction(viewer));
    registerAction(new ShowReplaceDialogAction(viewer));
    registerAction(new FindNextAction(viewer));
    registerAction(new RequestExitAction(viewer));
    registerAction(new AppendTimestampAction(viewer));
    registerAction(new PrintDocumentAction(viewer));
    registerAction(new ShowTextColorDialogAction(viewer));
    registerAction(new ShowViewHelpDialogAction(viewer));
    registerAction(new ToggleStatusBarAction(viewer));
    registerAction(new ShowUnsupportedOperationPopupAction(viewer));
    registerAction(new InsertImageAction(viewer, editorImageHandler));
  }

  private void registerAction(Action action) {
    actionsRegistry.put(action.getActionCommand(), action);
  }

  private Action getActionByCommand(ActionCommand command) {
    Action action = actionsRegistry.get(command);
    if (action == null) {
      return actionsRegistry.get(ActionCommand.Unsupported);
    }
    return action;
  }

  public void actionPerformed(ActionEvent event) {
    ActionCommand command = ActionCommand.valueOf(event.getActionCommand());
    Action action = getActionByCommand(command);
    action.execute();
  }
}
