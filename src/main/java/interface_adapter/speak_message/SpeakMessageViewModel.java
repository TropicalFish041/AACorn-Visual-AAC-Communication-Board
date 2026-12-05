package interface_adapter.speak_message;

import interface_adapter.ViewModel;

/**
 * View model for the Speak button on the child communication board.
 */
public class SpeakMessageViewModel extends ViewModel<SpeakMessageState> {

    /** The name of this view model. */
    public static final String VIEW_NAME = "speakMessage";

    /**
     * Creates the view model with an empty state.
     */
    public SpeakMessageViewModel() {
        super(VIEW_NAME);
        setState(new SpeakMessageState());
    }
}
