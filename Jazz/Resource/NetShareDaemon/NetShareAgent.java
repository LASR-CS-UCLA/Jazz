// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Local Resource Manager for the Jazz Architecture

// The Local Resolver is the main component of the 
// local resource management architecture.
// Functions :- TBW

package Jazz.Resource.NetShareDaemon;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Resource.*;

public class NetShareAgent extends ResourceAgent{

String myName = "NetShareAgent";
public NetShareAgent() {
    super();
    Utilities.debug("In NetShareAgent constructor ....");
}

public void init(){
  Utilities.debug("In NetShareAgent init ....");
}

  public static void main(String args[]) {
     NetShareAgent agent = new NetShareAgent();
  } 
}

