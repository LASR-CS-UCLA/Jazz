package Jazz.PersonalClusters.Reco;


import org.w3c.dom.Node;
import org.w3c.dom.NodeList;



/**
 * Base class for all Reco-to-Reco message types: broadcast, reply,
 * and query.
 *
 *
 * @author mathiask@cs.ucla.edu
 */
public abstract class RRMessage {


  /**
   * The preference level types.  These are used in query and data
   * messages.
   */
  public static class PrefLevel {
    public static PrefLevel NOT_VETTED = new PrefLevel(0);
    public static PrefLevel KINDA_LIKE_IT = new PrefLevel(1);
    public static PrefLevel LOVE_IT = new PrefLevel(2);

    private static PrefLevel[] __levels = 
    { NOT_VETTED, KINDA_LIKE_IT, LOVE_IT };

    private int __level;

    private PrefLevel(int i) {
      __level = i;
    }

    public static PrefLevel parse(String pl) throws RecoException {
      try {
        int i = Integer.parseInt(pl);
        if ((i>= 0) && (i < __levels.length)) {
          return(__levels[i]);
        }
      }
      catch(NumberFormatException e) {
        ;
      }
      throw(new RecoException("Invalid PrefLevel: " + pl));
    }
    
    public boolean equals(Object o) {
      if (o == this) {
        return true;
      }
      return((o instanceof PrefLevel) && 
             ((PrefLevel)o).__level == __level);
    }      

    public String toString() {
      return(Integer.toString(__level));
    }

  }//end class "PrefLevel"


  /**
   * This is a placeholder class until I figure out
   * how name resolution will work.
   */
  private class DummyAddress implements RecoAddress {
    private String __nym;
    public DummyAddress(String nym) {
      __nym = nym;
    }
    public String getPseudonym() {
      return(__nym);
    }
    public boolean isBroadcast() { 
      return false; 
    }
    public String toString() {
      return(getPseudonym());
    }
  }//end class "DummyAddress"



  /** 
   * This factory method parses an XML formatted reco message into the
   * appropriate RRMessage subclass.
   */
  public static RRMessage parse(Node xml) throws RecoException {
    String name = xml.getNodeName();
    if ("reco-query".equals(name)) {
      return(RRQuery.parseQuery(xml));
    }
    if ("reco-data".equals(name)) {
      return(RRData.parseData(xml));
    }

    throw(new RecoException("Unknown message type: " + name));
  }



  private String _domainID;
  private String _queryID;
  private RecoAddress _srcAddr;
  private int _corpusSize;


  /**
   * Convert the message into XML format suitable for transmission.
   *
   * @return the message wrapped up in a node.
   */
  public Node toXML() {
    throw(new RuntimeException("method not implemented"));
  }


  /**
   * Get the value of the domain id.
   */
  public String getDomainID() {
    return(_domainID);
  }


  /**
   * Get the source address (pseudonym) in specified in the reco
   * message.
   *
   * @return the source address in the reco message.
   */
  public RecoAddress getSourceAddress() {
    return(_srcAddr);
  }


  


  /**
   * Parse attributes common to both reco-query and reco-data.
   */
  protected void parseCommon(Node xml) throws RecoException {
    _queryID = XML.getTagValue(xml, "queryid");
    _domainID = XML.getTagValue(xml, "domain");
    String nym = XML.getTagValue(xml, "hello");
    if (nym != null) {
      _srcAddr = new DummyAddress(nym);
    }
  }



}//end class




