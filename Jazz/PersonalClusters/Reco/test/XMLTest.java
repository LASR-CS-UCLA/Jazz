package Jazz.PersonalClusters.Reco.test;


import org.w3c.dom.*;
import junit.framework.*;
import Jazz.PersonalClusters.Reco.*;
import java.util.Iterator;




/**
 * Tests for the XML class.
 *
 * @author mathiask@cs.ucla.edu 
 */
public class XMLTest extends TestCase {


  public static Test suite() {
    return new TestSuite(XMLTest.class);
  }


  public void testGetTagValue() {
    try {
      Node n1 = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch>oh my</ouch>\n" +
         "</spank>");
      
      assertEquals("missed n1", "oh my", XML.getTagValue(n1, "ouch"));


      Node n2 = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch>oh my</ouch>\n" +
         "  <ouch>no more</ouch>\n" +
         "</spank>");

      assertEquals("missed n2", "oh my", XML.getTagValue(n2, "ouch"));


      Node n3 = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch>oh my</ouch>\n" +
         "  <ouch>no more</ouch>\n" +
         "  <remedy>\n" +
         "     <lotion>rub</lotion>\n" +
         "  </remedy>\n" +
         "</spank>");

      assertEquals("missed n3", "rub", XML.getTagValue(n3, "lotion"));

      assertNull("found unknown node!", XML.getTagValue(n3, "xxx"));
    }
    catch(Exception err) {
      err.printStackTrace();
      fail(err.toString());
    }
  }



  public void testGetTagValueAsInt() {
    try {
      Node n = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch>33</ouch>\n" +
         "</spank>");
      
      assertEquals("missed simple test", 
                   33, XML.getTagValueAsInt(n, "ouch", 0));

      n = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch> 33 </ouch>\n" +
         "</spank>");
      
      assertEquals("messed up space", 
                   33, XML.getTagValueAsInt(n, "ouch", 0));
      assertEquals("failed to use def", 
                   666, XML.getTagValueAsInt(n, "xxx", 666));


      n = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch></ouch>\n" +
         "</spank>");
      assertEquals("empty processing failed", 
                   2, XML.getTagValueAsInt(n, "ouch", 2));

    }
    catch(Exception err) {
      err.printStackTrace();
      fail(err.toString());
    }
  }




  public void testGetTagValues() {
    try {
      Node n = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch>one</ouch>\n" +
         "  <ouch>2</ouch>\n" +
         "  <ouch>ew</ouch>\n" +
         "</spank>");

      Iterator i = XML.getTagValues((Element) n, "ouch");
      assertTrue("Nothing returned!", i.hasNext());
      
      assertEquals("one", i.next());

      assertTrue("Missing 2 & 3", i.hasNext());      
      assertEquals("2", i.next());

      assertTrue("Missing 3", i.hasNext());      
      assertEquals("ew", i.next());

      assertFalse("Too many results", i.hasNext());      
    }
    catch(Exception err) {
      err.printStackTrace();
      fail(err.toString());
    }
  }



  public void testGetTagAttribute() {
    try {
      Node n = XML.snippetToNode
        ("<spank>\n" +
         "  <ouch>one</ouch>\n" +
         "  <touch id=\"xyz\">ew</touch>\n" +
         "</spank>");

      assertEquals("xyz", XML.getTagAttribute(n, "touch", "id"));
      assertNull(XML.getTagAttribute(n, "touch", "name"));
    }
    catch(Exception err) {
      err.printStackTrace();
      fail(err.toString());
    }
  }



  public void testGetAttributeAsInt() {
    try {
      Node n = XML.snippetToNode("<touch id=\"13\" mode=\"\">ew</touch>\n");

      assertEquals(13, XML.getAttributeAsInt(n, "id", -1));
      assertEquals(-1, XML.getAttributeAsInt(n, "mode", -1));
    }
    catch(Exception err) {
      err.printStackTrace();
      fail(err.toString());
    }
  }


}//end class
