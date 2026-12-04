package interface_adapter.caregiver_pin;

import interface_adapter.ViewModel;

/** Holds the state of the caregiver PIN screen. */
public final class PinViewModel extends ViewModel<PinViewModel.State> {

  /** Creates the view model with an unauthenticated initial state. */
  public PinViewModel() {
    super("pin");
    setState(new State(false, false, " "));
  }

  /** Display state without storing the PIN itself. */
  public static final class State {

    public final boolean configured;
    public final boolean authenticated;
    public final String message;

    /** Creates the display state for PIN setup or authentication. */
    public State(boolean configured, boolean authenticated, String message) {
      this.configured = configured;
      this.authenticated = authenticated;
      this.message = message;
    }
  }
}
