

package Jazz.Resource;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Util.XMLHelper;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Message.*;


public abstract class ResourceMessageHandler extends Thread{
  protected NetworkInterface messageChannel = null;
  protected int registrationPort;
  protected String myName = "MessageHandler";
  protected Message msg;

  public ResourceMessageHandler() {
       // initialize all variables according to the configuration
       messageChannel = NetworkInterface.create(myName);  // get announcement channel
       // start();
  }

  public void run() {
     while(true){
             receiveMessage(msg); // wait for registration 
     }
  }

  public static ResourceMessageHandler create() {
      String handlerName = Utilities.getProperty("MessageHandler");
      Utilities.status("Creating MessageHandler = " + handlerName);
      ResourceMessageHandler handler = null;

      if (handlerName == null) {
        Utilities.error("ResourceMessageHandler.CreateAndStart Error:MessageHandlerClass set to null");
        return null;
      } else {
         try {
            Class handlerClass = Class.forName(handlerName);
            handler = (ResourceMessageHandler) handlerClass.newInstance();
         } catch (Exception e) {
            Utilities.error("Failure loading class: " + handlerName);
            return null;
         }
      }
      handler.init();
      return handler;
   }

 
  public abstract void receiveMessage(Message msg);
  
  public void sendMessage(Message msg) {
      messageChannel.sendMessage(msg);
  }

  public abstract void init();
} 


