package Jazz.PersonalClusters.Reco;

/**
 * Holds recommendation data that describes a domain object.
 *
 *
 * @see Jazz.PersonalClusters.Reco.RRData
 *
 * @author mathiask@cs.ucla.edu
 */
public class Recommendation {


  private int _id;
  private String _type;
  private RRMessage.PrefLevel _plevel;
  private RRMessage.PrefLevel _srcPlevel;
  private String _who;
  private String _srcNym;


  /**
   * Create a Recommendation data object without any of the
   * one-step-removed data.
   *
   * @param oid the object identifier that this recommendation object
   * describes.
   * @param type some kind of domain type identifier.
   * @param who the pseudonym of the immediate recommender.
   * @param level the immeidiate receommendation level.
   */
  public Recommendation(int oid, 
                        String type,
                        String who,
                        RRMessage.PrefLevel level)
  {
    this(oid, type, who, level, null, null);
  }


  /**
   * Create a Recommendation data object.
   *
   * @param oid the object identifier that this recommendation object
   * describes.
   * @param type some kind of domain type identifier.
   * @param who the pseudonym of the immediate recommender.
   * @param level the immeidiate receommendation level.
   * @param src the pseudonym of the one-step-removed recommender.
   * @param srcLevel the one-step-removed recommendation level.
   */
  public Recommendation(int oid, 
                        String type,
                        String who,
                        RRMessage.PrefLevel level, 
                        String src, 
                        RRMessage.PrefLevel srclevel) 
  {
    if (type == null) {
      throw(new NullPointerException("type cannot be null"));
    }
    if (who == null) {
      throw(new NullPointerException("who cannot be null"));
    }
    if (level == null) {
      throw(new NullPointerException("pref-level cannot be null"));
    }

    _id = oid;
    _type = type;
    _plevel = level;
    _srcPlevel = srclevel;
    _srcNym = src;
    _who = who;
  }
  

  /**
   * Get the object id.
   *
   * @return the object id
   */
  public int getObjectID() {
    return _id;
  }


  /**
   * Get the pseudonym of the recommender.
   *
   * @return a pseudonym.
   */
  public String getPseudonym() {
    return(_who);
  }    


  /**
   * Get the preference level of the recommender.
   *
   * @return the preference level.
   */
  public RRMessage.PrefLevel getPrefLevel() {
    return _plevel;
  }


  /**
   * Get the pseudonym of the one who recommended the item to
   * the recommender, if specified.
   *
   * @return the one-step-removed recommender or null.
   */
  public String getSourcePseudonym() {
    return _srcNym;
  }


  /**
   * Get the pref level of the one who recommended the item to
   * the recommender, if specified.
   *
   * @return the one-step-removed pref level or null.
   */
  public RRMessage.PrefLevel getSourcePrefLevel() {
    return _srcPlevel;
  }


  /**
   * Get the type identifier for this recommendation.
   */
  public String getTypeID() {
    return(_type);
  }

}//end class

