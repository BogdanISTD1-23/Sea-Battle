import java.awt.Image;

public class DocumentElement {
  public enum Type { TEXT, IMAGE }
  
  private Type type;
  private String text;
  private Image image;
  private int position; 
  private float alignment; 
  
  public DocumentElement(Type type, int position) {
    this.type = type;
    this.position = position;
    this.alignment = javax.swing.text.StyleConstants.ALIGN_LEFT; 
  }
  
  public static DocumentElement createText(String text, int position) {
    return createText(text, position, javax.swing.text.StyleConstants.ALIGN_LEFT);
  }
  
  public static DocumentElement createText(String text, int position, float alignment) {
    DocumentElement element = new DocumentElement(Type.TEXT, position);
    element.text = text;
    element.alignment = alignment;
    return element;
  }
  
  public static DocumentElement createImage(Image image, int position) {
    DocumentElement element = new DocumentElement(Type.IMAGE, position);
    element.image = image;
    return element;
  }
  
  public Type getType() {
    return type;
  }
  
  public String getText() {
    return text;
  }
  
  public Image getImage() {
    return image;
  }
  
  public int getPosition() {
    return position;
  }
  
  public float getAlignment() {
    return alignment;
  }
}

