package Jazz.PersonalClusters.Reco;


import Jazz.Resource.ResourceMessageHandler;
import Jazz.Message.Message;
import Jazz.Util.Utilities;


/**
 * Wait for messages from Jazz and send them to the RecoAgent.
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class JazzResourceMessageHandler extends ResourceMessageHandler { 

  private RecoAgent _agent;


  /**
   * Locate a RecoAgent.
   */
  public void init() { 
    _agent = RecoAgent.getInstance();
  }


  /**
   * This method is not used.
   */
  public void receiveMessage(Message msg) { 
    throw(new RuntimeException("Programmer error - method not used."));
  }


  /**
   * I will override the default run() behavior becuase the default
   * run behavior is a bit odd.  Here we will just wait for messages,
   * and when we get one we deliver it to reco.
   */
  public void run() {
    try {
      while(true) {
        Utilities.debug("Waiting for incoming Jazz messages for Reco..." + 
                        messageChannel);		
        byte []newMsg = messageChannel.receiveMessage();
        Message jazzQuery = new Message(newMsg);
        Envelope env = null;
        try {
          env = Envelope.enclose(jazzQuery);
        }
        catch(RecoException e) {
          Utilities.debug("Message discarded by Reco: " + e.getMessage());
        } 
        if (env != null) {
          _agent.deliver(env);
        }
      }
    }
    catch(Exception e) {
      e.printStackTrace();
      System.err.println("JazzResouceMessageHandler has failed");
    }
  }

}
