
package Jazz.Resource.Gnutella;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.Utilities;
import Jazz.Network.*;
import Jazz.Message.*;
import Jazz.Resource.*;

public class GnutellaAnnouncer extends ResourceAnnouncer{
 
  String myName = "Gnutella.Announcer";
  
  public GnutellaAnnouncer(){
       super();
       init();
  }

  public static void main(String args[]){
     System.out.println("Testing GnutellaAnnouncer....");
     GnutellaAnnouncer announcer = new GnutellaAnnouncer();
  } 
} 


