

package Jazz.Resource.Gnutella;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Message.*;
import Jazz.Resource.*;

public class GnutellaMessageHandler extends ResourceMessageHandler{

  static String myName = "MessageHandler";
  int GNUPort;
  String RA_server;	//Resource Agent server
  int RA_port;  	//Resource Agent port#
  int myport;  

  GnutellaInterface gnuInter; 
  
  public GnutellaMessageHandler() {
	// initialize all variables according to the configuration
        gnuInter = new GnutellaInterface(this); 
	init(); 
        start();
  }

  public void init() {
        GNUPort = Utilities.getIntProperty("Gnutella.port", 6346);
        RA_server = Utilities.getProperty("Jazz.ResourceAgent");
        RA_port = Utilities.getIntProperty("ResourceAgent.port", 5000);
        myport =  Utilities.getIntProperty("GnutellaMessageHandler.port", 9000);
  }

  public void run() {
    
	//wait for incoming messages
	while(true)
	{
		Utilities.debug("Waiting for incoming Jazz messages..." + messageChannel);		
		//receive incoming messages
		byte []newMsg = messageChannel.receiveMessage();

		//Create a new message packet from the byte array
		Message jazzQuery = new Message(newMsg);

		//Send out on the Gnutella Network using the LimeWire code 
		gnuInter.query(jazzQuery);

	}
  }

  public void receiveMessage(Message msg) {

  }
  
  public void sendReply(Message msg) {
         sendMessage(msg);
  }

  // Main function - for testing purposes only.
  // The class will be invoked by the Jazz Main class in practice
  public static void main(String[] args) {
      String home = System.getProperty("user.home");
      String fileName = new String(home + "/.jazz/" + "Gnutella" + ".properties"); 
      Utilities.status("Reading Resource properties...." + fileName);
      Utilities.readPropertiesFile(fileName);  

      GnutellaMessageHandler client = new GnutellaMessageHandler();
      client.start();
  }
}

