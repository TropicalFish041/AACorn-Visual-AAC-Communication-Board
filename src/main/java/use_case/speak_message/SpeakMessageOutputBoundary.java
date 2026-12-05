package use_case.speak_message;

/**
 * Output boundary for Speak Message.
 */
public interface SpeakMessageOutputBoundary {

    /**
     * Shows that the message was spoken and recorded.
     *
     * @param outputData the text that was spoken
     */
    void prepareSuccessView(SpeakMessageOutputData outputData);

    /**
     * Shows that the message could not be spoken or recorded.
     *
     * @param errorMessage what went wrong, words for user
     */
    void prepareFailView(String errorMessage);
}
