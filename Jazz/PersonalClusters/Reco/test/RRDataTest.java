package Jazz.PersonalClusters.Reco.test;


import org.w3c.dom.*;
import junit.framework.*;
import Jazz.PersonalClusters.Reco.*;





/**
 * Tests for the RRData class.
 *
 * @author mathiask@cs.ucla.edu 
 */
public class RRDataTest extends TestCase {


  public static Test suite() {
    return new TestSuite(RRDataTest.class);
  }


  /**
   * Test parsing that is unique to the Data object.  This also
   * exercises the RRMessage.parse() method.
   */
  public void testParse() {
    try {

      Node n = XML.snippetToNode
        ("<reco-data>\n" +
         "  <query-id>101011</query-id>\n" +
         "  <hello>razor</hello>\n" +
         "  <corpus>20000</corpus>\n" +
         "  <item id=\"100\">\n" +
         "     <preflevel>1</preflevel>     \n" +
         "     <source>haxor</source>\n" +
         "     <source-preflevel>2</source-preflevel>    \n" +
         "     <type>music:song</type>\n" +
         "  </item>\n" +
         "  <domain>music</domain>\n" +
         "  <domain-item id=\"100\">\n" +
         "     <music:artist>Prince</music:artist>\n" +
         "  </domain-item>\n" +
         "</reco-data>\n");

      RRMessage msg = RRMessage.parse(n, RRMessageTest.DUMMY_ADDR);
      assertNotNull(msg);
      assertTrue(msg instanceof RRData);      
      RRData data = (RRData) msg;

      assertEquals(1, data.getListSize());

      Recommendation r = data.getRecommendation(0);
      assertNotNull(r);

      assertEquals(100, r.getObjectID());

      assertEquals("razor", r.getPseudonym());
      assertEquals(RRMessage.PrefLevel.KINDA_LIKE_IT, r.getPrefLevel());

      assertEquals("haxor", r.getSourcePseudonym());
      assertEquals(RRMessage.PrefLevel.LOVE_IT, r.getSourcePrefLevel());

      assertNotNull(data.getDomainObjectByID(r.getObjectID()));
    }
    catch(Exception err) {
      err.printStackTrace();
      fail(err.toString());
    }
  }





}//end class
