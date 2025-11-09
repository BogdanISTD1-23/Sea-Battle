import javax.swing.JTextArea;
import javax.swing.JFrame;

public class TextColorDialog {
    private JFrame parentFrame;
    private JTextArea textArea;

    public TextColorDialog(JFrame parentFrame, JTextArea textArea) {
        this.parentFrame = parentFrame;
        this.textArea = textArea;
    }
}
