package Jazz.Client;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Registry.*;
import Jazz.Message.*;

public class JazzAgent extends JazzLayer{


  /**
   * Calls init()
   */
  public JazzAgent() {
    setName("JazzAgent");
    init();
  }



  /**
   * Initialize and start the JazzAgent thread.  This reads from
   * the properties file:
   * <tt>~/.jazz-hostname/JazzClientAgent.properties</tt>.
   *
   * <P>
   * Properties used:
   * <ul>
   * <li>All properties needed by RegistryInterface
   * <li>NetworkInterface key'd to "ClientAgent"
   * </ul>
   * 
   *<P>
   * <pre>
   * *** Steps are :-
   * *** 1 - Detect local environment
   * *** 2 - Load relevant cache
   * *** 3 - Load Local Registry
   * *** 4 - Get Network Channel
   * *** 5 - Start Thread
   * </pre>
   */  
  public void init() {
     String home = System.getProperty("user.home");
     Utilities.status("\n ---------- Jazz : Initializing JazzAgent ------- \n");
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


     Utilities.readPropertiesFile(home + "/.jazz-" + host + 
                                  "/JazzClientAgent.properties"); 

     Utilities.status("Loading relevant cache.");
     cache = RegistryInterface.create();

     Utilities.status("Creating Local Registry.");
     localRegistry = RegistryInterface.create();

     Utilities.status("Creating Network Interface.");
     agentChannel = NetworkInterface.create(myName);  // get announcement channel
     Utilities.status("Running Clustering protocol...");

     Utilities.status("\n ---------- Jazz Agent : Initialition Complete !! ---------\n\n");
     this.start();
  }

  public void run() {
       while(true) {
          byte recvPacket[] = agentChannel.receiveMessage();
          Message recvMessage = new Message(recvPacket);
          byte type = recvMessage.getType();
          if(type == 2) { 
               Utilities.debug("\nForwarding Registration ");
               register(recvMessage);
          }
          if(type == 3) { 
               Utilities.debug("\nForwarding Query \n");
               query(recvMessage,1);
          }
          if(type == 4) {
               Utilities.debug("\nForwarding Reply \n");
               receiveReply(recvMessage);
          }
       }  
  }
 
  public void register(Message registration) {
     //Utilities.debug("Adding registration to local registry....." + localRegistry);
     localRegistry.addRegistration(new String(registration.getDescriptor()));

     String reg =  new String(registration.getDescriptor());
     //Utilities.debug("Sending registration to resolver....." + reg);

     if (serverAddress == null) {
       Utilities.error("Refusing to send reg message to null address!");
     }
     else {
       registration.replaceDstAddress(serverAddress);
       agentChannel.sendMessage(registration);     
     }
  }

  public void query(Message query,int mode) {
     if(mode==0)
     {
        queryLocalRegistry(new String(query.getDescriptor()));
        //queryLocalCache(query);
     }
     
     if (serverAddress == null) {
       Utilities.error("Refusing to send query to null address");
     }
     else {
       query.replaceDstAddress(serverAddress);
       agentChannel.sendMessage(query);     
     }
  }

  public void receiveReply(Message reply) {
     //Utilities.debug("Received reply ....." + new String(reply.getPayload()));
  }


  public void queryLocalRegistry(String query) {
     Utilities.debug("Querying LocalRegistry...... = " + query);
     //Caching TBD -- registry.addRegistration(query);
     Vector results = localRegistry.Query(query);
     Utilities.debug("Results from LocalRegistry = " + results.toString()); 
     Vector tags = new Vector();
     tags.addElement("ADDRESS");
     results = localRegistry.Query(query,tags);
     Utilities.debug("Results from LocalRegistry for tag = " + results.toString()); 
  }

  public void queryLocalCache(String query) {
  }

  // Main function - for testing purposes only.
  // The class will be invoked by the Jazz Main class in practice
  public static void main(String[] args) {
    new JazzAgent();
  }

  public void cluster() {
     clusterPeer = new ClusterPeer(agentChannel,clusterHead,this);
     clusterPeer.detectPeers();
     clusterPeer.detectClusterHead(); 
     serverAddress = clusterPeer.getClusterHead(); 
  }

  public void detectedExternalCluster() {
     Utilities.debug("\nClusterHead detected external cluster\n");
  }
} 


