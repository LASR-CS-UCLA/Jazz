package Jazz.PersonalClusters.Reco;


/**
 * Thrown by the RecoAgent subsystem to indicate some kind of error in
 * the system.
 *
 * @author mathiask@cs.ucla.edu
 */
public class RecoError {


  public boolean isRelatedTo(RecoReceipt receipt) {
    return false;
  }
  
  public boolean isFatal() {
    return false;
  }

  public boolean isTransient() {
    return false;
  }

}
