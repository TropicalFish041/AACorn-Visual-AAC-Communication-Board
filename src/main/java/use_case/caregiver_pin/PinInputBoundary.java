package use_case.caregiver_pin;

/** Input boundary for caregiver PIN management. */
public interface PinInputBoundary {

  /** Opens the PIN setup or authentication form. */
  void open();

  /** Sets the initial PIN or checks the submitted PIN. */
  void submit(String pin);

  /** Checks the current PIN before saving a valid replacement. */
  void reset(String currentPin, String newPin);
}
