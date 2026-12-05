package interfaceadapter.speakmessage;

import java.util.Objects;
import java.util.concurrent.Executor;
import usecase.speakmessage.SpeakMessageInputBoundary;
import usecase.speakmessage.SpeakMessageInputBoundary.CoreAction;

/** Submits ordinary and core speech requests to a worker. */
public class SpeakMessageController {

  private final SpeakMessageInputBoundary interactor;
  private final Executor worker;

  /** Creates a speech controller with the given use case and executor. */
  public SpeakMessageController(SpeakMessageInputBoundary interactor, Executor worker) {

    this.interactor = Objects.requireNonNull(interactor);
    this.worker = Objects.requireNonNull(worker);
  }

  /** Submits the current request for speech. */
  public void speak() {
    worker.execute(interactor::speak);
  }

  /** Submits the chosen core message for speech. */
  public void speakCore(CoreAction action) {
    worker.execute(() -> interactor.speakCore(action));
  }
}
