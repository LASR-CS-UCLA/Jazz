// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Beacon message class for the Jazz Architecture

// Functions :- TBW

package Jazz.Message;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;

public class Beacon extends Message {
  
  String defaultBeacon = "Beacon";
  String defaultUserClass="Announcer";

  public Beacon(){
       byte type = 0;
       String descriptor  = new String("<JAZZBEACON>");
        byte desc[] = descriptor.getBytes();
        byte payload[]=null;
        writeHeader(type);
        writeSrcAddress(null);
        writeDstAddress(null);
        writeDescriptor(desc);
        writeMessagePacket();

  }

}

