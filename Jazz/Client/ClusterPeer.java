package Jazz.Client;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Registry.*;
import Jazz.Message.*;

public class ClusterPeer {
  byte [] clusterHeadAddress;
  NetworkInterface netIntf;  
  public ClusterPeer(NetworkInterface netInterface){
    Utilities.debug("In ClusterAgent constructor" );
    netIntf = netInterface;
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
} 

