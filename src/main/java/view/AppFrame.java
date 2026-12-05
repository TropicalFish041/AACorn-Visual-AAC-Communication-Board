package view;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** Main application window and screen navigator. */
public class AppFrame extends JFrame implements Navigator {

  private final CardLayout cards = new CardLayout();
  private final JPanel root = new JPanel(cards);

  /** Creates the main window and registers the caregiver menu and search screens. */
  public AppFrame() {
    super("AACorn");

    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setSize(480, 720);
    setLocationRelativeTo(null);

    root.add(new CaregiverMenuPanel(this), ScreenNames.CAREGIVER_MENU);
    root.add(new SearchPanel(this), ScreenNames.SEARCH);

    add(root);
  }

  /** Adds a screen whose dependencies are built in app.Main. */
  public void addScreen(JPanel screen, String screenName) {
    root.add(screen, screenName);
  }

  @Override
  public void show(String screenName) {
    cards.show(root, screenName);
  }
}
