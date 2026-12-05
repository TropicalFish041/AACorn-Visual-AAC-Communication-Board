package interface_adapter.speak_message;

import use_case.speak_message.SpeakMessageOutputBoundary;
import use_case.speak_message.SpeakMessageOutputData;

import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Presenter for UC3 - Speak a Message. Speaking runs on a background thread,
 * so results are handed to the UI thread through the given executor.
 */
public final class SpeakMessagePresenter implements SpeakMessageOutputBoundary {

    /** The view model to update. */
    private final SpeakMessageViewModel viewModel;
    /** Runs updates on the UI thread. */
    private final Executor uiExecutor;

    /**
     * Creates the presenter.
     *
     * @param viewModel the view model to update
     * @param uiExecutor runs updates on the UI thread
     */
    public SpeakMessagePresenter(
        final SpeakMessageViewModel viewModel,
        final Executor uiExecutor) {
        this.viewModel = Objects.requireNonNull(
            viewModel, "viewModel cannot be null");
        this.uiExecutor = Objects.requireNonNull(
            uiExecutor, "uiExecutor cannot be null");
    }

    @Override
    public void prepareSuccessView(
        final SpeakMessageOutputData outputData) {
        uiExecutor.execute(() -> {
            SpeakMessageState state = viewModel.getState();
            state.setSpokenText(outputData.getSpokenText());
            state.setErrorMessage(null);
            viewModel.firePropertyChange();
        });
    }

    @Override
    public void prepareFailView(final String errorMessage) {
        uiExecutor.execute(() -> {
            SpeakMessageState state = viewModel.getState();
            state.setSpokenText(null);
            state.setErrorMessage(errorMessage);
            viewModel.firePropertyChange();
        });
    }
}
