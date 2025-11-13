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
      textLines = wrapTextLines(g, pf.getImageableWidth());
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
        pageBreaks = new int[0];
      }
    }

    if (pageBreaks.length == 0) {
      if (pageIndex > 0) {
        return Printable.NO_SUCH_PAGE;
      }
      y = 50;
      for (int line = 0; line < textLines.length; line++) {
        y += lineHeight;
        g.drawString(textLines[line], x, y);
      }
    }

    if (pageIndex > pageBreaks.length) {
      return Printable.NO_SUCH_PAGE;
    }

    int start = (pageIndex == 0) ? 0 : pageBreaks[pageIndex - 1];
    int end = (pageIndex == pageBreaks.length)
        ? textLines.length : pageBreaks[pageIndex];

    y = 50;
    for (int line = start; line < end; line++) {
      y += lineHeight;
      g.drawString(textLines[line], x, y);
    }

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

  private String[] wrapTextLines(Graphics g, double pageWidth) {
    if (textLines == null) {
      initTextLines();
    }

    java.util.List<String> wrappedLines = new java.util.ArrayList<>();
    FontMetrics metrics = g.getFontMetrics(font);
    int maxWidth = (int)pageWidth - 100;

    if (maxWidth <= 0) {
      maxWidth = 100;
    }

    for (String line : textLines) {
      if (line == null || line.isEmpty()) {
        wrappedLines.add(" ");
        continue;
      }

      int lineWidth = metrics.stringWidth(line);
      if (lineWidth <= maxWidth) {
        wrappedLines.add(line);
      } else {
        String remaining = line;
        while (remaining != null && remaining.length() > 0) {
          int charsThatFit = 0;
          String currentLine = "";

          int low = 0;
          int high = remaining.length();
          while (low < high) {
            int mid = (low + high + 1) / 2;
            String testLine = remaining.substring(0, mid);
            int testWidth = metrics.stringWidth(testLine);
            if (testWidth <= maxWidth) {
              charsThatFit = mid;
              currentLine = testLine;
              low = mid;
            } else {
              high = mid - 1;
            }
          }

          if (charsThatFit == 0) {
            charsThatFit = 1;
            currentLine = remaining.substring(0, 1);
          }

          if (charsThatFit < remaining.length()) {
            int lastSpace = currentLine.lastIndexOf(' ');
            if (lastSpace > 0 && lastSpace >= charsThatFit * 0.6) {
              charsThatFit = lastSpace + 1;
              currentLine = remaining.substring(0, charsThatFit);
            }
          }

          wrappedLines.add(currentLine.trim());
          if (charsThatFit >= remaining.length()) {
            break;
          }
          remaining = remaining.substring(charsThatFit).trim();
        }
      }
    }

    return wrappedLines.toArray(new String[0]);
  }

}
