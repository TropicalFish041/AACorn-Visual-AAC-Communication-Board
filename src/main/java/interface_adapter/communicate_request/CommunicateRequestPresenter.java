package interface_adapter.communicate_request;

import use_case.communicate_request.CommunicateRequestOutputBoundary;
import use_case.communicate_request.CommunicateRequestOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Presenter for UC1 - Build a Request.
 */
public class CommunicateRequestPresenter
        implements CommunicateRequestOutputBoundary {

    private final CommunicateRequestViewModel viewModel;

    public CommunicateRequestPresenter(
            CommunicateRequestViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            CommunicateRequestOutputData outputData) {

        CommunicateRequestState state = viewModel.getState();

        state.setPictograms(toItems(outputData.getAvailablePictograms()));
        state.setLinkedThings(toItems(outputData.getLinkedThings()));
        state.setPreviewText(outputData.getPreviewText());
        state.setHasSelection(outputData.hasSelection());
        state.setErrorMessage(null);

        viewModel.firePropertyChange();
    }

    private static List<CommunicateRequestState.PictogramItem> toItems(
            List<CommunicateRequestOutputData.PictogramItem> pictograms) {
        List<CommunicateRequestState.PictogramItem> items = new ArrayList<>();
        for (CommunicateRequestOutputData.PictogramItem item : pictograms) {
            items.add(new CommunicateRequestState.PictogramItem(
                    item.getId(), item.getLabel(), item.getImageLocation()));
        }
        return items;
    }

    @Override
    public void prepareFailView(String errorMessage) {
        CommunicateRequestState state = viewModel.getState();

        state.setErrorMessage(errorMessage);

        viewModel.firePropertyChange();
    }
}
