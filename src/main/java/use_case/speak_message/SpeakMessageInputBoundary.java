package use_case.speak_message;

public interface SpeakMessageInputBoundary {

  enum CoreAction {
    HELP(-101, "Help", "I need HELP."),
    STOP(-102, "Stop", "Please STOP."),
    BREAK(-103, "Break", "I need a BREAK.");

    private final int id;
    private final String label;
    private final String text;

    CoreAction(int id, String label, String text) {
      this.id = id;
      this.label = label;
      this.text = text;
    }

    public int getId() {
      return id;
    }

    public String getLabel() {
      return label;
    }

    public String getText() {
      return text;
    }
  }

  void speak();

  void speakCore(CoreAction action);
}
