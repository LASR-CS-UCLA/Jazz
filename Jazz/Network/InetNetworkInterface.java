// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Internet(IP) Network Interface class for the Jazz Architecture

// Class to represent IP network to Jazz
// Functionality - TBW

package Jazz.Network;
import java.util.*;
import java.io.*;
import java.net.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Message.Message;

public class InetNetworkInterface extends NetworkInterface
{
  DatagramSocket socket;
  int channelPort;
  int defaultPortValue=7000; // JAI - default Port Value for now,change later  
  String userName;

  /**
   * Initializer function.  This is a framework method that is called
   * by the NetworkInterface.create() method.
   *
   * <p>
   * Properties used:
   * <ul>
   *
   * <li><tt>userClass.port</tt>: Where <tt>userClass</tt> is the
   * string passed as the argument to this method.
   *
   * </ul>
   *
   * This Sets port number on which the channel should be opened 
   */
  public void init(String userClass){
     userName = new String(userClass);
     String portString = new String(userClass + ".port" ); 
     channelPort = Utilities.getIntProperty(portString,defaultPortValue); 
     try{
       if(channelPort != -1) 
         socket = new DatagramSocket(channelPort);
       else {
         socket = new DatagramSocket();
       }
     }
     catch( Exception e)
     {
          Utilities.error("Socket creation error for " + userName + "->" + e);
     }    
  }



  /**
   * Clean up after the sockets
   */
  public void finalize()
  {
    if (socket != null) {
      socket.disconnect();
      socket.close();
    }

    // Make this object reapable by Java GC
    socket = null;
  }
 

  /**
   * Generic send message method accepts message in byte array form
   * and destination address and port pair
   */
  public void sendMessage(byte []msg, String netAddr, String secondAddr) {
    DatagramPacket sendPacket;
    int destPort = new Integer(secondAddr).intValue();
    try {
      System.err.println("InetNetworkInterface: sending to '" + netAddr + "'" +
                         ", port: " + destPort);
      InetAddress destAddress = InetAddress.getByName(netAddr);
      sendPacket = new DatagramPacket(msg, msg.length,destAddress,destPort);
      socket.send(sendPacket);
    }
    catch(Exception e) {
      Utilities.error("InetNetworkInterface" + userName + " : SendMessage Exception !!" + e);
    }
  }


  /**
   * Send message method - used Class Jazz.Message.Message accepts
   * message in byte array form and destination address and port pair
   */
  public void sendMessage( Message msg) {    
    DatagramPacket sendPacket;
    byte msgBytes[] = msg.getBytes();
    byte dstaddr[] = msg.getDstAddress();
    int destPort = Utilities.byteToInt(dstaddr[dstaddr.length-2],dstaddr[dstaddr.length-1]);

    if (destPort == 0) {
      System.err.println("InetNetworkInterface.sendMessage: port is 0!");
    }
    try {
      InetAddress destAddress = Utilities.byteToInetAddress(dstaddr,0);
      sendPacket = new DatagramPacket(msgBytes, msgBytes.length,destAddress,destPort);
      System.err.println("InetNetworkInterface: Dest: " + destAddress + 
                         ", port: " + destPort +
                         ", len: " + msgBytes.length);
      socket.send(sendPacket);
    }
    catch(Exception e) {
      Utilities.error("InetNetworkInterface" + userName + " : SendMessage Exception !!" + e);
      e.printStackTrace();
    }
  }


  /**
   * Generic receive message method returns message in byte array form
   */
  public byte [] receiveMessage() {
    byte[]	msg = null;

    try {
      if (socket != null) {
	DatagramPacket recvPacket = new DatagramPacket(new byte[1024],1024);
	socket.receive(recvPacket);

	int		pack_len = recvPacket.getLength();

	if (pack_len > 0) {
	  byte[]	data = recvPacket.getData();

	  msg = new byte[pack_len];
	  System.arraycopy(data, 0, msg, 0, pack_len);
	}
      }
    }

    catch( Exception e) {
      Utilities.error("InetNetworkInterface : ReceiveMessage Exception error !!" + e );
    }

    return msg;
  }

  /**
   * Generic receive message method returns message in byte array form
   */
  public byte [] receiveMessage(String sourceAddr,String port) {
     byte []msg=null;
     try {
         if(socket != null)
         {
             DatagramPacket recvPacket = new DatagramPacket(new byte[1024],1024);
             socket.receive(recvPacket);

             byte []data = recvPacket.getData();
             msg = new byte[recvPacket.getLength()];
             for(int i=0;i<msg.length;i++)
                  msg[i] = data[i];
             sourceAddr = (recvPacket.getAddress()).getHostAddress();
         }
     }
     catch( Exception e)
     {
             Utilities.error("InetNetworkInterface : ReceiveMessage Exception error !!" );
     }
  
     return msg;
  }


  /**
   * convert address:port pair into bytes
   * netString is in string format
   *     for e.g. "sacajawea.cs.ucla.edu:9000"
   */
  public byte[] getAddressBytes(String netString){
     byte[] address = new byte[Constants.addressLength];

     int index = netString.indexOf(":");
     String addressString = netString.substring(0,index);
     String portString = netString.substring(index+1);

     try {
             byte []netAddress = InetAddress.getByName(addressString).getAddress();
             System.arraycopy(netAddress,0,address,0,netAddress.length);
             //short portNumber = (short)Integer.parseInt(portString);
             int intPort= Integer.parseInt(portString);
             short portNumber = (short)(intPort);

             byte port[] = Utilities.shortToBytes(portNumber);
             System.arraycopy(port,0,address,address.length-port.length,port.length);
          }
          catch(Exception e) { 
             Utilities.error("Exception in InetNetworkInterface.getAddressBytes : " + e ); 
             return null;
          }
          return address; 
  }


  /**
   *  convert Channel->address:port pair into bytes
   * netString is in string format
   *     for e.g. "sacajawea.cs.ucla.edu:9000"
   */
  public byte[] getAddressBytes(){
    
     byte[] address = new byte[Constants.addressLength];
     

     try {
             String addressString = new String(
                         (InetAddress.getLocalHost()).getHostAddress());
             String portString = new String(
                         new Integer(socket.getLocalPort()).toString());
             //Utilities.debug("My address host: " + addressString + "port: " + portString ); 
             byte []netAddress = InetAddress.getByName(addressString).getAddress();
             System.arraycopy(netAddress,0,address,0,netAddress.length);
             //short portNumber = (short)Integer.parseInt(portString);
             int intPort= Integer.parseInt(portString);
             short portNumber = (short)(intPort);

             byte port[] = Utilities.shortToBytes(intPort);
             intPort =  Utilities.byteToInt(port[0],port[1]);
             //byte port[] = Utilities.shortToBytes(portNumber);
             System.arraycopy(port,0,address,address.length-port.length,port.length);
          }
          catch(Exception e) { 
             Utilities.error("Exception in InetNetworkInterface.getAddressBytes : " + e ); 
             return null;
          }
          return address; 
  }

  public String getAddressString(){
     String address = null;
     try {
             String addressString = new String(
                         (InetAddress.getLocalHost()).getHostAddress());
             String portString = new String(
                         new Integer(socket.getLocalPort()).toString());
             //Utilities.debug("My address host: " + addressString + "port: " + portString ); 
             address = new String(addressString + ":" + portString ); 
     }
     catch(Exception e) { 
           Utilities.error("Exception in InetNetworkInterface.getAddressBytes : " + e ); 
     }
     return address; 
  }

  // These are yet to be implemented for InetNetworkInterface
  public void detectNetworkPeers(){
  }
  public void setupAsClusterPeer(int peerType){
  }

  public void detectClusterHead() { }

  public boolean detectExternalNetworkPeers(){
     return false;
  }

  // These are the internal methods of InetNetworkInterface

  public void setTimeout(int timeout)throws SocketException{
     socket.setSoTimeout(timeout);
  }
} 


