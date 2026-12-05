package usecase.customizeboard;

/** Thrown when pictograms cannot be searched, e.g. the ARASAAC API is unavailable. */
public class PictogramSearchException extends Exception {

  /**
   * Creates an exception describing a failed pictogram search.
   *
   * @param message description of the search failure
   * @param cause underlying exception, or null if there is none
   */
  public PictogramSearchException(String message, Throwable cause) {
    super(message, cause);
  }
}
