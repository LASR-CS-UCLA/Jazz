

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

  /**
   * Passed to <code>NetworkInterface.create()</code> our constructor.
   */
  protected String myName = "MessageHandler";
  protected Message msg;



  /**
   * The default constructor will attempt to initialize the
   * <code>messageChannel</code> member variable (our
   * <code>NetworkInterface</cpde>) using the <code>myName</code>
   * memeber variable.  The default value of <code>myName</code> is
   * <code>MessageHandler</code>.
   *
   *
   */
  public ResourceMessageHandler() {
    // initialize all variables according to the configuration
    messageChannel = NetworkInterface.create(myName);  // get announcement channel
    // start();
  }


  /**
   * Calls receiveMessage in a tight loop.  (WTF?)
   */
  public void run() {
    while(true){
      receiveMessage(msg); // wait for registration 
    }
  }



  /**
   * Create a new ResourceMessageHandler subclass based on the class
   * name stored in the Utilities property under the key,
   * <code>MessageHandler</code>.  The init() method is called before
   * returning the new class.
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
   * no-arg constructor, and then init() is called on it.
   *
   *
   * @return a ResourceAnnouncer subclass or null.
   */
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


  /**
   * Called repeatedly and infinitly from a tight loop inside run().
   */
  public abstract void receiveMessage(Message msg);
  


  /**
   * The default implementation calls <code>sendMessage</code> on
   * the <code>NetworkInterface</code>.
   */
  public void sendMessage(Message msg) {
    messageChannel.sendMessage(msg);
  }


  /**
   * Called in the create() method after instantiation.
   */
  public abstract void init();

} 


