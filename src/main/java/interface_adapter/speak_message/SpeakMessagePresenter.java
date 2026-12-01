package interface_adapter.speak_message;

import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.speak_message.SpeakMessageOutputBoundary;
import use_case.speak_message.SpeakMessageOutputData;

/**
 * Presenter for UC3 - Speak a Message. Speaking runs on a background thread, so results are handed
 * to the UI thread through the given executor.
 */
public class SpeakMessagePresenter implements SpeakMessageOutputBoundary {

  private final SpeakMessageViewModel viewModel;
  private final Executor uiExecutor;

  public SpeakMessagePresenter(SpeakMessageViewModel viewModel, Executor uiExecutor) {
    this.viewModel = Objects.requireNonNull(viewModel, "viewModel cannot be null");
    this.uiExecutor = Objects.requireNonNull(uiExecutor, "uiExecutor cannot be null");
  }

  @Override
  public void prepareSuccessView(SpeakMessageOutputData outputData) {
    uiExecutor.execute(
        () -> {
          SpeakMessageState state = viewModel.getState();
          state.setSpokenText(outputData.getSpokenText());
          state.setErrorMessage(null);
          viewModel.firePropertyChange();
        });
  }

  @Override
  public void prepareFailView(String errorMessage) {
    uiExecutor.execute(
        () -> {
          SpeakMessageState state = viewModel.getState();
          state.setSpokenText(null);
          state.setErrorMessage(errorMessage);
          viewModel.firePropertyChange();
        });
  }
}
