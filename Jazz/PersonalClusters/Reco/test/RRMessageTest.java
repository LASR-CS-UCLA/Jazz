package Jazz.PersonalClusters.Reco.test;


import org.w3c.dom.*;
import junit.framework.*;
import Jazz.PersonalClusters.Reco.*;





/**
 * Tests for the RRMessage class.
 *
 * @author mathiask@cs.ucla.edu 
 */
public class RRMessageTest extends TestCase {


  /**
   * This is used by other tests too.
   */
  public static RecoAddress DUMMY_ADDR =
    new RecoAddress() {
      private String __nym;
      public String getPseudonym() {
        return(__nym);
      }
      public byte[] getJazzAddress() {
        return(null);
      }
      public void setPseudonym(String nym) { 
        __nym = nym;
      }     
      public String toString() {
        return(getPseudonym());
      }
    };
  

  public static Test suite() {
    return new TestSuite(RRMessageTest.class);
  }


  /**
   * Test parsing that is common to both the Query and the Data.
   */
  public void testParse() {
    try {
      Node n = buildQuery();
      System.out.println("Original:\n" + XML.toString(n));
            
      RRMessage msg = RRMessage.parse(n, DUMMY_ADDR);
      assertNotNull(msg);
      assertEquals("music", msg.getDomainID());      
      assertEquals("julian", msg.getSourceAddress().toString());

      assertTrue("Wrong type", msg instanceof RRQuery);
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
      "  <source-preflevel>1</source-preflevel>\n" +
      "  <source-preflevel>2</source-preflevel>\n" +
      "  <scope>1 day</scope>\n" +
      "  <domain>music</domain>\n" +
      "  <include method=\"or\">\n" +
      "    <music:genre>jazz</music:genre>\n" +
      "    <music:genre>rock</music:genre>\n" +
      "    <music:artist op=\"not\">weather report</music:artist>\n" +
      "  </include>\n" +
      "  <exclude>\n" +
      "    <music:genre>funk</music:genre>\n" +
      "  </exclude>\n" +
      "</reco-query>\n";
    
    Node n = XML.snippetToNode(qstr);
    return(n);
  }


}//end class
