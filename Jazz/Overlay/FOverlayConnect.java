/*------------------------------------------------------------------------
 * Overlay.FOverlayConnect.java
 *
 *----------------------------------------------------------------------*/
/**
 * @file   Overlay/OverlayConnect.java
 * @author Jaideep Dharap <jaideep@cs.ucla.edu>
 * @date   Sun Sep 14 12:37:39 2002
 * 
 * @brief Overlay Connection for Resolvers  
 */

package Jazz.Overlay;

import java.io.UnsupportedEncodingException;

//Import FLAPPS classes
//import org.aero.JFLAPPS.*;

import Jazz.Util.Utilities;
import Jazz.Util.XMLHelper;
import Jazz.Overlay.Flapps.FlappsInterface;
import Jazz.LocalArea.MessageHandler;
import Jazz.Util.Instrumenter;
/// FOverlayConnect

public class FOverlayConnect extends OverlayConnect 
{

  // Interface to Flapps
  FlappsInterface flappsInterface;
  Jazz.LocalArea.MessageHandler jazzHandler;

  /// The constructor
  public FOverlayConnect()
  {

  }

  // init method
  public void init(Jazz.LocalArea.MessageHandler jazzHandler)
  {
     try {
         flappsInterface = new FlappsInterface(jazzHandler);
     }
     catch (Exception e){
         Utilities.error("FOverlayConnect exception " + e);
     }

  }
 
  public void actionStaticRoute(String route){
     Utilities.debug("Adding Static Route " + route);
     flappsInterface.actionStaticRoute(route);
  } 
  
  public void propogateResource(String xmlString){
     int index=3;
     for(int i=0;i<index ;i++) {
        String format = XMLHelper.formatXML(xmlString,i+1);
        Utilities.debug("FOverlayConnect: Adding Resource : " + format);
        flappsInterface.propogateResource(format);
        format = format.concat(".*");
        actionStaticRoute(format);
     }
  } 

  public void propogateQuery(String request,byte []msg){
     System.out.println("Parsing XMLString = \n" + request);
     String format = XMLHelper.formatXML(request);
     if ( format.charAt(format.length() - 1) != '*')
         format = format.concat(".*");
     Utilities.debug("Propogating Query : " + format);
     flappsInterface.propogateQuery(format,msg);
  } 

  /// Debug Main!
  public static void main(String[] args)
  {
    FOverlayConnect 		fconnect;
  }

  
  public void logMessage(String sender,String message) {
     Instrumenter.message(sender,message);
 
  }
}
