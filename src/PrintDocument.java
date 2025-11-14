import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.text.StyleConstants;

public class PrintDocument implements Printable {

  private List<DocumentElement> elements;
  private Font font;
  private Color textColor;
  private List<PrintItem> printItems;
  private int[] pageBreaks;

  public PrintDocument(String content, Font font, Image image) {
    this(content, font, image != null ? Arrays.asList(image) : null, Color.BLACK);
  }

  public PrintDocument(String content, Font font, Image image, Color textColor) {
    this(content, font, image != null ? Arrays.asList(image) : null, textColor);
  }

  public PrintDocument(String content, Font font, List<Image> images, Color textColor) {
    List<DocumentElement> docElements = new ArrayList<>();
    if (content != null && !content.isEmpty()) {
      docElements.add(DocumentElement.createText(content, 0));
    }
    if (images != null) {
      for (int i = 0; i < images.size(); i++) {
        docElements.add(DocumentElement.createImage(images.get(i), content != null ? content.length() + i : i));
      }
    }
    this.elements = docElements;
    this.font = font;
    this.textColor = textColor != null ? textColor : Color.BLACK;
  }

  public PrintDocument(List<DocumentElement> elements, Font font, Color textColor) {
    this.elements = elements != null ? elements : new ArrayList<>();
    this.font = font;
    this.textColor = textColor != null ? textColor : Color.BLACK;
  }

  private static class PrintItem {
    DocumentElement.Type type;
    String text;
    Image image;
    float alignment; // Text alignment
  }


  public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
    Graphics2D g2d = (Graphics2D)g;

    g2d.translate(pf.getImageableX(), pf.getImageableY());

    g.setFont(font);
    g.setColor(textColor);

    FontMetrics metrics = g.getFontMetrics(font);
    int lineHeight = metrics.getHeight();

    if (printItems == null) {
      buildPrintItems(g, pf);
    }

    if (printItems == null || printItems.isEmpty()) {
      return Printable.NO_SUCH_PAGE;
    }

    double pageWidth = pf.getImageableWidth();
    double pageHeight = pf.getImageableHeight();
    int x = 50;
    int y = 50;
    int imageSpacing = 20;

    if (pageBreaks == null) {
      calculatePageBreaks(g, pf, pageHeight, lineHeight);
    }

    int startItem = 0;
    int endItem = printItems.size();

    if (pageBreaks.length > 0) {
      if (pageIndex > pageBreaks.length) {
        return Printable.NO_SUCH_PAGE;
      }
      startItem = (pageIndex == 0) ? 0 : pageBreaks[pageIndex - 1];
      endItem = (pageIndex == pageBreaks.length) ? printItems.size() : pageBreaks[pageIndex];
    } else {
      if (pageIndex > 0) {
        return Printable.NO_SUCH_PAGE;
      }
    }

    for (int i = startItem; i < endItem; i++) {
      PrintItem item = printItems.get(i);
      
      if (item.type == DocumentElement.Type.TEXT) {
        if (y + lineHeight > pageHeight - 50) {
          break; 
        }
        y += lineHeight;
        
        int textX = x;
        int textWidth = metrics.stringWidth(item.text);
        
        float align = item.alignment;
        if (Math.abs(align - StyleConstants.ALIGN_CENTER) < 0.001f) {
          textX = (int)((pageWidth - textWidth) / 2);
        } else if (Math.abs(align - StyleConstants.ALIGN_RIGHT) < 0.001f) {
          textX = (int)(pageWidth - textWidth - 50);
        } else {
          textX = x;
        }
        
        g.drawString(item.text, textX, y);
      } else if (item.type == DocumentElement.Type.IMAGE && item.image != null) {
        int imgWidth = item.image.getWidth(null);
        int imgHeight = item.image.getHeight(null);
        
        if (imgWidth <= 0 || imgHeight <= 0) {
          continue;
        }
        
        double scaleX = (pageWidth - 100) / (double)imgWidth;
        double scaleY = (pageHeight - 200) / (double)imgHeight;
        double scale = Math.min(scaleX, scaleY);
        scale = Math.min(scale, 1.0);
        
        int scaledWidth = (int)(imgWidth * scale);
        int scaledHeight = (int)(imgHeight * scale);
      
        int imageX = (int)((pageWidth - scaledWidth) / 2);
        
        if (y + scaledHeight > pageHeight - 50) {
          break; 
        }
        
        g.drawImage(item.image, imageX, y, scaledWidth, scaledHeight, null);
        
        y += scaledHeight + imageSpacing;
      }
    }

    return Printable.PAGE_EXISTS;
  }

  private void buildPrintItems(Graphics g, PageFormat pf) {
    printItems = new ArrayList<>();
    
    if (elements == null || elements.isEmpty()) {
      return;
    }

    FontMetrics metrics = g.getFontMetrics(font);
    double pageWidth = pf.getImageableWidth();
    int maxWidth = (int)pageWidth - 100;


    for (DocumentElement element : elements) {
      if (element.getType() == DocumentElement.Type.TEXT) {
        String text = element.getText();
        if (text != null && !text.isEmpty()) {
          for (String line : text.lines().toList()) {
            if (line == null || line.isEmpty()) {
              PrintItem item = new PrintItem();
              item.type = DocumentElement.Type.TEXT;
              item.text = " ";
              item.alignment = element.getAlignment();
              printItems.add(item);
              continue;
            }

            int lineWidth = metrics.stringWidth(line);
            if (lineWidth <= maxWidth) {
              PrintItem item = new PrintItem();
              item.type = DocumentElement.Type.TEXT;
              item.text = line;
              item.alignment = element.getAlignment();
              printItems.add(item);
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

                PrintItem item = new PrintItem();
                item.type = DocumentElement.Type.TEXT;
                item.text = currentLine.trim();
                item.alignment = element.getAlignment();
                printItems.add(item);

                if (charsThatFit >= remaining.length()) {
                  break;
                }
                remaining = remaining.substring(charsThatFit).trim();
              }
            }
          }
        }
      } else if (element.getType() == DocumentElement.Type.IMAGE) {
        PrintItem item = new PrintItem();
        item.type = DocumentElement.Type.IMAGE;
        item.image = element.getImage();
        printItems.add(item);
      }
    }
  }

  private void calculatePageBreaks(Graphics g, PageFormat pf, double pageHeight, int lineHeight) {
    if (printItems == null || printItems.isEmpty()) {
      pageBreaks = new int[0];
      return;
    }

    int imageSpacing = 20;
    int y = 50;
    List<Integer> breaks = new ArrayList<>();

    for (int i = 0; i < printItems.size(); i++) {
      PrintItem item = printItems.get(i);
      
      if (item.type == DocumentElement.Type.TEXT) {
        if (y + lineHeight > pageHeight - 50) {
          breaks.add(i);
          y = 50;
        }
        y += lineHeight;
      } else if (item.type == DocumentElement.Type.IMAGE && item.image != null) {
        int imgWidth = item.image.getWidth(null);
        int imgHeight = item.image.getHeight(null);
        
        if (imgWidth > 0 && imgHeight > 0) {
          double pageWidth = pf.getImageableWidth();
          double scaleX = (pageWidth - 100) / (double)imgWidth;
          double scaleY = (pageHeight - 200) / (double)imgHeight;
          double scale = Math.min(scaleX, scaleY);
          scale = Math.min(scale, 1.0);
          
          int scaledHeight = (int)(imgHeight * scale);
          
          if (y + scaledHeight > pageHeight - 50) {
            breaks.add(i);
            y = 50;
          }
          y += scaledHeight + imageSpacing;
        }
      }
    }

    pageBreaks = new int[breaks.size()];
    for (int i = 0; i < breaks.size(); i++) {
      pageBreaks[i] = breaks.get(i);
    }
  }

}
