package Jazz.NetShare;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Message.*;

//JAI_HACK
import com.limegroup.gnutella.QueryRequest;


public class NetShareService extends Thread
{
  String myName = "NetShareService";
  int sleepInterval = 100000000;
  short defaultPortValue = 5000;
  byte[] sourceAddress, destinationAddress;
  boolean isConnected = false;
  byte queryID[];
  Callback vcc;
  FileManager fileManager;
  int count=0;

  public NetShareService(Callback callback) {
     String home = System.getProperty("user.home");
     String host = null;
     try {
         host = (InetAddress.getLocalHost()).getHostName();
         int index =  host.indexOf(".");
         if (index != -1)
             host = host.substring(0,index);

     }
     catch(Exception e) {
         Utilities.error("Localresolver error: " + e);
     }
     Utilities.status("Reading NetShareService properties...." + home + "/.jazz-" + host + "/NetShareService.properties");
      Utilities.readPropertiesFile(home + "/.jazz-" + host + "/NetShareService.properties");
     isConnected = true;
     vcc = callback;
     // Jai - FileManager Hack rite now 
     loadSharedDirectories(); 
     fileManager = new FileManager();
     fileManager.initialize();
  }

  public void sendRegistration(String registration) {
  }

  public void query(byte []quid,String title,String contentType) {
     Utilities.debug("Instantiating a queryHandler for " + title);
     NetShareQueryHandler queryHandler;
     queryHandler = new NetShareQueryHandler(vcc);
     queryHandler.triggerSearch(quid,title,contentType); 
     queryHandler.start(); 
     //localQuery(title); 
  }

  public void query(byte []quid,String title,String contentType,
                    String name, String specialty) {
     Utilities.debug("Instantiating a queryHandler for " + title);
     NetShareQueryHandler queryHandler;
     queryHandler = new NetShareQueryHandler(vcc);
     queryHandler.triggerSearch(quid,title,contentType,name,specialty); 
     queryHandler.setDaemon(true);
     queryHandler.start(); 
     //localQuery(title); 
  }

  public void receiveResponse() {
  }
  
  public boolean isConnected() {
     return isConnected;
  }

  public void shutdown() {
  }
 
  public void disconnect() {
  }
 
  public void setIsShuttingDown(boolean flag) {
  }

  public int getNumDownloads() {
     return 0;
  }

  public int getNumUploads() {
     return 0;
  }
  
  public FileManager getFileManager() {
     return fileManager;
  }

  public byte[] newQueryID() {
     return QueryList.makeQuid(); 
  }

  public void loadSharedDirectories() {
     try {  
         int number = Utilities.getIntProperty("SharedDirectories",0);
         Utilities.debug("Loading direrctories = " + number);
         for(int i=0;i<number;i++){
            String dirNumber= new String("Directory" + new Integer(i+1).toString());
            String dir = Utilities.getProperty(dirNumber);
            File addFile = new File(dir);
            SettingsManager.instance().addDirectory(addFile);
            Utilities.debug("Loading shared direrctory " + addFile.toString());
         }
      }
      catch(Exception e) {
            System.out.println("Error in loading shared files" + e); 
      }
  }

  
  public void localQuery(String query) {
        Set reqUrns = new HashSet();
        fileManager.loadSettings(true);
	QueryRequest qr = //new QueryRequest(QueryList.makeQuid(), 
	               new QueryRequest((byte) 3, 
                       SettingsManager.instance().getTTL(),
		       query);
        fileManager.query(qr);
  }
} 


