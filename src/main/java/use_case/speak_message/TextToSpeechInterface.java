package use_case.speak_message;

/**
 * Reads text aloud. Implemented outside the use case, in data access.
 */
public interface TextToSpeechInterface {

    /**
     * Speaks the text and returns once it has been spoken.
     *
     * @param text the text to read aloud
     * @throws SpeechException if the text could not be spoken
     */
    void speak(String text) throws SpeechException;
}
