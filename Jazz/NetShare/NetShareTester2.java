package Jazz.NetShare;
//import java.util.*;
import java.io.*;
import java.net.*;
import java.util.Random;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Message.*;
import com.sun.java.util.collections.*;
import com.sun.java.util.collections.List;

public class NetShareTester2 extends Thread implements Callback{

  NetShareService netShareService;
  int counter=0;
  BufferedReader in;
  String queryStrings[] = { 
                            "200003",
                            "NOMADIC",
                          };
  java.util.Random randomGen = new java.util.Random();
  String loadedStrings[][] = new String[13][];
  double probabilities[][] = new double[13][]; 

  double standardProbability[] = {
                            7.92079207920792e-05,  //198_reports
                            0.00060377358490566,   // 1990-reports
                            0.000380952380952381,  // 1991-reports
                            0.00056140350877193,  // 1992-reports
                            0.000780487804878049, // 1993-reports
                            0.000820512820512821, // 1994-reports
                            0.000507936507936508, // 1995-reports
                            0.000627450980392157, // 1996-reports
                            0.000727272727272727, // 1997-reports
                            0.000780487804878049, // 1998-reports
                            0.00235294117647059, // 1999-reports
                            0.0136363636363636, // 2000-reports
                            0.15                // 2001-reports
                         };


  int MAX_QUERY_STRINGS = 2; //update if Query Strings added
  String contentType = "text";
  String specialty = "TechReports";
  String name = "NetShare";
 
  public void run() {
     Utilities.debug("Starting loop");
     while(true){
          triggerSearch();
          try {
             sleep(100);
          }
          catch (Exception e) {
          }
     }
  }


  public void triggerSearch() {
     byte[] quid = netShareService.newQueryID();
     String stext = null;
     if ( counter > MAX_QUERY_STRINGS)
        counter =0;

     double randomDouble = randomGen.nextDouble();
     for(int i=0;i<12;i++) {
        for(int j=0; j < probabilities[i].length;j++) {
           if( randomDouble <= probabilities[i][j]) {
               System.out.println("randomProb = " + randomDouble + " FileProb=" + probabilities[i][j]);
               stext = new String (loadedStrings[i][j]);
               break; 
           }
        } 
        if( stext != null )
               break; 
     }
     if( stext == null ) {
         return;
     }
     netShareService.query(quid, stext,contentType,name,specialty);
  }
  
  public void initialize() {
      netShareService = new NetShareService(this);
      loadQueries();
      netShareService.start();
      this.start();
  }
 
 private void loadQueries(){
    int numberFiles=12;
    double oldProbability=0;
    for (int i=0;i<numberFiles;i++) {
        int numberOfLines=0;
        String      numberOfLinesStr;
        try {
            in = new BufferedReader(new FileReader("QueryStrings" + (i+1) + ".dat"));
            numberOfLinesStr = in.readLine();
            numberOfLines = Integer.parseInt(numberOfLinesStr);
	    loadedStrings[i] = new String[numberOfLines];      
            probabilities[i] = new double[numberOfLines];      
            for(int j=0;j<numberOfLines;j++) { 
                 loadedStrings[i][j] = new String(in.readLine());
                 probabilities[i][j] = oldProbability + standardProbability[i];
                 oldProbability = probabilities[i][j]; 
            }
        }
        catch (Exception exc) {
            System.out.println("Exception =  " + exc);
            System.exit(1);
        }
     }
 }


 public void handleQueryReply( QueryResponse qr )
 {
    com.sun.java.util.collections.List results=null;
    results=qr.getResultsAsList();
    Iterator iter = results.iterator();
    while(iter.hasNext()){
         Response response = (Response)iter.next(); long size=response.getSize();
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
     NetShareTester2 tester = new NetShareTester2();
     tester.initialize();
 }

} 


