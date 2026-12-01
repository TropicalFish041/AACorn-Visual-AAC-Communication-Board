package use_case.customize_board;

import java.util.List;
import java.util.Map;

/** Receives board state, search results, and validation feedback for presentation. */
public interface CustomizeBoardOutputBoundary {
  /**
   * Presents the board and its current links.
   *
   * @param tiles pictograms on the board
   * @param linkedThings linked pictograms grouped by action ID
   * @param capacity maximum number of board tiles
   * @param message feedback to display with the board
   */
  void showBoard(
      List<PictogramData> tiles,
      Map<Integer, List<PictogramData>> linkedThings,
      int capacity,
      String message);

  /**
   * Presents feedback for a rejected board edit.
   *
   * @param message explanation to display
   */
  void showValidationError(String message);

  /**
   * Presents the outcome of a pictogram search.
   *
   * @param results pictograms returned by the search
   * @param message feedback to display with the results
   */
  void showSearchResults(List<PictogramData> results, String message);
}
