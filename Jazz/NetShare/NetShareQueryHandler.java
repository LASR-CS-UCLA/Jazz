package Jazz.NetShare;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Message.*;


public class NetShareQueryHandler extends Thread
{
  NetworkInterface clientChannel = null;
  String myName = "NetShareQueryHandler";
  int sleepInterval = 10000;
  short defaultPortValue = 5000;
  byte[] sourceAddress, destinationAddress;
  boolean isConnected = false;
  byte queryID[];
  Callback vcc;
  QueryList queryList;
  Query jazzQuery;

  String queryStart = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/resource.dtd\"><RESOURCE>";

  String type1 = "<TYPE>";
  String type2 = "</TYPE>";

  String name1 = "<NAME>";
  String name2 = "</NAME>";
  
  String specialty1 = "<SPECIALTY>";
  String specialty2 = "</SPECIALTY>";

  String queryEnd = "</RESOURCE>";
  String query = null;

  String payload1 = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/audio.dtd\"><AUDIO><TITLE>";

  String payload2 = "</TITLE><ARTIST>*</ARTIST><GENRE>ROCK</GENRE></AUDIO>";

  String payload=null;

  public NetShareQueryHandler(Callback callback )
  {
     clientChannel = NetworkInterface.create(myName);  
     try {
	 System.err.println("NetShareQueryHandler. FIX ME!");
	 //
	 // I am commenting the next line out since the method does
	 // not appear to exist.
	 //   --mathias
	 //

	 //     clientChannel.setTimeout(sleepInterval);
     }
     catch (Exception e){
     }
     sourceAddress = clientChannel.getAddressBytes();
     isConnected = true;
     vcc = callback;
     queryList = new QueryList(3);
  }

  public void finalize()
  {
    System.out.println("Destroying NetShareQueryHandler---####------");
  }

  public void triggerSearch(byte []quid,String title,String contentType) {
     String temp = new String(payload1 + title + payload2);
     query = new String(queryStart + 
                        type1 + contentType + type2 +
                        queryEnd);
     jazzQuery = new Query(query,sourceAddress,null);
     jazzQuery.addPayload(temp.getBytes());
     queryList.add(quid, jazzQuery);
     payload = new String(payload1 + title + payload2);
  }

  public void triggerSearch(byte []quid,String title,String contentType,
                            String name, String specialty) {
     String temp = new String(payload1 + title + payload2);

     query = new String(queryStart);
     if(contentType!=null)
         query = query.concat(type1 + contentType + type2);
     if(name!=null)
         query = query.concat(name1 + name + name2);
     if(specialty!=null)
         query = query.concat(specialty1 + specialty + specialty2);
     query = query.concat(queryEnd);

     jazzQuery = new Query(query,sourceAddress,null);
     jazzQuery.addPayload(temp.getBytes());
     queryList.add(quid, jazzQuery);
     payload = new String(payload1 + title + payload2);
  }

  public void query() {
     Utilities.logMessage("Jazz.NetShareClient","Query|" + queryList.getQUID(0));
     clientChannel.sendMessage(jazzQuery);     
  }

  public void receiveReply() {
    byte msgBytes[] = clientChannel.receiveMessage();
    Message reply = new Message(msgBytes);

    if (reply != null) {
      String xmlReply;

      xmlReply = new String(reply.getPayload());
      xmlReply = xmlReply.substring(1,xmlReply.length()-1);

      String resourceHost = XMLHelper.getAttribute(xmlReply,"ADDRESS");
      String resourcePort = XMLHelper.getAttribute(xmlReply,"PORT");

      if (resourceHost != null && resourcePort != null) {
	Utilities.status("Sending request to resource at : " + resourceHost + ":" + resourcePort + "\n");
	Utilities.logMessage("Jazz.NetShareClient","Reply|" + queryList.getQUID(0) +
			     "HostName=" + resourceHost + ":" + resourcePort);
	 Query q = new Query(query,sourceAddress,null);
	 q.addPayload(payload.getBytes());
	 clientChannel.sendMessage(q.getBytes(),resourceHost,resourcePort);     
      } else {
	Utilities.debug("NetShareQueryHandler got XML parse exception, xmlReply = '" + xmlReply + "'");
      }
    } else
      Utilities.debug("NetShareQueryHandler: got null reply");
  }

  public void receiveResponse() {
     byte responseBytes[] = clientChannel.receiveMessage();
     QueryResponse response = new QueryResponse(responseBytes);
     response.setQUID(queryList.getQUID(0));
     String responseStr = new String(response.getPayload());
     Utilities.logMessage("Jazz.NetShareClient","Reply|" + queryList.getQUID(0)
			   + "Result=" + responseStr);
     vcc.handleQueryReply(response);
     //Utilities.debug(responseStr);
  }
  
  public void run()
  {
    try { 
       query();
       receiveReply();
       receiveResponse();
    }
    catch (Exception e ){
       System.out.println("Unblocking NetShareQueryHandler--->>>>>>>>>>");
    }
  }
  
  public boolean isConnected() {
     return isConnected;
  }

} 


