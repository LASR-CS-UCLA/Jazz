package Jazz.Resource.NetShareDaemon;

import java.io.*;
import com.sun.java.util.collections.*;

import Jazz.Message.Message; 
import Jazz.Message.QueryResponse;
import Jazz.Message.Response;
import Jazz.Util.*;
import Jazz.NetShare.NetShareService;
import Jazz.NetShare.FileManager;
import Jazz.NetShare.SettingsManager;
 
public class NetShareInterface{

    int responses = 0;
    int MAX_RESPONSES = 10;
    QueryList queryList;
    NetShareMessageHandler netShareMessageHandler;

    FileManager fileManager;
    // test Constructor - only to be used for testing
    public NetShareInterface() {

         System.out.println("Entering the NetShareInterface Constructor...");
         queryList = new QueryList();
         loadSharedDirectories();
         fileManager = new FileManager();
         fileManager.initialize();
         System.out.println("Initialized...");
    }


    public NetShareInterface(NetShareMessageHandler msgHandler) {
        System.out.println("Entering the Interface Constructor...");
        queryList = new QueryList();
        netShareMessageHandler = msgHandler; 
        loadSharedDirectories();
        fileManager = new FileManager();
        fileManager.initialize();
        System.out.println("Initialized...");
    }



    public void query(Jazz.Message.Message jazzQuery) {
      byte []queryID = QueryList.makeQuid();
      String strQuery = parseJazzQuery(jazzQuery);
      addQueryList(queryID, jazzQuery);
      System.out.println("Sending search request for " + strQuery + "with GUID: " + queryID);
      String results = localQuery(strQuery);
      System.out.println("Final Results : " + results);
      int id = matchResponseID(queryID);

       // No need to lookup query in QueryList table
       // This is just a local query so just send back results
      //sendJazzResponse(results, id);
      sendJazzResponse(results, jazzQuery);

    }

    private String parseJazzQuery(Jazz.Message.Message jazzQuery) {

        //Extract the query from the network message
        byte[] query = jazzQuery.getPayload();

        //Create a String from the byte array
        String xmlQuery = new String(query);

        String strQuery = XMLHelper.getAttribute(xmlQuery,"TITLE");

        strQuery = strQuery.concat(" - ");
        strQuery = strQuery.concat(XMLHelper.getAttribute(xmlQuery,"ARTIST"));

       return strQuery;
    }

    private void addQueryList(byte []queryID, Jazz.Message.Message jazzQuery) {
        queryList.add(queryID, jazzQuery);
    }
 
    public int matchResponseID(byte []responseID) {
      int id = queryList.matchID(responseID); 
      return id;
    }

  public int sendJazzResponse(String results,int queryID)
  {
      if (queryID >= 0) {
	Message query = queryList.getQuery(queryID); 
	QueryResponse queryResponse = new QueryResponse(query,results);
	netShareMessageHandler.sendReply(queryResponse);
      }

      return 0;
  }
 
  public int sendJazzResponse(String results,Message query) {
      QueryResponse queryResponse = new QueryResponse(query,results);
      netShareMessageHandler.sendReply(queryResponse);
      return 0;
  } 


  public void loadSharedDirectories() {
     try {
        int numberDirs= Utilities.getIntProperty("SharedDirectories",0); 
        for(int i=0;i<numberDirs;i++){
            String dirNumber= new String("Directory" + new Integer(i+1).toString());
            String directory = Utilities.getProperty(dirNumber); 
            Utilities.debug("Loading shared direrctory " + directory);
            File addFile = new File(directory);
            SettingsManager.instance().addDirectory(addFile);
        }
     }
     catch(Exception e) {
            System.out.println("Error in loading shared files" + e);
     }
  }

  public String localQuery(String query) {
        Set reqUrns = new HashSet();
        String tempResults;
        try { 
             //fileManager.loadSettings(true);
             tempResults = fileManager.query(query);
        }
        catch(Exception e) {
            System.out.println("No results found"); 
            String results = new String( 
                             netShareMessageHandler.getAddressString() 
                             + " Speed:"  
                             +  netShareMessageHandler.getSpeed() 
                             + ":");
            results = results.concat("File Not Found:0:");
            return results;
        }
        String results = new String( netShareMessageHandler.getAddressString() 
                                    + " Speed:"  
                                    +  netShareMessageHandler.getSpeed() 
                                    + ":");
        results = results.concat(tempResults);
        return results;

  }



}

