package use_case.suggest_things;

/** Implemented by the presenter. */
public interface SuggestThingsOutputBoundary {

  /** Shows the suggestions. */
  void prepareSuccessView(SuggestThingsOutputData outputData);

  /** Shows why no suggestions could be made. */
  void prepareFailView(String errorMessage);
}
