package Jazz.NetShare;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Network.NetworkInterface;
import Jazz.Message.*;


public class NetShareSearchHandler extends Thread{
  NetworkInterface clientChannel = null;
  String myName = "NetShareSearchHandler";
  int sleepInterval = 100000000;
  short defaultPortValue = 5000;
  byte[] sourceAddress, destinationAddress;
  boolean isConnected = false;
  byte queryID[];
  Callback vcc;
  QueryList queryList;
  Query jazzQuery;

  String query = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/resource.dtd\"><RESOURCE><TYPE>FileSharing</TYPE></RESOURCE>";
  String payload1 = "<?xml version=\"1.0\"?><!DOCTYPE DOCUMENT SYSTEM \"http://www.cs.ucla.edu/~jaideep/research/audio.dtd\"><AUDIO><TITLE>";

  String payload2 = "</TITLE><ARTIST>*</ARTIST><GENRE>ROCK</GENRE></AUDIO>";

  String payload=null;
  public NetShareSearchHandler(Callback callback ) {
     clientChannel = NetworkInterface.create(myName);  
     sourceAddress = clientChannel.getAddressBytes();
     isConnected = true;
     vcc = callback;
     queryList = new QueryList();

  }

  public void triggerSearch(byte []quid,String title) {
     String temp = new String(payload1 + title + payload2);
     jazzQuery = new Query(query,sourceAddress,null);
     jazzQuery.addPayload(temp.getBytes());
     queryList.add(quid, jazzQuery);
     payload = new String(payload1 + title + payload2);
  }

  public void query() {
     clientChannel.sendMessage(jazzQuery);     
  }

  public void receiveReply() {
     byte msgBytes[] = clientChannel.receiveMessage();
     Message reply = new Message(msgBytes);
     String xmlReply = new String(reply.getPayload());
     xmlReply = xmlReply.substring(1,xmlReply.length()-1);
     //Utilities.debug("Received reply ....." + xmlReply);
     String resourceHost = XMLHelper.getAttribute(xmlReply,"ADDRESS");
     String resourcePort = XMLHelper.getAttribute(xmlReply,"PORT");
     Utilities.debug("Sending request to resource at : " + resourceHost + ":" + resourcePort + "\n" + payload);
     Query q = new Query(query,sourceAddress,null);
     q.addPayload(payload.getBytes());
     clientChannel.sendMessage(q.getBytes(),resourceHost,resourcePort);     
  }

  public void receiveResponse() {
     byte responseBytes[] = clientChannel.receiveMessage();
     QueryResponse response = new QueryResponse(responseBytes);
     response.setQUID(queryList.getQUID(0));
     String responseStr = new String(response.getPayload());
     vcc.handleQueryReply(response);
     Utilities.debug(responseStr);
  }
  
  public void run() {
     Utilities.debug("Starting loop");
     while(true){
          try {
             sleep(1000);
          }
          catch (Exception e) {}

          if(payload != null) {
             Utilities.debug("Handling Query");
             query();
             receiveReply();
             for (int i=0;i<20;i++) {
               i++;
               receiveResponse();
               payload = null;
             }
          }
     }
  }

  
  public boolean isConnected() {
     return isConnected;
  }

} 


