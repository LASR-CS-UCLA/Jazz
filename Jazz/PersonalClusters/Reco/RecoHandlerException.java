package Jazz.PersonalClusters.Reco;


/**
 * Thrown by handler methods in RecoListener.
 *
 * @author mathiask@cs.ucla.edu
 */
public class RecoHandlerException extends RecoException {

  /**
   * @param reason the reason for the exception.
   */
  public RecoHandlerException(String reason) {
    super(reason);
  }


  /**
   * @param reason the reason for the exception.
   * @param cause a nested exception.
   */
  public RecoHandlerException(String reason, Throwable cause) {
    super(reason, cause);
  }

}
