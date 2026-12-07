package usecase.customizeboard;

import entity.CommunicationBoard;

/** Loads and saves the child's communication board. */
public interface CustomizeBoardDataAccessInterface {

  /** Returns the child's current board. */
  CommunicationBoard getBoard();

  /** Saves the updated board. */
  void saveBoard(CommunicationBoard board);
}
