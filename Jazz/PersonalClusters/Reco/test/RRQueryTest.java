package Jazz.PersonalClusters.Reco.test;


import org.w3c.dom.*;
import junit.framework.*;
import Jazz.PersonalClusters.Reco.*;





/**
 * Tests for the RRQuery class.
 *
 * @author mathiask@cs.ucla.edu 
 */
public class RRQueryTest extends TestCase {


  public static Test suite() {
    return new TestSuite(RRQueryTest.class);
  }


  /**
   * Test parsing that is unique to the Query object.  This also
   * exercises the RRMessage.parse() method.
   */
  public void testParse() {
    try {
      Node n = buildQuery();
      
      RRMessage msg = RRMessage.parse(n);
      assertNotNull(msg);
      assertTrue(msg instanceof RRQuery);
      
      RRQuery query = (RRQuery) msg;
      
      assertEquals(0, query.getStartIndex());
      assertTrue(query.isStartIndexSpecified());
      assertEquals(5, query.getMaxResults());
      assertTrue(query.isMaxResultsSpecified());
      assertTrue
        (query.isDesiredPrefLevel(RRMessage.PrefLevel.KINDA_LIKE_IT));
      assertTrue
        (query.isDesiredPrefLevel(RRMessage.PrefLevel.LOVE_IT));
      assertFalse
        (query.isDesiredPrefLevel(RRMessage.PrefLevel.NOT_VETTED));
      assertTrue
        (query.isDesiredSourcePrefLevel(RRMessage.PrefLevel.KINDA_LIKE_IT));
      assertTrue
        (query.isDesiredSourcePrefLevel(RRMessage.PrefLevel.LOVE_IT));
      assertFalse
        (query.isDesiredSourcePrefLevel(RRMessage.PrefLevel.NOT_VETTED));
      assertTrue(query.isDesiredSource("anything"));
      assertFalse(query.isDesiredSource("BUNNY"));
      assertEquals(RRQuery.TYPE_OR, query.getIncludeType());
      assertEquals(RRQuery.TYPE_AND, query.getExcludeType());
    }
    catch(Exception err) {
      err.printStackTrace();
      fail(err.toString());
    }
  }




  private Node buildQuery() throws Exception {
    String qstr = 
      "<reco-query>\n" +
      "  <queryid>101011</queryid>\n" +
      "  <hello>julian</hello>\n" +
      "  <index>0</index>\n" +
      "  <max>5</max>\n" +
      "  <preflevel>1</preflevel>\n" +
      "  <preflevel>2</preflevel>\n" +
      "  <xsource-preflevel>0</xsource-preflevel>\n" +
      "  <xsource>bunny</xsource>\n" +
      "  <scope>1 day</scope>\n" +
      "  <domain>music</domain>\n" +
      "  <include method=\"or\">\n" +
      "    <music:genre>jazz</music:genre>\n" +
      "    <music:genre>rock</music:genre>\n" +
      "    <music:artist op=\"not\">weather report</music:artist>\n" +
      "  </include>\n" +
      "  <exclude method=\"and\">\n" +
      "    <music:genre>funk</music:genre>\n" +
      "  </exclude>\n" +
      "</reco-query>\n";
    
    Node n = XML.snippetToNode(qstr);
    return(n);
  }


}//end class
