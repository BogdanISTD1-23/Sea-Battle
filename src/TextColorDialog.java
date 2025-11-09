import javax.swing.JTextArea;
import javax.swing.JFrame;

public class TextColorDialog {
    private JFrame parentFrame;
    private JTextArea textArea;

    public TextColorDialog(JFrame parentFrame, JTextArea textArea) {
        this.parentFrame = parentFrame;
        this.textArea = textArea;
    }

    public void showColorDialog() {
    }

    private JDialog createColorDialog() {
        JDialog dialog = new JDialog(parentFrame, "Text Color", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setResizable(false);

        colorchooser = createColorChooser();

        dialog.add(colorchooser, BorderLayout.CENTER);

        dialog.pack();
        return dialog;
    }

    private JColorChooser createColorChooser() {
        JColorChooser chooser = new JColorChooser(textArea.getForeground());
        chooser.setBorder(BorderFactory.createTitledBorder("Choose text color"));
        chooser.setPreviewPanel(new JPanel());

        AbstractColorChooserPanel[] panels = chooser.getChooserPanels();

        for (AbstractColorChooserPanel panel : panels) {
          String displayName = panel.getDisplayName();
          if (displayName.equals("HSV") ||
              displayName.equals("HSL") ||
              displayName.equals("CMYK")) {

              chooser.removeChooserPanel(panel);
          }
        }
        return chooser;
    }
}
