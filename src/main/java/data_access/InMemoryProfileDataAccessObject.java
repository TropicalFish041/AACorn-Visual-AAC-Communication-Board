package data_access;

import entity.ChildProfile;
import entity.CommunicationBoard;
import entity.CommunicationMessage;
import entity.LinkedVocabulary;
import java.util.List;
import java.util.Objects;
import use_case.communicate_request.CommunicateRequestDataAccessInterface;
import use_case.speak_message.SpeakMessageDataAccessInterface;
import use_case.customize_board.CustomizeBoardDataAccessInterface;
import use_case.suggest_things.SuggestThingsDataAccessInterface;
import use_case.view_history.ViewHistoryDataAccessInterface;

/**
 * Keeps the child's profile in memory only (nothing is saved to a file). Used for development and
 * testing until JSON storage is ready.
 */
public class InMemoryProfileDataAccessObject
    implements CommunicateRequestDataAccessInterface,
        SpeakMessageDataAccessInterface,
        CustomizeBoardDataAccessInterface,
        ViewHistoryDataAccessInterface,
        SuggestThingsDataAccessInterface {

  private ChildProfile profile;

  /** Creates a data access object that keeps this profile in memory only. */
  public InMemoryProfileDataAccessObject(ChildProfile profile) {
    this.profile = Objects.requireNonNull(profile, "profile cannot be null");
  }

  @Override
  public CommunicationBoard getBoard() {
    return profile.getBoard();
  }

  @Override
  public LinkedVocabulary getLinks() {
    return profile.getLinks();
  }

  @Override
  public void saveBoard(CommunicationBoard board) {
    Objects.requireNonNull(board, "board cannot be null");
    // Actions that were removed from the board lose their links too.
    LinkedVocabulary links = profile.getLinks();
    links.removeLinksNotOn(board);
    // Keep the links and history and replace the board, so a different board is really saved.
    profile = new ChildProfile(board, links, profile.getHistory());
  }

  @Override
  public void saveMessage(CommunicationMessage message) {
    profile.addMessage(message);
  }

  @Override
  public List<CommunicationMessage> getHistory() {
    return profile.getHistory();
  }
}
