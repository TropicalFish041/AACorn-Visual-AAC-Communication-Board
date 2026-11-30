package use_case.communicate_request;

import entity.CommunicationDraft;
import entity.Pictogram;

import java.util.List;
import java.util.Objects;

/**
 * Implements UC1 - Build a Request.
 */
public class CommunicateRequestInteractor
        implements CommunicateRequestInputBoundary {

    static final String PICTOGRAM_NOT_FOUND =
            "That pictogram is not available on the board.";

    private final CommunicateRequestDataAccessInterface dataAccess;
    private final CommunicateRequestOutputBoundary presenter;
    private final CommunicationDraft draft;

    public CommunicateRequestInteractor(
            CommunicateRequestDataAccessInterface dataAccess,
            CommunicateRequestOutputBoundary presenter,
            CommunicationDraft draft) {

        this.dataAccess =
                Objects.requireNonNull(dataAccess, "dataAccess cannot be null");

        this.presenter =
                Objects.requireNonNull(presenter, "presenter cannot be null");

        this.draft =
                Objects.requireNonNull(draft, "draft cannot be null");
    }

    @Override
    public void loadBoard() {
        presentCurrentState();
    }

    @Override
    public void selectPictogram(int pictogramId) {
        selectFrom(dataAccess.getBoard().getPictograms(), pictogramId);
    }

    @Override
    public void selectLinkedThing(int pictogramId) {
        selectFrom(linkedThings(), pictogramId);
    }

    private void selectFrom(List<Pictogram> choices, int pictogramId) {
        Pictogram pictogram = findPictogram(choices, pictogramId);

        if (pictogram == null) {
            presenter.prepareFailView(PICTOGRAM_NOT_FOUND);
            return;
        }

        draft.addPictogram(pictogram);
        presentCurrentState();
    }

    @Override
    public void removeLastSelection() {
        if (!draft.isEmpty()) {
            draft.removeLastPictogram();
        }

        presentCurrentState();
    }

    @Override
    public void clearDraft() {
        draft.clear();
        presentCurrentState();
    }

    private Pictogram findPictogram(
            List<Pictogram> choices,
            int pictogramId) {

        for (Pictogram pictogram : choices) {
            if (pictogram.getId() == pictogramId) {
                return pictogram;
            }
        }

        return null;
    }

    private List<Pictogram> linkedThings() {
        List<Pictogram> selections = draft.getSelectedPictograms();
        if (selections.isEmpty()) {
            return List.of();
        }
        Pictogram last = selections.get(selections.size() - 1);
        return last.isAction() ? dataAccess.getLinks().getThings(last) : List.of();
    }

    private void presentCurrentState() {
        presenter.prepareSuccessView(new CommunicateRequestOutputData(
                toItems(dataAccess.getBoard().getPictograms()),
                toItems(linkedThings()),
                draft.previewText(),
                !draft.isEmpty()));
    }

    private static List<CommunicateRequestOutputData.PictogramItem> toItems(List<Pictogram> pictograms) {
        return pictograms.stream()
                .map(pictogram -> new CommunicateRequestOutputData.PictogramItem(
                        pictogram.getId(), pictogram.getLabel(), pictogram.getImageLocation()))
                .collect(java.util.stream.Collectors.toList());
    }
}
