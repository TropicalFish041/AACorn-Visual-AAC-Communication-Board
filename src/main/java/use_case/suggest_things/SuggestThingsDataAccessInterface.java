package use_case.suggest_things;

import entity.CommunicationBoard;
import entity.CommunicationMessage;
import entity.LinkedVocabulary;
import java.util.List;

/** What the suggest-things use case needs from the child's saved profile. */
public interface SuggestThingsDataAccessInterface {

  /** Returns the child's current board. */
  CommunicationBoard getBoard();

  /** Returns the things already linked to each action. */
  LinkedVocabulary getLinks();

  /** Returns all saved messages. */
  List<CommunicationMessage> getHistory();
}
