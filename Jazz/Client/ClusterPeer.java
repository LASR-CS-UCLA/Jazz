package Jazz.Client;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Registry.*;
import Jazz.Message.*;

public class ClusterPeer extends Thread{
  byte [] clusterHeadAddress;
  ClusterHead clusterHead;
  boolean isClusterHead;
  NetworkInterface netIntf; 
  JazzAgent myJazzAgent;
 
  public ClusterPeer(NetworkInterface netInterface,boolean head,
                     JazzAgent jazzAgent){
    //Utilities.debug("In ClusterPeer constructor" );
    netIntf = netInterface;
    myJazzAgent = jazzAgent;
    isClusterHead = head;
  }

  public void detectPeers(){
   // netIntf.detectNetworkPeers();
    //Utilities.debug("In ClusterPeer detectPeers" );
  }
  
  public void detectClusterHead(){
    if(isClusterHead) {
       clusterHead = new ClusterHead(netIntf,myJazzAgent);
       clusterHeadAddress = clusterHead.address();
       clusterHead.start();
    }
    //netIntf.detectClusterHead();
    //Utilities.debug("In ClusterPeer detectClusterHead" );
  }

  public byte[] getClusterHead(){
    //Utilities.debug("In ClusterPeer getClusterHead" );
    return clusterHeadAddress;
  }

  public void run(){
  }
} 

