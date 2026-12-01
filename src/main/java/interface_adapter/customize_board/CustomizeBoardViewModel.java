package interface_adapter.customize_board;

import interface_adapter.ViewModel;
import java.util.List;
import java.util.Map;
import use_case.customize_board.PictogramData;

/** Holds the independent board and search state for the caregiver screen. */
public final class CustomizeBoardViewModel extends ViewModel<CustomizeBoardViewModel.State> {
  /** Creates the view model before the board or search results have been loaded. */
  public CustomizeBoardViewModel() {
    super("Customize Board");
    setState(new State(null, null, " "));
  }

  /** Combines the board, search results, and current board feedback. */
  public static final class State {
    public final Board board;
    public final SearchResults searchResults;
    public final String boardMessage;

    State(Board board, SearchResults searchResults, String boardMessage) {
      this.board = board;
      this.searchResults = searchResults;
      this.boardMessage = boardMessage;
    }
  }

  /** Contains board tiles, links grouped by action ID, and board capacity. */
  public static final class Board {
    public final List<PictogramData> tiles;
    public final Map<Integer, List<PictogramData>> linkedThings;
    public final int capacity;

    Board(List<PictogramData> tiles, Map<Integer, List<PictogramData>> linkedThings, int capacity) {
      this.tiles = List.copyOf(tiles);
      this.linkedThings = Map.copyOf(linkedThings);
      this.capacity = capacity;
    }
  }

  /** Contains matching pictograms and feedback for the current search. */
  public static final class SearchResults {
    public final List<PictogramData> tiles;
    public final String message;

    SearchResults(List<PictogramData> tiles, String message) {
      this.tiles = List.copyOf(tiles);
      this.message = message;
    }
  }
}
