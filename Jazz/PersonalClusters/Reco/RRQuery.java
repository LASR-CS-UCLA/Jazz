package Jazz.PersonalClusters.Reco;

import org.w3c.dom.NodeList;
import org.w3c.dom.Node;



/**
 * Represents a Reco-toReco Query message (either going or coming).
 * 
 *
 * @author mathiask@cs.ucla.edu
 */
public class RRQuery extends RRMessage {

  public static final int TYPE_OR = 0;
  public static final int TYPE_AND = 1;



  public int getStartIndex() {
    return 0;
  }

  public int getMaxResults() {
    return 0;
  }

  public int[] getDesiredPrefLevels() {
    return new int[0];
  }

  public int[] getDesiredSourcePrefLevels() {
    return new int[0];
  }

  public Timeval getScope() {
    return null;
  }

  public int getIncludeType() {
    return 0;
  }

  public int getExcludeType() {
    return 0;
  }

  public NodeList getIncludePayload() {
    return null;
  }

  public NodeList getExcludePayload() {
    return null;
  }


  protected static RRQuery parseQuery(Node xml) throws RecoException {
    RRQuery q = new RRQuery();
    q.parseCommon(xml);
    return(q);
  }



  private RRQuery() { }

}
