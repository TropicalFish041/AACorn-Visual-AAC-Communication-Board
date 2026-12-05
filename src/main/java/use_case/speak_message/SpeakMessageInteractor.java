package use_case.speak_message;

import entity.CommunicationDraft;
import entity.CommunicationMessage;
import entity.Pictogram;
import entity.WordType;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * UC3 - Speak a Message.
 *
 * <p>The message is spoken first and recorded after, so history only
 * contains messages that were actually said. If speech fails, nothing is
 * recorded and the draft is kept so the child can try again.
 */
public class SpeakMessageInteractor implements SpeakMessageInputBoundary {

    /** Shown when Speak is pressed with nothing chosen. */
    static final String NO_MESSAGE =
        "Choose a picture before pressing Speak.";
    /** Shown when the message could not be spoken. */
    static final String SPEECH_FAILED =
        "The message could not be spoken. Please try again.";
    /** Shown when the message was spoken but not saved. */
    static final String SAVE_FAILED =
        "The message was spoken but could not be saved to history.";

    /** Saves completed messages to history. */
    private final SpeakMessageDataAccessInterface dataAccess;
    /** Reads text aloud. */
    private final TextToSpeechInterface speech;
    /** Shows the result. */
    private final SpeakMessageOutputBoundary presenter;
    /** The message the child is building. */
    private final CommunicationDraft draft;
    /** Gives the timestamp for each message. */
    private final Clock clock;

    /**
     * Creates the use case, timestamping messages with the system clock.
     *
     * @param dataAccess saves completed messages to history
     * @param speech reads text aloud
     * @param presenter shows the result
     * @param draft the message
     */
    public SpeakMessageInteractor(SpeakMessageDataAccessInterface dataAccess,
                                  TextToSpeechInterface speech,
                                  SpeakMessageOutputBoundary presenter,
                                  CommunicationDraft draft) {
        this(dataAccess, speech, presenter, draft, Clock.systemDefaultZone());
    }

    /**
     * Creates the use case with a given clock, so tests can fix the time.
     *
     * @param dataAccess saves completed messages to history
     * @param speech reads text aloud
     * @param presenter shows the result
     * @param draft the message
     * @param clock gives the timestamp for each message
     */
    SpeakMessageInteractor(SpeakMessageDataAccessInterface dataAccess,
                           TextToSpeechInterface speech,
                           SpeakMessageOutputBoundary presenter,
                           CommunicationDraft draft,
                           Clock clock) {
        this.dataAccess = Objects.requireNonNull(
            dataAccess, "dataAccess cannot be null");
        this.speech = Objects.requireNonNull(
            speech, "speech cannot be null");
        this.presenter = Objects.requireNonNull(
            presenter, "presenter cannot be null");
        this.draft = Objects.requireNonNull(
            draft, "draft cannot be null");
        this.clock = Objects.requireNonNull(
            clock, "clock cannot be null");
    }

    @Override
    public void speak() {
        if (draft.isEmpty()) {
            presenter.prepareFailView(NO_MESSAGE);
            return;
        }

        CommunicationMessage message =
                draft.buildMessage(LocalDateTime.now(clock));

        speakAndRecord(message, true);
    }

    @Override
    public void speakCore(CoreAction action) {
        Objects.requireNonNull(action, "action cannot be null");

        Pictogram pictogram = new Pictogram(
                action.getId(),
                action.getLabel(),
                "core/" + action.name(),
                WordType.ACTION);

        CommunicationMessage message = new CommunicationMessage(
                List.of(pictogram),
                action.getText(),
                LocalDateTime.now(clock));

        speakAndRecord(message, false);
    }

    private void speakAndRecord(CommunicationMessage message,
                                boolean clearDraft) {
        try {
            speech.speak(message.getText());
        } catch (SpeechException exception) {
            presenter.prepareFailView(SPEECH_FAILED);
            return;
        }

        if (clearDraft) {
            draft.clear();
        }

        try {
            dataAccess.saveMessage(message);
        } catch (RuntimeException exception) {
            presenter.prepareFailView(SAVE_FAILED);
            return;
        }

        presenter.prepareSuccessView(
                new SpeakMessageOutputData(message.getText()));
    }
}
