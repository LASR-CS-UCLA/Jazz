package Jazz.PersonalClusters.Reco;

/**
 * Holds recommendation data that describes a domain object.
 *
 *
 * @author mathiask@cs.ucla.edu
 */
public class Recommendation {


  private int _id;
  private int _plevel;
  private int _srcPlevel;
  private String _who;
  private String _srcNym;

  /**
   * Create a Recommendation data object.
   *
   * @param oid the object identifier that this recommendation object
   * describes.
   * @param who the pseudonym of the immediate recommender.
   * @param level the immeidiate receommendation level.
   * @param src the pseudonym of the one-step-removed recommender.
   * @param srcLevel the one-step-removed recommendation level.
   */
  public Recommendation(int oid, 
                        String who,
                        int level, 
                        String src, 
                        int srclevel) {
    _id = oid;
    _plevel = level;
    _srcPlevel = srclevel;
    _srcNym = src;
    _who = who;
  }
  

  public int getObjectID() {
    return _id;
  }


  public String getRecommenderPseudonym() {
    return(_who);
  }    


  public int getPrefLevel() {
    return _plevel;
  }


  public int getSourcePrefLevel() {
    return _srcPlevel;
  }


  public String getSourcePseudonym() {
    return _srcNym;
  }

}

