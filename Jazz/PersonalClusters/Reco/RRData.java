package Jazz.PersonalClusters.Reco;

import org.w3c.dom.Node;



/**
 * Represents a reply or broadcast Reco-toReco message (either coming
 * or going). 
 *
 * @author mathiask@cs.ucla.edu
 */
public class RRData extends RRMessage { 


  private static final int NO_CORPUS = -1;


  private int _corpusSize;

  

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
   * whose meta-data should be returned.
   *
   * @see #listSize()
   */
  public Recommendation getRecommendation(int index) {
    return null;
  }


  
  /**
   * A data message might contain a list of domain specific items as
   * XML nodes.  This method returns one of the items in that list.
   *
   * @param index the index into the list of domain objects.
   * @return the domain object at the given index.
   *
   * @see #listSize()
   */
  public Node getDomainObject(int index) {
    // TODO: Do we want a getDomainObjectByID method too?
    return null;
  }


  /**
   * Get the number of items in the domain object list.
   *
   * @return the number of items in the domain object list.
   */
  public int listSize() {
    return(0);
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

    return(d);
  }


  /**
   * Set the corpus size, making sure it is reasonable.
   */
  private void setCorpusSize(int size) {
    _corpusSize = (size >= 0) ? size : NO_CORPUS;
  }


}
