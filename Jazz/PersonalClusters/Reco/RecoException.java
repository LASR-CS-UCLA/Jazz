package Jazz.PersonalClusters.Reco;


/**
 * Base class for all Reco exceptions.
 *
 * @author mathiask@cs.ucla.edu
 */
public class RecoException extends Exception {

  public RecoException(String msg) {
    super(msg);
  }

  public RecoException(String msg, Throwable cause) {
    super(msg, cause);
  }

}
