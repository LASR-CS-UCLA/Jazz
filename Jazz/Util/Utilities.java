// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Utilities message class for the Jazz Architecture

// Functions :- TBW

package Jazz.Util;
import java.util.*;
import java.io.*;
import java.net.*;

public class Utilities
{
   public static boolean debug = true;
   static boolean status = true;

   private static String hostname = null;
   private static Properties props;
   private static final String DEFAULT_PROPERTIES_FILE =
                                          "Jazz.properties";

   public static InetAddress getMask(byte[] address, int offset)
    throws UnknownHostException {
    byte[] mask = new byte[4];
    if(address[offset]==0){
      throw new UnknownHostException();
    }
    mask[0]=(byte)255;
    if((address[offset]&  0x80000000)==0) {
      // Adresse de classe A
      return byteToInetAddress(mask,0);
    }
    mask[1]=(byte)255;
    if((address[offset]& 0x40)==0) {
      // Adresse de classe B
      return byteToInetAddress(mask,0);
    }
    if((address[offset] & 0x20)==0){
      // Adresse de classe C
      mask[2]=(byte)255;
      return byteToInetAddress(mask,0);
    }
    // Adresse de classe D ou E
    throw new UnknownHostException();
  }

  public static InetAddress getBroadcast(byte[] address, int offset)
    throws UnknownHostException{
    byte[] broadcast = new byte[4];
    broadcast[0]=address[offset];
    if((address[offset]&  0x80000000)==0) {
      // Adresse de classe A
      broadcast[1]=(byte)255;
      broadcast[2]=(byte)255;
      broadcast[3]=(byte)255;
      return byteToInetAddress(broadcast,0);
    }
    broadcast[1]=address[offset+1];
    if((address[offset]& 0x40)==0) {
      // Adresse de classe B
      broadcast[2]=(byte)255;
      broadcast[3]=(byte)255;
      return byteToInetAddress(broadcast,0);
    }
    if((address[offset] & 0x20)==0){
      // Adresse de classe C
      broadcast[2]=address[offset+2];
      broadcast[3]=(byte)255;
      return byteToInetAddress(broadcast,0);
    }
    // Adresse de classe D ou E
    throw new UnknownHostException();
  }

  public static InetAddress getLocalBroadcast()
    throws UnknownHostException{
    byte[] localAddress = InetAddress.getLocalHost().getAddress();
    return getBroadcast(localAddress,0);
  }
    
  public static InetAddress byteToInetAddress(byte[] address, int offset)
    throws UnknownHostException{

    StringBuffer buffer = new StringBuffer(15);
    int tmp;
    for(int i=0;i<4;i++){
      tmp = address[offset+i] & 0x7F;
      if((address[offset+i]&80000000)!=0)
        tmp = tmp | 0x80;
      
      buffer.append(tmp);
      if(i!=3)
        buffer.append('.');
    }
    InetAddress a = InetAddress.getByName(buffer.toString());
    return(a);
  }
 

  /**
   * Convert an ip address in a byte array into standard form.
   */
  public static String byteAddrToString(byte[] address) {
    if (address.length != 4) {
      throw(new RuntimeException("address[] must be of length 4! (got " +
                                 address.length  + ")"));
    }
    StringBuffer buffer = new StringBuffer(15);
    int tmp;
    for(int i=0;i<4;i++){
      tmp = address[i] & 0x7F;
      if((address[i]&80000000)!=0) {
        tmp = tmp | 0x80;
      }
      
      buffer.append(tmp);
      if(i!=3)
        buffer.append('.');
    }
    return buffer.toString();
  }



   // Print out Status Message
   public static void status(String msg){
     if(status) {
       print(msg);
     }
   }

   // Print out Debug Message
   public static void debug(String msg){
     if(debug) {
       print(msg); 
     }
   }


  /**
   * Check if debugging is enabled.
   *
   * @return true if debugging is enabled.
   */
  public static boolean isDebug() {
    return(debug);
  }


   // Print out Error Message
   public static void error(String msg){
      print(msg);
   }


   public static void logMessage(String sender,String msg){
     print(sender + ": " + msg);
   }


  /**
   * All printing in this class should go through this method.
   * This formats the output and also displays the current thread
   * name.
   */
  private static void print(String msg) {
    StringBuffer buf = new StringBuffer();
    buf.append("<").append(Thread.currentThread().getName()).append("> ");
    buf.append(msg);
    System.out.println(buf.toString());
  }



   /* Create Instrumenter Messages
   // Flapps stuff ...move it to Intstrumenter.java in Overlay/Flapps.
   public static void createLogger(){
    if (Instrumenter.instrumenter() == null) {
      String            instrument_file = Utilities.getProperty("InstrumentLog");
      try {
        Instrumenter.newInstrumenter(instrument_file);
      }
      catch (FileNotFoundException fnf_exc) {
        System.out.println("Could not open instrumentation file");
        System.out.println(fnf_exc);
      }
    }

   }

*/



   // Bit conversion and short <-> byte methods

   public static byte[] shortToBytes(short shortNumber) {
      //debug("Converting short = " + shortNumber + "int = " + (int)shortNumber);
      byte []bytes = new byte[2];  
      short left = (short) (shortNumber & 0xff00);
      short right = (short) (shortNumber & 0x00ff);
      bytes[1] =  (byte)(right>>0);
      bytes[0] =  (byte)(left >> 8);
      return bytes;
   }

   public static byte[] shortToBytes(int shortNumber) {
      byte []bytes = new byte[2];  
      short left = (short) (shortNumber & 0xff00);
      short right = (short) (shortNumber & 0x00ff);
      bytes[1] =  (byte)(right>>0);
      bytes[0] =  (byte)(left >> 8);
      return bytes;
   }

   public static int byteToInt(byte left,byte right) {
      int number = left;
      if (number < 0)
               number += 256;
      number = (number << 8);

      int rightNumber = right;
      if (rightNumber < 0)
               number += (256 + rightNumber);
      else 
               number += rightNumber;
      return number;
   }

   
   // Property related methods 

   /**
    * Returns the boolean value of a property from the property
    * file.
    * @param name The name of the property to test.
    * @param defaultValue The default value to return if the property is
    *                     not defined.
    * @return If the property is defined, returns <code>true</code> iff the
    *         property value is "true", "1", or "yes" (case insensitive).
    *         If the property is not defined, returns the value passed
    *         as defaultValue.
    */
   public static boolean getBooleanProperty(String name){
      boolean defaultValue=false;
      if (props == null) {
         return defaultValue;
      }

      String value = getProperty(name);
      if (value == null) {
         return defaultValue;
      } else {
         return (value.equalsIgnoreCase("true") ||
                 value.equals("1") ||
                 value.equalsIgnoreCase("yes"));
      }
   }

      /**
    * Returns the integer value of a property from the property
    * file.
    * @param name The name of the property to fetch.
    * @param defaultValue The default value to return if the property is
    *                     not defined.
    * @return If the property is defined, it's integer value is returned.
    *         If the property is not defined, the value passed
    *         as defaultValue is returned.
    */
   public static int getIntProperty(String name, int defaultValue) {
      if (props == null) {
         return defaultValue;
      }

      String value = getProperty(name);
      if (value == null) {
         return defaultValue;
      } else {
         return Integer.parseInt(value.trim());
      }
   }

  /// Get a long-valued property
  public static long getLongProperty(String prop_name)
  {
    Long        retval = new Long(-1);
    String      prop_val;

    prop_val = getProperty(prop_name);
    if (prop_val != null) {
      try {
        retval = Long.decode(prop_val);
      }

      catch (NumberFormatException exc) { /* ignored */ }
    }

    return retval.longValue();
  }

  /// Get a long-valued option
  /**
   * @note
   *
   * This method differs from getLongProperty() in that it will return 0
   * instead of -1 if the property doesn't exist.
   */
  public static long getLongOption(String prop_name)
  {
    Long        retval = new Long(0);
    String      prop_val;

    prop_val = getProperty(prop_name);
    if (prop_val != null) {
      try {
        retval = Long.decode(prop_val);
      }

      catch (NumberFormatException exc) { /* ignored */ }
    }

    return retval.longValue();
  }


  /// Get a double value property
  /**
   * @return null if property doesn't exist or has an unrecognized value,
   * otherwise Double object.
   */

  public static Double getDoubleProperty(String prop_name)
  {
    Double      retval = null;
    String      prop_val;

    prop_val = getProperty(prop_name);
    if (prop_val != null) {
      try {
        retval = new Double(prop_val);
      }

      catch (NumberFormatException exc) {
        retval = null;
      }
    }
  
    return retval;
  }
  
    /**
    * Obtain the requested property which represents a filename.  If the
    * result contains ${HOSTNAME}, this substring is replaced with the
    * hostname of the local host prior to returning the result.
    * @param name The name of the desired property
    * @param defaultValue The default value to use if the property was not
    *                     specified.
    * @return The value of the requested property, or the default value.
    */
   public static String getFilenameProperty(String name, String defaultValue) {
      if (hostname == null) {
         try {
            hostname = InetAddress.getLocalHost().getHostName();
         } catch (UnknownHostException e) {
            throw new RuntimeException("Unexpected error: " + e);
         }
      }

      return StringOps.replace(getProperty(name, defaultValue),
                               "${HOSTNAME}", hostname);
   }


  /**
   * Returns the string value of a property from the property
   * file.
   * @param name The name of the property to fetch.
   * @return If the property is defined, it's value is returned.  If the
   *         property is not defined, null is returned.
   */
  public static String getProperty(String name) {
    StringBuffer buf = new StringBuffer("seeking property: ").append(name);
    if (props == null) {
      debug(buf.append(" <no props file>").toString());
      return null;
    }
    String v = props.getProperty(name);
    debug(buf.append("  [").append(v).append("]").toString());
    return(v);
  }


  /**
   * Returns the string value of a property from the property
   * file.
   * @param name The name of the property to fetch.
   * @param defaultValue The default value to return if the property is
   *                     not defined.
   * @return If the property is defined, it's value is returned.
    *         If the property is not defined, the value passed
    *         as defaultValue is returned.
    */
  public static String getProperty(String name, String defaultValue) {
    if (props == null) {
      return null;
    }
    String v = getProperty(name);
    return((v == null) ? defaultValue : v);
  }
  

   /**
    * Reads the properties file into the <code>props</code> variable.
    * If the file is not found or is inaccessible, no properties are loaded
    * and no warning occurs.
    * @param filename The name of the file to read the properties from.
    * @return No return value.
    */
   public static void readPropertiesFile(String filename) {
     status("Reading properties: " + filename);
      /* if the user specified a null filename, don't read any properties */
      if (filename.length() == 0) {
         props = new Properties();
         return;
      }

      /* read the properties file */
      props = PropsLoader.readProps(filename, true);
      if (props == null) {
         props = new Properties();
         // Verbosity is not set yet, so just go ahead and warn the user
         error("Warning: error reading properties file");
      }
   }

   /**
    * Update the value of a property using the given string.  The string
    * should either be the name of a property or in the form "propname=value".
    * If only the name of a property is given (ie, no equals sign), then
    * the value is set to "true".
    * @param propString A string containing a property name or both a
    *                   property name and value.
    */
   private static void updateProperty( String propString) {
      int index = propString.indexOf('=');

      if (index == -1) {
         props.put(propString, "true");
      } else {
         String property = propString.substring(0, index);
         String value = propString.substring(index + 1, propString.length());
         props.put(property, value);
      }
   }

   /**
    * Determine the name of the file containing the application properties.
    * If a filename is specified as an option on the command line, it will be
    * returned, otherwise, the default file name will be returned.
    * @param args The arguments passed to the application at startup.
    * @return The name of the file containing the application properties
    */
   private String getPropsFilename(String[] args) {
      String propsFilename = DEFAULT_PROPERTIES_FILE;

      for (int i=0; i < args.length; i++) {
         if (args[i].startsWith("-P")) {
            propsFilename = args[i].substring(2,args[i].length());
         }
      }

      return propsFilename;
   }
}
