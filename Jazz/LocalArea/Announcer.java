package Jazz.LocalArea;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Message.Beacon;

public class Announcer extends Thread{
  NetworkInterface announcerChannel = null;
  Beacon beacon= null;
  boolean announcerMode;
  int announcerPort;
  int announceInterval=10000; // Jai - default value 
  String myName = "Announcer";

  public Announcer() {
       // initialize all variables according to the configuration
       init();  
  }

  private void init() {
     announcerMode = true;  // act in beacon node by default
     beacon = new Beacon();  // create beacon to send out 
     announcerChannel = NetworkInterface.create(myName);  // get announcement channel
     announceInterval = Utilities.getIntProperty("Announcer.Interval",announceInterval);
     this.start();
  }

  public void run() {
     Utilities.debug("Creating Announcer ... \n");
     while(announcerMode){
         try {
             sendAnnouncement(); // send 
             sleep(announceInterval);
         }
         catch(Exception e) {
             Utilities.status("Announcer.run: Sleep exception" + e);
         } 
     }
  }
 
  private void sendAnnouncement() {
     String broadcastAddress=null;
     try {
     broadcastAddress = Utilities.getLocalBroadcast().toString();
     }
     catch(UnknownHostException e) {
          Utilities.status("Announcer: UnknownHostException");
     }
     String port = String.valueOf(announcerPort);
     //announcerChannel.sendMessage(beacon.toBytes(),broadcastAddress,port);     
  }



  // Main function - for testing purposes only.
  // The class will be invoked by the Jazz Main class in practice
  public static void main(String[] args) {
      Utilities.readPropertiesFile("Jazz.Properties");
      Announcer announcer = new Announcer();
      announcer.start();
  }



} 


