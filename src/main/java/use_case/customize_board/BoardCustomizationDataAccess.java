package use_case.customize_board;

import entity.CommunicationBoard;
import entity.LinkedVocabulary;

/** Stores both parts of the child's vocabulary together. */
public interface BoardCustomizationDataAccess extends CustomizeBoardDataAccessInterface {
  /**
   * Returns the links associated with the current board.
   *
   * @return the current action-to-thing links
   */
  LinkedVocabulary getLinks();

  /**
   * Saves the board and its links together.
   *
   * @param board updated communication board
   * @param links updated action-to-thing links
   */
  void saveVocabulary(CommunicationBoard board, LinkedVocabulary links);
}
