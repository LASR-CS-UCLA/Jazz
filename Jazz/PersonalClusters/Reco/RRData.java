package Jazz.PersonalClusters.Reco;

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


  private static final int NO_CORPUS = -1;
  private static final int NO_ID = -1;

  private int _queryID;
  private int _corpusSize;
  private List _metas;
  private HashMap _domainMap;
  private NodeList _domains;
  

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
    return(_domains.item(index.intValue()));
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
   * If specified, get the corpus size.
   *
   * @see #isCorpusSizeSpecified()
   */
  public int getCorpusSize() {
    return(_corpusSize);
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
   * Do data message specific parsing.
   *
   *
   * @param xml the raw xml message.
   * @throws RecoException if there is a parseing error.
   */
  protected static RRData parseData(Node xml) throws RecoException {
    if (xml.getNodeType() != Node.ELEMENT_NODE) {
      /* This shouldn't happen */
      throw(new RecoException("BAD ERROR - call to parseQuery was not passed an XML Element."));
    }
    RRData d = new RRData();
    d.parseCommon(xml);
    d.setCorpusSize(XML.getTagValueAsInt(xml, "corpus", NO_CORPUS));
    d._queryID = XML.getTagValueAsInt(xml, "query-id", NO_ID);

    NodeList metaitems = ((Element) xml).getElementsByTagName("item");
    d.parseMetaItems(d.getSourceAddress().toString(), metaitems);

    NodeList domainitems = ((Element) xml).getElementsByTagName("domain-item");
    d.parseDomainItems(domainitems);

    if (!d.verifyMetaAndDomain()) {
      throw(new RecoException("RRData XML parse error: inconsistency between item and domain-item."));
    }

    return(d);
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
    _domainMap = new HashMap();
    _domains = list;
    for(int i=0; i < list.getLength(); ++i) {
      Node item = list.item(i);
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


  /**
   * Set the corpus size, making sure it is reasonable.
   */
  private void setCorpusSize(int size) {
    _corpusSize = (size >= 0) ? size : NO_CORPUS;
  }


}
