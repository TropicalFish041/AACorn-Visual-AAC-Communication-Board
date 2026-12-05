package use_case.speak_message;

import entity.CommunicationMessage;

/**
 * Data access needed by Speak Message.
 */
public interface SpeakMessageDataAccessInterface {

    /**
     * Saves a completed message to the child's history.
     *
     * @param message the message that was spoken
     */
    void saveMessage(CommunicationMessage message);
}
