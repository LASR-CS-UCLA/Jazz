package Jazz.PersonalClusters.Reco;

import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;




/**
 * Represents a reply or broadcast Reco-toReco message (either coming
 * or going). 
 *
 * @author mathiask@cs.ucla.edu
 */
public class RRData extends RRMessage { 


  private static final int NO_ID = -1;


  /* A list of Recommendation objects */
  private List _metas;

  /* Map object ID's to indexes in _domains */
  private HashMap _domainMap;

  /* The domain-item nodes */
  private ArrayList _domains;
  




  /**
   * Construct a minimal data message that includes the name of the
   * sender and the domain of the message.  Use the various set/add
   * methods to add more detail to the data.
   *
   * @param mynym the name of the sender.
   * @param domainID the domain identifier (eg, "music").
   *
   * @throws RecoException if initialization fails.
   */
  public RRData(String nym, String domain) throws RecoException {
    super(nym, domain);
    init();
  }



  /**
   * Add a single recommendation to this data message.
   *
   * @param level the pref level of this recommendation.
   * @param typeID some type identifier of the passed XML.
   * @param xmlstr an arbitrary XML block to include.
   */
  public void addRecommendation(PrefLevel level,
                                String typeID,
                                String xmlblock)
    throws RecoException
  {
    try {
      Node n = snippetToNode(xmlblock);
      
      // TODO: Check that node.id == oid

      int sz = _domains.size();
      _domains.add(n);
      _domainMap.put(new Integer(sz), new Integer(sz));

      Recommendation reco = new Recommendation(sz, typeID, getNym(), level);
      _metas.add(reco);
    }
    catch(XML.XMLException e) {
      throw(new RecoException("XML parsing failure", e));
    }    
  }
                                
    


  /**
   * A data message might be a reply to a query, this checks to see if
   * that is the case for this one.
   */
  public boolean isReplyTo(RecoReceipt receipt) {
    throw(new RuntimeException("method not implemented"));
  }


  /**
   * A data message might contain a list of domain specific items, if
   * so, then it also contains meta about them.  This method returns
   * the metadata associated with a particular item in the list.
   *
   * @param index indicates the index in the list of the domain item
   * whose meta-data should be returned.  The indexing runs from
   * <tt>0</tt> to <tt>1 - getListSize()</tt>
   *
   * @see #getListSize()
   */
  public Recommendation getRecommendation(int index) {
    return((Recommendation) _metas.get(index));
  }


  
  /**
   * A data message might contain a list of domain specific items as
   * XML nodes.  This method returns one of the items in that list.
   *
   * @param id The id of the domain object.
   * @return the raw domain XML or null if there is no domain object
   * with the specified id.
   *
   * @see #getListSize()
   */
  public Node getDomainObjectByID(int id) {
    Integer key = new Integer(id);
    Integer index = (Integer) _domainMap.get(key);
    if (index == null) {
      return(null);
    }
    return((Node) _domains.get(index.intValue()));
  }


  /**
   * Get the number of items in the domain object and recommendation
   * object list list.
   *
   * @return the number of items in the domain object list.
   */
  public int getListSize() {
    return(_metas.size());
  }


  /**
   * We are either a broadcast or a reply.  This will figure out which
   * and notify the given listener appropriately.
   */
  public void notifyListener(RecoListener l) throws RecoHandlerException
  {
    if (isBroadcast()) {
      l.handleRecoBroadcast(this);
    }
    else {
      l.handleRecoReply(this);
    }
  }

  protected void subclassAddXMLBlockStart(StringBuffer buf) 
    throws RecoException 
  {
    buf.append("<reco-data>\n");
  }


  protected void subclassAddXMLBlockEnd(StringBuffer buf) 
    throws RecoException
  {
    buf.append("</reco-data>");
  }


  /**
   * Add RRData specific XML to the message.
   */
  protected void subclassAddXML(StringBuffer partial) {
    for(Iterator i = _metas.iterator(); i.hasNext(); ) {
      Recommendation r = (Recommendation) i.next();
      partial.append("<item id=\"").append(r.getObjectID()).append("\">\n");
      setIfNotNull(r.getPrefLevel(), partial, "preflevel");
      setIfNotNull(r.getSourcePseudonym(), partial, "source");
      setIfNotNull(r.getSourcePrefLevel(), partial, "source-preflevel");
      setIfNotNull(r.getTypeID(), partial, "type");
      partial.append("</item>\n");
    }

    for(Iterator i = _domainMap.entrySet().iterator(); i.hasNext(); ) {
      Map.Entry ent = (Map.Entry) i.next();
      partial.append("<domain-item id=\"").append(ent.getKey()).append("\"");
      partial.append(">\n");
      Node entNode = 
        (Node) _domains.get(((Integer) ent.getValue()).intValue());

      // TODO: convert entNode to string.
      partial.append(entNode.toString());
      
      partial.append("</domain-item>\n");
    }
  }


  /**
   * Do data message specific parsing.
   *
   *
   * @param xml the raw xml message.
   * @throws RecoException if there is a parseing error.
   */
  protected static RRData parseData(Node xml, RecoAddress source) 
    throws RecoException 
  {
    if (xml.getNodeType() != Node.ELEMENT_NODE) {
      /* This shouldn't happen */
      throw(new RecoException("BAD ERROR - call to parseQuery was not passed an XML Element."));
    }
    RRData d = new RRData();
    d.parseCommon(xml, source);

    NodeList metaitems = ((Element) xml).getElementsByTagName("item");
    d.parseMetaItems(d.getSourceAddress().toString(), metaitems);

    NodeList domainitems = ((Element) xml).getElementsByTagName("domain-item");
    d.parseDomainItems(domainitems);

    if (!d.verifyMetaAndDomain()) {
      throw(new RecoException("RRData XML parse error: inconsistency between item and domain-item."));
    }

    return(d);
  }



  private RRData() { 
    init();
  }



  /**
   * Common initialization to get the object into a sane state.
   * Should be called by all constructors.
   */
  private void init() {
    _metas = new ArrayList();
    _domainMap = new HashMap();
    _domains = new ArrayList();
  }



  /**
   * By our definition, a reco-data type message is a broadcast if
   * it does not include a query-id value.
   *
   * And, if a reco-data is not a broadcast then it MUST be a reply.
   */
  private boolean isBroadcast() {
    return(getQueryID() == null);
  }



  /**
   * Fills in the meta items list by parsing the item blocks.
   */
  private void parseMetaItems(String nym, NodeList list) 
    throws RecoException 
  {
    _metas = new ArrayList();
    for(int i=0; i < list.getLength(); ++i) {
      Node item = list.item(i);
      int id = XML.getAttributeAsInt(item, "id", NO_ID);
      if (id == NO_ID) {
        throw(new RecoException("RRData XML parse error: invalid item id"));
      }
      String source = XML.getTagValue(item, "source");
      String preflevelStr = XML.getTagValue(item, "preflevel");
      RRMessage.PrefLevel preflevel = null;
      if (preflevelStr != null) {
        preflevel = RRMessage.PrefLevel.parse(preflevelStr);
      }        

      String srcpreflevelStr = XML.getTagValue(item, "source-preflevel");
      RRMessage.PrefLevel srcpreflevel = null;
      if (srcpreflevelStr != null) {
        srcpreflevel = RRMessage.PrefLevel.parse(srcpreflevelStr);
      }
      String type = XML.getTagValue(item, "type");
      
      Recommendation reco = 
        new Recommendation(id,
                           type,
                           nym,
                           preflevel,
                           source,
                           srcpreflevel);
      _metas.add(reco);      
    }
  }


  /**
   * Fills in the domainMap and the domains variable.
   */
  private void parseDomainItems(NodeList list) throws RecoException {
    for(int i=0; i < list.getLength(); ++i) {
      Node item = list.item(i);
      _domains.add(item);
      int id = XML.getAttributeAsInt(item, "id", NO_ID);
      if (id == NO_ID) {
        throw(new RecoException
              ("RRData XML parse error: invalid domain-type id"));
      }
      Integer key = new Integer(id);
      _domainMap.put(key, new Integer(i));      
    }        
  }


  /**
   * Once the domains and the metas have been loaded, this method just
   * checks to make sure that for each meta there exists a domain with
   * the proper id.
   *
   * @return false if the verification step fails.
   */
  private boolean verifyMetaAndDomain() {
    for(Iterator i = _metas.iterator(); i.hasNext(); ) {
      Recommendation reco = (Recommendation) i.next();
      if (!_domainMap.containsKey(new Integer(reco.getObjectID()))) {
        return(false);
      }
    }
    return(true);
  }

}
