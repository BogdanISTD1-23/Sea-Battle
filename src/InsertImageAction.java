import java.io.File;


public class InsertImageAction implements Action {

    private final Viewer viewer;
    private final EditorImageHandler editorImageHandler;


    public InsertImageAction(Viewer viewer, EditorImageHandler editorImageHandler) {
        this.viewer = viewer;
        this.editorImageHandler = editorImageHandler;
    }

    public ActionCommand getActionCommand() {
        return ActionCommand.OpenImage;
    }

    public void execute() {
        File file = viewer.selectImageFile();
        if (file == null) return;
        editorImageHandler.insertResizableImageToEditor(file);
    }
}