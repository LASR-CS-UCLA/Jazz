// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Reply message class for the Jazz Architecture

// Functions :- TBW

package Jazz.Message;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;

public class Reply extends Message {
  
// Registration method to be sent
// xmlDescriptor -> Descriptor of service - see Service/sampleservice.xml
// src -> service host address. If null localhost + default Jazz port is used
// dst -> clientAgent address. If null server address from Jazz.properties and default Jazz port is used.

  byte messageType = 4;

  public Reply(String results){
        byte type = 4;
        writeHeader(type);
        writeSrcAddress(null);
        writeDstAddress(null);
        writePayload(results.getBytes());
        writeMessagePacket();
  }

  public Reply(Message queryMsg,String results){
     writeHeader(messageType);
     try{
     byte temp[] = queryMsg.getDstAddress(); 
     InetAddress srcAddress = Utilities.byteToInetAddress(temp,0);
     int srcPtr = Utilities.byteToInt(temp[16],temp[17]);

     writeSrcAddress(temp);

     temp = queryMsg.getSrcAddress(); 
  
     /*short portNumber = 11000;
     byte port[] = Utilities.shortToBytes(portNumber);
     System.arraycopy(port,0,temp,temp.length-port.length,port.length);*/
     srcAddress = Utilities.byteToInetAddress(temp,0);
     srcPtr = Utilities.byteToInt(temp[16],temp[17]);


     writeDstAddress(temp);
     //writeDstAddress(null);
     }
     catch (Exception e){ 
         Utilities.error("Reply error = " + e);
     }

     writeDescriptor(queryMsg.getDescriptor());
     writePayload(results.getBytes());
     writeMessagePacket();

  }
 
  public Reply(Message queryMsg,String results,byte []dstAddress){
     super(queryMsg.getBytes());
     swapAddDestinationAddress(dstAddress);      	
     setReplyType();
     addPayload(results.getBytes());
  }
 
  public void setReplyType() {
    header = (short)4;
    messagePacket[0] = (short)4; 
  }
}

