package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the data a screen needs to display (its state) and tells the screen when that data changes.
 * Each screen has its own ViewModel and State class.
 *
 * @param <T> the type of state this view model holds
 */
public class ViewModel<T> {

  private final String viewName;
  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private T state;

  /** Creates a view model with the given view name. */
  public ViewModel(String viewName) {
    this.viewName = viewName;
  }

  public String getViewName() {
    return viewName;
  }

  public T getState() {
    return state;
  }

  public void setState(T state) {
    this.state = state;
  }

  /** Tells every listening view that the state has changed. */
  public void firePropertyChange() {
    support.firePropertyChange("state", null, state);
  }

  /** Registers a view to be told when the state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
