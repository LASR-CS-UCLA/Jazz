// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Abstract Registry Interface class for the Jazz Architecture

// Functionality - TBW

package Jazz.Registry;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;

public abstract class RegistryInterface {
  
  // Generic send message method
  public abstract void addRegistration(String registration);
  
  // Generic query method
  public abstract Vector Query( String query); 

  // Query for specific tags method
  public abstract Vector Query( String query,Vector tagVector); 





  /**
   * Instantiate a new RegistryInterface subclass.  
   *
   * <P>
   * Properties used:
   * <ul>
   *
   * <li><tt>RegistryInterfaceClass</tt>: The class name of the class
   * (RegistryInterface subclass) we will instantiate.  In most cases
   * this is likely to be "Jazz.Registry.XSetRegistry"
   *
   * </ul>
   *
   *
   */
  public static RegistryInterface create() {
    String interfaceName = Utilities.getProperty("RegistryInterfaceClass");
    //Utilities.status("Creating RegistryInterface = " + interfaceName + "\n");
    RegistryInterface iface = null;

    if (interfaceName == null) {
      Utilities.error("RegistryInterface.create Error: RegistryInterfaceClass set to null");
      return null;
    } else {
      try {
        Class interfaceClass = Class.forName(interfaceName);
        iface = (RegistryInterface) interfaceClass.newInstance();
      } catch (Exception e) {
        Utilities.error("Failure loading interface: " + interfaceName);
        return null;
      }
    }
    return iface;
  }
   
  public abstract void init();
} 


