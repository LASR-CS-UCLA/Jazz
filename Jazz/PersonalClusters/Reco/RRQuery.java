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
  private List _prefLevels;
  private List _sourcePrefLevels;
  private Timeval _scope;
  private int _includeType;
  private int _excludeType;

  
  /**
   * @see #isStartIndexSpecified()
   */
  public int getStartIndex() {
    return _startIndex;
  }


  /**
   * @return true if the start index is specified in the query.
   */
  public boolean isStartIndexSpecified() {
    return(_startIndex != NO_INDEX);
  }


  /**
   * @see #isMaxResultsSpecified()
   */
  public int getMaxResults() {
    return _maxResults;
  }


  /**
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
  public boolean isDesiredPrefLevel(int level) {
    Integer i = new Integer(level);
    return(_prefLevels.indexOf(i) != -1);
  }

  
  /**
   * Check if a source pref-level is desired.
   *
   * @param level the level to test.
   * @return true if it is specified, false otherwise.
   */
  public boolean isDesiredSourcePrefLevel(int level) {
    Integer i = new Integer(level);
    return(_sourcePrefLevels.indexOf(i) != -1);
  }


  public Timeval getScope() {
    return _scope;
  }

  public int getIncludeType() {
    return _includeType;
  }

  public int getExcludeType() {
    return _excludeType;
  }

  public NodeList getIncludePayload() {
    return null;
  }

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
      q._prefLevels = toIntegerList(itr);

      itr = XML.getTagValues((Element) xml, "source-preflevel");
      q._sourcePrefLevels = toIntegerList(itr);

      /* FIX: need to figure out timeval */
      q._scope = Timeval.ANY;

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


  private void setIncludeType(String str) {
    _includeType = stringToType(str);
  }


  private void setExcludeType(String str) {
    _excludeType = stringToType(str);
  }


  private int stringToType(String str) {
    if ((str != null) && ("and".equals(str.toLowerCase()))) {
      return(TYPE_AND);
    }
    return(TYPE_OR);
  }

}
