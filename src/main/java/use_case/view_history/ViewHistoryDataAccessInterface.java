package use_case.view_history;

import entity.CommunicationMessage;
import java.util.List;

/** Data access for UC4: reads the saved messages. */
public interface ViewHistoryDataAccessInterface {

  /** Returns all saved messages, oldest first. */
  List<CommunicationMessage> getHistory();
}
