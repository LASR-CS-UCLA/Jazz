package Jazz.PersonalClusters.Reco;

import java.io.InputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import javax.xml.parsers.*;
import javax.xml.transform.Result;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;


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
   * Helper method to parse from an input stream.  The main benefit that
   * this method provides is the collapsing of all the different
   * exceptions into a single XMLException.
   *
   * @param builder your builder.
   * @param in an input stream with XML on it.
   * @return A document (Same as DocumentBuilder.parse(InputStream)).
   *
   * @throws XMLException should parsing fail.
   */
  public static Document parse(DocumentBuilder builder, InputStream in) 
    throws XML.XMLException
  {
    try {
      return(builder.parse(in));
    }
    catch(IOException e) {
      throw(new XMLException("I/O Error occured during parsing", e));
    }
    catch(SAXException e) {
      throw(new XMLException("SAX Error occured during parsing", e));
    }
    catch(IllegalArgumentException e) {
      throw(new XMLException("Illegal Arg Error occured during parsing", e));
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
    return(snippetToNode(snippet, createLenientBuilder()));
  }


  /**
   * Given a snippet of well-formed XML, convert it to a node using
   * the builder provided.
   *
   * @param snippet a snippet of XML.
   * @param bldr a DocumentBuilder to use to create a DOM.
   * @return a Node in a private document.
   * @throws XMLException if anything goes wrong.
   */
  public static Node snippetToNode(String snippet, DocumentBuilder bldr) 
    throws XMLException
  {
    StringBuffer buf = new StringBuffer();
    buf.append("<?xml version=\"1.0\"?>\n");
    buf.append(snippet).append("\n");

    InputSource xsrc = 
      new InputSource(new StringReader(buf.toString()));
    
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


  public static String toHackedString(Node n) 
    throws XMLException 
  {
    String s = toString(n);
    int i = s.indexOf("\n");
    if ((i > 0) && ((i+1) < s.length())) {
      String hacked = s.substring(i+1);
      return(hacked);
    }
    else {
      return(s);
    }
  }



  /**
   * Convert a node to byte array form.  This will produce a valid XML
   * document.  
   *
   * @param n a node.
   * @param xformer your transformer.
   * @return array of bytes.
   */
  public static byte[] toByteArray(Node n, Transformer xformer) 
    throws XMLException 
  {
    try {
      ByteArrayOutputStream buf = new ByteArrayOutputStream();
      Result xout = new StreamResult(buf);

      xformer.transform(new DOMSource(n), xout);
      return(buf.toByteArray());
    }
    catch(TransformerConfigurationException e) {
      throw(new XMLException("toByteArray() failure", e));
    }
    catch(TransformerException e) {
      throw(new XMLException("toByteArray() failure", e));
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
   * Given a node, return the first child element node found.
   */
  public static Node getChildElement(Node n) {
    if (!n.hasChildNodes()) {
      return(null);
    }
    NodeList list = n.getChildNodes();
    for(int i=0; i < list.getLength(); ++i) {
      Node item = list.item(i);
      if (item.getNodeType() == Node.ELEMENT_NODE) {
        return(item);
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
   * Locate a child node.
   *
   * @param n a node with children.
   * @param name the name of a child node to return.
   * @return the value of the first occuring child of n named "name", or
   * null.
   */
  public static Node getTag(Node n, String name) { 
    if (!n.hasChildNodes()) {
      return(null);
    }
    NodeList children = n.getChildNodes();
    Node target = findNode(children, name);
    return(target);
  }






  /**
   * Given an element, find all the sub-nodes that have the given
   * name and return their values in an iterator.
   *
   * @param n an element node.
   * @param name the name of the tag to look for.
   * @return the values (String's) of all the tags with the given name
   * that are "below" n.
   */
  public static Iterator getTagValues(Element n, String name) {
    ArrayList list = new ArrayList();
    NodeList els = n.getElementsByTagName(name);
    for(int i=0; i < els.getLength(); ++i) {
      Node c = els.item(i);
      list.add(getTagValue(c));
    }
    return(list.iterator());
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
   * Lookup an attribute on a tag.
   *
   * @param n a base node (only children of this node are searched).
   * @param tagname the name of the tag to look for.
   * @param attrname the name of the attribute on the tag to return.
   * @return the value of the attribute from the tag, or null if there
   * is no attribute or no tag.
   */
  public static String getTagAttribute(Node n, String tagname, String attrname)
  {
    if (!n.hasChildNodes()) {
      return(null);
    }    
    Node tag = findNode(n.getChildNodes(), tagname);
    if (tag == null) {
      return(null);
    }
    return(getAttribute(tag, attrname));
  }


  /**
   * Given a node and the name of an attribute, return the value of
   * the attribute.
   *
   * @param n a node
   * @param name the name of an attribute
   * @return the value of the attribute or null if there is no
   * attribute with that name on the node.
   */
  public static String getAttribute(Node n, String name) {
    if (!n.hasAttributes()) {
      return(null);
    }
    Node attr = n.getAttributes().getNamedItem(name);
    if (attr == null) {
      return(null);
    }
    return(attr.getNodeValue());
  }


  /**
   * Given a node and the name of an attribute, return the value of
   * the attribute as an int.
   *
   * @param n a node
   * @param name the name of an attribute
   * @param def the value to use if the attribute is not found, or
   * cannot be converted into an int.
   *
   * @return the value of the attribute or def.
   */
  public static int getAttributeAsInt(Node n, String name, int def) {
    if (!n.hasAttributes()) {
      return(def);
    }
    Node attr = n.getAttributes().getNamedItem(name);
    if (attr == null) {
      return(def);
    }
    try {      
      return(Integer.parseInt(attr.getNodeValue().trim()));
    }
    catch(NumberFormatException e) {
      ;
    }
    return(def);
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
