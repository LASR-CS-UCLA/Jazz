// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Abstract Network Interface class for the Jazz Architecture

// Functionality - TBW

package Jazz.Network;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Message.*;


public abstract class NetworkInterface {


  /**
   * Instantiate a NetworkInterface subclass with the name given
   * by the <tt>NetworkInterfaceClass</tt> property.
   *
   * Uses properties:
   * <ul>
   *
   * <li><tt>NetworkInterfaceClass</tt>: The class name of a
   * NetworkInterface subclass.
   *
   * <li>The particular NetworkInterface subclass that is created will
   * probably use some properties aswell.
   *
   * </ul>
   *
   * @param userClass a value that is passed to init().
   */
 public static NetworkInterface create(String userClass) {
      String interfaceName = Utilities.getProperty("NetworkInterfaceClass");
      NetworkInterface iface = null;

      if (interfaceName == null) {
        Utilities.error("NetworkInterface.CreateAndStart Error: NetworkInterfaceClass set to null");
        return null;
      } else {
         try {
            Class interfaceClass = Class.forName(interfaceName);
            iface = (NetworkInterface) interfaceClass.newInstance();
         } catch (Exception e) {
            Utilities.error("Failure loading interface: " + interfaceName);
            return null;
         }
      }
      iface.init(userClass);
      return iface;
   }
  
  /**
   * Instantiate a NetworkInterface subclass with the name given
   * by the <tt>NetworkInterfaceClass</tt> property.
   *
   * Uses properties:
   * <ul>
   *
   * <li><tt>NetworkInterfaceClass</tt>: The class name of a
   * NetworkInterface subclass.
   *
   * <li>The particular NetworkInterface subclass that is created will
   * probably use some properties aswell.
   *
   * </ul>
   *
   * @param userClass a value that is passed to init().
   * @param channelType defines the type of network channel 
                                  1. Cluster channel
                                  2. Communication channel.
            This is so that the cluster channel can perform the clustering
            and set up the cluster so that the higher layers can then use
            a different channel if they want to.
            E.g. Personal clusters - the cluster channel is bluetooth. Once
            the clustering is done, then higher layers can use just the IP 
            network-interface for the communication channel 
   */
 public static NetworkInterface create(String userClass,String channelType) {
      NetworkInterface iface = null;
      String interfaceName = Utilities.getProperty(channelType);

      if (interfaceName == null) {
        Utilities.error("NetworkInterface.CreateAndStart Error: NetworkInterfaceClass set to null");
        return null;
      } else {
         try {
            Class interfaceClass = Class.forName(interfaceName);
            iface = (NetworkInterface) interfaceClass.newInstance();
         } catch (Exception e) {
            Utilities.error("Failure loading interface: " + interfaceName);
            return null;
         }
      }
      iface.init(userClass);
      return iface;
   }
  
  
  /**
   * Called from the create() method with the same argument that
   * is passed into create().
   *
   * @param userClass the argument passed to create()
   */
  public abstract void init(String userClass);
  

   // Send message
  public abstract void sendMessage(byte []msg, String netAddr, String secondAddr);
  public abstract void sendMessage(Message m);

  // Generic receive message method
  public abstract byte[] receiveMessage(); 

   // get NetworkAddress 
   public abstract byte[] getAddressBytes(String addressString);
   public abstract byte[] getAddressBytes();
   public abstract String getAddressString();
   
   /*
    * Clustering Methods
   */
   // detect network peers ( this will differ for each  network type 
   public abstract void detectNetworkPeers();
   public abstract void detectClusterHead();
   public abstract boolean detectExternalNetworkPeers();
   // setup my node as a cluster peer
   // peerType will indicate whether its a 
   // normal peer = 0
   // clusterhead = 1 
   // Again, each network type might have additional uses for this 
   public abstract void setupAsClusterPeer(int peerType);
   protected int CLUSTER_PEER= 0;
   protected int CLUSTER_HEAD =1;
} 


