package Jazz.LocalArea;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Message.Beacon;

/**
 * An announcer is a thread that just sends out a "beacon" message
 * every once and a while.  The frequence of sends is controlled by
 * the <tt>Announcer.interval</tt> property.
 *
 */
public class Announcer extends Thread{
  NetworkInterface announcerChannel = null;
  Beacon beacon= null;
  boolean announcerMode;
  int announcerPort;
  int announceInterval=10000; // Jai - default value 
  String myName = "Announcer";



  /**
   * Create an announcer Thread and start it.
   * 
   * Properties used:
   * <ul>
   * <li><tt>Announcer.interval</tt>
   * <li>Any properties needed by <tt>NetworkInterface</tt>
   *   <ul>
   *   <li>The argument passed to the NetworkInterface.create method is
   *       <tt>"Announcer"</tt>.
   *   </ul>
   * <li>Any properties needed by <tt>Message</tt>
   * </ul>
   *
   *
   */
  public Announcer() {
       // initialize all variables according to the configuration
       init();  
  }


  /**
   * Ends up starting the thread.
   */
  private void init() {
     announcerMode = true;  // act in beacon node by default
     beacon = new Beacon();  // create beacon to send out 
     announcerChannel = NetworkInterface.create(myName);  // get announcement channel
     announceInterval = Utilities.getIntProperty("Announcer.Interval",announceInterval);
     this.start();
  }



  /**
   * Send out an announcement "beacon" message at the specified
   * frequency.
   */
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
      System.err.println("Announcer: bcast='" + broadcastAddress + "'");
    }
    catch(UnknownHostException e) {
      Utilities.status("Announcer: UnknownHostException");
    }
    String port = String.valueOf(announcerPort);
    System.err.println("Announcer: sending beacon");
    announcerChannel.sendMessage(beacon.getBytes(),broadcastAddress,port);
  }



  /**
   * Main function - for testing purposes only.  The class will be
   * invoked by the Jazz Main class in practice
   */
  public static void main(String[] args) {
      Utilities.readPropertiesFile("Jazz.Properties");
      Announcer announcer = new Announcer();
  }



} 


