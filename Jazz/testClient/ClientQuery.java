
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Message.*;


public class ClientQuery extends Thread{
  Jazz.Network.NetworkInterface clientChannel = null;
  String myName = "Client";
  int sleepInterval = 100000000;
  short defaultPortValue = 31337;
  byte[] sourceAddress, destinationAddress;
  String query = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/resource.dtd\"><RESOURCE><TYPE>FileSharing</TYPE></RESOURCE>";
  String payload = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/audio.dtd\"><AUDIO><TITLE>*</TITLE><ARTIST>ledzeppelin</ARTIST><GENRE>ROCK</GENRE></AUDIO>";
  //String payload = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/audio.dtd\"><AUDIO><ARTIST>metallica</ARTIST></AUDIO>";

  public ClientQuery() {
       // initialize all variables according to the configuration
       init();  
  }

  private void init() {
     clientChannel = InetNetworkInterface.create(myName);  // get announcement channel
      // Create srcAddress byte array
      sourceAddress = new byte[Constants.addressLength];
      try {
             byte []srcAddress = InetAddress.getLocalHost().getAddress();
             System.arraycopy(srcAddress,0,sourceAddress,16-srcAddress.length,srcAddress.length);
             short portNumber = (short)Utilities.getIntProperty("Jazz.port",defaultPortValue);
             // use resource-specific port number 
             //  rite now just a random port number for testing 
             byte port[] = Utilities.shortToBytes((short)9000);  
             System.arraycopy(port,0,sourceAddress,16,port.length);
       }
       catch(Exception e) { 
             Utilities.error("Error in writing srcAddress " + e);      
       }

      // Create dstAddress byte array
      destinationAddress = new byte[Constants.addressLength];
       try {
             String server = Utilities.getProperty("ClientAgent");
             Utilities.debug("\n\nClientAgent = " + server);
             byte []dstAddress = InetAddress.getByName(server).getAddress();
             System.arraycopy(dstAddress,0,destinationAddress,0,dstAddress.length);
             short portNumber = (short)Utilities.getIntProperty("ClientAgent.port",defaultPortValue);

             Utilities.debug("Setting destination to " + server + ":" + portNumber);
             byte port[] = Utilities.shortToBytes(portNumber);
             System.arraycopy(port,0,destinationAddress,destinationAddress.length-2,port.length);
          }
          catch(Exception e) {
             Utilities.error("Exception in Message.writeDstAddress(): " + e);
          }
  }

  public void run() {
      
             Utilities.debug("Client sending registration with clientChannel =" + clientChannel);
             sendRegistration(); // send registration
             sendQuery(); //send query
             receiveReply();
  }
 
  private void sendRegistration() {
 
     String msg = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/resource.dtd\"><RESOURCE><TYPE>FileSharing</TYPE><NAME>Gnutella</NAME><OWNER>Jai</OWNER><NETWORK name=\"IP\"><ADDRESS>sacajawea.cs.ucla.edu</ADDRESS><PORT>6340</PORT></NETWORK><LOCATION name=\"LOGICAL\"><GPS>112.23</GPS><LOGICAL>LASRLAB</LOGICAL></LOCATION><ENSEMBLEGROUP name=\"GROUP1\"><GROUP1>Jai</GROUP1><GROUP2>LASR</GROUP2><GROUP3>CS,UCLA</GROUP3></ENSEMBLEGROUP><ADDITIONALXML></ADDITIONALXML></RESOURCE>";
     

     Registration r = new Registration(msg,null,null);
     clientChannel.sendMessage(r);     
  }

  private void sendQuery() {
     Query q = new Query(query,null,null);
     q.addPayload(payload.getBytes());
     clientChannel.sendMessage(q);     
     //clientChannel.sendMessage(q.getBytes(),"localhost","6340");     
  }

    public void receiveReply() {
     byte msgBytes[] = clientChannel.receiveMessage();
     Message reply = new Message(msgBytes);
     String xmlReply = new String(reply.getPayload());
     xmlReply = xmlReply.substring(1,xmlReply.length()-1);
     Utilities.debug("Received reply ....." + xmlReply);
     String resourceHost = XMLHelper.getAttribute(xmlReply,"ADDRESS");
     String resourcePort = XMLHelper.getAttribute(xmlReply,"PORT");
     Utilities.debug("Sending request to resource at : " + resourceHost + ":" + resourcePort);
     Query q = new Query(query,null,null);
     q.addPayload(payload.getBytes());
     clientChannel.sendMessage(q.getBytes(),resourceHost,resourcePort);     


     while ( true) { 
     Utilities.debug("Received response : ");
     byte responseBytes[] = clientChannel.receiveMessage();
     QueryResponse response = new QueryResponse(responseBytes);
     String responseStr = new String(response.getPayload());
     response.parseResults();
     Utilities.debug(responseStr);
     }
  }

  // Main function - for testing purposes only.
  // The class will be invoked by the Jazz Main class in practice
  public static void main(String[] args) {
     String home = System.getProperty("user.home");
     String host = null;
     try {
         host = (InetAddress.getLocalHost()).getHostName();
         host=host.substring(0,host.indexOf("."));
     }
     catch(Exception e) {
         Utilities.error("Localresolver error: " + e);
     }
      Utilities.status("Reading Jazz properties...." + home + "/.jazz-" + host + "/JazzClient.properties");
      Utilities.readPropertiesFile(home + "/.jazz-" + host + "/JazzClient.properties");

      ClientQuery client = new ClientQuery();
      client.start();
  }



} 


