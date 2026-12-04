package interface_adapter.communicate_request;

import use_case.communicate_request.CommunicateRequestInputBoundary;

/** Controller for UC1 - Build a Request. */
public class CommunicateRequestController {

  private final CommunicateRequestInputBoundary interactor;

  /** Creates a controller for the request use case. */
  public CommunicateRequestController(CommunicateRequestInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Requests the current communication board. */
  public void loadBoard() {
    interactor.loadBoard();
  }

  /** Passes the selected pictogram ID to the use case. */
  public void selectPictogram(int pictogramId) {
    interactor.selectPictogram(pictogramId);
  }

  /** Requests removal of the latest selection. */
  public void removeLastSelection() {
    interactor.removeLastSelection();
  }

  /** Requests that the current draft be cleared. */
  public void clearDraft() {
    interactor.clearDraft();
  }
}
