// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Abstract Network Interface class for the Jazz Architecture

// Functionality - TBW

package Jazz.Network;
import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Message.*;

public abstract class NetworkInterface {
  
   // Generic send message method
  public abstract void sendMessage(byte []msg, String netAddr, String secondAddr);
  
   // Send message method - using Class Jazz.Message.Message
  public abstract void sendMessage(Message m);

  // Generic receive message method
  public abstract byte[] receiveMessage(); 

  public static NetworkInterface create(String userClass) {
      String interfaceName = Utilities.getProperty("NetworkInterfaceClass");
      NetworkInterface iface = null;

      if (interfaceName == null) {
        Utilities.error("NetworkInterface.CreateAndStart Error: NetworkInterfaceClass set to null");
        return null;
      } else {
         try {
            Class interfaceClass = Class.forName(interfaceName);
            iface = (NetworkInterface) interfaceClass.newInstance();
         } catch (Exception e) {
            Utilities.error("Failure loading interface: " + interfaceName);
            return null;
         }
      }
      iface.init(userClass);
      return iface;
   }
  
   // cant declare method both static and abstract which is 
   // what we want ...so write a empty implementation  
   public abstract byte[] getAddressBytes(String addressString);
   

   public abstract byte[] getAddressBytes();
   public abstract String getAddressString();
   
   public abstract void init(String userClass);
   public abstract void setTimeout(int timeout)throws SocketException;
} 


