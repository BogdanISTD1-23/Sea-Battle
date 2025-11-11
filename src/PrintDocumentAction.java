import java.awt.Font;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Image;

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
        job.print();
        viewer.setStatus("Printing...");
      }
    } catch (PrinterException ex) {
      viewer.showPrintError(ex.getMessage());
      viewer.setStatus("Print Error");
    }
  }
}
