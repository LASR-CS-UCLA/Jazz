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


  void handleClusterDetect() 
    throws RecoHandlerException;

}
