// Date created:7/24/2002 
// Date last modified:7/24/2002 
// Jaideep Dharap (jaideep@cs.ucla.edu)
// Local Resource Manager for the Jazz Architecture

// The Local Resolver is the main component of the 
// local resource management architecture.
// Functions :- TBW

package Jazz.Resource.Gift;

import java.util.*;
import java.io.*;
import java.net.*;
import Jazz.Util.*;
import Jazz.Network.*;
import Jazz.Resource.*;

public class GiftAgent extends ResourceAgent{

String myName = "GiftAgent";
public GiftAgent() {
    super();
    Utilities.debug("In GiftAgent constructor ....");
}

public void init(){
  Utilities.debug("In GiftAgent init ....");
}

  public static void main(String args[]) {
     GiftAgent agent = new GiftAgent();
  } 
}

