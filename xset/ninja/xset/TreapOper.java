/**
 ** @author: Ben Y. Zhao (ravenben@cs.berkeley.edu)
 ** @version: Release 1.1 $date:  June 17, 1999$
 ** (c) 1999 by Ben Yanbin Zhao and the Regents of the University of California
 **/

package ninja.xset;

public class TreapOper {

  public static final short STRINGKEY = 0;
  public static final short INTKEY = 1;
  public static final short FLOATKEY = 2;
  public boolean lessEquals = false, moreEquals = false;
  public String lessThan = null, moreThan = null;
  public short keyType = 0;
  
  public TreapOper() {
  }
  public TreapOper(boolean me, String MT, boolean le, String LT, 
		   short keyT) {
    lessEquals = le;
    moreEquals = me;
    lessThan = LT;
    moreThan = MT;
    keyType = keyT;
  }
}
