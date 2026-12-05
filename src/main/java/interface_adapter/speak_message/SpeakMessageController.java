package interface_adapter.speak_message;

import use_case.speak_message.SpeakMessageInputBoundary;
import use_case.speak_message.SpeakMessageInputBoundary.CoreAction;

import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Controller for UC3 - Speak a Message. Speech can take time,
 * so the use case runs on a background executor, not the UI thread.
 */
public class SpeakMessageController {

    /** The use case to run. */
    private final SpeakMessageInputBoundary interactor;
    /** The background executor the use case runs on. */
    private final Executor worker;

    /**
     * Creates the controller.
     *
     * @param interactor the use case to run
     * @param worker the background executor the use case runs on
     */
    public SpeakMessageController(
            SpeakMessageInputBoundary interactor,
            Executor worker) {

        this.interactor = Objects.requireNonNull(interactor);
        this.worker = Objects.requireNonNull(worker);
    }

    /**
     * Speaks the message the child has built and records it in history.
     */
    public void speak() {
        worker.execute(interactor::speak);
    }

    /**
     * Speaks a Help, Stop or Break message and records it in history.
     *
     * @param action the core action that was pressed
     */
    public void speakCore(CoreAction action) {
        worker.execute(() -> interactor.speakCore(action));
    }
}
