package Jazz.PersonalClusters.Reco;

import org.w3c.dom.NodeList;
import org.w3c.dom.Node;
import org.w3c.dom.Element;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;


/**
 * Represents a Reco-toReco Query message (either going or coming).
 * 
 *
 * @author mathiask@cs.ucla.edu
 */
public class RRQuery extends RRMessage {

  /** Type value of "OR" for include/exclude block */
  public static final int TYPE_OR = 0;

  /** Type value of "AND" for include/exclude block */
  public static final int TYPE_AND = 1;


  private static final int NO_MAX = -1;


  private int _maxResults;

  private List _includePrefLevels;
  private List _excludePrefLevels;

  private List _includeSourcePrefLevels;
  private List _excludeSourcePrefLevels;

  private List _includeSources;
  private List _excludeSources;

  private Timeval _scope;

  private Node _includePayload;
  private int _includeType;

  private Node _excludePayload;
  private int _excludeType;


  

  /**
   * If a max results is specified, return it here.
   *
   * @see #isMaxResultsSpecified()
   */
  public int getMaxResults() {
    return _maxResults;
  }


  /**
   * Check if a max results value is specified.
   *
   * @return true if the max results is specified in the query.
   */
  public boolean isMaxResultsSpecified() {
    return(_maxResults != NO_MAX);
  }


  /**
   * Check if a pref-level is desired.
   *
   * @param level the level to test.
   * @return true if it is specified, false otherwise.
   */
  public boolean isDesiredPrefLevel(RRMessage.PrefLevel level) {
    return(isDesired(_includePrefLevels, _excludePrefLevels, level));
  }

  
  /**
   * Check if a source pref-level is desired.
   *
   * @param level the level to test.
   * @return true if it is specified, false otherwise.
   */
  public boolean isDesiredSourcePrefLevel(RRMessage.PrefLevel level) {
    return
      (isDesired(_includeSourcePrefLevels, _excludeSourcePrefLevels, level));
  }


  /**
   * Check if a source is desired.
   *
   * @param pseudonym the pseudonym to check (not case sensitive).
   */
  public boolean isDesiredSource(String pseudonym) {
    String s = pseudonym.toLowerCase();
    return(isDesired(_includeSources, _excludeSources, s));
  }


  /**
   * Get the include type for the domain specific include block.
   *
   * @return one of the TYPE constants defined in this class.
   */
  public int getIncludeType() {
    return _includeType;
  }


  /**
   * Get the exclude type for the domain specific include block.
   *
   * @return one of the TYPE constants defined in this class.
   */
  public int getExcludeType() {
    return _excludeType;
  }


  /**
   * Get the domain specific include payload as a single XML block.
   *
   * @return the XML block (the list of nodes in the block, in order).
   */
  public NodeList getIncludePayload() {
    return null;
  }


  /**
   * Get the domain specific include payload as a single XML block.
   *
   * @return the XML block (the list of nodes in the block, in order).
   */
  public NodeList getExcludePayload() {
    return null;
  }


  /**
   * Notify the listener that a query (this) has arrived.
   */
  public void notifyListener(RecoListener l) throws RecoHandlerException {
    l.handleRecoQuery(this);
  }


  /**
   * Build up a RRQuery object from its XML representation.
   *
   * @param xml must be an XML "reco-query" block.
   */
  protected static RRQuery parseQuery(Node xml, RecoAddress source) 
    throws RecoException 
  {
    if (xml.getNodeType() != Node.ELEMENT_NODE) {
      /* This shouldn't happen */
      throw(new RecoException("BAD ERROR - call to parseQuery was not passed an XML Element."));
    }
    RRQuery q = new RRQuery();
    try {
      q.parseCommon(xml, source);
      q._maxResults = XML.getTagValueAsInt(xml, "max", NO_MAX);

      Iterator itr = XML.getTagValues((Element) xml, "preflevel");
      q._includePrefLevels = toPrefLevelList(itr);

      itr = XML.getTagValues((Element) xml, "xpreflevel");
      q._excludePrefLevels = toPrefLevelList(itr);

      itr = XML.getTagValues((Element) xml, "source-preflevel");
      q._includeSourcePrefLevels = toPrefLevelList(itr);

      itr = XML.getTagValues((Element) xml, "xsource-preflevel");
      q._excludeSourcePrefLevels = toPrefLevelList(itr);

      itr = XML.getTagValues((Element) xml, "source");
      q._includeSources = toList(itr);

      itr = XML.getTagValues((Element) xml, "xsource");
      q._excludeSources = toList(itr);

      /* FIX: need to figure out timeval */
      //      q._scope = Timeval.ANY;

      q.setIncludeType(XML.getTagAttribute(xml, "include", "method"));
      q.setExcludeType(XML.getTagAttribute(xml, "exclude", "method"));

      // TODO: Extract the include and exclude blocks.
      q._includePayload = null;
      q._excludePayload = null;

      return(q);
    }
    catch(NumberFormatException e) {
      throw(new RecoException("Parse error", e));
    }
  }



  /**
   * Add RRQuery specific XML to the message.
   */
  protected void subclassAddXML(StringBuffer partial) {
    setIfNot(_maxResults, NO_MAX, partial, "max");
    setEach(_includePrefLevels, partial, "preflevel");
    setEach(_excludePrefLevels, partial, "xpreflevel");
    setEach(_includeSourcePrefLevels, partial, "source-preflevel");
    setEach(_excludeSourcePrefLevels, partial, "xsource-preflevel");
    setEach(_includeSources, partial, "source");
    setEach(_excludeSources, partial, "xsource");

    // TODO: Figure out timeval
    partial.append("<scope>1 week</scope>\n");
    
    if (_includePayload != null) {
      partial.append("<include method=\"").append(typeToString(_includeType));
      partial.append("\">\n");

      // TODO: convert this to string
      partial.append(_includePayload.toString());
      partial.append("</include>\n");
    }

    if (_excludePayload != null) {
      partial.append("<exclude method=\"").append(typeToString(_excludeType));
      partial.append("\">\n");
      
      // TODO: convert this to string
      partial.append(_excludePayload.toString());
      partial.append("</exclude>\n");
    }
  }




  /**
   * We don't wan't anyone calling this.  Use the factory methods
   * instead.
   */
  private RRQuery() { }



  /**
   * A helper method to add a list of values in XML form to
   * a buffer.
   *
   * @param list the list
   * @param buf the buffer for the XML (MODIFIED).
   * @param tag the name of the tag to use for each element in the
   * list.
   */
  private void setEach(List list, StringBuffer buf, String tag) {
    for(Iterator i = list.iterator(); i.hasNext(); ) {
      buf.append("<").append(tag).append(">").append(i.next());
      buf.append("</").append(tag).append(">\n");
    }
  }


  /**
   * @param itr a list of integers in strings.
   * @return a list of Integer objects.
   */
  private static List toIntegerList(Iterator itr) {
    ArrayList list = new ArrayList();
    while(itr.hasNext()) {
      try {
        list.add(new Integer((String) itr.next()));
      }
      catch(NumberFormatException e) {
        ;
      }
    }
    return(list);
  }


  /**
   * @param itr a list of integers in strings.
   * @return a list of PrefLevel objects.
   */
  private static List toPrefLevelList(Iterator itr) {
    ArrayList list = new ArrayList();
    while(itr.hasNext()) {
      try {
        list.add(RRMessage.PrefLevel.parse((String) itr.next()));
      }
      catch(RecoException e) {
        // If the preflevel can't be parsed, oh well.
        ;
      }
    }
    return(list);
  }


  /**
   * Convert an iterator of Strings into a list of lower-case strings.
   */
  private static List toList(Iterator itr) {
    ArrayList list = new ArrayList();
    while(itr.hasNext()) {
      String s = (String) itr.next();
      list.add(s.toLowerCase());
    }
    return(list);
  }


  private void setIncludeType(String str) {
    _includeType = stringToType(str);
  }


  private void setExcludeType(String str) {
    _excludeType = stringToType(str);
  }

  
  /**
   * Figure out what constant to use for the include/exclude type
   * field.
   */
  private int stringToType(String str) {
    if ((str != null) && ("and".equals(str.toLowerCase()))) {
      return(TYPE_AND);
    }
    return(TYPE_OR);
  }


  /**
   * Convert from include/exclude type value into a string.
   */
  private String typeToString(int type) {
    return(type == TYPE_AND ? "and" : "or");
  }


  /**
   * An object is desired if it is in the list of includeds, or if
   * there are no includes, then it must NOT be in the list of
   * excludes.
   */
  private boolean isDesired(List include, List exclude, Object o) {
    return
      (((!include.isEmpty()) && (include.indexOf(o) != -1)) ||
       (include.isEmpty() && (exclude.indexOf(o) == -1)));
  }



}
