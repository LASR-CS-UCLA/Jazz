package Jazz.PersonalClusters.Reco;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Iterator;
import Jazz.Message.Message;
import Jazz.Resource.ResourceMessageHandler;
import Jazz.Util.Utilities;


/**
 * The RecoAgent is the heart of the Personal Cluster recommendation
 * exchange system.  The purpose of the system is to exchange
 * recommendations between programs with little or no user mediation.
 *
 * <P>
 *
 * The purpose of the RecoAgent class is to interface with the Jazz
 * layers, handle actual device addresses, multiplex messages and
 * generally hide network transport complexities from programs that
 * just want to exchange recommendation data.
 *
 * <p>
 *
 * Clients of the RecoAgent register as listeners of a particular
 * "domain" (or of all domains).  When messages arrive, the proper
 * listeners are notified.
 *
 * <p>
 *
 * Clients can send queries, replies, or broadcasts.  The agent does
 * not attempt to match queries with replies, so if a client sends a
 * reply, he must also be registered as a listener for the proper
 * domain in order to get the reply.  RecoReceipts objects can be used
 * to match a query with a reply.
 *
 * <p>
 *
 * The RecoAgent interfaces with the Jazz layer via a
 * ResourceMessageHandler class.  This must be set using the the
 * <code>setMessageHandler()</code> method.  This interface may
 * change.
 *
 * 
 *
 * @author mathiask@cs.ucla.edu
 */
public class RecoAgent {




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
   * A task to manage the output queue.   The output queue holds
   * messages that are going towards Jazz.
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
        Utilities.error("Reco output thread has died!");
        e.printStackTrace();
      }
    }
  }//end class "Sender"




  /**
   * A task to manage the input queue.  The inputqueue holds messages
   * from, presumably, Jazz.
   */
  private class Dispatcher implements Runnable {    

    private boolean __keepGoing = true;

    public void stop() {
      __keepGoing = false;
      synchronized(_inputQueue) {
        _inputQueue.notify();
      }
    }

    public void run() {      
      try {
        while(__keepGoing) {
          Envelope msg = null;
          synchronized(_inputQueue) {
            if (_inputQueue.isEmpty()) {
              _inputQueue.wait();
              if (__keepGoing && (!_inputQueue.isEmpty())) {
                msg = (Envelope) _inputQueue.removeFirst();
              }
            }
          }
          if (msg != null) {            
            sendMessageToListeners(msg);
          }
        }
      }
      catch(Exception e) {
        // The dispatch thread has died, this is a fatal error.
        // TODO: notify listeners.
        Utilities.error("Reco dispatch thread has died!");
        e.printStackTrace();
      }
    }
  }//end class "Sender"


  
  private static final int PORT = 31338;
  
  private static RecoAgent _instance;
  private static final byte[] _lock = new byte[0];
  private static ResourceMessageHandler _handler = null;

  private static int _idspinner = 0;
  private static final byte[] _idlock = new byte[0];
  

  // A semaphore for locking the listener and monitor tables.
  private final byte[] _listenerlock = new byte[0];
  

  // Maps domainID's to ArrayLists of RecoListeners
  private HashMap _listeners;
    
  // A list of RecoListeners
  private ArrayList _monitors;

  // A list of Envelopes
  private LinkedList _outputQueue;

  private Sender _sender;
  private Thread _senderThread;

  // A list of RRMessages
  private LinkedList _inputQueue;

  private Dispatcher _dispatcher;
  private Thread _dispatchThread;



  

  /**
   * Get the shared (in this JVM anyway) singleton instance of this
   * class.  Note that the the MessageHandler must be set for this
   * object to be useful.
   *
   * @throws RuntimeException if something really bad happens.
   */
  public static RecoAgent getInstance() {
    if (_instance == null) {
      synchronized(_lock) {
        if (_instance == null) {
          try {
            _instance = new RecoAgent();
          }
          catch(RecoException e) {
            e.printStackTrace();
            throw(new RuntimeException("Reco failed on create."));
          }
        }
      }
    }
    return(_instance);
  }



  /**
   * The RecoAgent is connected to the Jazz system through a message
   * handler.  The natural message handler to use is the
   * <code>JazzResourceMessageHandler</code>.  The RecoAgent object is
   * useless until a message handler has been attached.
   *
   * <p>
   *
   * Also, to keep confusion to a minimum, you cannot change the
   * message handler once it has been assigned.  Only the first
   * call to this method does anything.
   *
   * @param h a ResourceMessageHandler object.
   */
  public static void setMessageHandler(ResourceMessageHandler h) {
    getInstance().setHandler(h);
  }


  private void setHandler(ResourceMessageHandler h) {
    if (_handler == null) {
      _handler = h;
    }
  }


  private RecoAgent() throws RecoException {
    _listeners = new HashMap();
    _monitors = new ArrayList();
    _outputQueue = new LinkedList();

    _sender = new Sender();
    _senderThread = new Thread(_sender, "reco-send");
    _senderThread.setDaemon(true);
    _senderThread.start();    

    _inputQueue = new LinkedList();
    
    _dispatcher = new Dispatcher();
    _dispatchThread = new Thread(_dispatcher, "reco-dispatch");
    _dispatchThread.setDaemon(true);
    _dispatchThread.start();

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
    Utilities.status("Preparing to send a query: Q: " + query + 
                     ", A: " + addr);
    String qid = nextQueryID();
    query.setQueryID(qid);
    Envelope e = Envelope.enclose(addr, query);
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
   */
  public RecoReceipt sendBroadcast(RRData data) 
    throws RecoException
  {
    Utilities.debug("Preparing to send a broadcast");
    Envelope e = Envelope.enclose(AddressImpl.BCAST_ADDR, data);
    RecoReceipt r = queueForOutput(e);
    return(r);
  }


  /**
   * Send a reply... UNDER CONSTRUCTION.
   *
   *
   * @return A receipt of the operation.
   * @throws RecoException if there is an unexpected error.
   */
  public RecoReceipt sendReply(RRQuery query, RRData reply) 
    throws RecoException
  {
    Utilities.debug("Preparing to send a reply");
    reply.setQueryID(query.getQueryID());
    //    Envelope e = Envelope.enclose(query.getSourceAddress(), reply);
    Envelope e = Envelope.enclose(AddressImpl.BCAST_ADDR, reply);
    RecoReceipt r = queueForOutput(e);
    return(r);
  }


  /**
   * Add a listener to the RecoAgent.  The listener will be notified
   * when messages arrive or errors occur.
   *
   * @param domainID the domain that the listener is interested in.
   * The special value "*" will match any domain.
   * @param listener a listener object.
   */
  public void addRecoListener(String domainID, 
                              RecoListener listener)
  {
    synchronized(_listenerlock) {
      if (domainID.equals("*")) {
        _monitors.add(listener);
      }
      else {
        if (!_listeners.containsKey(domainID)) {
          _listeners.put(domainID, new ArrayList());
        }
        ArrayList list = (ArrayList) _listeners.get(domainID);
        list.add(listener);
      }
    }
  }



  /**
   * Notify the reco system that an external cluster has been
   * detected.  This is usually called from the Jazz message handler
   * thread.
   *
   */
  public void externalClusterDetected() {
    Utilities.status("RECO: External cluster detect!");
    
  }


  /**
   * Deliver a message from the Jazz layer to any RecoListeners.
   *
   * @param msg a message from the Jazz layer.
   */
  public void deliver(Envelope msg) {
    Utilities.status("RECO: New message from Jazz!");         
    synchronized(_inputQueue) {
      _inputQueue.addLast(msg);
      _inputQueue.notify();
    }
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
    Utilities.status(":::RecoAgent->Jazz:::");

    // TODO: If an error occurs here, I need to send the appropriate
    // message to a listener.
    
    Message jm = env.getJazzMessage();
    _handler.sendMessage(jm);
  }


  /**
   * This method forwards a message from the Jazz (presumably) system
   * to any listeners.  
   *
   * This method should only be called from the dispatch thread.
   */
  private void sendMessageToListeners(Envelope en) {
    Utilities.status(":::Jazz->RecoAgent:::");

    // 
    // HACK-> need to figure out how to deal with this notification
    // thing.
    //    
    if (!en.isNotification()) {

      RRMessage msg = en.getRRMessage();

      synchronized(_listenerlock) {
        // First, tell all monitors
        for(Iterator i = _monitors.iterator(); i.hasNext(); ) {          
          try {
            msg.notifyListener((RecoListener) i.next());
          }
          catch(Exception e) {
            // TODO: Deal with errors better.
            e.printStackTrace();
          }
        }
        
        //
        // Tell any interested domain people.
        //
        String dom = msg.getDomainID();
        if (dom != null) {
          ArrayList listeners = (ArrayList) _listeners.get(dom);
          if (listeners != null) {
            for(Iterator i = listeners.iterator(); i.hasNext(); ) {
              try {
                msg.notifyListener((RecoListener) i.next());
              }
              catch(Exception e) {
                // TODO: Deal with errors better.
              e.printStackTrace();
              }
            }
          }
        }
      }
    }
    else {
      /* HACK : Deal with notification Envelope */
      Utilities.debug("Dispatching a notification event");
      synchronized(_listenerlock) {
        for(Iterator i = _listeners.keySet().iterator(); i.hasNext(); ) {
          String dom = (String) i.next();
          ArrayList listeners = (ArrayList) _listeners.get(dom);
          for(Iterator itr = listeners.iterator(); itr.hasNext(); ) {
            try {
              ((RecoListener) itr.next()).handleClusterDetect();
            }
            catch(Exception e) {
              e.printStackTrace();
            }
          }
        }
      }
    }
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



