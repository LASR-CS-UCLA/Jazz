/**
 ** @author: Ben Y. Zhao (ravenben@cs.berkeley.edu)
 ** @version: CVS Version: $Revision: 1.1 $  Date: $Date: 2003/01/11 00:52:47 $
 ** (c) 2000 by Ben Yanbin Zhao and the Regents of the University of California
 **/

package ninja.xset;

/**
 ** RecoveryException class
 **/

public class RecoveryException extends Exception {
  /**
   ** Null constructor
   **/
  public RecoveryException ( ) {
  }

  /**
   ** RecoveryException constructor comment.
   ** @param s java.lang.String
   **/
  public RecoveryException(String s) {
    super(s);
  }
}
