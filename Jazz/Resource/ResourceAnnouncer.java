package Jazz.Resource;


import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Util.Constants;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Message.*;




public abstract class ResourceAnnouncer extends Thread{
 
  protected NetworkInterface announcerChannel = null;
  protected Registration registration;
  protected boolean announcerMode;
  protected int announceInterval=10000; // Jai - default value 
  protected String myName = "Announcer";
  protected byte[] sourceAddress, destinationAddress;

  /**
   * This default constructor does nothing.
   */
  public ResourceAnnouncer() { 
        init();
  }




  /**
   * Calls the init() method to initialize all variables according to
   * the configuration.
   *
   * @param name NOT USED.
   */
  public ResourceAnnouncer(String name) {
    init();  
  }



  
  protected void init() {
    announcerMode = true;  // act in beacon node by default
    try {
      announcerChannel = NetworkInterface.create(myName);  // get announcement channel
    } 
    catch (Exception e) {
      Utilities.error("Announcer channel creation error = " + e + "\n");
    }
    announceInterval = Utilities.getIntProperty("Announcer.Interval",announceInterval);
    writeAddresses();
    createRegistration();
    this.start();
  }



  public void run() {
    Utilities.debug("Announcer running now ...");
    while(announcerMode){
      try {
        Utilities.debug("ResourceAnnouncer: sending registration");
        announcerChannel.sendMessage(registration);// send 
        sleep(announceInterval);
      }
      catch(InterruptedException ignore) {
        ;
      } 
    }
  }
 


  private void writeAddresses(){
    // Create srcAddress byte array
    sourceAddress = new byte[Constants.addressLength];
    try {
      byte []srcAddress = InetAddress.getLocalHost().getAddress();
      System.arraycopy(srcAddress,0,sourceAddress,Constants.addressLength-srcAddress.length,srcAddress.length);
      short portNumber = (short)Utilities.getIntProperty("DefaultPort",9000);
      // use resource-specific port number
      //  rite now just a random port number for testing
      byte port[] = Utilities.shortToBytes((short)portNumber);
      System.arraycopy(port,0,
                       sourceAddress,Constants.addressLength-port.length
                       ,port.length);
    }
    catch(Exception e) {
      Utilities.error("Error in writing srcAddress " + e);
    }

    // Create dstAddress byte array
    destinationAddress = new byte[Constants.addressLength];
    try {
      String server = Utilities.getProperty("JazzAgent");
      Utilities.debug("\n\nJazzAgent = " + server);
      byte []dstAddress = InetAddress.getByName(server).getAddress();
      System.arraycopy(dstAddress,0,destinationAddress,0,dstAddress.length);
      short portNumber = (short)Utilities.getIntProperty("ClientAgent.port",31337);

      byte port[] = Utilities.shortToBytes(portNumber);
      System.arraycopy(port,0,destinationAddress,destinationAddress.length-2,port.length);
    }
    catch(Exception e) {
      Utilities.error("Exception in Message.writeDstAddress(): " + e);
    }
  }



  /**
   * Create a new ResourceAnnouncer subclass based on the class name
   * stored in the Utilities property under the key,
   * <code>Announcer</code>.
   *
   * <p>
   *
   * In the normal operation of the Jazz framework, the properties
   * would have been loaded by the appropriate
   * <code>ResourceAgent</code> object, and its create() method would
   * be calling this method.
   *
   * <p>
   *
   * The class returned by this method is created via the default
   * no-arg constructor.
   *
   *
   * @return a ResourceAnnouncer subclass or null.
   */
  public static ResourceAnnouncer create() {
    String announcerName = Utilities.getProperty("Announcer");
    Utilities.status("Creating Announcer = " + announcerName);
    ResourceAnnouncer announcer = null;

    if (announcerName == null) {
      Utilities.error("ResourceAnnouncer.CreateAndStart Error:AnnouncerClass set to null");
      return null;
    } else {
      try {
        Class announcerClass = Class.forName(announcerName);
        announcer = (ResourceAnnouncer) announcerClass.newInstance();
      } catch (Exception e) {
        Utilities.error("Failure loading Announcer: " + announcerName +"\n" + e);
        return null;
      }
    }
    return announcer;
  }

   
  protected void createRegistration() {
     
    String DTD = Utilities.getProperty("Xml.DTD");
    String TYPE = Utilities.getProperty("Xml.TYPE");
    String NAME = Utilities.getProperty("Xml.NAME");
    String SPECIALTY = getSpecialty();
    String OWNER = Utilities.getProperty("Xml.OWNER");
    String NETNAME = Utilities.getProperty("Xml.NETNAME");
    String ADDRESS = Utilities.getProperty("Xml.ADDRESS");
    String PORT = Utilities.getProperty("Xml.PORT");
    String GPS = Utilities.getProperty("Xml.GPS");
    String LOGICAL = Utilities.getProperty("Xml.LOGICAL");
    String GROUP1 = Utilities.getProperty("Xml.GROUP1");
    String GROUP2 = Utilities.getProperty("Xml.GROUP2");
    String GROUP3 = Utilities.getProperty("Xml.GROUP3");

    //Build XML Registration Message
    String xmlDescriptor = buildMsg(DTD, TYPE, NAME, SPECIALTY,OWNER, NETNAME, ADDRESS, PORT, GPS, LOGICAL, GROUP1, GROUP2, GROUP3);
    registration = new Registration(xmlDescriptor,sourceAddress,destinationAddress);
  }

  protected String buildMsg(String dtd, String type, String name, String specialty,String owner, 
                            String netname, String address, String port,
                            String GPS, String logical, String group1, 
                            String group2, String group3) {
    String xmlMsg = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"" + dtd + "\"><RESOURCE><TYPE>" + type + 
      "</TYPE><NAME>" + name + 
      "</NAME><SPECIALTY>" + specialty + 
      "</SPECIALTY><OWNER>" + owner + 
      "</OWNER><NETWORK name=\"" + netname + 
      "\"><ADDRESS>" + address + 
      "</ADDRESS><PORT>" + port + 
      "</PORT></NETWORK><LOCATION><GPS>" + GPS + 
      "</GPS><LOGICAL>" + logical + 
      "</LOGICAL></LOCATION><ENSEMBLEGROUP><GROUP1>" + group1 + 
      "</GROUP1><GROUP2>" + group2 + 
      "</GROUP2><GROUP3>" + group3 + 
      "</GROUP3></ENSEMBLEGROUP><ADDITIONALXML></ADDITIONALXML></RESOURCE>";

    return xmlMsg;
  }

  protected String getSpecialty() {
    String specialty = Utilities.getProperty("Xml.SPECIALTY");
    if ( specialty != null)
      return specialty;
    else
      return "*";
  }

  public static String getOwner() {
    String specialty = Utilities.getProperty("Xml.OWNER");
    if ( specialty != null)
      return specialty;
    else
      return "*";
  }


} 


