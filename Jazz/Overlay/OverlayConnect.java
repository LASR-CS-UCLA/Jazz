// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Abstract Network Interface class for the Jazz Architecture

// Functionality - TBW

package Jazz.Overlay;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Message.*;
import Jazz.LocalArea.MessageHandler;

public abstract class OverlayConnect {


  /**
   * Instantiate a new OverlayConnect subclass as named in the
   * properties.
   *
   * <p>
   * Properties used:
   * <ul>
   * <li><tt>OverlayConnectClass</tt>
   * <li><tt>StaticConnections</tt>
   * </ul>
   */
  public static OverlayConnect create() {
    String interfaceName = Utilities.getProperty("OverlayConnectClass");
    int connections = Utilities.getIntProperty("StaticConnections",0);
    Utilities.status("Creating OverlayConnect = " + interfaceName + " with connections = " + connections + "\n");
    OverlayConnect iface = null;

    if (interfaceName == null || connections == 0) {
      Utilities.error("OverlayConnect.Create : Either interfaceName or connections set to null" );
      return null;
    } else {
      try {
        Class interfaceClass = Class.forName(interfaceName);
        iface = (OverlayConnect) interfaceClass.newInstance();
      } catch (Exception e) {
        Utilities.error("Failure loading interface: " + interfaceName);
        return null;
      }
    }
    //iface.init(jazzHandler);
    return iface;
  }
   
   public abstract void init(Jazz.LocalArea.MessageHandler jazzHandler);
   public abstract void propogateResource(String xmlString);
   public abstract void propogateQuery(String xmlString,byte []message);
   public abstract void logMessage(String sender,String message);
} 
