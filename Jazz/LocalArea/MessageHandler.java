
package Jazz.LocalArea;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Util.XMLHelper;
import Jazz.Util.Constants;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Registry.*;
import Jazz.Message.*;
import Jazz.Overlay.OverlayConnect;


public class MessageHandler extends Thread
{
  NetworkInterface messageChannel = null;
  int registrationPort;
  String myName = "MessageHandler";
  RegistryInterface registry;
  OverlayConnect overlayConnect;
  Reply replyMsg;
  private LinkedList  buffer=new LinkedList();
  QueryHandler queryHandler;


  /**
   * This will create a new NetworkInterface key'd to
   * "MessageHandler".
   */
  public MessageHandler(RegistryInterface registryInterface) {
       // initialize all variables according to the configuration
       //Utilities.status("\nCreating MessageHandler.... \n");
       registry = registryInterface;
       messageChannel = NetworkInterface.create(myName);  // get announcement channel
       queryHandler = new QueryHandler();
       queryHandler.start();
       start();
  }


  /**
   * This will create a new NetworkInterface key'd to
   * "MessageHandler".
   */
  public MessageHandler(RegistryInterface registryInterface,OverlayConnect oc) {
       // initialize all variables according to the configuration
       Utilities.status("\nCreating MessageHandler.... \n");
       registry = registryInterface;
       messageChannel = NetworkInterface.create(myName);  // get announcement channel
       if(oc !=null) {
          overlayConnect = oc; 
          overlayConnect.init(this);
       }
       queryHandler = new QueryHandler();
       queryHandler.start();
       start();
  }

  public void run() {
    int		gc_count = 0;

    while(true) {
      receiveMessage(); // wait for message 
      if (++gc_count >= 200) {
	Runtime.getRuntime().gc();
	gc_count = 0;
      }
    }
  }
 
  public void receiveMessage(){
     byte []msgBytes = messageChannel.receiveMessage();
     if(msgBytes == null)
         return;
     Message msg = new Message(msgBytes);
     byte []packetBytes = msgBytes;
     String resourceDescriptor = getMessage(msg);
     int type = msg.getType();
     //Utilities.debug("\n\n Packet recieved with type = " + type);
     switch(type){
      case 1:
         Utilities.status("Beacon packet recieved");
         return; 
      case 2:
         Utilities.status("Registration packet recieved");
          receiveRegistration(resourceDescriptor);
         if(overlayConnect != null )
           propogateResource(resourceDescriptor);
         return; 
      case 3:
         Utilities.status("Query packet recieved");
         boolean handled = 
                receiveQuery(msg, resourceDescriptor);
         if(overlayConnect != null && !handled)
           propogateQuery(resourceDescriptor,packetBytes);
         return; 
     default:
       Utilities.error("Invalid packet type");
     }
  }

  // LocalResolver interaction methods
  public void receiveRegistration(String resourceDescriptor){
     Utilities.debug("Registration received \n" + resourceDescriptor);
     registry.addRegistration(resourceDescriptor);
  }

  public boolean receiveQuery(Message queryMsg,String resourceDescriptor){
     //Caching TBD -- registry.addRegistration(query);
     Utilities.debug("Query received = \n" + queryMsg);
     Vector resultsVector = registry.Query(resourceDescriptor);
     if(resultsVector.size() != 0 ) {
        sendReply(queryMsg,resultsVector);
        return true;
     }
     return false;
  }

  // Overlay interaction methods
  public void propogateResource(String resourceDescriptor){
     Utilities.status("\nPropogate registration..");
     overlayConnect.propogateResource(resourceDescriptor);
  }

  public void propogateQuery(String resourceDescriptor,byte []packetBytes){
     //Utilities.debug("\nPropogate query.. ");
     overlayConnect.logMessage("Jazz.LocalArea.MessageHandler", "propogateQuery");
     overlayConnect.propogateQuery(resourceDescriptor,packetBytes);
  }

  public void sendReply(Message queryMsg,Vector resultsVector){
     String results = resultsVector.toString();
     results = results.substring(0,results.indexOf("/RESOURCE") + 10);
     results = results.concat("]");
     //Utilities.status("Sending Results .... \n" + resultsVector.toString());
     replyMsg= new Reply(queryMsg,results);
     messageChannel.sendMessage(replyMsg);
  }

  public void forwardRequest(Message queryMsg,Vector resultsVector){
     String results = resultsVector.toString();
     Utilities.status("Forwarding Query ....");
     String dest = XMLHelper.getAttribute(
                            (resultsVector.firstElement()).toString(),"ADDRESS");
     String destPort = XMLHelper.getAttribute(
                            (resultsVector.firstElement()).toString(),"PORT");
     String destAddress = new String(dest+":"+destPort); 
     Utilities.status("Forwarding Query to ...." + destAddress);
     byte []address = messageChannel.getAddressBytes(destAddress);
     queryMsg.replaceDstAddress(address);
     messageChannel.sendMessage(queryMsg);     
  }

  public String getMessage(Message msg) {
     String message = new String(msg.getDescriptor());
     return message;
  }

  public void overlayQuery(byte []query){
     //Utilities.debug("\nUpcall Query from Overlay......\n " + new String (query));
     Message msg = new Message(query);
     String resourceDescriptor = getMessage(msg);
     Vector resultsVector = registry.Query(resourceDescriptor);
     if(resultsVector.size() != 0 ) {
        sendReply(msg,resultsVector);
     }
  }

  public void overlayUpCall(byte []query){
       synchronized (buffer) {
            buffer.addLast(query);
            //Ensure bounds on size of buffer.
            if (buffer.size() > Constants.BUFFER_SIZE)
                buffer.removeFirst();
            buffer.notify();
        }

  }

  private class QueryHandler extends Thread {
        public void run() {
            try {
                 while (true) {
                      // Wait for result.
                      byte []query = null;
                      synchronized (buffer) {
                            while (buffer.isEmpty()) {
                                 try {
                                      buffer.wait();
                                 } catch (InterruptedException e) { }
                            }
                            query=(byte[])buffer.removeLast();
                       }
                       // Handle query
                       overlayQuery(query);
                       // Sleep
                       long sleepTime = Constants.SLEEP_TIME;
                       if (sleepTime>0) {
                            try {
                                Thread.sleep(sleepTime);
                            } catch (InterruptedException e) { }
                       }

                }
           } catch(Exception e) {
                Utilities.error("Thread exception in QueryHandler :" + e);
           }
     }
 }


} 


