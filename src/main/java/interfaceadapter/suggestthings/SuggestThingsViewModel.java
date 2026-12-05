package interfaceadapter.suggestthings;

import interfaceadapter.ViewModel;

/** The view model for the screen that shows suggested things for an action. */
public class SuggestThingsViewModel extends ViewModel<SuggestThingsState> {

  public static final String VIEW_NAME = "suggest things";

  /** Creates the view model with an empty state. */
  public SuggestThingsViewModel() {
    super(VIEW_NAME);
    setState(new SuggestThingsState());
  }
}
