package Jazz.NetShare;

//import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Message.*;
import com.sun.java.util.collections.*;
import com.sun.java.util.collections.List;

public class NetShareTester extends Thread implements Callback{

  NetShareService netShareService;
  int counter=0;
  String queryStrings[] = { 
                            "NOMADIC",
                            "led zeppelin",
                            "coltrane",
                            "miles davis", 
                            "metallica", 
                            "pink floyd", 
                            "beethoven", 
                            "mozart", 
                            "bach", 
                            "vivaldi"};
  int MAX_QUERY_STRINGS = 5; //update if Query Strings added
  String contentType = "text";
  String specialty = "Ubicomp Papers";
  String name = "NetShare";
 
  public void run() {
     Utilities.debug("Starting loop");
     while(true){
          triggerSearch();
          try {
             sleep(10000);
          }
          catch (Exception e) {
          }
     }
  }


  public void triggerSearch() {
     byte[] quid = netShareService.newQueryID();
     String stext = queryStrings[counter++];
     if ( counter > MAX_QUERY_STRINGS)
        counter =0;
     netShareService.query(quid, stext,contentType);
     netShareService.query(quid, stext,contentType,name,specialty);
  }
  
  public void initialize() {
      netShareService = new NetShareService(this);
      netShareService.start();
      this.start();
  }
 public void handleQueryReply( QueryResponse qr )
 {
    com.sun.java.util.collections.List results=null;
    results=qr.getResultsAsList();
    Iterator iter = results.iterator();
    while(iter.hasNext()){
         Response response = (Response)iter.next();
         long size=response.getSize();
         String name = response.getName();
         String ipAddress = qr.getIP();
         int port = qr.getPort();
         output("Host = " + ipAddress + ":" + port + " FileName = " + name +
                " Size = " + size );
    } 
 }

 public void output(String result) {
    System.out.println(result);
 }

 public static void main(String args[]) {
     NetShareTester tester = new NetShareTester();
     tester.initialize();
 }

} 


