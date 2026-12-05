package usecase.speakmessage;

import entity.CommunicationMessage;

public interface SpeakMessageDataAccessInterface {

  /** Saves a completed message to the child's history. */
  void saveMessage(CommunicationMessage message);
}
