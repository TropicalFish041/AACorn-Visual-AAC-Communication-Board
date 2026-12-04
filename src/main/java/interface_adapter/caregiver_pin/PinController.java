package interface_adapter.caregiver_pin;

import use_case.caregiver_pin.PinInputBoundary;

/** Translates caregiver PIN actions into use-case calls. */
public final class PinController {

  private final PinInputBoundary interactor;

  /** Creates a controller for the caregiver PIN use case. */
  public PinController(PinInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Requests the PIN form. */
  public void open() {
    interactor.open();
  }

  /** Submits the PIN for setup or authentication. */
  public void submit(String pin) {
    interactor.submit(pin);
  }

  /** Submits the current and replacement PINs for validation. */
  public void reset(String currentPin, String newPin) {
    interactor.reset(currentPin, newPin);
  }
}
