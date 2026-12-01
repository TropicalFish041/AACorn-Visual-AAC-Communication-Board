package interface_adapter.customize_board;

import use_case.customize_board.CustomizeBoardInputBoundary;
import use_case.customize_board.PictogramData;

/** Translates caregiver actions into calls to the use case. */
public final class CustomizeBoardController {
  private final CustomizeBoardInputBoundary interactor;

  /**
   * Creates a controller that delegates caregiver actions to the use case.
   *
   * @param interactor input boundary for Customize Board
   */
  public CustomizeBoardController(CustomizeBoardInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Loads the current board for display. */
  public void open() {
    interactor.loadBoard();
  }

  /**
   * Searches for pictograms matching the caregiver’s keyword.
   *
   * @param keyword search text entered by the caregiver
   */
  public void search(String keyword) {
    interactor.search(keyword);
  }

  /**
   * Adds the selected pictogram to the board with the chosen word type.
   *
   * @param tile selected pictogram
   * @param action whether to add the pictogram as an action
   */
  public void addToBoard(PictogramData tile, boolean action) {
    interactor.addToBoard(tile, action);
  }

  /**
   * Removes a pictogram from the board.
   *
   * @param id identifier of the pictogram to remove
   */
  public void removeFromBoard(int id) {
    interactor.removeFromBoard(id);
  }

  /**
   * Links the selected pictogram as a thing for an action.
   *
   * @param actionId identifier of the action on the board
   * @param tile pictogram to link
   */
  public void linkThing(int actionId, PictogramData tile) {
    interactor.linkThing(actionId, tile);
  }

  /**
   * Removes a link between an action and a thing.
   *
   * @param actionId identifier of the action on the board
   * @param thingId identifier of the linked thing
   */
  public void unlinkThing(int actionId, int thingId) {
    interactor.unlinkThing(actionId, thingId);
  }
}
