// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Generic network message class for the Jazz Architecture

// Functions :- TBW

package Jazz.Message;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;


/**
 * A Jazz message.
 *
 * <p>
 *
 * Properties used by this class
 * <ul>
 * <li><tt>My.port</tt> Source port (optional?)
 * <li><tt>Server</tt> Jazz server target address (what server?)
 * <li><tt>Server.port</tt> Jazz server target port 
 * </ul>
 *
 */
public class Message {
   byte header; 
                                     // header - Version(4 bits)
                                     //        - Message Type ( 4 bits)
   byte miscHdr[] = new byte[3]; 
                                     /* miscHeader
                                         - Unused (20 bits)
                                         - Network Type (4 bits) */
   byte descriptorPtr[] = new byte[2];
   byte payloadPtr[] = new byte[2];
   byte []sourceAddress;
   byte []destinationAddress;
   byte []descriptor;
   byte []payload; 
   byte defaultVersion = 0;
   short messageLength = 0;
   byte messagePacket[];

   int defaultPortValue = 0;


  /**
   * Default constructor, does nothing.
   */
  public Message(){ } 


  public Message(byte messageType,byte []src, byte []dst,byte []desc, byte []data) {
        writeHeader(messageType);
        writeSrcAddress(src);
        writeDstAddress(dst);
        writeDescriptor(desc);
        writePayload(data); 
        writeMessagePacket();
  }   

  // Construct MessagePacket from packet received over network
  public Message(byte packet[]){
        // copy the bytes - entire packet
        messagePacket = new byte[packet.length];
        System.arraycopy(packet,0,messagePacket,0,packet.length);
        messageLength= (short)messagePacket.length;
 
        // copy individual fields
        int marker  = 0 ;
        header = messagePacket[0]; 
        marker++;
        System.arraycopy(messagePacket,marker,miscHdr,0,miscHdr.length);
        marker += miscHdr.length;

        System.arraycopy(messagePacket,marker,descriptorPtr,0,descriptorPtr.length);
        marker += descriptorPtr.length;

        System.arraycopy(messagePacket,marker,payloadPtr,0,payloadPtr.length);
        marker += payloadPtr.length;

        getSrcAddress();
        getDstAddress();
        getDescriptor();
        getPayload();  
  }
 
  public void writeHeader(byte type){
        header  = defaultVersion;  // hex = 00000000 - version 0
        header |= type;
        descriptorPtr[1] = (byte) Constants.defaultHdrLength;  
                               // Assuming max address length for
                               // srcAddress and destAddress 
                               // = Constants.addressLengthbytes
                               // e.g. IPv6 address = 16 and port = 2 bytes  
                               // miscHeader remains same assuming IP address
  }
  // return message Type - just Header rite now...coz version=0
  public byte getType() {
       return messagePacket[0];
  } 
  
  // writeSrcAddress method
  // if src = null -> use localhost address + default Jazz port
  public void writeSrcAddress(byte []src ){
       sourceAddress = new byte[Constants.addressLength]; 
       if(src != null) {
       System.arraycopy(src,0,sourceAddress,Constants.addressLength-src.length,src.length); 
       }
       else {
          try {
             byte []srcAddress = InetAddress.getLocalHost().getAddress();
             System.arraycopy(srcAddress,0,sourceAddress,0,srcAddress.length);
             short portNumber = (short)Utilities.getIntProperty("My.port",defaultPortValue);

             byte port[] = Utilities.shortToBytes(portNumber);
             System.arraycopy(port,0,sourceAddress,sourceAddress.length-port.length,port.length);
          }
          catch(Exception e) { }
       }
  }

  public byte[] getSrcAddress() {
       if (sourceAddress == null) { 
          sourceAddress = new byte[Constants.addressLength];
          System.arraycopy(messagePacket,8,sourceAddress,0,sourceAddress.length); 
       }
       return sourceAddress;
  } 

  // writeDstAddress method
  // if dst = null -> use server address from Jazz.properties + default Jazz port
  public void writeDstAddress(byte []dst ){
       destinationAddress = new byte[Constants.addressLength]; 
       if(dst != null) {
           System.arraycopy(dst,0,destinationAddress,Constants.addressLength-dst.length,dst.length);
       } 
       else {
          try {
             String server = Utilities.getProperty("Server");
             byte []dstAddress = InetAddress.getByName(server).getAddress();
             System.arraycopy(dstAddress,0,destinationAddress,0,dstAddress.length);
             short portNumber = (short)Utilities.getIntProperty("Server.port",defaultPortValue);

             byte port[] = Utilities.shortToBytes(portNumber);
             System.arraycopy(port,0,destinationAddress,destinationAddress.length-port.length,port.length);
          }
          catch(Exception e) { 
             Utilities.error("Exception in Message.writeDstAddress(): " + e);
          }
       }
  }

  public byte[] getDstAddress() {
       if( destinationAddress == null) {  
          destinationAddress = new byte[Constants.addressLength];
          System.arraycopy(messagePacket,26,destinationAddress,0,destinationAddress.length);
       }
       return destinationAddress;
  } 

  public void writeDescriptor(byte []desc){
       descriptor = new byte[desc.length];
       System.arraycopy(desc,0,descriptor,0,desc.length);
       messageLength = (short)( desc.length + Constants.defaultHdrLength);
       payloadPtr =  Utilities.shortToBytes(messageLength);
  }

  public byte[] getDescriptor() {
       if(descriptor == null) { 
          descriptorPtr[0] = messagePacket[4];
          descriptorPtr[1] = messagePacket[5];
          int descPtr = Utilities.byteToInt(messagePacket[4],messagePacket[5]);
          int payloadPtr = Utilities.byteToInt(messagePacket[6],messagePacket[7]);
          descriptor = new byte[payloadPtr-descPtr];
          System.arraycopy(messagePacket,descPtr,descriptor,0,descriptor.length);
       }
       return descriptor;
  } 

  public void writePayload( byte []data){
       payload = new byte[data.length];
       System.arraycopy(data,0,payload,0,data.length);
       messageLength = (short) (messageLength + data.length);
  }
   
  public byte[] getPayload() {
       if( payload == null) {
          int payloadPtr = Utilities.byteToInt(messagePacket[6],messagePacket[7]);
          int payloadLength = messagePacket.length - payloadPtr; 
          if(payloadLength !=0) { 
             payload = new byte[payloadLength];
             System.arraycopy(messagePacket,payloadPtr,payload,0,payloadLength);
          }
          else 
           return null;
       }
       return payload;
  }

  public void addPayload( byte[] data) {
       writePayload(data);
       messageLength = (short) messagePacket.length;
       short totalLength = (short) (messageLength + data.length);
       byte temp[] = new byte[totalLength];
       System.arraycopy(messagePacket,0,temp,0,messageLength);
       System.arraycopy(data,0,temp,messageLength,data.length);
       messagePacket = temp;
  }

  protected void writeMessagePacket() {
        messagePacket = new byte[messageLength];
        int marker = 0;

        messagePacket[0] = header; 
        marker++;

        System.arraycopy(miscHdr,0,messagePacket,marker,miscHdr.length);
        marker += miscHdr.length;

        System.arraycopy(descriptorPtr,0,messagePacket,marker,descriptorPtr.length);
        marker += descriptorPtr.length;

        System.arraycopy(payloadPtr,0,messagePacket,marker,payloadPtr.length);
        marker += payloadPtr.length;

        System.arraycopy(sourceAddress,0,messagePacket,marker,sourceAddress.length);
        marker += sourceAddress.length;

        System.arraycopy(destinationAddress,0,messagePacket,marker,destinationAddress.length);
        marker += destinationAddress.length;

        if(descriptor !=null) { 
           System.arraycopy(descriptor,0,messagePacket,marker,descriptor.length);
           marker += descriptor.length;  
        }
 
        if(payload !=null)
          System.arraycopy(payload,0,messagePacket,marker,payload.length);
  }

  // swap source and address fields
  // used to form reply packets for queries
  public void swapAddress(){
        byte temp[] = new byte[Constants.addressLength]; 
        System.arraycopy(destinationAddress,0,temp,0,temp.length);
        System.arraycopy(sourceAddress,0,destinationAddress,0,temp.length);
        System.arraycopy(temp,0,sourceAddress,0,temp.length);
        
        System.arraycopy(sourceAddress,0,messagePacket,8,destinationAddress.length);
        System.arraycopy(destinationAddress,0,messagePacket,26,destinationAddress.length);

  }  
  
  // write destination address in packet to src address field
  // and then write new destination field
  // used for forwarding requests directly to requested resource 
  public void swapAddDestinationAddress(byte []dstAddress){

        // copy destination address field into the source address field 
        System.arraycopy(messagePacket, 8 + sourceAddress.length,
                         messagePacket, 8, sourceAddress.length);
        System.arraycopy(destinationAddress,0,sourceAddress,0,sourceAddress.length);

        // now copy passed parameter dstAddress in destination address field
        System.arraycopy(dstAddress,0,
                         messagePacket, 8 + sourceAddress.length,
                         sourceAddress.length);
        System.arraycopy(dstAddress,0,destinationAddress,0,destinationAddress.length);

  }

  // replace destination address fields
  // used to form reply packets for queries
  public void replaceDstAddress(byte []dstAddress){
        // now copy passed parameter dstAddress in destination address field
        System.arraycopy(dstAddress,0,
                         messagePacket, 8 + Constants.addressLength,
                         Constants.addressLength);
        System.arraycopy(dstAddress,0,destinationAddress,0,Constants.addressLength);

  }  

  public byte[] getBytes(){
     return messagePacket;  
   }
  

  /**
   * Get a handy string representation of this object.
   */
  public String toString(){
    StringBuffer buf = new StringBuffer();
    buf.append(getClass().getName()).append(" {");
    buf.append("src: ").append(Utilities.byteAddrToString(getSrcIP()));
    buf.append(", dest: ").append(Utilities.byteAddrToString(getDstIP()));
    buf.append(" }");
    return(buf.toString());
  }
  

  public void debugMessage(){
    try{
      byte srcaddr[] = getSrcAddress();
      InetAddress srcAddress = Utilities.byteToInetAddress(srcaddr,0);
      int srcPtr = Utilities.byteToInt(srcaddr[16],srcaddr[17]);
      Utilities.debug("srcAddress = " + srcAddress + ":" + srcPtr);
      
      byte dstaddr[] = getDstAddress();
      InetAddress dstAddress = Utilities.byteToInetAddress(dstaddr,0);
      int dstPtr = Utilities.byteToInt(dstaddr[16],dstaddr[17]);
      Utilities.debug("dstAddress = " + dstAddress + ":" + dstPtr);
    }
    catch(Exception e) {
      Utilities.error("Error in debugMessage: " + e);
    }
  } 


  /*
   * Helper method to extract the source IP address.
   */
  private byte[] getSrcIP() {
    byte[] addr = getSrcAddress();
    byte[] ip = new byte[]{0, 0, 0, 0};
    for(int i=0; i < ip.length; ++i) {
      ip[i] = addr[i];
    }
    return(ip);
  }


  /*
   * Helper method to extrace the dest IP address.
   */
  private byte[] getDstIP() {
    byte[] addr = getDstAddress();
    byte[] ip = new byte[]{0, 0, 0, 0};
    for(int i=0; i < ip.length; ++i) {
      ip[i] = addr[i];
    }
    return(ip);
  }
  

}

