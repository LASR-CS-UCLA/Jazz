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
  
  public ClusterPeer(){
    Utilities.debug("In ClusterAgent constructor" );
  }

  public void detectPeers(){
    Utilities.debug("In ClusterAgent detectPeers" );
  }
  
  public void detectClusterHead(){
    Utilities.debug("In ClusterAgent detectClusterHead" );
  }

  public byte[] getClusterHead(){
    Utilities.debug("In ClusterAgent getClusterHead" );
    return clusterHeadAddress;
  }
} 

