

package Jazz.Resource.Gift;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Message.*;
import Jazz.Resource.*;

public class GiftMessageHandler extends ResourceMessageHandler{

  static String myName = "MessageHandler";
  int GiftPort;
  String RA_server;	//Resource Agent server
  int RA_port;  	//Resource Agent port#
  int myport;  

  GiftInterface giftInter; 
  
  public GiftMessageHandler() {
	// initialize all variables according to the configuration
        giftInter = new GiftInterface(this); 
	init(); 
        start();
  }

  public void init() {
        GiftPort = Utilities.getIntProperty("Gift.port", 6400);
        RA_server = Utilities.getProperty("Jazz.ResourceAgent");
        RA_port = Utilities.getIntProperty("ResourceAgent.port", 5000);
        myport =  Utilities.getIntProperty("GiftMessageHandler.port", 9000);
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

		//Send out on the Gift Network 
	        //try{
		        giftInter.query(jazzQuery);
		/*}
       		catch(Exception e) {
                        System.out.println("Error in GiftMessageHandler run(): " + e); 
                }*/	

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
      String fileName = new String(home + "/.jazz/" + "Gift" + ".properties"); 
      Utilities.status("Reading Resource properties...." + fileName);
      Utilities.readPropertiesFile(fileName);  

      GiftMessageHandler client = new GiftMessageHandler();
      client.start();
  }
}

