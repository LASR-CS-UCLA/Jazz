package Jazz.PersonalClusters.Music;


import java.util.LinkedList;


/**
 * Single threaded state machine for the Music app.
 *
 *
 * @author mathiask@cs.ucla.edu 
 */
public class MuStateMachine implements Runnable {


  /* TODO */
  private class MuEventSendQuery extends MuEvent {

    public void dispatch(MuStateMachine mach) throws Exception { }

  }//end class "MuEventSendQuery"




  private LinkedList _eventQ;


  public MuStateMachine() {
    _eventQ = new LinkedList();
  }



  public void run() {
    try {
      MuEvent evt = null;
      synchronized(_eventQ) {
        if (_eventQ.isEmpty()) {
          _eventQ.wait();
        }
        if (!_eventQ.isEmpty()) {
          evt = (MuEvent) _eventQ.removeFirst();
        }
      }
      if (evt != null) {
        evt.dispatch(this);
      }
    }
    catch(Exception e) {
      e.printStackTrace();
    }
  }



  public void fireEvent(MuEvent e) {
    synchronized(_eventQ) {
      _eventQ.addLast(e);
      _eventQ.notify();
    }
  }


  

  public void handleSendQuery(MuEventSendQuery e) {
    //
    // Extract nym to send to from param.
    // Ask RecoAgent to send a query.
    //
  }


  public void handleRecvQuery(MuEventRecvQuery e) {
    //
    // If the nym in 'e' is "ours" (or has this already been checked?)
    // Search our database for proper entries
    // Generate a return message
    // Tell RecoAgent to send return message
    //
  }


  public void handleSendBcast(MuEventSendBcast e) {
    //
    // The user has requested a brodcast to be sent.
    // Extract nym from arg
    // Extract data to send from database
    // Ask RecoAgent to send it.
    //
    String nym = e.getNym();
    System.err.println("MyStateMachine: ready to send broadcast from " + nym);
  }


  public void handleRecvBcast(MuEventRecvBcast e) {
    //
    // Note the nym on the broadcast.
    // If we have not sent to this nym "lately", then:
    //   Schedule nym for a query by creating a MuEventSendQuery
    // 
    // In any case: 
    //   Check data in the broadcast and possibly update our
    //   database.
    // 
  }


  



}//end class
