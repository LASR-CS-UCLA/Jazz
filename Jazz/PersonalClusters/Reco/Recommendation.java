package Jazz.PersonalClusters.Reco;

/**
 * Holds recommendation data that describes a domain object.
 *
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
    _id = oid;
    _type = type;
    _plevel = level;
    _srcPlevel = srclevel;
    _srcNym = src;
    _who = who;
  }
  

  public int getObjectID() {
    return _id;
  }


  public String getPseudonym() {
    return(_who);
  }    


  public RRMessage.PrefLevel getPrefLevel() {
    return _plevel;
  }


  public String getSourcePseudonym() {
    return _srcNym;
  }

  public RRMessage.PrefLevel getSourcePrefLevel() {
    return _srcPlevel;
  }

  public String getTypeID() {
    return(_type);
  }

}

