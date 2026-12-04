package use_case.caregiver_pin;

/** Output boundary for caregiver PIN management. */
public interface PinOutputBoundary {

  /** Presents the PIN form and any feedback message. */
  void showForm(boolean configured, String message);

  /** Indicates successful caregiver authentication. */
  void prepareSuccessView();
}
