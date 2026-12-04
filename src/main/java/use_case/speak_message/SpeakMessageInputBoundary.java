package use_case.speak_message;

/** Input boundary for speaking requests and core messages. */
public interface SpeakMessageInputBoundary {

  /** Fixed messages for the Help, Stop and Break shortcuts. */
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

  /** Speaks the current request. */
  void speak();

  /** Speaks a core message without changing the current draft. */
  void speakCore(CoreAction action);
}
