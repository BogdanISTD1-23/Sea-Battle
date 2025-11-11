import java.io.File;
import javax.swing.ImageIcon;


public class IconsLoader {
  private File imagesDir;

  public IconsLoader() {
    imagesDir = findImagesFolder();
  }

  private File findImagesFolder() {
    int parentsCountToCheck = 3;
    File currentDir = new File(System.getProperty("user.dir"));

    File result = null;
    for (int i = 0; i < parentsCountToCheck; i++) {
      if (currentDir == null) {
        break;
      }

      File candidate = new File(currentDir, "images");

      if (candidate.exists() && candidate.isDirectory()) {
        result = candidate;
        break;
      }

      currentDir = currentDir.getParentFile();
    }
    return result;
  }

  public ImageIcon getImageIconByName(String iconName) {
    if (imagesDir == null) {
      System.err.println("Images directory not found.");
      return null;
    }
    if (iconName == null) {
      System.err.println("Icon name not provided.");
      return null;
    }
    File iconFile = new File(imagesDir, iconName);
    if (!iconFile.exists()) {
      System.err.println("Icon " + iconName + " not found.");
      return null;
    }
    return new ImageIcon(iconFile.getAbsolutePath());
  }
}
