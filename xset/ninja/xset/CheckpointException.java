/**
 ** @author: Ben Y. Zhao (ravenben@cs.berkeley.edu)
 ** @version: Release 2.0 CVS Version: $Revision: 1.1 $  Date: $Date: 2003/01/11 00:52:47 $
 ** (c) 2000 by Ben Yanbin Zhao and the Regents of the University of California
 **/

package ninja.xset;

/**
 ** CheckpointException class
 **/

public class CheckpointException extends Exception {
  /**
   ** Null constructor
   **/
  public CheckpointException ( ) {
  }

  /**
   ** CheckpointException constructor comment.
   ** @param s java.lang.String
   **/
  public CheckpointException(String s) {
    super(s);
  }
}
