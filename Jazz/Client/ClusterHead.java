package Jazz.Client;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Registry.*;
import Jazz.Message.*;
import Jazz.LocalArea.*;

public class ClusterHead extends Thread{
  byte [] address;
  NetworkInterface netIntf;  
  JazzAgent myJazzAgent;
  MessageHandler messageHandler;
  public ClusterHead(NetworkInterface netInterface, JazzAgent jazzAgent){
    Utilities.debug("In ClusterHead constructor" );
    netIntf = netInterface;
    myJazzAgent = jazzAgent;
    messageHandler = new MessageHandler(jazzAgent.getRegistry());
  }

  public boolean detectExternalClusters(){
    Utilities.debug("In ClusterHead detectPeers" );
    return netIntf.detectExternalNetworkPeers();
  }

  public byte []address(){
    return address;
  }
  
  public void run(){
    while(true) {
      boolean found = detectExternalClusters();
      if(found) {
           Utilities.debug("ClusterHead detected external cluster" );
           String interClusterScript = Utilities.getProperty("InterClusterScript");
           Utilities.debug("Bringing up cluster peer from - " + interClusterScript);
           if(interClusterScript !=null){   
              try{
                 Runtime.getRuntime().exec(interClusterScript); 
              }
              catch(Exception e){
                 Utilities.error("BlueTooth Init : " + e);
              }
           }
           // !!HACK!!
           // Hardcoding peer address right now for demo
           String clusterPeer = Utilities.getProperty("ClusterPeer");
           myJazzAgent.detectedExternalCluster(clusterPeer);
           try{
               sleep(1000000);
           }
           catch (java.lang.InterruptedException e){
              Utilities.error("ClusterHead thread interrupted " + e );
           }
      }
      // test code --remove --
      else {
           try{
               sleep(10000);
               String clusterPeer = Utilities.getProperty("ClusterPeer");
               myJazzAgent.detectedExternalCluster(clusterPeer);
           }
           catch (java.lang.InterruptedException e){
              Utilities.error("ClusterHead thread interrupted " + e );
           }
      }
    }
  }
} 

