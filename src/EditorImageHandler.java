import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import java.awt.Point;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.File;


public class EditorImageHandler {


    private final Viewer viewer;

    public EditorImageHandler(Viewer viewer) {
        this.viewer = viewer;
    }
    

    public void insertResizableImageToEditor(File imageFile) {
        try {
            BufferedImage originalImage = ImageIO.read(imageFile);
            if (originalImage == null) return;

            JLabel imageLabel = new JLabel(new ImageIcon(originalImage));
            imageLabel.setSize(originalImage.getWidth(), originalImage.getHeight());

            final Point[] dragStartPoint = new Point[1];
            final int[] originalDimensions = new int[2];

            imageLabel.addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    dragStartPoint[0] = e.getPoint();
                    originalDimensions[0] = imageLabel.getWidth();
                    originalDimensions[1] = imageLabel.getHeight();
                }
            });

            imageLabel.addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    int newWidth = Math.max(20, originalDimensions[0] + e.getX() - dragStartPoint[0].x);
                    int newHeight = Math.max(20, originalDimensions[1] + e.getY() - dragStartPoint[0].y);

                    imageLabel.setIcon(new ImageIcon(originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH)));
                    imageLabel.setSize(newWidth, newHeight);
                    imageLabel.revalidate();
                    imageLabel.repaint();
                }
            });

            viewer.insertImageToEditor(imageLabel);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}