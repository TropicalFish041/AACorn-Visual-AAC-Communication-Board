package interfaceadapter.suggestthings;

import usecase.suggestthings.SuggestThingsInputBoundary;
import usecase.suggestthings.SuggestThingsInputData;

/** Called by the customize screen when the caregiver asks for suggestions for an action. */
public class SuggestThingsController {

  private final SuggestThingsInputBoundary interactor;

  /** Creates a controller that sends requests to the given interactor. */
  public SuggestThingsController(SuggestThingsInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Loads suggestions for the action with this id. */
  public void execute(int actionId) {
    interactor.execute(new SuggestThingsInputData(actionId));
  }
}
