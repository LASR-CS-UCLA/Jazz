package Jazz.PersonalClusters.Reco;



/**
 * This is the primary interface between the RecoAgent and client
 * programs that are using it.  A client must implement one of these
 * listeners and then register it with the agent.
 *
 * <p> 
 *
 * A client need only implement the methods that are of interest.
 * Also, clients should make sure to return from the methods quickly
 * since any delay will hold up processing of incomming reco messages.
 *
 *
 * 
 * @author mathiask@cs.ucla.edu
 */
public interface RecoListener {

  /**
   * Handle a reply message from the network.
   *
   * @param reply the reply message.
   * @throw RecoHandlerException if an unexpected error occurs.
   */
  void handleRecoReply(RRData reply)
    throws RecoHandlerException;


  /**
   * Handle a broadcast message from the network.
   *
   * @param bcast the broadcast message.
   */
  void handleRecoBroadcast(RRData bcast) 
    throws RecoHandlerException;


  /**
   * Handle a query from the network.
   *
   * @param query the query message.
   */
  void handleRecoQuery(RRQuery query) 
    throws RecoHandlerException;


  /**
   * Handle an error that has occured in the reco agent system.  A
   * listener will generally only get errors that are related to some
   * message that has been sent.
   *
   * @param err some details about the error.
   */
  void handleRecoError(RecoError err) 
    throws RecoHandlerException;


  /**
   * This method is called if any other method in this interface
   * throws an exception of any kind.
   *
   * This method must not throw an error-- if it does, it will be
   * ignored by the reco.
   *
   * @param handler the name of the handler method that failed.
   * @param msg the RRMessage that the handler was processing.
   * @param err the exception from the handler.
   */
  void handleRecoHandlerError(String handler, RRMessage msg, Throwable err);

}
