// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Local Resource Manager for the Jazz Architecture

// The Local Resolver is the main component of the 
// local resource management architecture.
// Functions :- TBW

package Jazz.Resource;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;



/**
 * This class defines a framework for loading ResourceAgent subclasses
 * by specifing their name.
 *
 *
 */
public class ResourceAgent{

  private ResourceMessageHandler messageHandler= null;
  private ResourceAnnouncer announcer = null;




  /**
   * The default constructor just calls the create methods on
   * ResourceAnnouncer and ResourceMessageHandler.  This constructor
   * is the one used by the create() method when a new ResourceAgent
   * subclass is instantiated.
   */
  public ResourceAgent() {
  
    //Utilities.debug("\nCreating ResourceAnnouncer.....");
    announcer = ResourceAnnouncer.create();

    //Utilities.debug("\nCreating ResourceMessageHandler.....");
    messageHandler = ResourceMessageHandler.create();

  }


  /**
   * Get a reference to the current message handler.  The message
   * handler should be available after instantiation.
   *
   * @return the message handler associated with this agent.
   */
  public final ResourceMessageHandler getMessageHandler() {
    return(messageHandler);
  }


  /**
   * Get a reference to the current announcer.  The resource announcer
   * should be available after instantiation.
   *
   * @return the announcer associated with this agent. 
   */
  public final ResourceAnnouncer getAnnouncer() {
    return(announcer);
  }



  /**
   * Expects a single argument which is passed to the create() method
   * of this class.
   */
  public static void main(String []args) {
    ResourceAgent resourceAgent = ResourceAgent.create(args[0]);
  } 


  /**
   * The default implentation of this does nothing.  However this
   * method is called just after the ResourceAgent subclass is
   * instantiated by the create() method.
   */
  public void init(){ }



  /**
   * Create a new ResourceAgent given a resource name.  The resource
   * name must map to the name of a properties file.  A ResourceAgent
   * subclass specified in the properties file is instantiated via the
   * default no-arg constructor, init() is called on the new class,
   * and the class is returned to the caller.
   *
   * <p>
   *
   * The properties are loaded into the Utilities object from a file
   * whose name is based on the passed in resourceName.  These
   * properties are then used in many places in the Jazz system.
   *
   * <p>
   *
   * The properties file is expected to be called:
   * <tt>~/.jazz-HOSTNAME-resourceName.properties</tt>
   * 
   * <p>
   *
   * The only property that this particular method requires is
   * <code>Agent</code>.  And this must be set to the class name of 
   * a subclass of ResourceAgent.  This is the class that is returned
   * by this method.
   *
   *
   * @param resourceName a java class name.
   * @return a new ResourceAgent subclass, or null.
   */
  public static ResourceAgent create(String resourceName) {

    String home = System.getProperty("user.home");
    String host = null;
    try {
      host = (InetAddress.getLocalHost()).getHostName();
      int index =  host.indexOf(".");
      if (index != -1)
        host = host.substring(0,index);
    }
    catch(Exception e) {
      Utilities.error("Localresolver error: " + e);
    }

    String fileName = home + "/.jazz-" + host + "/" + 
      resourceName + ".properties"; 

    Utilities.status("Reading Resource properties...." + fileName);
    Utilities.readPropertiesFile(fileName);  

    String agentName = Utilities.getProperty("Agent");
    Utilities.status("\nCreating ResourceAgent = " + agentName);
    ResourceAgent agent = null;

    if (agentName == null) {
      Utilities.error("ResourceAgent.CreateAndStart Error:Agent set to null");
      return null;
    } else {
      try {
        Class agentClass = Class.forName(agentName);
        agent = (ResourceAgent) agentClass.newInstance();
      } catch (Exception e) {
        Utilities.error("Failure loading class: " + agentName);
        return null;
      }
    }
    agent.init();
    return agent;
  }

}

