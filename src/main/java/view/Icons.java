package view;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

/** Loads and scales icons for the application views. */
public final class Icons {
  private Icons() {}

  /**
   * Loads the acorn icon and scales it to the requested height.
   *
   * @param height the requested height in pixels
   * @return the scaled icon, or null if the image resource is missing
   */
  public static ImageIcon acorn(int height) {
    URL url = Icons.class.getResource("/acorn.png");
    if (url == null) {
      return null;
    }
    ImageIcon raw = new ImageIcon(url);
    int width = raw.getIconWidth() * height / raw.getIconHeight();
    return new ImageIcon(raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
  }
}
