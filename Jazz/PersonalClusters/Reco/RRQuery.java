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


  private static final int NO_INDEX = -1;
  private static final int NO_MAX = -1;


  private int _startIndex;
  private int _maxResults;

  private List _includePrefLevels;
  private List _excludePrefLevels;

  private List _includeSourcePrefLevels;
  private List _excludeSourcePrefLevels;

  private List _includeSources;
  private List _excludeSources;

  private Timeval _scope;
  private int _includeType;
  private int _excludeType;

  
  /**
   * If a starting index is specified, return it here.
   *
   * @see #isStartIndexSpecified()
   */
  public int getStartIndex() {
    return _startIndex;
  }


  /**
   * Check if a starting index is specified.
   *
   * @return true if the start index is specified in the query.
   */
  public boolean isStartIndexSpecified() {
    return(_startIndex != NO_INDEX);
  }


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
   * Build up a RRQuery object from its XML representation.
   *
   * @param xml must be an XML "reco-query" block.
   */
  protected static RRQuery parseQuery(Node xml) throws RecoException {
    if (xml.getNodeType() != Node.ELEMENT_NODE) {
      /* This shouldn't happen */
      throw(new RecoException("BAD ERROR - call to parseQuery was not passed an XML Element."));
    }
    RRQuery q = new RRQuery();
    try {
      q.parseCommon(xml);
      q._startIndex = XML.getTagValueAsInt(xml, "index", NO_INDEX);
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

      return(q);
    }
    catch(NumberFormatException e) {
      throw(new RecoException("Parse error", e));
    }
  }



  private RRQuery() { }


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
   * Convert an iterator back into a list.  Any type.
   */
  private static List toList(Iterator itr) {
    ArrayList list = new ArrayList();
    while(itr.hasNext()) {
      list.add(itr.next());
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
