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
  NetworkInterface netIntf; 
  JazzAgent myJazzAgent;
 
  public ClusterPeer(NetworkInterface netInterface,boolean head,
                     JazzAgent jazzAgent){
    Utilities.debug("In ClusterAgent constructor" );
    netIntf = netInterface;
    myJazzAgent = jazzAgent;
    if(head) {
       clusterHead = new ClusterHead(netIntf,jazzAgent);
       clusterHeadAddress = clusterHead.address();
    }
  }

  public void detectPeers(){
    netIntf.detectNetworkPeers();
    Utilities.debug("In ClusterAgent detectPeers" );
  }
  
  public void detectClusterHead(){
    netIntf.detectClusterHead();
    Utilities.debug("In ClusterAgent detectClusterHead" );
  }

  public byte[] getClusterHead(){
    Utilities.debug("In ClusterAgent getClusterHead" );
    return clusterHeadAddress;
  }

  public void run(){
  }
} 

