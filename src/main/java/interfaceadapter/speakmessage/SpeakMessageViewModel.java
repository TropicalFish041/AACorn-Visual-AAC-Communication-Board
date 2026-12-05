package interfaceadapter.speakmessage;

import interfaceadapter.ViewModel;

public class SpeakMessageViewModel extends ViewModel<SpeakMessageState> {

  public static final String VIEW_NAME = "speakMessage";

  public SpeakMessageViewModel() {
    super(VIEW_NAME);
    setState(new SpeakMessageState());
  }
}
