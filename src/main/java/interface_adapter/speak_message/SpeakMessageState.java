package interface_adapter.speak_message;

/**
 * The result of the most recent speak request.
 */
public class SpeakMessageState {

    /** The text that was spoken. */
    private String spokenText;
    /** The error to show. */
    private String errorMessage;

    /**
     * Returns the text that was spoken.
     *
     * @return the spoken text, or null if the last request failed
     */
    public String getSpokenText() {
        return spokenText;
    }

    /**
     * Sets the text that was spoken.
     *
     * @param spokenText the spoken text, or null to clear it
     */
    public void setSpokenText(String spokenText) {
        this.spokenText = spokenText;
    }

    /**
     * Returns the error to show.
     *
     * @return the error message, or null if the last request succeeded
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error to show.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
