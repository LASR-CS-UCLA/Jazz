
package Jazz.Util;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Message.*;
import Jazz.Resource.*;

public class QueryList{
 
  Message queryArray [];
  byte queryID[][];
  int currentPtr;
  private static Random rand=new Random();
  int size=50;

  public QueryList(){
      queryArray = new Message[size];
      queryID = new byte[size][];
      currentPtr = 0;
  }

  public QueryList(int size){
      queryArray = new Message[size];
      queryID = new byte[size][];
      currentPtr = 0;
  }
  public void add(byte []id, Message query) {
      queryArray[currentPtr] = query;
      int idLength = id.length;
      queryID[currentPtr] = new byte[idLength];
      System.arraycopy(id,0,queryID[currentPtr],0,id.length);
      currentPtr++;
      if(currentPtr == size)
         currentPtr = 0; 
  }

  public int matchID(byte []id) {
       int i,j;
       for (i = 0; i < currentPtr;i++) {
          for (j =0; j < queryID[i].length; j++) {
             if ( queryID[i][j] != id[j])
                 break;
          }
          if ( j == queryID[i].length) {
             break;
          }
       }
       if ( i < currentPtr) 
          return i;
       return -1;
  } 
  
  public Message getQuery(int id) {
       return (queryArray[id]);
  }

  public byte[] getQUID(int id) {
       return (queryID[id]);
  }


  public byte[] getLatestQUID(int id) {
       return (queryID[currentPtr]);
  }
  /** Returns the bytes for a new QUID. */
  public static byte[] makeQuid() {
        // Random bytes
        byte[] ret=new byte[16];
        rand.nextBytes(ret);
        return ret;
  }

  public static byte[] makeQuidRequery() {
        byte[] ret = makeQuid();
        return ret;
 }


} 


