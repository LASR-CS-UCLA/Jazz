package Jazz.PersonalClusters.Reco;




/**
 * The RecoAgent is the heart of the Personal Cluster recommendation
 * exchange system.  The purpose of the system is to exchange
 * recommendations between programs with little or no user mediation.
 *
 * The purpose of the RecoAgent is to interface with the Jazz layers,
 * handle actual device addresses, multiplex messages and generally
 * hide network transport complexities from programs that just want to
 * exchange recommendation data.
 *
 *
 * @author mathiask@cs.ucla.edu
 */
public class RecoAgent {


  /** 
   * The broadcast address.  Use this to send broadcasts via the
   * sendQuery method.
   */
  public static RecoAddress BROADCAST_ADDRESS = 
    new RecoAddress() {
      public String getPseudonym() { 
        return("*");
      }
      public boolean isBroadcast() {
        return(true);
      }
    };
      


  private static RecoAgent _instance;
  private static final byte[] _lock = new byte[0];



  /**
   * Get the shared (in this JVM anyway) singleton instance of this
   * class.
   */
  public static RecoAgent getInstance() {
    if (_instance == null) {
      synchronized(_lock) {
        if (_instance == null) {
          _instance = new RecoAgent();
        }
      }
    }
    return(_instance);
  }



  /**
   * Send a query towards an address, get a receipt.  Queries are sent
   * asynchonously.  In order to get the reply (if any) you must have
   * a listener registered for replies.  Same for errors.  This method
   * will return right away, queries will be queued internally and
   * sent when appropriate.
   *
   *
   * @param query The query object.
   * @param addr The destination address.
   * @return A receipt of the operation.
   * @throws RecoException if there is an unexpected error.
   */
  public RecoReceipt sendQuery(RRQuery query, RecoAddress addr) 
    throws RecoException
  {
    // keep 2 tables:
    //
    //      receipt|nym   and   nym|listener(s)
    //
    throw new RuntimeException("Method not implemented");
  }


  /**
   * Send a broadcast, get a receipt.  Broadcasts are sent
   * asynchonously, as in queries.  
   *
   *
   * @param data broadcast data message.
   * @return A receipt of the operation.
   * @throws RecoException if there is an unexpected error.
   *
   * @see #sendQuery
   */
  public RecoReceipt sendBroadcast(RRData data) 
    throws RecoException
  {
    throw new RuntimeException("Method not implemented");
  }


  /**
   * Add a listener to the RecoAgent.  The listener will be notified
   * when messages arrive or errors occur.
   *
   * @param nym the pseudonym of the listener (used to route replies).
   * @param listener a listener object.
   * @param monitor if set TRUE the all messages will be sent to the
   * listener, otherwise only replies for which there are outstanding
   * receipts are sent.  All listeners always get every broadcast and
   * every query.
   */
  public void addRecoListener(String nym, 
                              RecoListener listener, 
                              boolean monitor)
  {
    throw new RuntimeException("Method not implemented");
  }


  /**
   * Remove any listeners for the given pseudonym.
   *
   * @param nym the pseudonym.
   */
  public void removeRecoListeners(String nym)
  {
    throw new RuntimeException("Method not implemented");
  }



  /*
   * Loop:
   *
   *  wait for message.
   *  call RecoMessage to decode XML into RecoMessage subclass.
   *  notify(RecoMessage) -> tells the listeners.
   *
   */




}//end class
