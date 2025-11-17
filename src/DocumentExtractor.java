import java.awt.Component;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.text.BadLocationException;
import javax.swing.text.ComponentView;
import javax.swing.text.Document;
import javax.swing.text.Element;
import javax.swing.text.JTextComponent;
import javax.swing.text.StyleConstants;
import javax.swing.text.View;

public class DocumentExtractor {
  private JTextComponent textComponent;

  public DocumentExtractor(JTextComponent textComponent) {
    this.textComponent = textComponent;
  }

  public List<Image> getAllImages() {
    List<Image> images = new ArrayList<>();
    List<DocumentElement> elements = getDocumentElements();
    for (DocumentElement elem : elements) {
      if (elem.getType() == DocumentElement.Type.IMAGE && !images.contains(elem.getImage())) {
        images.add(elem.getImage());
      }
    }
    return images;
  }

  public List<DocumentElement> getDocumentElements() {
    List<DocumentElement> elements = new ArrayList<>();
    try {
      Document doc = textComponent.getDocument();
      Element root = doc.getDefaultRootElement();
      
      extractDocumentElements(root, doc, elements, null);
      extractImagesFromViews(doc, elements);
      
      elements.sort((e1, e2) -> Integer.compare(e1.getPosition(), e2.getPosition()));
      
      return mergeConsecutiveTextElements(elements);
    } catch (Exception ex) {
      System.err.println("Error getting document elements: " + ex.getMessage());
      return elements;
    }
  }
  
  private List<DocumentElement> mergeConsecutiveTextElements(List<DocumentElement> elements) {
    List<DocumentElement> merged = new ArrayList<>();
    for (DocumentElement current : elements) {
      if (current.getType() == DocumentElement.Type.TEXT && !merged.isEmpty()) {
        DocumentElement last = merged.get(merged.size() - 1);
        if (last.getType() == DocumentElement.Type.TEXT && 
            Math.abs(last.getAlignment() - current.getAlignment()) < 0.001f) {
          merged.set(merged.size() - 1, 
              DocumentElement.createText(last.getText() + current.getText(), 
                  last.getPosition(), last.getAlignment()));
          continue;
        }
      }
      merged.add(current);
    }
    return merged;
  }
  
  private void extractDocumentElements(Element element, 
                                      Document doc,
                                      List<DocumentElement> elements,
                                      Float parentAlignment) {
    try {
      int startOffset = element.getStartOffset();
      int endOffset = element.getEndOffset();
      
      Float currentAlignment = getCurrentAlignment(element, parentAlignment);
      Image img = extractImageFromElement(element);
      
      if (img != null) {
        elements.add(DocumentElement.createImage(img, startOffset));
      }
      
      if (element.isLeaf()) {
        extractTextFromLeafElement(doc, element, startOffset, endOffset, img, currentAlignment, elements);
      } else {
        for (int i = 0; i < element.getElementCount(); i++) {
          extractDocumentElements(element.getElement(i), doc, elements, currentAlignment);
        }
      }
    } catch (Exception ex) {
      System.err.println("Error extracting document elements: " + ex.getMessage());
    }
  }
  
  private Float getCurrentAlignment(Element element, Float parentAlignment) {
    Float alignment = extractAlignmentFromElement(element);
    if (alignment == null) {
      alignment = parentAlignment;
    }
    return alignment != null ? alignment : Float.valueOf(StyleConstants.ALIGN_LEFT);
  }
  
  private void extractTextFromLeafElement(Document doc, Element element, 
                                         int startOffset, int endOffset, 
                                         Image img, Float alignment,
                                         List<DocumentElement> elements) {
    if (img == null && startOffset < endOffset) {
      try {
        String text = doc.getText(startOffset, endOffset - startOffset);
        if (text != null && !text.isEmpty()) {
          elements.add(DocumentElement.createText(text, startOffset, alignment));
        }
      } catch (BadLocationException e) {
        System.err.println("Error extracting text from leaf element: " + e.getMessage());
      }
    }
  }
  
  private Float extractAlignmentFromElement(Element element) {
    Object alignmentAttr = element.getAttributes().getAttribute(StyleConstants.Alignment);
    if (alignmentAttr != null) {
      return convertToFloat(alignmentAttr);
    }
    return null;
  }
  
  private Float convertToFloat(Object value) {
    if (value instanceof Float) {
      return (Float) value;
    } else if (value instanceof Integer) {
      return ((Integer) value).floatValue();
    } else if (value instanceof Number) {
      return ((Number) value).floatValue();
    }
    return null;
  }
  
  private Image extractImageFromElement(Element element) {
    Object compAttr = element.getAttributes().getAttribute(StyleConstants.ComponentAttribute);
    if (compAttr instanceof JLabel) {
      Icon icon = ((JLabel) compAttr).getIcon();
      if (icon instanceof ImageIcon) {
        return ((ImageIcon) icon).getImage();
      }
    }
    
    Object iconAttr = element.getAttributes().getAttribute(StyleConstants.IconAttribute);
    if (iconAttr instanceof ImageIcon) {
      return ((ImageIcon) iconAttr).getImage();
    }
    return null;
  }
  
  private void extractImagesFromViews(Document doc, List<DocumentElement> elements) {
    try {
      View rootView = textComponent.getUI().getRootView(textComponent);
      if (rootView != null) {
        extractImagesFromView(rootView, elements);
      }
    } catch (Exception ex) {
    }
  }
  
  private void extractImagesFromView(View view, List<DocumentElement> elements) {
    try {
      if (view instanceof ComponentView) {
        Component comp = ((ComponentView) view).getComponent();
        if (comp instanceof JLabel) {
          Icon icon = ((JLabel) comp).getIcon();
          if (icon instanceof ImageIcon) {
            Image img = ((ImageIcon) icon).getImage();
            if (img != null) {
              addImageIfNotExists(view, img, elements);
            }
          }
        }
      }
      
      for (int i = 0; i < view.getViewCount(); i++) {
        extractImagesFromView(view.getView(i), elements);
      }
    } catch (Exception ex) {
    }
  }
  
  private void addImageIfNotExists(View view, Image img, List<DocumentElement> elements) {
    int offset = view.getStartOffset();
    boolean exists = elements.stream()
        .anyMatch(e -> e.getType() == DocumentElement.Type.IMAGE && e.getPosition() == offset);
    if (!exists) {
      elements.add(DocumentElement.createImage(img, offset));
    }
  }
}

