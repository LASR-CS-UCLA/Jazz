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

public class ResourceAgent{

private ResourceMessageHandler messageHandler= null;
private ResourceAnnouncer announcer = null;

public ResourceAgent() {
  
  //Utilities.debug("\nCreating ResourceAnnouncer.....");
  announcer = ResourceAnnouncer.create();

  //Utilities.debug("\nCreating ResourceMessageHandler.....");
  messageHandler = ResourceMessageHandler.create();

}

public static void main(String []args) {
   ResourceAgent resourceAgent = ResourceAgent.create(args[0]);
} 

  public void init(){

  }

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
      String fileName = new String(home + "/.jazz-" + host + "/" + resourceName + ".properties"); 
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

