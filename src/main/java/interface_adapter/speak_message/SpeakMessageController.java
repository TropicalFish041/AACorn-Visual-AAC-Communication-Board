package interface_adapter.speak_message;

import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.speak_message.SpeakMessageInputBoundary;
import use_case.speak_message.SpeakMessageInputBoundary.CoreAction;

public class SpeakMessageController {

  private final SpeakMessageInputBoundary interactor;
  private final Executor worker;

  public SpeakMessageController(SpeakMessageInputBoundary interactor, Executor worker) {

    this.interactor = Objects.requireNonNull(interactor);
    this.worker = Objects.requireNonNull(worker);
  }

  public void speak() {
    worker.execute(interactor::speak);
  }

  public void speakCore(CoreAction action) {
    worker.execute(() -> interactor.speakCore(action));
  }
}
