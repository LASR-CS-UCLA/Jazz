package Jazz.PersonalClusters.Music;


import Jazz.PersonalClusters.Reco.RRMessage;
import java.util.List;



/**
 * Simple database abstraction for the music application.  This is a
 * hack to get something working of the demo.  This stores album names
 * along with their genres.
 *
 *
 * 
 * @author mathiask@cs.ucla.edu 
 */
public interface MuDB {


  /**
   * Get the name used to indicate that an entry is self-recommended.
   */
  public String getSelfName();


  /** 
   * Method to search database for for "genres".  
   *
   * @return a list of MuDBEntry objects.
   */
  public List searchByGenre(String genre);


  /**
   * Method to to search for at most max of the most popular titles.
   *
   * @return a list of MuDBEntry objects.
   */
  public List searchForPopular(int max);


  /**
   * Get a list of matching entries based on the passed in 
   * recommender name.
   *
   * @return a list of MuDBEntry objects.
   */
  public List searchByRecommender(String reconame);


  /**
   */  
  public MuDBEntry searchForAlbum(String name);


  /**
   * Add an entry that is not from an external recommender.
   */
  public MuDBEntry addEntry(String album, 
                            String genre, 
                            RRMessage.PrefLevel preflevel);


  /**
   * Add an entry from an external recommender.
   */
  public MuDBEntry addEntry(String album, 
                            String genre, 
                            String recommender,
                            RRMessage.PrefLevel preflevel);



  /**
   * Modify the recommender and preflevel for an entry.
   */
  public void updateRecommendation(Object key, 
                                   String name,
                                   RRMessage.PrefLevel level);


  /**
   * Modify the preflevel for an entry, and make sure that the
   * recommender is set to SELF.
   */
  public void updateRecommendation(Object key, 
                                   RRMessage.PrefLevel level);


  /**
   * Load a db entry based on its row number.
   */
  public MuDBEntry getDBEntryAtRow(int row);


}
