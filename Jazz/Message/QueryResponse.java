package Jazz.Message;

import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import com.sun.java.util.collections.*;
import com.sun.java.util.collections.List;
//import java.util.*;

public class QueryResponse extends Message {
    private byte[] payload;
    private volatile int supportsBrowseHost=FALSE;
    private static final int TRUE=1;
    private static final int FALSE=0;
    private static final int UNDEFINED=-1;

    Response results [];
    String hostIP;
    int port;
    long speed;
    byte quid[];
    int MAX_RESPONSES = 50;
 
    byte messageType = 5;

    public QueryResponse(String res){
        writeHeader(messageType);
        writeSrcAddress(null);
        writeDstAddress(null);
        writePayload(res.getBytes());
        writeMessagePacket();
        results = new Response[MAX_RESPONSES];
    }

    public QueryResponse(Message queryMsg,String response){
        writeHeader(messageType);
        try{
            byte temp[] = queryMsg.getDstAddress(); 
            writeSrcAddress(temp);

            temp = queryMsg.getSrcAddress(); 
            writeDstAddress(temp);
        }
        catch (Exception e){ 
             Utilities.error("QueryResponse error = " + e);
        }

        writeDescriptor(queryMsg.getPayload());
        //Utilities.debug("QueryResponse descriptor = " + new String(getDescriptor()));
        writePayload(response.getBytes());
        //Utilities.debug("QueryResponse payload = " + new String(getPayload()));
        writeMessagePacket();

        results = new Response[MAX_RESPONSES];
  }
 
  public QueryResponse(Message queryMsg,String results,byte []dstAddress){
     super(queryMsg.getBytes());
     swapAddDestinationAddress(dstAddress);      	
     setReplyType();
     addPayload(results.getBytes());
  }
 
  public QueryResponse(byte []packetBytes){
     super(packetBytes); 
  }
 
  public void setReplyType() {
    header = (short)5;
    messagePacket[0] = (short)5; 
  }

    //JAI - Jazz.QueryResponse ends

    /**
    public QueryReply(byte[] guid, byte ttl,
            int port, byte[] ip, long speed, Response[] responses,
            byte[] clientGUID) {
        //this(guid, ttl, port, ip, speed, responses, clientGUID, new byte[0],
        //     false, false, false, false, false, false, true);
    }
    */

    /**
     * Sets the quid for this message. Is needed, when we want to cache 
     * query replies or sfor some other reason want to change the GUID as 
     * per the guid of query request
     * @param guid The guid to be set 
   */
    public void setQUID(byte []id) {
       quid = new byte[id.length];
       System.arraycopy(id,0,quid,0,id.length); 
    }
    
    
    /** Returns the number of bytes necessary to represent responses
     *  in the payload .
    private static int rLength(Response[] responses) {
        return 0;
    }
    */

    /** Creates a new query reply with data read from the network. */
    public QueryResponse(byte[] guid, byte ttl, byte hops,
              byte[] payload) {
    }


    /** Return the number of results N in this query. */
    public short getResultCount() {
        short count=0;
        return count;
    }

    public int getPort() {
        return port;
    }

    /** Returns the IP address of the responding host in standard
     *  dotted-decimal format, e.g., "192.168.0.1" */
    public String getIP() {
        return hostIP;
    }

    public long getSpeed() {
        return speed;
    }

    /** Returns an iterator that will yield the results, each as an
     *  instance of the Response class.  Throws Exception if
     *  this data couldn't be extracted.  
    public Iterator getResults() throws Exception {
        Iterator iter=null;
        return iter;
    }
    */

    /** 
     * Returns the name of this' vendor, all capitalized.  Throws
     * Exception if the data couldn't be extracted, either because it
     * is missing or corrupted. 
     */
    public String getVendor() throws Exception {
        String vendor = "Jazz";
        return vendor;
    }

    /** 
     * Returns true if this's push flag is set, i.e., a push download is needed.
     * Returns false if the flag is present but not set.  Throws
     * Exception if the flag couldn't be extracted, either because it
     * is missing or corrupted.  
     */
    public boolean getNeedsPush() throws Exception {
        return false; 
    }

    /** 
     * Returns true if this has no more download slots.  Returns false if the
     * busy bit is present but not set.  Throws Exception if the flag
     * couldn't be extracted, either because it is missing or corrupted.  
     */
    public boolean getIsBusy() throws Exception {
        return false;
    }

    /** 
     * Returns true if this has successfully uploaded a complete file (bit set).
     * Returns false if the bit is not set.  Throws Exception if the
     * flag couldn't be extracted, either because it is missing or corrupted.  
     */
    public boolean getHadSuccessfulUpload() throws Exception {
        return false;
    }

    /** 
     * Returns true if the speed in this QueryReply was measured (bit set).
     * Returns false if it was set by the user (bit unset).  Throws
     * Exception if the flag couldn't be extracted, either because it
     * is missing or corrupted.  
     */
    public boolean getIsMeasuredSpeed() throws Exception {
        return false;
    }

    /** 
     * Returns true iff the client supports chat.  Throws Exception if
     * the flag couldn't be extracted, either because it is missing or
     * corrupted.  Typically this exception is treated the same way as returning
     * false.  
     */
    public boolean getSupportsChat() throws Exception {
        return false;
    }

    /** 
     * Returns true iff the client supports browse host feature.
     * @return true, if the client supports browse host feature,
     * false otherwise
     * @exception Throws Exception if
     * the flag couldn't be extracted, either because it is missing or
     * corrupted.  Typically this exception is treated the same way as returning
     * false. 
     */
    public boolean getSupportsBrowseHost() throws Exception {
        return false;
    }
   
    public List getResultsAsList() {
        parseResults(); 
        List list=Arrays.asList(results);
        return list;
    } 

    public void parseResults() {
       String responseStr = new String(getPayload());
       int index = responseStr.indexOf(':'); 
       hostIP = new String(responseStr.substring(0,index-1));
       int index1 = responseStr.indexOf(' '); 
       port = Integer.parseInt(responseStr.substring(index+1,index1));

       index = responseStr.indexOf(':',index1);
       index1 = responseStr.indexOf(':',index+1);
       speed = (long)Integer.parseInt(responseStr.substring(index+1,index1));

       index = index1;
       index1 = responseStr.indexOf(':',index+1);
       int index2 = responseStr.indexOf(':',index1+1);
       int num=0;
       Response []tempArray = new Response[MAX_RESPONSES];
       while(index1 != -1) { 
          String name = responseStr.substring(index+1,index1);
          int size = Integer.parseInt(responseStr.substring(index1+1,index2));
          tempArray[num] = new Response(num,size,name); 
          index = index2;
          index1 = responseStr.indexOf(':',index+1);
          if(index1 != -1)  
              index2 = responseStr.indexOf(':',index1+1);
          num++;
       }
       if(num !=0) {
          results = new Response[num];
          System.arraycopy(tempArray,0,results,0,num);
       }
    }

    /** Returns the 16 byte client ID (i.e., the "footer") of the
     *  responding host.  */
    public byte[] getClientGUID() {
        byte guid[] = null;
        return guid;
    }

    public int calculateQualityOfService(final boolean iFirewalled) {
        return 1;                     
    }


    public byte[] getGUID() {
        return quid;
    }

} //end QueryReply
