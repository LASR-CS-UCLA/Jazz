/**
 ** @author: Ben Y. Zhao (ravenben@cs.berkeley.edu)
 ** @version: Release 2.0 CVS Version: $Revision: 1.1 $  Date: $Date: 2003/01/11 00:52:47 $
 ** (c) 2000 by Ben Yanbin Zhao and the Regents of the University of California
 **/

package ninja.xset;

class DOMParser extends org.apache.xerces.parsers.DOMParser
{
    public void reset () {
	try {
	    super.reset();
	} catch (Exception e) {
	    e.printStackTrace();
	}
    }
}
