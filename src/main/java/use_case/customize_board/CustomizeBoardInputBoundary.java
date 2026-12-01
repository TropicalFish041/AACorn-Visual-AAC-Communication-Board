package use_case.customize_board;

/** Defines the caregiver operations for editing the communication board. */
public interface CustomizeBoardInputBoundary {
  /** Loads and presents the current board and its links. */
  void loadBoard();

  /**
   * Searches for pictograms and presents the results.
   *
   * @param keyword search text entered by the caregiver
   */
  void search(String keyword);

  /**
   * Adds a search result to the board with the caregiver’s chosen word type.
   *
   * @param result pictogram to add
   * @param action whether to add the pictogram as an action
   */
  void addToBoard(PictogramData result, boolean action);

  /**
   * Removes a tile and its associated links from the board.
   *
   * @param pictogramId identifier of the tile to remove
   */
  void removeFromBoard(int pictogramId);

  /**
   * Links a search result as a thing for an action on the board.
   *
   * @param actionId identifier of the action on the board
   * @param result pictogram to link
   */
  void linkThing(int actionId, PictogramData result);

  /**
   * Removes the link between the specified action and thing.
   *
   * @param actionId identifier of the action on the board
   * @param thingId identifier of the linked thing
   */
  void unlinkThing(int actionId, int thingId);
}
