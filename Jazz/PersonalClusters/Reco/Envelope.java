package Jazz.PersonalClusters.Reco;




/**
 * This class is an envelope in which we place reco messages
 * that are destined for the Jazz system.
 *
 *
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class Envelope {
    
  private static int __nextid = 1;

  private String __id;
  private RecoAddress __addr;
  private RRMessage __msg;
  private String __qid;

  private static synchronized int nextEnvelopeID() {
    int id = __nextid;
    if (id >= Integer.MAX_VALUE) {
      id = 1;
    }
    else {
      ++__nextid;
    }
    return(id);
  }

  public static Envelope enclose(RecoAddress addr, 
                                 RRMessage msg, 
                                 String qid)
  {
    Envelope env = new Envelope(addr, msg);
    env.__qid = qid;
    env.__id = "E" + nextEnvelopeID() + ":Q" + qid;
    return(env);
  }
  
  public static Envelope enclose(RecoAddress addr,
                                 RRMessage msg)
  {
    Envelope env = new Envelope(addr, msg);
    env.__id = "E" + nextEnvelopeID();
    return(env);
  }

  public String getID() {
    return(__id);
  }

  public RecoAddress getAddress() {
    return(__addr);
  }

  public RRMessage getMessage() {
    return(__msg);
  }

  private Envelope(RecoAddress addr, RRMessage msg)
  {
    __addr = addr;
    __msg = msg;
  }

}//end class "Envelope"
