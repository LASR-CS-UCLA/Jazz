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
   * This factory method parses an XML formatted reco message into the
   * appropriate RRMessage subclass.
   */
  public static RRMessage parse(Node xml, RecoAddress source) 
    throws RecoException 
  {
    String name = xml.getNodeName();
    if ("reco-query".equals(name)) {
      return(RRQuery.parseQuery(xml, source));
    }
    if ("reco-data".equals(name)) {
      return(RRData.parseData(xml, source));
    }

    throw(new RecoException("Unknown message type: " + name));
  }



  private static final int NO_CORPUS = -1;


  private String _domainID;
  private String _queryID;
  private RecoAddress _srcAddr;
  private String _srcNym;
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
   * Get the source address specified in the reco message.
   *
   * @return the source address in the reco message.
   */
  public RecoAddress getSourceAddress() {
    return(_srcAddr);
  }


  public void setCorpusSize(int s) {
    _corpusSize = (s >= 0) ? s : NO_CORPUS;
  }


  /**
   * Check if the corpus size is specified.
   *
   * @return true if the corpus size is specfied.
   */
  public boolean isCorpusSizeSpecified() {
    return(_corpusSize != NO_CORPUS);
  }


  /**
   * Factory method to create a broadcast message.
   *
   * @param addr the local address.
   * @param domain the domain of the message.
   */
  public static RRData createBroadcast(RecoAddress addr, String domain) {
    RRData d = new RRData(addr, domain);
    return(d);
  }


  /**
   * Subclasses must implement this method to properly notify a
   * listener that a new message has arrived.
   *
   * @param l a listener who may be interested in this message.
   * @throws RecoHandlerException if the listener does.
   */
  public abstract void notifyListener(RecoListener l) 
    throws RecoHandlerException;


  protected RRMessage(RecoAddress source, String domain) {
    _srcAddr = source;
    _domainID = domain;
  }


  /**
   * To be used for parsing only.
   */
  protected RRMessage() { }



  /**
   * Set the query ID.
   */
  protected void setQueryID(String id) {
    _queryID = id;
  }


  /**
   * Get the query ID.
   */
  protected String getQueryID() {
    return(_queryID);
  }

 

  /**
   * Parse attributes common to both reco-query and reco-data.
   */
  protected void parseCommon(Node xml, RecoAddress source) 
    throws RecoException 
  {
    _srcAddr = source;
    _queryID = XML.getTagValue(xml, "queryid");
    _domainID = XML.getTagValue(xml, "domain");
    _srcNym = XML.getTagValue(xml, "hello");
    _srcAddr.setPseudonym(_srcNym);
    setCorpusSize(XML.getTagValueAsInt(xml, "corpus", NO_CORPUS));
  }





}//end class




