package Jazz.PersonalClusters.Reco;


import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import Jazz.Util.Utilities;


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

    /**
     * Check if this PrefLevel is higher than the given one.
     */
    public boolean isHigherThan(RRMessage.PrefLevel level) {
      if (level == null) {
        return(true);
      }
      if (level == this) {
        return(false);
      }
      return(__level > level.__level);
    }

    public String toString() {
      return(Integer.toString(__level));
    }

    public String toPrettyString() {
      switch(__level) {
      case 0:
        return("not vetted");
      case 1:
        return("kinda like it");
      case 2:
        return("love it");
      default:
        return("n/a");
      }
    }

  }//end class "PrefLevel"



  /** 
   * This factory method parses an XML formatted reco message into the
   * appropriate RRMessage subclass.  This is a framework method that
   * ends up calling either RRQuery.parseQuery() or
   * RRData.parseData().  It is expected that those method will each
   * call parseCommon() in this class as their first activity.
   *
   * @param xml the message as a DOM
   * @param source the source of the message
   *
   * @throw RecoException if something goes wrong.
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



  private static DocumentBuilder _builder;


  /*
   * Class initialization.  This could throw a runtime exception.
   */
  static {
    try {
      _builder = XML.createLenientBuilder();
    }
    catch(XML.XMLException e) {
      throw(new RuntimeException("RRMessage failed to get XML builder"));
    }
  }



  private static final int NO_CORPUS = -1;

  private String _domainID;
  private String _queryID;
  private RecoAddress _srcAddr;
  private String _srcNym;
  private int _corpusSize;




    
  /**
   * Construct a minimal RRMessage that includes the name of the
   * sender and the domain of the message.  Subclasses should provide
   * set methods to add more detail to the message.
   *
   * @param mynym the name of the sender.
   * @param domainID the domain identifier (eg, "music").
   */
  public RRMessage(String mynym, String domainID) throws RecoException {
    init();
    _domainID = domainID;
    _srcNym = mynym;
    _srcAddr = RecoResolver.getInstance().getLocalAddress(_srcNym);
  }
  




  /**
   * Convert the message into XML format suitable for transmission.
   * This is another framework method that will fill in the XML
   * preamble and then make a call to subclassAddXML() before
   * finishing off the XML.
   *
   *
   * @return the message wrapped up in a node.
   *
   * @throws RecoException if the message cannot be properly converted to
   * XML.
   */
  public final Node toXML() throws RecoException {
    StringBuffer buf = new StringBuffer();
    subclassAddXMLBlockStart(buf);
    setIfNotNull(_queryID, buf, "queryid");
    setIfNotNull(_srcNym, buf, "hello");
    setIfNotNull(_domainID, buf, "domain");
    setIfNot(_corpusSize, NO_CORPUS, buf, "corpus");
    
    subclassAddXML(buf);
    
    subclassAddXMLBlockEnd(buf);

    if (Utilities.isDebug()) {
      Utilities.debug("RRMessage: toXML()\n" + buf.toString() + "\n");
    }
    
    synchronized(_builder) {
      try {
        System.err.println("\n\nBEGIN-------------------------------\n");
        System.err.println(buf.toString());
        System.err.println("\n-------------------------------END\n\n");

        Node n = XML.snippetToNode(buf.toString(), _builder);
        return(n);
      }
      catch(XML.XMLException e) {
        throw(new RecoException("Problem during XML conversion", e));
      }
    }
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
   * Get the source pseudonym of this message.  This is the one passed
   * to the constructor or specified in the "hello" block.
   *
   * @return the creator of the message.
   */
  public String getNym() {
    return(_srcNym);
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




  /**
   * To be used for parsing only.
   */
  protected RRMessage() { 
    init();
  }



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
   *
   * <p>
   *
   * This is a framework method: we expect the subclasses to call this
   * as part of their parse() routines.
   *
   * @param xml XML structure containing a reco message.
   * @param source the source address of the xml.
   */
  protected void parseCommon(Node xml, RecoAddress source) 
    throws RecoException 
  {

    //
    // Source does not contain the pseudonym since we are only just
    // now going to parse it.
    //
    _srcAddr = source;

    _queryID = XML.getTagValue(xml, "queryid");
    _domainID = XML.getTagValue(xml, "domain");
    _srcNym = XML.getTagValue(xml, "hello");
    
    if (! _srcNym.equals(_srcAddr.getPseudonym())) {
      //
      // A different pseudonym than expected.  For now just create
      // a new address.
      //
      _srcAddr = RecoResolver.getInstance().createAddress(_srcAddr, _srcNym);
    }
    setCorpusSize(XML.getTagValueAsInt(xml, "corpus", NO_CORPUS));
  }


  /**
   * Subclasses must implement this method and use it to add their
   * specific XML tags to the XML string passed in.  This is a
   * framework method; it is called by RRMessage.toXML().
   *
   * @param partial a partially complete XML structure in string form.
   * Child is free to add to this.  When this method returns, toXML()
   * will finish off the XML block in and return it.
   *
   * @throws RecoException if it is not possible to convert to XML.
   */
  protected abstract void subclassAddXML(StringBuffer partial)
    throws RecoException;


  /**
   * Subclasses must implement this method and use it to add their
   * specific XML opening tag(s) to an XML string passed in.  This is
   * a framework method; it is called by RRMessage.toXML().
   *
   * @param buf a fresh buffer to start the XML string in.
   *
   * @throws RecoException if it is not possible to convert to XML.
   */
  protected abstract void subclassAddXMLBlockStart(StringBuffer buf)
    throws RecoException;


  /**
   * Subclasses must implement this method and use it to add their
   * specific XML closing tag(s) to the XML string passed in.  This is a
   * framework method; it is called by RRMessage.toXML().
   *
   * @param partial a partially complete XML structure in string form.
   * Child is should to add to this.
   *
   * @throws RecoException if it is not possible to convert to XML.
   */
  protected abstract void subclassAddXMLBlockEnd(StringBuffer buf)
    throws RecoException;


  /**
   * Create an XML tag if the specified object is not null.
   *
   * @param v the object to put in the tag unless it is null.
   * @param buf the buffer to add the tag to (MODIFIED).
   * @param tag the tag name.
   */
  protected void setIfNotNull(Object v, StringBuffer buf, String tag) {
    if (v != null) {
      buf.append("<").append(tag).append(">").append(v.toString());
      buf.append("</").append(tag).append(">\n");
    }
  }


  /**
   * Create an XML tag if the specified integer value is not equal to
   * the skip value.
   *
   * @param v an interger value.
   * @param skipv the "skip" value.  A tag will only be created in buf
   * if <code>(v not equal skipv)</code>.
   * @param buf the buffer to add the tag to (MODIFIED).
   * @param tag the tag name.
   */
  protected void setIfNot(int v, int skipv, StringBuffer buf, String tag) {
    if (v != skipv) {
      buf.append("<").append(tag).append(">").append(Integer.toString(v));
      buf.append("</").append(tag).append(">\n");
    }
  }


  /**
   * Helper method provided to subclasses to convert an XML block
   * into a Node object using our shared builder.
   *
   * @param snippet the XML snippet.
   * @return a Node object.
   * @throws RecoException if parsing fails.
   */
  protected Node snippetToNode(String snippet) throws XML.XMLException {
    synchronized(_builder) {
      return(XML.snippetToNode(snippet, _builder));
    }
  }



  /**
   * Initialization routine: to be called from all constructors.
   */
  private void init() {
    _domainID = null;
    _queryID = null;
    _srcAddr = null;
    _srcNym = null;
    _corpusSize = NO_CORPUS;
  }



}//end class




