package usecase.customizeboard;

import entity.Pictogram;
import java.util.List;

/** Provides pictogram search results for a keyword. */
public interface PictogramSearchDataAccessInterface {

  /**
   * Searches ARASAAC for pictograms matching the keyword. Returns an empty list if nothing matches.
   *
   * @throws PictogramSearchException if the API cannot be reached
   */
  List<Pictogram> searchPictograms(String keyword) throws PictogramSearchException;
}
