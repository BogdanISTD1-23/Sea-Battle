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
  private java.awt.Color textColor;
  private String[] textLines;
  private int[] pageBreaks;
  private Image image;

  public PrintDocument(String content, Font font, Image image) {
    this(content, font, image, java.awt.Color.BLACK);
  }

  public PrintDocument(String content, Font font, Image image, java.awt.Color textColor) {
    this.content = content;
    this.font = font;
    this.image = image;
    this.textColor = textColor != null ? textColor : java.awt.Color.BLACK;
  }

  public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
    Graphics2D g2d = (Graphics2D)g;
    g2d.translate(pf.getImageableX(), pf.getImageableY());

    g.setFont(font);
    g.setColor(textColor);
    FontMetrics metrics = g.getFontMetrics(font);
    int lineHeight = metrics.getHeight();

    // Draw image if provided
    if (image != null) {
      g.drawImage(image, 150, 150, null);
    }

    int x = 50;
    int y = 50;

    if (pageBreaks == null) {
      initTextLines();
      if (textLines.length == 0) {
        textLines = new String[]{" "};
      }
      int linesPerPage = (int)((pf.getImageableHeight() - (y * 2)) / lineHeight);
      if (linesPerPage <= 0) {
        linesPerPage = 1; // Ensure at least 1 line per page
      }
      int numBreaks = (textLines.length - 1) / linesPerPage;
      if (numBreaks > 0) {
        pageBreaks = new int[numBreaks];
        for (int b = 0; b < numBreaks; b++) {
          pageBreaks[b] = (b + 1) * linesPerPage;
        }
      } else {
        pageBreaks = new int[0];
      }
    }

    // Handle single page case (no page breaks)
    if (pageBreaks.length == 0) {
      if (pageIndex > 0) {
        return Printable.NO_SUCH_PAGE;
      }
      // Print all lines on page 0
      y = 50;
      for (int line = 0; line < textLines.length; line++) {
        y += lineHeight;
        g.drawString(textLines[line], x, y);
      }
      // Draw page numbers
      g.setColor(java.awt.Color.RED);
      g.drawString("Page: 1", 150, 30);
      g.setColor(java.awt.Color.BLUE);
      g.drawString("Page Down : 1", 50, (int)(pf.getImageableHeight() - 20));
      return Printable.PAGE_EXISTS;
    }

    // Multiple pages case
    if (pageIndex > pageBreaks.length) {
      return Printable.NO_SUCH_PAGE;
    }

    int start = (pageIndex == 0) ? 0 : pageBreaks[pageIndex - 1];
    int end = (pageIndex == pageBreaks.length)
        ? textLines.length : pageBreaks[pageIndex];

    // Reset y for each page
    y = 50;
    for (int line = start; line < end; line++) {
      y += lineHeight;
      g.drawString(textLines[line], x, y);
    }

    // Draw page numbers
    g.setColor(java.awt.Color.RED);
    g.drawString("Page: " + (pageIndex + 1), 150, 30);
    g.setColor(java.awt.Color.BLUE);
    g.drawString("Page Down : " + (pageIndex + 1), 50, (int)(pf.getImageableHeight() - 20));

    return Printable.PAGE_EXISTS;
  }

  private void initTextLines() {
    if (textLines == null) {
      if (content == null || content.isEmpty()) {
        textLines = new String[]{" "};
      } else {
        textLines = content.split("\n");
        if (textLines.length == 0) {
          textLines = new String[]{" "};
        }
      }
    }
  }

}
