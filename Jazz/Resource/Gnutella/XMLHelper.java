// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Utilities message class for the Jazz Architecture

// Functions :- TBW

package Jazz.Resource.Gnutella;
import Jazz.Util.Utilities;

import java.util.*;
import java.io.*;
import java.net.*;
import org.w3c.dom.*;
import org.apache.xerces.parsers.*;
import org.xml.sax.InputSource;


public class XMLHelper {
   static DOMParser parser = new DOMParser();
   static final String DEFAULT_PROPERTIES_FILE =
                                          "Jazz.properties";
   //static String tagNames[] = {"TYPE","LOGICAL","GROUP1"};
   //static String tagNames[] = {"TYPE"};
   //static String tagNames[] = {"NAME","TYPE"};

   static String tagNames[] = {"TYPE","NAME","SPECIALTY"};

   // method call for converting XML descriptor to a route
   // compatible with underlying Routing Infrastructure
   // Convert XML descriptor to FLAPPS Routable Name
   public static String formatXML(String xmlString){
      String outputString = "Jazz";
      if (xmlString == null) {
          Utilities.error("Null string input");
          return null; 
      }
      Document d = null;
      try {
          parser.reset();
          ByteArrayInputStream bais = new ByteArrayInputStream(xmlString.getBytes());
          parser.parse(new InputSource(bais));
          d = parser.getDocument();
      } 
      catch (Exception e) {
          Utilities.error("XMLHelper error: " + e);
          return null;
      }

      int temp=0;
      for(int i=0; i < tagNames.length; i++) {
          NodeList nl = d.getElementsByTagName(tagNames[i]);
          String tempString =  new String("." + getText(nl.item(0)));
          if(!tempString.equals(".*"))
             outputString = outputString.concat(tempString);
      } //for
      return outputString;   
   }

   // method call for converting XML descriptor to a route
   // compatible with underlying Routing Infrastructure
   // Convert XML descriptor to FLAPPS Routable Name
   public static String formatXML(String xmlString,int index){
      String outputString = "Jazz";
      if (xmlString == null) {
          Utilities.error("Null string input");
          return null; 
      }
      Document d = null;
      try {
          parser.reset();
          ByteArrayInputStream bais = new ByteArrayInputStream(xmlString.getBytes());
          parser.parse(new InputSource(bais));
          d = parser.getDocument();
      } 
      catch (Exception e) {
          Utilities.error("XMLHelper error: " + e);
          return null;
      }

      int temp=0;
      for(int i=0; i < tagNames.length && i < index ; i++) {
          Utilities.debug("Retrieving tagName " + tagNames[i]);
          NodeList nl = d.getElementsByTagName(tagNames[i]);
          String tempString =  new String("." + getText(nl.item(0)));
          if(!tempString.equals(".*"))
             outputString = outputString.concat(tempString);
      } //for
      return outputString;   
   }



   // method call for retrieving attribute from an xml string 
   public static String getAttribute(String xmlString,String attribute){
      if (xmlString == null) { 
          Utilities.error("Null string input for SETregister");
          return null; 
      }

      Document d = null;
      try {
          parser.reset();
          ByteArrayInputStream bais = new ByteArrayInputStream(xmlString.getBytes());
          parser.parse(new InputSource(bais));
          d = parser.getDocument();
      } 
      catch (Exception e) {
           Utilities.error("XMLHelper error: " + e);
           return null;
      }

      int temp=0;
      NodeList nl = d.getElementsByTagName(attribute);
      
      // FOR each tag found of this tagname, DO:
      String outString =  new String(getText(nl.item(0)));
      return outString;   
   }

 
   private static String getText(Node n) {
     Node child;
     if (n == null)
         return "*";
     if (n.getNodeType() == Node.ELEMENT_NODE) {
        if ((child = n.getFirstChild()) != null) {
           return child.getNodeValue();
        }
     } else if (n.getNodeType() == Node.TEXT_NODE)
      return n.getNodeValue();
     return null;
  } 

  public static void main(String []args) {
     String xmlString = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/resource.dtd\"><RESOURCE><TYPE>FileSharing</TYPE><NAME>Gnutella</NAME><OWNER>Jaideep Dharap</OWNER><NETWORK name=\"IP\"><ADDRESS>sacajawea.cs.ucla.edu</ADDRESS><PORT>9000</PORT></NETWORK><LOCATION name=\"LOGICAL\"><GPS>112.23</GPS><LOGICAL>LASRLAB</LOGICAL></LOCATION><ENSEMBLEGROUP name=\"GROUP1\"><GROUP1>Jai</GROUP1><GROUP2>LASR</GROUP2><GROUP3>CS,UCLA</GROUP3></ENSEMBLEGROUP><ADDITIONALXML></ADDITIONALXML></RESOURCE>";
    formatXML(xmlString);
  }
}

