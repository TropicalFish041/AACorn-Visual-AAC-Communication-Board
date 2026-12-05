package view;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Screen header with a title and a Back button. */
public class HeaderBar extends JPanel {

  /**
   * Creates a header with the given title and Back destination.
   *
   * @param nav the navigator used by the Back button
   * @param backTarget the name of the screen to show when Back is pressed
   * @param title the text displayed in the header
   */
  public HeaderBar(Navigator nav, String backTarget, String title) {
    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

    JButton back = new JButton("Back", Icons.acorn(28));
    back.addActionListener(e -> nav.show(backTarget));

    JLabel label = new JLabel(title, SwingConstants.CENTER);
    label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));

    add(back, BorderLayout.WEST);
    add(label, BorderLayout.CENTER);
  }
}
