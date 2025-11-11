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
        linesPerPage = 1;
      }

      int numBreaks = (textLines.length - 1) / linesPerPage;
      if (numBreaks > 0) {
        pageBreaks = new int[numBreaks];
        for (int b = 0; b < numBreaks; b++) {
          pageBreaks[b] = (b + 1) * linesPerPage;
        }
      } else {
        pageBreaks = new int[0]; // No page breaks needed (single page document)
      }
    }

    // CASE 1: Single page document (all content fits on one page)
    if (pageBreaks.length == 0) {
      // If Java asks for page 1, 2, etc., tell it there are no more pages
      if (pageIndex > 0) {
        return Printable.NO_SUCH_PAGE; // Signal: "This page doesn't exist"
      }
      // Draw all lines on page 0
      y = 50; // Start 50 pixels from top
      for (int line = 0; line < textLines.length; line++) {
        y += lineHeight; // Move down one line
        g.drawString(textLines[line], x, y); // Draw the text
      }
      // Draw page numbers at top and bottom
      g.setColor(java.awt.Color.RED);
      g.drawString("Page: 1", 150, 30);
      g.setColor(java.awt.Color.BLUE);
      g.drawString("Page Down : 1", 50, (int)(pf.getImageableHeight() - 20));
      return Printable.PAGE_EXISTS; // Signal: "Page drawn, ask for next"
    }

    // CASE 2: Multiple pages document
    // Check if requested page is beyond the last page
    if (pageIndex > pageBreaks.length) {
      return Printable.NO_SUCH_PAGE; // Signal: "No more pages"
    }

    // Calculate which lines belong to THIS page
    // Example: 50 lines total, 20 per page, pageIndex = 1
    //   start = pageBreaks[0] = 20 (page 1 starts at line 20)
    //   end = pageBreaks[1] = 40 (page 1 ends at line 40)
    int start = (pageIndex == 0) ? 0 : pageBreaks[pageIndex - 1];
    int end = (pageIndex == pageBreaks.length)
        ? textLines.length : pageBreaks[pageIndex];

    // Draw only the lines that belong to this page
    y = 50; // Reset y position for each page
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
