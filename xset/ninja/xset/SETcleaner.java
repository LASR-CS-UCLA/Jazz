/**
 ** @author: Ben Y. Zhao (ravenben@cs.berkeley.edu)
 ** @version: CVS Version: $Revision: 1.1 $  Date: $Date: 2003/01/11 00:52:47 $
 ** (c) 2000 by Ben Yanbin Zhao and the Regents of the University of California
 **
 ** This is the cleaner support class for the SET server.
 ** An ongoing progress homepage of the project can be found at 
 ** http://www.cs.berkeley.edu/~ravenben/xset
 **/

package ninja.xset;

import java.util.*;
import java.io.*;

/**
 ** The thread class that runs periodically to clean out the expired 
 ** service entries.
 **/
public class SETcleaner implements Runnable {
  protected SETserver server = null;
  private long cleanRate;
  private long timeout;
  int division;  //how many passes to clean the whole search engine
  
  public SETcleaner(SETserver owner, long refreshRate) {
    division = 4;  // need to make this a more manageable constant
    server = owner;
    timeout = refreshRate;
    cleanRate = timeout / division;
  }
  
  public void run() {
    long currTimeMill = 0;
    while (true) {
      currTimeMill = System.currentTimeMillis();
      try {
	Thread.sleep(cleanRate);
	clean(currTimeMill);
      } catch (Exception e) {
	e.printStackTrace();
      }
    }
  }
  
  /**
   ** Method that is the main function executed by the thread
   ** Should traverse the list of XMLdocuments by traversing
   ** the flat XML storage space (vector of hashtables) and checking 
   ** the expiration dates of all documents
   **/
  private void clean(long currTime) {
    long cutoff = currTime - timeout; //
    Enumeration enu = server.globalHashSID.elements();
    Enumeration ePtr = null;
    ServiceEntry se = null;
    Vector vPtr = null;
    Hashtable hPtr = null;
    try {
      while (enu.hasMoreElements()) {
	se = (ServiceEntry) enu.nextElement();
	if (se.getHeartBeat() < cutoff) {
	  server.delete(se);
	}
      }
    } catch (XSetException xse) {
      xse.printStackTrace(System.err);
    }
  }
}
