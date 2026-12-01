package use_case.customize_board;

/** Pictogram information exchanged across the Customize Board boundaries. */
public final class PictogramData {
  private final int id;
  private final String label;
  private final String imageLocation;
  private final boolean action;

  /**
   * Creates a pictogram value for use across the Customize Board boundaries.
   *
   * @param id pictogram identifier
   * @param label text displayed for the pictogram
   * @param imageLocation location of the pictogram image
   * @param action whether the pictogram represents an action
   */
  public PictogramData(int id, String label, String imageLocation, boolean action) {
    this.id = id;
    this.label = label;
    this.imageLocation = imageLocation;
    this.action = action;
  }

  public int getId() {
    return id;
  }

  public String getLabel() {
    return label;
  }

  public String getImageLocation() {
    return imageLocation;
  }

  public boolean isAction() {
    return action;
  }
}
