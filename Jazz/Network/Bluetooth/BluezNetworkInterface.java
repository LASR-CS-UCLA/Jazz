// Jaideep Dharap (jaideep@cs.ucla.edu)
// Bluetooth Network Interface class for the Jazz Architecture
// Meant for the bluez interface to java

// Class to represent Bluetooth network to Jazz
// Functionality - TBW

package Jazz.Network.Bluetooth;
import java.util.*;
import java.io.*;
import java.net.*;

import Jazz.Util.*;
import Jazz.Message.Message;
import Jazz.Network.*;

import com.appliancestudio.jbluez.*;

public class BluezNetworkInterface extends Jazz.Network.NetworkInterface {
  String userName="Bluez";

    /**
     * Bluetooth Specifications
     */
    private BluetoothSpecifications btSpecs;
    private String clusterHeadURL;

    // Bluez classes
    BlueZ bluez = new BlueZ();
    InquiryInfo inquiryInfo;
    Vector networkPeers,externalNetworkPeers;


  // Initializer function 
  // Sets port number on which the channel should be opened 
  public void init(String userClass){
        if(userClass != null)
            userName = new String(userClass);
        //Utilities.status("BlueTooth Init : " + userName );
        /*
         * Set up our side of the Peer point
         */
         setupAsClusterPeer(CLUSTER_PEER);
  }

  // Generic send message method
  // accepts message in byte array form and destination address and port pair 
  public void sendMessage(byte []data, String netAddr, String secondAddr) {
        //Utilities.status("BlueTooth sendMessage : " + netAddr + ":" + secondAddr + "--  " + data );
    
  }

  // Send message method - used Class Jazz.Message.Message
  // accepts message in byte array form and destination address and port pair 
  public void sendMessage( Message msg) {
    //Utilities.status("BlueTooth sendMessage : " + msg.toString());
  }

  // Generic receive message method
  // returns message in byte array form 
  public byte [] receiveMessage() {
    byte []message=null;
    String messageStr = "";
    byte[] data = null;
    int length;

    Utilities.status("BlueTooth receiveMessage : ");
    return data;
  }

  // convert address:port pair into bytes
  // netString is in string format
  //     for e.g. "sacajawea.cs.ucla.edu:9000"

  public byte[] getAddressBytes(String netString){
    byte []address=null;
    //Utilities.status("BlueTooth getAddressBytes: ");
    return address; 
  }

  public byte[] getAddressBytes(){
    String localAddress=null;
    try{
         localAddress = new String(bluez.hciDevBTAddress(0).toString());
    }
    catch(BlueZException e) {
    }
    return localAddress.getBytes(); 
  }

  public String getAddressString(){
     String address=null;
     //Utilities.status("BlueTooth getAddressBytes: localhost");
     try{
         address = new String(bluez.hciDevBTAddress(0).toString());
     }
     catch(BlueZException e) {
     }
     return address; 
  }
  
  public void detectNetworkPeers(){
     Utilities.debug(userName + ": Detecting Bluetooth Network Peers");
     try{
         inquiryInfo = bluez.hciInquiry(0);
         networkPeers = inquiryInfo.devices();
         System.out.println("Network peers = " + ((InquiryInfoDevice)networkPeers.elementAt(0)).toString());
     }
     catch(BlueZException e) {
         Utilities.error(userName + ": Error Detecting Bluetooth Network Peers" + e);
     }
  }

  public void setupAsClusterPeer(int peerType) {
     String clusterInitScript = Utilities.getProperty("ClusterInitScript");
     Utilities.debug("Bringing up cluster peer from - " + clusterInitScript);
     if(clusterInitScript !=null){   
        try{
           Runtime.getRuntime().exec(clusterInitScript); 
        }
        catch(Exception e){
           Utilities.error("BlueTooth Init : " + e);
        }
     }
  }

  public boolean detectExternalNetworkPeers(){
    Utilities.debug(userName + ": Detecting External Clusters");
     try{
         inquiryInfo = bluez.hciInquiry(0);
         externalNetworkPeers = inquiryInfo.devices();
         if(!externalNetworkPeers.isEmpty()) {
             System.out.println("Network peers = " + ((InquiryInfoDevice)externalNetworkPeers.elementAt(0)).toString());
             return true;
         }
     }
     catch(BlueZException e) {
         Utilities.error(userName + ": Error Detecting Bluetooth Network Peers" + e);
         return false;
     }
    return false; 
  }

  public void detectClusterHead(){

  }

  // --------------------------------------------------------------------
} 


