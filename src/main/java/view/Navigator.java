package view;

/** Switches between application screens by name. */
public interface Navigator {

  /**
   * Shows the named screen.
   *
   * @param screenName the name under which the screen was registered
   */
  void show(String screenName);
}
