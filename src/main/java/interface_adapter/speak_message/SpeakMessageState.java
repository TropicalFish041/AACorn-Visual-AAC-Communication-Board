package interface_adapter.speak_message;

public class SpeakMessageState {

  private String spokenText;
  private String errorMessage;

  public String getSpokenText() {
    return spokenText;
  }

  public void setSpokenText(String spokenText) {
    this.spokenText = spokenText;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}
