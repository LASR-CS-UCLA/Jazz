package Jazz.PersonalClusters.Music;


import Jazz.PersonalClusters.Reco.RRMessage;


/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public interface MuDBEntry {

  public Object getKey();

  public RRMessage.PrefLevel getPrefLevel();

  public String getAlbumName();
  
  public String getGenre();

  public String getRecommender();

}
