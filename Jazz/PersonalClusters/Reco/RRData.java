package Jazz.PersonalClusters.Reco;

import org.w3c.dom.Node;



/**
 * Represents a reply or broadcast Reco-toReco message (either coming
 * or going). 
 *
 * @author mathiask@cs.ucla.edu
 */
public class RRData extends RRMessage { 
  

  public boolean isReplyTo(RecoReceipt receipt) {
    throw(new RuntimeException("method not implemented"));
  }
  
  public int getHits() {
    return 0;
  }

  public Recommendation getRecommendation(int index) {
    return null;
  }

  public Node getDomainObject(int id) {
    return null;
  }


  protected static RRData parseData(Node xml) throws RecoException {
    return null;
  }

}
