/**
 ** @author: Ben Y. Zhao (ravenben@cs.berkeley.edu)
 ** @version: CVS Version: $Revision: 1.1 $  Date: $Date: 2003/01/11 00:52:47 $
 ** (c) 2000 by Ben Yanbin Zhao and the Regents of the University of California
 **/

package ninja.xset;

/**
 ** DuplicateException class
 **/

public class DuplicateException extends Exception {
  /**
   ** Null constructor
   **/
  public DuplicateException ( ) {
  }

  /**
   ** DuplicateException constructor comment.
   ** @param s java.lang.String
   **/
  public DuplicateException(String s) {
    super(s);
  }
}
