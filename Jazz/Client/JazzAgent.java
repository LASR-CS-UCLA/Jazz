package Jazz.Client;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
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
     Utilities.status("\n ---------- Jazz : Initializing JazzLayer ------- \n");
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

     //Utilities.status("Loading relevant cache.");
     cache = RegistryInterface.create();

     //Utilities.status("Creating Local Registry.");
     localRegistry = RegistryInterface.create();

     //Utilities.status("Creating Network Interface.");
     agentChannel = NetworkInterface.create(myName);  // get announcement channel
     //Utilities.status("Running Clustering protocol...");
     cluster();
     String clusterPeer = Utilities.getProperty("ClusterPeer");
     //clusterPeerAddress = agentChannel.getAddressBytes(clusterPeer);
     clusterOwner = Utilities.getProperty("ClusterOwner");

     Utilities.status("\n ---------- Jazz Layer : Initialition Complete !! ---------\n\n");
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

     if (clusterHeadAddress != null) {
       registration.replaceDstAddress(clusterHeadAddress);
       agentChannel.sendMessage(registration);     
     }
  }

  public void query(Message queryMessage,int mode) {
     Vector resultsVector;
     String query = new String(queryMessage.getDescriptor());
     String queryOwner = XMLHelper.getAttribute(
                            query,"OWNER");

     Utilities.debug("---------------Query owner = " + queryOwner );
     //if(mode==0)
     if(queryOwner.equals(clusterOwner)){
         propagateQuery(queryMessage); 
     }
     else 
     {
        int index1 = query.indexOf(queryOwner);
        int index2 = index1 + queryOwner.length();
        String tempQuery=query.substring(0,index1);
        query = new String(tempQuery+query.substring(index2));     
        resultsVector = queryLocalRegistry(query);
        if(resultsVector.size() != 0 ) {
           //sendReply(query,resultsVector);
           forwardRequest(queryMessage,resultsVector);
           return;
        }
     }
  }

  public void propagateQuery(Message query) {
     Utilities.debug("Propagting query .................." );
     if(!isClusterHead){
       query.replaceDstAddress(clusterHeadAddress);
       agentChannel.sendMessage(query);     
       return;
     }
     if(isClusterHead && clusterPeerAddress!=null){
       query.replaceDstAddress(clusterPeerAddress);
       agentChannel.sendMessage(query);     
     }
  }

  public void receiveReply(Message reply) {
  }

  public Vector queryLocalRegistry(String query) {
     Utilities.debug("Querying LocalRegistry...... = " + query);
     //Caching TBD -- registry.addRegistration(query);
     Vector results = localRegistry.Query(query);
     Utilities.debug("Results from LocalRegistry " + results.toString());
     return results; 
  }

  public void forwardRequest(Message queryMsg,Vector resultsVector){
     String results = resultsVector.toString();
     String dest = XMLHelper.getAttribute(
                            (resultsVector.firstElement()).toString(),"ADDRESS");
     String destPort = XMLHelper.getAttribute(
                            (resultsVector.firstElement()).toString(),"PORT");
     String destAddress = new String(dest+":"+destPort); 
     //Utilities.status("Forwarding Query to ...." + destAddress);
     byte []address = agentChannel.getAddressBytes(destAddress);
     queryMsg.replaceDstAddress(address);
     agentChannel.sendMessage(queryMsg);     
  }

  public void sendReply(Message queryMsg,Vector resultsVector){
     String results = resultsVector.toString();
     results = results.substring(0,results.indexOf("/RESOURCE") + 10);
     results = results.concat("]");
     //Utilities.status("Sending Results .... \n" + resultsVector.toString());
     Message replyMsg= new Reply(queryMsg,results);
     agentChannel.sendMessage(replyMsg);
  }

  public void queryLocalCache(String query) {
  }

  // Main function - for testing purposes only.
  // The class will be invoked by the Jazz Main class in practice
  public static void main(String[] args) {
      JazzAgent agent = new JazzAgent();
  }

  public void cluster() {
     
     clusterChannel = NetworkInterface.create(myName,"ClusterChannel");  // get announcement channel
     clusterPeer = new ClusterPeer(clusterChannel,isClusterHead,this);
     clusterPeer.detectPeers();
     clusterPeer.detectClusterHead(); 
     //clusterHeadAddress = clusterPeer.getClusterHead(); 
  }

  public void detectedExternalCluster(String peerAddress) {

    String genericQuery = "<?xml version=\"1.0\"?><RESOURCE><TYPE>reco</TYPE></RESOURCE>";
    //String genericQuery = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/resource.dtd\"><RESOURCE><TYPE>reco</TYPE></RESOURCE>";


     Utilities.debug("\nClusterHead detected external cluster" + peerAddress);
     // Get External Cluster Address
     clusterPeerAddress = agentChannel.getAddressBytes(peerAddress);
     
     // Inform all applications of new cluster
     Beacon beacon = new Beacon();
     beacon.addPayload(new String("Found new Personal Cluster").getBytes());
     // Use generic query to find all applications from registry
     Vector resultsVector = queryLocalRegistry(genericQuery);
     while(resultsVector.size() != 0 ) {
         String dest = XMLHelper.getAttribute(
                            (resultsVector.firstElement()).toString(),"ADDRESS");
         String destPort = XMLHelper.getAttribute(
                            (resultsVector.firstElement()).toString(),"PORT");
         agentChannel.sendMessage(beacon.getBytes(),dest,destPort);     
         resultsVector.remove(0);
     } 
  }
} 


