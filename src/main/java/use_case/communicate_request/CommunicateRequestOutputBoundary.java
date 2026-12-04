package use_case.communicate_request;

/** Output boundary for UC1 - Build a Request. */
public interface CommunicateRequestOutputBoundary {

  /** Presents the available pictograms and updated request. */
  void prepareSuccessView(CommunicateRequestOutputData outputData);

  /** Presents an error without changing the request. */
  void prepareFailView(String errorMessage);
}
