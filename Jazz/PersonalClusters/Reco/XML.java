package Jazz.PersonalClusters.Reco;


import java.io.StringReader;
import java.io.StringWriter;
import java.io.IOException;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.Result;
import javax.xml.transform.TransformerFactory;

import java.util.LinkedList;


/**
 * The XML utilities that really should be in java since you can't do
 * anything useful without them.
 *
 * @author mathiask@cs.ucla.edu
 */
public class XML {

  /**
   * Handy class to wrap all the XMLExceptions.
   */
  public static class XMLException extends Exception {
    public XMLException(String desc, Throwable err) {
      super(desc, err);
    }
  }




  /**
   * Create a very lenient document builder factory.  These are not
   * thread safe, but you can reuse them.
   *
   * @return a new document builder.
   */
  public static DocumentBuilderFactory createLenientFactory() 
    throws XMLException
  {
    DocumentBuilderFactory fac = DocumentBuilderFactory.newInstance();
    fac.setIgnoringComments(true);
    fac.setNamespaceAware(false);
    fac.setValidating(false);
    return(fac);
  }


  /**
   * Create a very lenient document builder.  These are not thread
   * safe, but you can reuse them.
   *
   * @return a new document builder.
   */
  public static DocumentBuilder createLenientBuilder() 
    throws XMLException
  {
    try {
      DocumentBuilderFactory fac = createLenientFactory();
      return(fac.newDocumentBuilder());
    }
    catch(ParserConfigurationException e) {
      throw(new XMLException("createLenientBuilder failed", e));
    }
  }


  /**
   * Given a snippet of well-formed XML, convert it to a node.
   * Internally we will create a document and then return the document
   * element.
   *
   * @param snippet a snippet of XML.
   * @return a Node in a private document.
   * @throws XMLException if anything goes wrong.
   */
  public static Node snippetToNode(String snippet) 
    throws XMLException
  {
    StringBuffer buf = new StringBuffer();
    buf.append("<?xml version=\"1.0\"?>\n");
    buf.append(snippet).append("\n");

    InputSource xsrc = 
      new InputSource(new StringReader(buf.toString()));
    
    DocumentBuilder bldr = createLenientBuilder();
    try {
      Document dom = bldr.parse(xsrc);
      return(dom.getDocumentElement());
    }
    catch(SAXException e) {
      throw(new XMLException("parse error", e));
    }
    catch(IOException e) {
      throw(new XMLException("parse error", e));
    }
  }


  /**
   * Convert a node to string form.  This will produce a valid XML
   * document.  If you want to embedd this in another document you
   * must remove the xml header line (the first line).
   *
   * @param n a node.
   * @return an XML document in a string.
   */
  public static String toString(Node n) 
    throws XMLException 
  {
    try {
      TransformerFactory fac = TransformerFactory.newInstance();
      Transformer xformer = fac.newTransformer();

      StringWriter buf = new StringWriter();
      Result xout = new StreamResult(buf);

      xformer.transform(new DOMSource(n), xout);
      return(buf.toString());
    }
    catch(TransformerConfigurationException e) {
      throw(new XMLException("toString() failure", e));
    }
    catch(TransformerException e) {
      throw(new XMLException("toString() failure", e));
    }
  }



  /**
   * Given a normal old node, return the value of the text that the
   * node encloses.
   *
   * @param n a normal node.
   * @return the value or NULL if we can't find a text node there.
   */
  public static String getTagValue(Node n) {
    if (!n.hasChildNodes()) {
      return(null);
    }
    NodeList list = n.getChildNodes();
    for(int i=0; i < list.getLength(); ++i) {
      Node item = list.item(i);
      if (item.getNodeType() == Node.TEXT_NODE) {
        return(item.getNodeValue().trim());
      }
    }
    return(null);
  }



  /**
   * @param n a node with children.
   * @param name the name of a child node whose value you want.
   * @return the value of the first occuring child of n named "name".
   * returns null if name does not occur.
   */
  public static String getTagValue(Node n, String name) { 
    if (!n.hasChildNodes()) {
      return(null);
    }
    NodeList children = n.getChildNodes();
    Node target = findNode(children, name);
    if (target == null) {
      return(null);
    }
    return(getTagValue(target));
  }


  /**
   * Just like getTagValue, but will attempt to convert to an integer.
   * If there is no tag found with the given name, or if the tag is
   * empty, then the default value is returned.
   *
   * @param n a node
   * @param name the name of a child of n
   * @param def the default value to return in the case where name does
   * not occur.
   * @return the value of the first occuring child of n named name
   * cast to an int.
   *
   * @throws NumberFormatException if the value cannot be coerced into
   * an int.
   */
  public static int getTagValueAsInt(Node n, String name, int def) 
  {
    String val = getTagValue(n, name);
    if ((val == null) || (val.length() == 0)) {
      return(def);
    }
    return(Integer.parseInt(val));
  }



  /**
   * Find a node searching level by level (breadth first).
   *
   * @param list a list of nodes
   * @param name the name of the node you are seeking.
   * @return the node or null if it can't be found.
   */
  private static Node findNode(NodeList list, String name) {
    LinkedList queue = new LinkedList();
    queue.addLast(list);
    while(!queue.isEmpty()) {
      NodeList nl = (NodeList) queue.removeFirst();
      for(int i=0; i < nl.getLength(); ++i) {
        Node n = nl.item(i);
        if(name.equals(n.getNodeName())) {
          return(n);
        }
        if (n.hasChildNodes()) {
          queue.addLast(n.getChildNodes());
        }
      }
    }
    return(null);
  }


}//end class
