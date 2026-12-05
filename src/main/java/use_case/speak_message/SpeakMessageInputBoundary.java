package use_case.speak_message;

/**
 * Input boundary for Speak Message.
 */
public interface SpeakMessageInputBoundary {

    /**
     * A one-tap message with fixed wording: Help, Stop or Break.
     */
    enum CoreAction {
        /** The child needs help. */
        HELP(-101, "Help", "I need HELP."),
        /** The child wants something to stop. */
        STOP(-102, "Stop", "Please STOP."),
        /** The child needs a break. */
        BREAK(-103, "Break", "I need a BREAK.");

        /** The negative id of this action's pictogram. */
        private final int id;
        /** The short name shown on the button. */
        private final String label;
        /** The sentence that is spoken and recorded. */
        private final String text;

        /**
         * Creates a core action.
         *
         * @param id the negative id of its pictogram, so it never clashes
         *           with an ARASAAC id
         * @param label the short name shown on the button
         * @param text the sentence that is spoken and recorded in history
         */
        CoreAction(int id, String label, String text) {
            this.id = id;
            this.label = label;
            this.text = text;
        }

        /**
         * Returns the id of this action's pictogram.
         *
         * @return the negative pictogram id
         */
        public int getId() {
            return id;
        }

        /**
         * Returns the short name shown on the button.
         *
         * @return the button label
         */
        public String getLabel() {
            return label;
        }

        /**
         * Returns the sentence that is spoken and recorded in history.
         *
         * @return the message text
         */
        public String getText() {
            return text;
        }
    }

    /**
     * Speaks the message the child has built, then records it in history.
     */
    void speak();

    /**
     * Speaks a Help, Stop or Break message, then records it in history.
     *
     * @param action the core action that was pressed
     */
    void speakCore(CoreAction action);
}
