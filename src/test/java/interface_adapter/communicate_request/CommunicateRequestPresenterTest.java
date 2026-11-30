package interface_adapter.communicate_request;

import org.junit.jupiter.api.Test;
import use_case.communicate_request.CommunicateRequestOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommunicateRequestPresenterTest {

    @Test
    void successUpdatesViewModel() {
        CommunicateRequestViewModel viewModel =
                new CommunicateRequestViewModel();

        CommunicateRequestPresenter presenter =
                new CommunicateRequestPresenter(viewModel);

        CommunicateRequestOutputData output =
                new CommunicateRequestOutputData(
                        List.of(
                                new CommunicateRequestOutputData.PictogramItem(
                                        1,
                                        "play",
                                        "play.png")),
                        List.of(new CommunicateRequestOutputData.PictogramItem(2, "ball", "ball.png")),
                        "I want to play.",
                        true);

        presenter.prepareSuccessView(output);

        CommunicateRequestState state =
                viewModel.getState();

        assertEquals(
                "I want to play.",
                state.getPreviewText());

        assertEquals(
                1,
                state.getPictograms().size());

        assertEquals(
                "play",
                state.getPictograms().get(0).getLabel());

        assertEquals(1, state.getLinkedThings().size());
        assertEquals("ball", state.getLinkedThings().get(0).getLabel());

        assertTrue(state.hasSelection());
        assertNull(state.getErrorMessage());
    }

    @Test
    void failureUpdatesErrorMessage() {
        CommunicateRequestViewModel viewModel =
                new CommunicateRequestViewModel();

        CommunicateRequestPresenter presenter =
                new CommunicateRequestPresenter(viewModel);

        presenter.prepareFailView("error");

        assertEquals(
                "error",
                viewModel.getState().getErrorMessage());
    }
}
