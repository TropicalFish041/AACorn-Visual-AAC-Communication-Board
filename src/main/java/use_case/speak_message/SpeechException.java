package use_case.speak_message;

/**
 * Thrown when a message cannot be spoken, for example when no
 * text-to-speech tool is available.
 */
public class SpeechException extends Exception {

    /**
     * Creates a speech failure.
     *
     * @param message what went wrong
     * @param cause the failure, or null if there is none
     */
    public SpeechException(String message, Throwable cause) {
        super(message, cause);
    }
}
