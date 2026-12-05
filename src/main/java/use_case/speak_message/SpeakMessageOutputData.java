package use_case.speak_message;

import java.util.Objects;

/**
 * The result of successfully speaking a message.
 */
public final class SpeakMessageOutputData {

    private final String spokenText;

    /**
     * Creates the result of a spoken message.
     *
     * @param spokenText the text that was spoken
     */
    public SpeakMessageOutputData(String spokenText) {
        this.spokenText = Objects.requireNonNull(
            spokenText, "spokenText cannot be null");
    }

    /**
     * Returns the text that was spoken.
     *
     * @return the spoken text
     */
    public String getSpokenText() {
        return spokenText;
    }
}