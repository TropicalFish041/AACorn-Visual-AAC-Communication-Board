package interfaceadapter.speakmessage;

import java.util.Objects;
import java.util.concurrent.Executor;
import usecase.speakmessage.SpeakMessageInputBoundary;
import usecase.speakmessage.SpeakMessageInputBoundary.CoreAction;

/**
 * Controller for UC3 - Speak a Message. Speech can take time, so the use case runs on a background
 * executor, not the UI thread.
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
  public SpeakMessageController(SpeakMessageInputBoundary interactor, Executor worker) {

    this.interactor = Objects.requireNonNull(interactor);
    this.worker = Objects.requireNonNull(worker);
  }

  /** Submits the current draft to the worker for speech and recording in history. */
  public void speak() {
    worker.execute(interactor::speak);
  }

  /**
   * Submits a Help, Stop or Break message to the worker for speech and recording in history.
   *
   * @param action the core action that was pressed
   */
  public void speakCore(CoreAction action) {
    worker.execute(() -> interactor.speakCore(action));
  }
}
