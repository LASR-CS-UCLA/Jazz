package Jazz.Client;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Registry.*;
import Jazz.Message.*;

public abstract class JazzLayer extends Thread {

  String myName = "ClientAgent";
  String clusterHead = null;
  byte []clusterHeadAddress = null;
  byte []clusterPeerAddress = null;
  RegistryInterface localRegistry = null;
  RegistryInterface cache = null;
  NetworkInterface agentChannel = null;
  NetworkInterface clusterChannel = null;
  ClusterPeer clusterPeer = null;
  boolean isClusterHead = true;
  String clusterOwner=null;

     // Initialize all variables according to the configuration
     // *** Steps are :-
     // *** 1 - Bootup
     //             - Detect local environment 
     //             - Initialize environment
     //             - Load Local Registry ( If I am clusterhead ..
     //               load it as the local registry service for the cluster)
     // *** 2 - Detect network and cluster peers.
     // *** 3 - Detect (elect in the future) clusterhead
     // *** 4 - Get Network Channel
     // *** 5 - Start Thread - Query and Reply to messages 
     //  *****/

  public abstract void init();

  public abstract void cluster();
  public abstract void detectedExternalCluster(String peerAddress);

  public abstract void register(Message registration);

  public abstract void query(Message query,int mode);

  public abstract void receiveReply(Message reply);
  public abstract void sendReply(Message queryMsg,Vector resultsVector);
  public abstract void forwardRequest(Message queryMsg,Vector resultsVector);

  public abstract Vector queryLocalRegistry(String query);

  public abstract void queryLocalCache(String query);

  // Member access methods
  public RegistryInterface getRegistry(){
     return localRegistry; 
  }
} 


