package Jazz.PersonalClusters.Reco;


import Jazz.Resource.ResourceMessageHandler;
import Jazz.Message.Message;
import Jazz.Message.Query;
import Jazz.Util.Utilities;


/**
 * Wait for messages from Jazz and send them to the RecoAgent.
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class JazzResourceMessageHandler extends ResourceMessageHandler { 



  /*
   * Copied from NetShareQueryHandler, not sure what this does.
   */
  private static final String JAZZ_QUERY_XML =
    "<?xml version=\"1.0\"?>\n" +
    "<RESOURCE>\n" +
    "<TYPE>reco</TYPE>\n" +
    "<OWNER>" + JazzResourceAnnouncer.getOwner() +"</OWNER>\n" +
    "</RESOURCE>";




  private RecoAgent _agent;





  /**
   * Locate a RecoAgent.
   */
  public void init() { 
    setName("reco-MH");
    _agent = RecoAgent.getInstance();
  }


  /**
   * This method is not used.
   */
  public void receiveMessage(Message msg) { 
    throw(new RuntimeException("Programmer error - method not used."));
  }




  public static Query createJazzQuery(RecoAddress destAddr) {
    Query q = new Query(JAZZ_QUERY_XML, null, destAddr.getJazzAddress());
    return(q);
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
        Utilities.debug("Got Jazz messages (len " + newMsg.length + 
                        ") for Reco");

        //        Utilities.debug("Got Jazz messages (len " + newMsg.length + 
        //                        ") for Reco...\n" + 
        //                        new String(jazzQuery.getPayload())); 

        Envelope env = null;
        if(jazzQuery.getType() == 0) {
          _agent.deliver(Envelope.notificationEnvelope());
        } 
        if(jazzQuery.getType() == 3) {
            try {
              env = Envelope.enclose(jazzQuery);
            }
            catch(RecoException e) {
              Utilities.debug("Jazz Message discarded by Reco: " + e.getMessage());
            } 
            if (env != null) {
              _agent.deliver(env);
            }
        }
      }
    }
    catch(Exception e) {
      e.printStackTrace();
      Utilities.error("JazzResouceMessageHandler has failed");
    }
  }

}
