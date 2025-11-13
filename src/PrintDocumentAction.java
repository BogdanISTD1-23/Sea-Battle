import java.awt.Font;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.Color;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

public class PrintDocumentAction implements Action {
  private Viewer viewer;

  public PrintDocumentAction(Viewer viewer) {
    this.viewer = viewer;
  }

  public ActionCommand getActionCommand() {
    return ActionCommand.PrintDocument;
  }

  public void execute() {
    try {
      String content = viewer.contentTextArea();
      Font font = viewer.getCurrentFont();
      Color textColor = viewer.getCurrentTextColor();
      Image image = null;
      PrintDocument printDoc = new PrintDocument(content, font, image, textColor);
      PrinterJob job = PrinterJob.getPrinterJob();
      job.setPrintable(printDoc);
      boolean doPrint = job.printDialog();
      if (doPrint) {
        viewer.setStatus(FooterStatus.PrintStarted);
        try {
          job.print();
          // Show success notification with Duke icon in EDT
          javax.swing.SwingUtilities.invokeLater(() -> {
            showPrintSuccessNotification();
            viewer.setStatus(FooterStatus.Printed);
          });
        } catch (PrinterException printEx) {
          javax.swing.SwingUtilities.invokeLater(() -> {
            viewer.showPrintError(printEx.getMessage());
            viewer.setStatus(FooterStatus.PrintFailed);
          });
        }
      }
    } catch (Exception ex) {
      viewer.showPrintError(ex.getMessage());
      viewer.setStatus(FooterStatus.PrintFailed);
    }
  }

  private void showPrintSuccessNotification() {
    ImageIcon dukeIcon = null;

    // Try to load icon using IconsLoader first (more reliable)
    try {
      IconsLoader iconsLoader = new IconsLoader();
      dukeIcon = iconsLoader.getImageIconByName("duke_printer.png");
      if (dukeIcon == null || dukeIcon.getIconWidth() <= 0) {
        dukeIcon = iconsLoader.getImageIconByName("duke.png");
      }
    } catch (Exception e) {
      System.out.println("Icon not found");
    }

    if (dukeIcon == null || dukeIcon.getIconWidth() <= 0) {
      try {
        dukeIcon = new ImageIcon("images/duke_printer.png");
        if (dukeIcon.getIconWidth() <= 0) {
          dukeIcon = new ImageIcon("images/duke.png");
        }
      } catch (Exception e) {
        dukeIcon = null;
      }
    }

    // Show notification with or without icon
    JOptionPane.showMessageDialog(
        null,
        "Document printed successfully!",
        "Print Success",
        JOptionPane.INFORMATION_MESSAGE,
        dukeIcon
    );
  }
}
