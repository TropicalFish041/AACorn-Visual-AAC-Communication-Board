package interfaceadapter.speakmessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.speakmessage.SpeakMessageOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SpeakMessagePresenterTest {

    private SpeakMessageViewModel viewModel;
    private SpeakMessagePresenter presenter;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new SpeakMessageViewModel();
        notifications = 0;
        viewModel.addPropertyChangeListener(event -> notifications++);
        presenter = new SpeakMessagePresenter(viewModel, Runnable::run);
    }

    @Test
    void successShowsTheSpokenTextAndNotifiesTheView() {
        presenter.prepareSuccessView(new SpeakMessageOutputData("I want water."));

        assertEquals("I want water.", viewModel.getState().getSpokenText());
        assertNull(viewModel.getState().getErrorMessage());
        assertEquals(1, notifications);
    }

    @Test
    void failureShowsTheErrorAndClearsTheSpokenText() {
        presenter.prepareSuccessView(new SpeakMessageOutputData("I want water."));

        presenter.prepareFailView("Could not speak.");

        assertNull(viewModel.getState().getSpokenText());
        assertEquals("Could not speak.", viewModel.getState().getErrorMessage());
        assertEquals(2, notifications);
    }

    @Test
    void resultsAreHandedToTheUiExecutor() {
        List<Runnable> queued = new ArrayList<>();
        presenter = new SpeakMessagePresenter(viewModel, queued::add);

        presenter.prepareSuccessView(new SpeakMessageOutputData("I want water."));

        assertNull(viewModel.getState().getSpokenText());
        assertEquals(0, notifications);

        queued.get(0).run();

        assertEquals("I want water.", viewModel.getState().getSpokenText());
        assertEquals(1, notifications);
    }
}
