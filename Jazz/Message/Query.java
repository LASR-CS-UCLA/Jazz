// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Query message class for the Jazz Architecture

// Functions :- TBW

package Jazz.Message;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;

public class Query extends Message {
  
  public Query(){
  }

  public Query(String query){
       byte type = 3;
       String descriptor  = query;
        byte desc[] = descriptor.getBytes();
        byte payload[];
        writeHeader(type);
        writeSrcAddress(null);
        writeDstAddress(null);
        writeDescriptor(desc);
        writeMessagePacket();
  }

// Registration method to be sent
// xmlDescriptor -> Descriptor of service - see Service/sampleservice.xml
// src -> service host address. If null localhost + default Jazz port is used
// dst -> clientAgent address. If null server address from Jazz.properties and default Jazz port is used.
  public Query(String query,byte src[],byte dst[]){
       byte type = 3;
       String descriptor  = query;
        byte desc[] = descriptor.getBytes();
        byte payload[];
        writeHeader(type);
        writeSrcAddress(src);
        writeDstAddress(dst);
        writeDescriptor(desc);
        writeMessagePacket();
  }

}

