package Jazz.NetShare.Search;

import javax.swing.*;
import java.awt.Component;
//import Jazz.Message.QueryReply;
import Jazz.Message.QueryResponse;
import Jazz.Message.Response;
import com.limegroup.gnutella.*;
import Jazz.NetShare.*;
import com.limegroup.gnutella.util.*;
import com.sun.java.util.collections.*;
import com.sun.java.util.collections.List;
import com.limegroup.gnutella.xml.*;

/**
 * The search panel.  Initiates search, displays search results, and provides
 * controls for the user to start downloads.<p>
 *
 * This provides the primary external interface to the search package.
 */
final class SearchResultPipeliner {
    /** The max number of queries to buffer at any time. */
    private static final int BUFFER_SIZE=2000;
    /** The maximum number of replies to display per SECOND.  Must be greater
     *  than 0. Note that one query reply may have many (up to 255!) results. */
    private static final int MAX_RATE=200;
    /** The (amortized) min time to wait between any two results, in MSECS.
     *  DELAY_TIME==1/(MAX_RATE [replies/sec] * .001 [sec/msec]) */
    private static final int DELAY_TIME=1000/MAX_RATE;

	/** Define how many rows are allowed based on platform
     *  Note:  Mac goes out of memory quickly. */
	private static int PlatformSpecificNumRows = 3000;
	static {
		if ( CommonUtils.isMacClassic() )
		    PlatformSpecificNumRows = 1000;
	}

    /** The queue of buffered query replies.  Used to decouple backend,
     *  grouping, and Swing threads.  Also needed for rate limiting.  Follows
     *  stack policy, with replies added to and removed from tail.  This means
     *  that a slow older search won't prevent newer results from coming in. We
     *  use a linked list instead of standard buffer because it shrinks in size
     *  as needed.  We limit the size in handleQueryReply. */
    private LinkedList /* of QueryResponse */ buffer=new LinkedList();
    /** The time of the last result passed to the GUI, as returned by
     *  System.currentTimeMillis().  Used for rate limiting. */
    private long lastTime;

    /**
     * @param maxRate the maximum number of replies to display per SECOND.
     *  Must be greater than 0. Note that one query reply may have many (up to
     *  255!) results.
     */
    SearchResultPipeliner() {
        //Start buffer consumer thread.
        Thread t=new SearchViewRunner();
        t.setDaemon(true);
        t.start();
    }

    /**
     * Adds the query reply.  It may take some time to actually process
     * the qr.  This method is safe to call from outside a swing thread.
     */
    void handleQueryResult(QueryResponse qr) {
        synchronized (buffer) {
            buffer.addLast(qr);
            //Ensure bounds on size of buffer.
            if (buffer.size() > BUFFER_SIZE)
                buffer.removeFirst();
            buffer.notify();
        }
    }

    private class SearchViewRunner extends Thread {
        public void run() {
			try {
				while (true) {
					//1. Wait for result.
					QueryResponse qr=null;
					synchronized (buffer) {
						while (buffer.isEmpty()) {
							try {
								buffer.wait();
							} catch (InterruptedException e) { }
						}
						qr=(QueryResponse)buffer.removeLast();
					}
					
					//2. Look at time. If not enough time has elapsed, sleep
					//long enough so that
					//       (elapsed+sleepTime)/qr.getResultCount()==DELAY_TIME
					long now=System.currentTimeMillis();
					long elapsed=now-lastTime;
					long sleepTime=DELAY_TIME*qr.getResultCount()-elapsed;
					if (sleepTime>0) {
						try {
							Thread.sleep(sleepTime);
						} catch (InterruptedException e) { }
					}
					
					//3. Actually handle this.
					boolean displayed=handleQueryReplyInternal(qr);
					if (displayed)
						lastTime=System.currentTimeMillis();
				}
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}
		}
	}

    /////////////////////////////////////////////////////////////////

    /** Handles the given query reply, doing as absolutely little work
     *  on the Swing thread as possible.   This is safe to call outside
     *  the Swing thread, but only one thread may call it at a time.
     *      Returns true if the GUI will (probably) display qr, or false
     *  otherwise, e.g., because the search was cancelled.  (This is used
     *  for rate limiting.)
     *      @modifies this
     */
    private boolean handleQueryReplyInternal(final QueryResponse qr) {
        //Note: See StandardSearchView for a note about why this code is 
        // synchronized.
        synchronized(SearchMediator.REPEAT_SEARCH_LOCK) {
		final int i = SearchMediator.getIndexForGUID(new GUID(qr.getGUID()));
                System.out.println("ResultPanel = " + i);
		if(i == -1) return false;

		final ResultPanel rp = SearchMediator.getPanelAtIndex(i);

		if(rp == null) return false;

        //Extract information from qr.
        byte[] clientGUID=qr.getClientGUID();
        byte[] replyGUID=qr.getGUID();
        final byte[] replyGUIDClone = (byte[])replyGUID.clone();

        com.sun.java.util.collections.List results=null;
        results=qr.getResultsAsList();

        TableLineGrouper grouper=rp.getGrouper();
        int numResults = results.size();
        int k = -1;//for counting iterations...initialized to -1

        Iterator iter = results.iterator();
        while(iter.hasNext()){
            k++;
            //create a TableLine in each iteration
            Response response = (Response)iter.next();
            // Don't load more than a defined number of results.
            if ( rp.numResults() >= PlatformSpecificNumRows )
                return false;
            //Throw away files that are two big to fit in an integer.
            long size=response.getSize();
            long index=response.getIndex();
            long maxIndex = LimeXMLProperties.DEFAULT_NONFILE_INDEX;
            if (size>Integer.MAX_VALUE || index>maxIndex)
                continue;
            //Get speed.  Try to extract whether its measured from QHD.
            int speed=ByteOrder.long2int(qr.getSpeed()); //safe cast
            boolean isMeasured=false;
            boolean chatEnabled = false;
            boolean browseHostEnabled = false;
            
            ArrayList docs = null;
            final TableLine line = new TableLine(
			    response.getName(),
                new Integer((int)size),
				new Integer(speed),
				qr.getIP(),
				new Integer(qr.getPort()),
				clientGUID,
				new Long(index),
				new Integer(qr.calculateQualityOfService(true)),
				new Integer(0),
				isMeasured,
				chatEnabled,docs,
				browseHostEnabled,
				response.getUrns());
            //OK we created a Line out of a response.
            //Do the grouping.  This is expensive!  May return null.
            final TableLine group = grouper.match(line);
            if (group==null)
                grouper.add(line);
            
            //IN SWING THREAD, add to list.This updates counts on tabs too.
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    try {
                        SearchMediator.addQueryResult
                        (replyGUIDClone,line, group, rp, i);
                    } catch(Exception e) {
                        GUIMediator.showInternalError(e);
                    }
                }
            });
        }//end of for loop. Done with all responses
        }//end of snchronized block
        //if you came this far, we have done it...
        return true;
    }//end of method
    

    private final boolean debugOn = false;
    private void debug(String out) {
        if (debugOn)
            System.out.println(out);
    }
}
