package Jazz.NetShare;

//import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Message.*;
import com.sun.java.util.collections.*;
import com.sun.java.util.collections.List;

public class NetShareTester
  extends Thread
  implements Callback
{
  NetShareService netShareService;
  int counter=0;
  long delay_time = 5000;

  String queryStrings[] = { 
                            "200003",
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
  String specialty = "TechReports";
  String name = "NetShare";

  public NetShareTester(long delay)
  {
    delay_time = delay;
  }
 
  public void run() {
    int		loop_count = 0;

    while (true) {
      try {
	triggerSearch();
      }

      catch (Exception exc) {
	System.out.println("Exception caught after triggerSearch" + exc);
	exc.printStackTrace();
      }

      if (++loop_count == 200) {
	Runtime.getRuntime().gc();
	loop_count = 0;
      }

      try {
	sleep(delay_time);
      }

      catch (InterruptedException e) { /* ignored */ }
    }
  }


  public void triggerSearch() {
     byte[] quid = netShareService.newQueryID();
     String stext = queryStrings[counter++];
     if ( counter > MAX_QUERY_STRINGS)
        counter =0;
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

  public static void main(String args[])
  {
    long	delay_time = 67;
    long	runtime = 1200 * 1000;

    if (args.length != 0) {
      try {
	delay_time = Integer.parseInt(args[0]);
      }

      catch (NumberFormatException exc) {
	System.out.println("Want a delay time in a valid numeric format");
	System.exit(1);
      }
    }

    NetShareTester tester = new NetShareTester(delay_time);
    tester.initialize();
    try {
      sleep(runtime);
    }

    catch (InterruptedException exc) { /* ignored */ }
    System.exit(0);
  }
} 
