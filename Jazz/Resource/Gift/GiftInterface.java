package Jazz.Resource.Gift;

import java.io.*;
import java.net.*;
import java.util.StringTokenizer;
import com.sun.java.util.collections.*;

import Jazz.Message.*;
import Jazz.Util.*;
/**
 * The command-line UI for the Gift servent.
 */
public class GiftInterface {

    int responses = 0;
    int MAX_RESPONSES = 10;
    int currentQueryID = 1;
    QueryList queryList;
    GiftServer listen = null;
    GiftMessageHandler giftMessageHandler;
    
    public GiftInterface() {

    System.out.println("Entering the Gift Interface Constructor...");
    queryList = new QueryList();

    listen = new GiftServer();
    System.out.println("Connecting to Localhost...");
    connect("laika.cs.ucla.edu",1213);
    //connect("localhost",6346); 
    }

    public GiftInterface(GiftMessageHandler msgHandler) {

    System.out.println("Entering the Gift Interface Constructor...");
    giftMessageHandler = msgHandler;
    queryList = new QueryList();

    listen = new GiftServer();
    System.out.println("Connecting to Localhost...");
    connect("laika.cs.ucla.edu",1213);
    //connect("localhost",6346);
   
    } 

    public void query(byte []queryID, String query, String richQuery,int minSpeed, String type) {

        String msg = "";
	String reply = "";
	Byte newbyte = new Byte(queryID[0]);

	//Create the search message to send to the server
        msg = "SEARCH (" + newbyte.intValue() + ") query(" + query + ");";
        System.out.println("Message is: " + msg);

	//Send the message to the GiftServer, and record the results returned
        reply = listen.send(msg);

	//Forward results to the function
	handleQueryReply(reply);
    }

    //Called from GiftMessageHandler - need to write GiftMessageHandler
    public void query(Jazz.Message.Message jazzQuery) {
      byte []queryID = newQueryID(); 
      String strQuery = parseJazzQuery(jazzQuery);
      addQueryList(queryID, jazzQuery);
      System.out.println("Sending search request for " + strQuery + "with GUID: " + queryID);
      query(queryID,strQuery,null,0,null); // call your GIFT search() 
    }

    public byte[] newQueryID() {
      byte queryID[] = new byte[1];
      queryID[0] = (new Integer(currentQueryID)).byteValue();
      currentQueryID++;
      return queryID;
    } 

    public void connect(String hostname,int port) {

	String msg = "";

        msg = "ATTACH client=(giFTcurs) version=(0.5.2);";
        System.out.println("Send attach message: " + msg);

        listen.connect(msg);
    }

    public void handleQueryReply( String reply ) {
    synchronized(System.out) {
	if (responses++ > MAX_RESPONSES )
		return;
	
	//The results are seperated by spaces, so tokenize them
	//Results are always in this order: file name, session id of file
        
	//StringTokenizer token = new StringTokenizer(reply);
	StringTokenizer token = new StringTokenizer(reply.trim(),";");

	while (token.hasMoreTokens()) {
		
              String resultToken = token.nextToken();
              String results = extractResults(resultToken);
	      int id = extractID(resultToken);
              System.out.println("\nResultToken: " + resultToken);
              System.out.println("\nResult: " + results + "ID: " + id);
	      	
	      //Convert the next token to the ID
              int queryID = matchResponseID(id); 
              if (queryID == -1) { 
                    System.out.println("Query not found !");
	            return;
              }
	      sendJazzResponse(results, queryID);  
	}
    }
    }

    public String extractResults(String reply) {
        //HostName
	int start = reply.indexOf("OpenFT://") + 9;
        int end = reply.indexOf('/',start);
	String results = new String(reply.substring(start, end));

        //Speed
	start = reply.indexOf("bitrate");
        end = reply.indexOf("kbps",start);
	if(( start != -1) && ( end != -1)) {
             start +=8;
             results = results.concat(" Speed:" + reply.substring(start,end) + ":");  
        }
        else
             results = results.concat(" Speed:" + "256:");  

        //FileName
	start = reply.indexOf("mime");
        if(start != -1)
            start = reply.lastIndexOf('/',start) + 1;
        else 
            start = reply.lastIndexOf('/') + 1;
        end = reply.indexOf(')',start);
        String fileName = new String(reply.substring(start,end) + ":");  
        fileName = StringOps.replace(fileName,"%20", " ");  
        results = results.concat(fileName);  

        //FileSize
	start = reply.indexOf("size") + 5;
        end = reply.indexOf(')',start);
        results = results.concat(reply.substring(start,end) + ":");  
        return results ;
    }

    public int extractID(String reply) {
        //HostName
	int start = reply.indexOf("ITEM") + 5;
        int end = reply.indexOf(')',start);
        String idString = reply.substring(start,end);
        int id = Integer.parseInt(idString);
        return id;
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
 
    public int matchResponseID(int response) {
      Integer newbyte = new Integer(response);
      byte []responseID = new byte[]{ newbyte.byteValue() };
      int id = queryList.matchID(responseID); 
      return id;
    }

  public int sendJazzResponse(String results,int queryID) {
      Message query = queryList.getQuery(queryID);
      QueryResponse queryResponse = new QueryResponse(query,results);
      giftMessageHandler.sendReply((Message)queryResponse);
      return 0;
  }

    public static void main(String args[]){
        GiftInterface GiftIntf = new GiftInterface();
        String query = "Paint it black";
        String richQuery = "<?xml version=\"1.0\"?><audios xsi:noNamespaceSchemaLocation=\"http://www.limewire.com/schemas/audio.xsd\"><audio title=\"Paint it black\" artist=\"Rolling Stones\" genre=\"Classic Rock\"></audio></audios>";      

	//Creates an uninitialized outgoing Gift connection to the specified host and port

        try{
           BufferedReader in=new BufferedReader(new InputStreamReader(System.in));
           String queryStr = in.readLine();
        	while(!queryStr.equals("quit")) {
                 	GiftIntf.query(GiftIntf.newQueryID(),queryStr,null,0,null);
                        queryStr = in.readLine();
                 
        	}
        }
        catch(IOException e) {} 

    }        
}
