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



  /**
   * Placeholder.
   */
  private class ReceiptImpl implements RecoReceipt {

    private int __qid;

    public ReceiptImpl(int qid) {
      __qid = qid;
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
          RRMessage msg = null;
          synchronized(_outputQueue) {
            if (_outputQueue.isEmpty()) {
              _outputQueue.wait();
              if (__keepGoing && (!_outputQueue.isEmpty())) {
                msg = (RRMessage) _outputQueue.removeFirst();
              }
            }
          }
          if (msg != null) {
            sendMessageToJazz(msg);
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

    _sender = new Sender();
    _senderThread = new Thread(_sender);
    _senderThread.setDaemon(true);
    _senderThread.start();    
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

    //
    // TODO:
    //
    //  assign serial number to query
    //  place in outgoing queue
    //  Use other thread to process it.
    //


    return(null);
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
    System.err.println("RecoAgent->Jazz -bcast-\n" 
                       + data);
    return(null);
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
    if (!_listeners.containsKey(nym)) {
      _listeners.put(nym, new ArrayList());
    }
    ArrayList list = (ArrayList) _listeners.get(nym);
    list.add(listener);

    if (monitor) {
      _monitors.add(listener);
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
  private void queueForOutput(RRMessage msg) {
    synchronized(_outputQueue) {
      _outputQueue.addLast(msg);
      _outputQueue.notify();
    }
  }



  /**
   * This method is supposed to send a reco message to the jazz 
   * layer.
   *
   * This should only be called by the "sender" thread.
   */
  private void sendMessageToJazz(RRMessage msg) {
    System.err.println(":::RecoAgent->Jazz::: \n" + msg);

    // If jazz has an error, I need to update some struture...
  }


  /*
   * Loop:
   *
   *  wait for message.
   *  call RecoMessage to decode XML into RecoMessage subclass.
   *  notify(RecoMessage) -> tells the listeners.
   *
   */


}//end class "RecoAgent"



