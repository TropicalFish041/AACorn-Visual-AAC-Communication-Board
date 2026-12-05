package view;

import javax.swing.JLabel;
import javax.swing.JPanel;

/** Placeholder screen for the search feature. */
public class SearchPanel extends JPanel {

  /**
   * Creates the search placeholder.
   *
   * @param nav the application navigator, currently unused by this panel
   */
  public SearchPanel(Navigator nav) {
    add(new JLabel("Search (coming soon)"));
  }
}
