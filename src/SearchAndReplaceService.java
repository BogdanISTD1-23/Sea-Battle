import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.text.JTextComponent;

public class SearchAndReplaceService {

  private final JFrame parentFrame;
  private final JTextComponent textComponent;
  private final SearchEngine searchEngine;
  private final DialogBuilder dialogBuilder;

  private JDialog findDialog;
  private JDialog replaceDialog;

  public SearchAndReplaceService(JFrame parentFrame, JTextComponent textComponent) {
    this.parentFrame = parentFrame;
    this.textComponent = textComponent;
    this.searchEngine = new SearchEngine(textComponent);
    this.dialogBuilder = new DialogBuilder(parentFrame, searchEngine, textComponent);
  }

  public void showFindDialog() {
    if (findDialog == null) {
      findDialog = dialogBuilder.buildFindDialog();
    }
    findDialog.setVisible(true);
  }

  public void showReplaceDialog() {
    if (replaceDialog == null) {
      replaceDialog = dialogBuilder.buildReplaceDialog();
    }
    replaceDialog.setVisible(true);
  }

  public boolean findNext() {
    return searchEngine.findNext();
  }
}
