package Jazz.Resource.Gnutella;

import java.io.*;
import com.sun.java.util.collections.*;
import com.limegroup.gnutella.chat.*;
import com.limegroup.gnutella.security.DummyAuthenticator;
import com.limegroup.gnutella.security.User;
import com.limegroup.gnutella.*;
import com.limegroup.gnutella.ActivityCallback;

import Jazz.Message.Message; 
import Jazz.Message.QueryResponse;
//import Jazz.Message.QueryReply;
 
/**
 * The command-line UI for the Gnutella servent.
 */
public class GnutellaInterface implements ActivityCallback {

    //com.limegroup.gnutella.RouterService service;
    //com.limegroup.gnutella.FileManager fm;
    RouterService service;
    FileManager fm;
    int responses = 0;
    int MAX_RESPONSES = 10;
    QueryList queryList;
    GnutellaMessageHandler gnutellaMessageHandler;

    // test Constructor - only to be used for testing
    public GnutellaInterface() {

    System.out.println("Entering the Interface Constructor...");
    queryList = new QueryList();
    try {
        fm = new FileManager();
        service = new RouterService(this,
            (new StandardMessageRouter(this,fm)),fm,
             new DummyAuthenticator());

        System.out.println("Created RouterService...");
    	service.initialize();

    	service.postGuiInit();
    	service.setListeningPort(9007);
        System.out.println("Initialized...");
    } catch (Exception e) { 
        System.out.println("Exception in GnutellaInterface" + e); 
    }    

    System.out.println("Connecting to Localhost...");
    connect("sacajawea.cs.ucla.edu",6346);
    //connect("localhost",6346);
   
    }


    public GnutellaInterface(GnutellaMessageHandler msgHandler) {

    System.out.println("Entering the Interface Constructor...");
    queryList = new QueryList();
    gnutellaMessageHandler = msgHandler; 
    try {
        fm = new FileManager();
        service = new RouterService(this,
            (new StandardMessageRouter(this,fm)),fm,
             new DummyAuthenticator());

        System.out.println("Created RouterService...");
    	service.initialize();

    	service.postGuiInit();
    	service.setListeningPort(9007);
        System.out.println("Initialized...");
    } catch (Exception e) { 
        System.out.println("Exception in GnutellaInterface" + e); 
    }    

    System.out.println("Connecting to Localhost...");
    connect("lever.cs.ucla.edu",6346);
    //connect("localhost",6346);
   
    }

    /////////////////////////// ActivityCallback methods //////////////////////

    public void connectionInitializing(Connection c) {
    String host = c.getOrigHost();
    int    port = c.getOrigPort();
    String direction=null;
    String direction2=null;
    if (c.isOutgoing()) {
        direction="outgoing";
        direction2="to ";
    } else {
        direction="incoming";
        direction2="from ";
    }

    //System.out.println("Creating "+direction+" connection "+direction2+host+":"+port+"...");
    }

    public void connectionInitialized(Connection c) {
    String host = c.getOrigHost();
    int    port = c.getOrigPort();
    //System.out.println("Connected to "+host+":"+port+".");
    }

    public void connectionClosed(Connection c) {
    String host = c.getOrigHost();
    int    port = c.getOrigPort();
    //System.out.println("Connection to "+host+":"+port+" closed.");
    }

    public void knownHost(Endpoint e) {
    //Do nothing.
    }

    public void handleQueryReply( QueryReply qr ) {
    synchronized(System.out) {
        if (responses++ > MAX_RESPONSES )
           return;
         int queryID = matchResponseID(qr.getGUID());
        if (queryID == -1)
            return;
        String results = new String(extractResults(qr));

        sendJazzResponse(results, queryID); 
    }
    }

    /**
     *  Add a query string to the monitor screen
     */
    public void handleQueryString( String query ) {
    }


    public void error(int message) {
		error(message, null);
    }

	/**
	 * Implements ActivityCallback.
	 */
    public void error(Throwable problem) {}

    public void error(int message, Throwable t) {
		System.out.println("ActivityCallback Error: "+ message);
    }

    ///////////////////////////////////////////////////////////////////////////


    /** Returns an array of strings containing the words of s, where
     *  a word is any sequence of characters not containing a space.
     */
    public static String[] split(String s) {
    s=s.trim();
    int n=s.length();
    if (n==0)
        return new String[0];
    Vector buf=new Vector();

    //s[i] is the start of the word to add to buf
    //s[j] is just past the end of the word
    for (int i=0; i<n; ) {
        Assert.that(s.charAt(i)!=' ');
        int j=s.indexOf(' ',i+1);
        if (j==-1)
        j=n;
        buf.add(s.substring(i,j));
        //Skip past whitespace (if any) following s[j]
        for (i=j+1; j<n ; ) {
        if (s.charAt(i)!=' ')
            break;
        i++;
        }
    }
    String[] ret=new String[buf.size()];
    for (int i=0; i<ret.length; i++)
        ret[i]=(String)buf.get(i);
    return ret;
    }


    /*******************************/

    public boolean overwriteFile(String file) {return false;};

    public void addDownload(Downloader mgr) {}

    public void removeDownload(Downloader mgr) {}

    public void addUpload(Uploader mgr) {}

    public void removeUpload(Uploader mgr) {}

    public void setPort(int port){}

    public int getNumUploads(){ return 0; }

    public void addSharedDirectory(File file, File parent) {}

    public void addSharedFile(File file, File parent) {}

    public void addSharedFile(FileDesc desc, File parent) {}
    public void handleSharedFileUpdate(File file) {}
    public void setAnnotateEnabled(boolean b) {}
    public String getHostValue(String host) {
        return host; 
    }

    public void clearSharedFiles() {}

    public void acceptChat(Chatter chat) {}

    public void receiveMessage(Chatter chat) {}
	
    public void chatUnavailable(Chatter chatter) {}

    public void chatErrorMessage(Chatter chatter, String st) {}
        
    public void downloadsComplete() {
           System.out.println("Download Completed!");
    }        
    
    public User getUserAuthenticationInfo(String host){
        return null;
    }

    public void uploadsComplete() {}

    public void promptAboutCorruptDownload(Downloader dloader) {
        dloader.discardCorruptDownload(false);
    }

    public void browseHostFailed(GUID guid) {};
        
    public void query(String query, String richQuery,int minSpeed, MediaType type) {
      responses = 0;
      if(richQuery != null)
            service.query(service.newQueryGUID(), query, richQuery, minSpeed, type);
      else {
            service.query(service.newQueryGUID(), query, 0);
      }
 
    }

    public void query(byte []queryID, String query, String richQuery,int minSpeed, MediaType type) {
      responses = 0;
      if(richQuery != null)
            service.query(queryID, query, richQuery, minSpeed, type);
      else {
            service.query(queryID, query, 0);
      }

    }

    public void query(Jazz.Message.Message jazzQuery) {
      byte []queryID = service.newQueryGUID();
      String strQuery = parseJazzQuery(jazzQuery);
      addQueryList(queryID, jazzQuery);
      System.out.println("Sending search request for " + strQuery + "with GUID: " + queryID);
      query(queryID,strQuery,null,0,null);
    }

    public void connect(String hostname,int port) { 
        try {
                service.connectToHostBlocking(hostname, port);
            } catch (IOException e) {
                System.out.println("Couldn't establish connection." + e);
        }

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

  public int sendJazzResponse(String results,int queryID) {
      Message query = queryList.getQuery(queryID); 
      QueryResponse queryResponse = new QueryResponse(query,results);
      gnutellaMessageHandler.sendReply(queryResponse);
      return 0;
  } 
  
  public String extractResults( QueryReply qr) {
         String results = new String( qr.getIP()  + ":" + qr.getPort() + " Speed:" + qr.getSpeed() + ":");
         try {
            Response response=null;
            for (Iterator iter=qr.getResults(); iter.hasNext(); ) {
               response = (Response)iter.next();
               System.out.println("Response : \n" + response.toString() );
               results = results.concat(response.getName() + ":" + 
                                        response.getSize() + ":");
            }
               //results = results.concat(((Response)iter.next()).getName() + ":");   

        } 
        catch (BadPacketException e) { 
            System.out.println("Gnutella Exception " + e );
        }
        System.out.println("Results : \n" + results );
        /* RemoteFileDesc[] rfds = null;
        try {
               rfds = qr.toRemoteFileDescArray();
               //System.out.println("Downloading ... ->  "+ rfds[0].toString());  
               // service.download(rfds,true); 
            
        }
        catch (Exception bpe) {
            rfds = new RemoteFileDesc[0];
            System.out.println("Gnutella Exception " + bpe );
        } */ 

        return results;
    }

    // For test purposes only
    public static void main(String args[]){
        GnutellaInterface gnutellaIntf = new GnutellaInterface();
        String query = "Paint it black";
        String richQuery = "<?xml version=\"1.0\"?><audios xsi:noNamespaceSchemaLocation=\"http://www.limewire.com/schemas/audio.xsd\"><audio title=\"Paint it black\" artist=\"Rolling Stones\" genre=\"Classic Rock\"></audio></audios>";      

	//Creates an uninitialized outgoing Gnutella connection to the specified host and port

        try{
           BufferedReader in=new BufferedReader(new InputStreamReader(System.in));
           String queryStr = in.readLine();
        	while(!queryStr.equals("quit")) {
                 	gnutellaIntf.query(queryStr,null,0,null);
                        queryStr = in.readLine();
                 
        	}
        }
        catch(IOException e) {} 

    }        
}

