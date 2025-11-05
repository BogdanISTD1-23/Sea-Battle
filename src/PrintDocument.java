import java.awt.print.Printable;
import java.awt.Graphics;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Image;

public class PrintDocument implements Printable {

  private String content;
  private Font font;
  private String[] textLines;
  private int[] pageBreaks;
  private Image image;

  public PrintDocument(String content, Font font, Image image) {
    this.content = content;
    this.font = font;
    this.image = image;
  }

  public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
    g.setFont(font);
    FontMetrics metrics = g.getFontMetrics(font);
    int lineHeight = metrics.getHeight();

    g.drawImage(image, 150, 150, null);


    int x = 50;
    int y = 50;

    if (pageBreaks == null) {
      initTextLines();
      int linesPerPage = (int)((pf.getImageableHeight() - (y * 2)) / lineHeight);
      int numBreaks = (textLines.length-1)/linesPerPage;
      pageBreaks = new int[numBreaks];
      for (int b=0; b<numBreaks; b++) {
        pageBreaks[b] = (b+1)*linesPerPage;
      }
    }

    if (pageIndex > pageBreaks.length) {
      return NO_SUCH_PAGE;
    }

    Graphics2D g2d = (Graphics2D)g;
    g2d.translate(pf.getImageableX(), pf.getImageableY());
    int start = (pageIndex == 0) ? 0 : pageBreaks[pageIndex-1];
    int end   = (pageIndex == pageBreaks.length)
    ? textLines.length : pageBreaks[pageIndex];
    for (int line=start; line<end; line++) {
      y += lineHeight;
      g.drawString(textLines[line], x, y);
    }

    g.setColor(java.awt.Color.RED);
    g.drawString("Page: " + (pageIndex + 1), 150, 30);
    g.setColor(java.awt.Color.BLUE);
    g.drawString("Page Down : " + (pageIndex + 1), 50, (int)(pf.getImageableHeight() - 20));


    return PAGE_EXISTS;
  }

  private void initTextLines() {
    if (textLines == null) {
      textLines = content.split("\n");
    }
  }

}
