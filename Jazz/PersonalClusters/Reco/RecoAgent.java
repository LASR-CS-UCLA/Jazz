package Jazz.PersonalClusters.Reco;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedList;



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
   * Placeholder for the broadcast address: I'm not sure yet how
   * addresses will work.
   *
   * This address has to make sense to jazz.
   */
  private RecoAddress BCAST_ADDR =
    new RecoAddress() {
      public String getPseudonym() {
        return("*");
      }      
      public String toString() {
        return(getPseudonym());
      }
    };


  /**
   * Placeholder-- until I figure out how to use receipts.
   */
  private class ReceiptImpl implements RecoReceipt {

    private String __id;

    public ReceiptImpl(String id) {
      __id = id;
    }

    public String toString() {
      return(__id);
    }

  }//end class "ReceiptImpl"



  /**
   * A task to manage the output queue.  
   */
  private class Sender implements Runnable {    

    private boolean __keepGoing = true;

    public void stop() {
      __keepGoing = false;
      synchronized(_outputQueue) {
        _outputQueue.notify();
      }
    }

    public void run() {      
      try {
        while(__keepGoing) {
          Envelope env = null;
          synchronized(_outputQueue) {
            if (_outputQueue.isEmpty()) {
              _outputQueue.wait();
              if (__keepGoing && (!_outputQueue.isEmpty())) {
                env = (Envelope) _outputQueue.removeFirst();
              }
            }
          }
          if (env != null) {            
            sendMessageToJazz(env);
          }
        }
      }
      catch(Exception e) {
        // The output thread has died, this is a fatal error.
        // TODO: notify listeners.
        System.err.println("Reco output thread has died!");
        e.printStackTrace();
      }
    }
  }//end class "Sender"


    

  private static RecoAgent _instance;
  private static final byte[] _lock = new byte[0];

  private static int _idspinner = 0;
  private static final byte[] _idlock = new byte[0];
  
  private HashMap _listeners;
  private ArrayList _monitors;

  private LinkedList _outputQueue;
  private Sender _sender;
  private Thread _senderThread;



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



  private RecoAgent() {
    _listeners = new HashMap();
    _monitors = new ArrayList();
    _outputQueue = new LinkedList();

    _sender = new Sender();
    _senderThread = new Thread(_sender);
    _senderThread.setDaemon(true);
    _senderThread.start();    
  }


  /**
   * Construct a local reco address using the given psudonym.
   */
  public RecoAddress getLocalAddress(String nym) {
    return(new AddressImpl(nym));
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
    String qid = nextQueryID();
    query.setQueryID(qid);
    Envelope e = Envelope.enclose(addr, query, qid);
    RecoReceipt r = queueForOutput(e);
    return(r);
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
    Envelope e = Envelope.enclose(BCAST_ADDR, data);
    RecoReceipt r = queueForOutput(e);
    return(r);
  }


  /**
   * Add a listener to the RecoAgent.  The listener will be notified
   * when messages arrive or errors occur.
   *
   * @param nym the pseudonym of the listener (used to route replies), 
   * the special value "*" will match any nym.
   * @param listener a listener object.
   */
  public void addRecoListener(String nym, 
                              RecoListener listener)
  {
    if (nym.equals("*")) {
      _monitors.add(listener);
    }
    else {
      if (!_listeners.containsKey(nym)) {
        _listeners.put(nym, new ArrayList());
      }
      ArrayList list = (ArrayList) _listeners.get(nym);
      list.add(listener);
    }
  }


  /**
   * Remove any listeners for the given pseudonym.
   *
   * @param nym the pseudonym.
   */
  public void removeRecoListeners(String nym)
  {
    _listeners.remove(nym);
  }



  /**
   * Queue a message for delivery to Jazz.
   */
  private RecoReceipt queueForOutput(Envelope msg) {
    synchronized(_outputQueue) {
      _outputQueue.addLast(msg);
      _outputQueue.notify();
    }
    return(new ReceiptImpl(msg.getID()));
  }



  /**
   * This method is supposed to send a reco message to the jazz 
   * layer.
   *
   * This should only be called by the "sender" thread.
   *
   *
   * @param env an Envelope with a message in it.
   */
  private void sendMessageToJazz(Envelope env) {
    System.err.println(":::RecoAgent->Jazz::: \n" + 
                       "     id: " + env.getID() + "\n" +
                       "   addr: " + env.getAddress() + "\n" +
                       "    msg: " + env.getMessage());

    // If an error occurs here, I need to send the appropriate message
    // to a listener.
    
    System.err.println("NOP- Missing jazz interface!");
  }



  /**
   * Calculate and return the next query id.
   */
  private static String nextQueryID() {
    long id = (System.currentTimeMillis() * 10);
    synchronized(_idlock) {
      id += _idspinner;
      ++_idspinner;
      if (_idspinner > 10) {
        _idspinner = 0;
      }
    }
    return(Long.toString(id));
  }


}//end class "RecoAgent"



