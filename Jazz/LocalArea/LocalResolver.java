// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Local Resource Manager for the Jazz Architecture

// The Local Resolver is the main component of the 
// local resource management architecture.
// Functions :- TBW

package Jazz.LocalArea;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Registry.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Overlay.*;


public class LocalResolver {
  private Jazz.Network.NetworkInterface announceChannel = null; 
  private Jazz.Network.NetworkInterface requestChannel = null; 
  private RegistryInterface registry = null;
  private MessageHandler messageHandler= null;
  private Announcer announcer = null;
  private OverlayConnect overlayConnect;




  /**
   * Create the LocalResolver by reading a properties file and
   * creating a bunch of classes: an Announcer, a RegistryInterface,
   * an OverlayConnect, and a MessageHandler.
   *
   * <P>
   * Properties file is: <tt>~/.jazz-hostname/JazzResolver.properties</tt>.
   *
   * <p>
   * Properties needed:
   * <ul>
   * <li>Whatever properties are needed by Announcer.
   * <li>Wheverer properties are needed by RegistryInterface.
   * <li>Wheverer properties are needed by OverlayConnect.
   * <li>Wheverer properties are needed by MessageHandler.
   * </ul>
   *
   */
  public LocalResolver() {
    Utilities.status
      ("\n------------- Jazz: Initializing Local Resolver -----------");
  
    Utilities.status("\nReading LocalResolver properties.");
    String home = System.getProperty("user.home");
    String host=null;
    try {
      host = (InetAddress.getLocalHost()).getHostName();
      int index =  host.indexOf(".");
      if (index != -1)
        host = host.substring(0,index);
    }
    catch(Exception e) {
      Utilities.error("Localresolver error: " + e);
    }

    if (host != null) {
      String pfile = home + "/.jazz-" + host + "/JazzResolver.properties";
      Utilities.status("Attempting to read properties from: " + pfile);

      Utilities.readPropertiesFile
        (home + "/.jazz-" + host + "/JazzResolver.properties");  
    }
    else {
      Utilities.error
        ("Unable to determine host name, giving up on properties.");
    }

    announcer = new Announcer();

    registry = RegistryInterface.create();

    overlayConnect = OverlayConnect.create();

    messageHandler = new MessageHandler(registry,overlayConnect);
  
    Utilities.status
      ("-------------- Jazz : Initialization Complete !! -------------\n\n");

  }



  public static void main(String []args) {
    LocalResolver resolver = new LocalResolver();
  } 

 
}

