package interface_adapter.speak_message;

import interface_adapter.ViewModel;

public class SpeakMessageViewModel extends ViewModel<SpeakMessageState> {

  public static final String VIEW_NAME = "speakMessage";

  public SpeakMessageViewModel() {
    super(VIEW_NAME);
    setState(new SpeakMessageState());
  }
}
