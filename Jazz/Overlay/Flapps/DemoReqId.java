/*------------------------------------------------------------------------
 * DemoReqId.java
 *
 * (c) 2000-2002 Scott Michel and The Aerospace Corporation
 * All Rights Reserved.
 *
 * Licensing of this source code is not yet determined. Copying,
 * publication, or redistribution in any form is strictly prohibited.
 *
 * $Id: DemoReqId.java,v 1.2 2003/01/15 01:50:21 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   jni/example/DemoReqId.java
 * @author Scott Michel <scottm@cs.ucla.edu>
 * @date   Sun May 26 22:57:39 2002
 * @ingroup jni_impl
 * 
 * @brief  Demo request identifier class
 *
 * This class implements the Comparable interface, necessary when
 * storing in java.util.Map-based structures.
 */

package Jazz.Overlay.Flapps;

import java.lang.Comparable;

/// Demo request identifier class
/**
 * @ingroup jni_impl
 */

public class DemoReqId
  implements Comparable
{
  /// Internal representation of a request identifier
  byte[]			id_;

  /// Default constructor
  public DemoReqId()
  {
    id_ = null;
  }

  /// Constructor with byte array
  public DemoReqId(byte[] req_id)
  {
    id_ = new byte[req_id.length];
    System.arraycopy(req_id, 0, id_, 0, req_id.length);
  }

  // Get the byte array
  public byte[] getByteArray()
  {
    return id_;
  }
  
  /// The equality method
  public boolean equals(Object rhs)
  {
    return (compareTo(rhs) == 0);
  }

  /// The Comparable interface method
  public int compareTo(Object rhs)
  {
    int			retval = 0;
    DemoReqId		id_rhs = (DemoReqId) rhs;
    int			i;

    /*
    System.out.println("DemoReqId.compareTo() this:");
    HexDump.dump(System.out, id_);
    System.out.println("DempReqId.compareTo() rhs:");
    HexDump.dump(System.out, id_rhs.id_);
    */

    for (i = 0; i < id_.length; ++i) {
      int		diff = id_[i] - id_rhs.id_[i];

      if (diff != 0) {
	retval = diff;
	break;
      }
    }

    if (retval == 0) {
      // Equal so far, but what about lengths?
      if (i < id_rhs.id_.length)
	retval = -1;
      else if (i > id_rhs.id_.length)
	retval = 1;
    }

    // System.out.println("DemoReqId.compareTo() returns " + retval);

    return retval;
  }

  /// Pretty printer
  public String toString()
  {
    StringBuffer	result = new StringBuffer();

    result.append("0x");
    for (int i = 0; i < id_.length; ++i) {
      if (id_[i] >= 0 && id_[i] < 0x10)
	result.append("0");

      result.append(Integer.toHexString((int) (id_[i] & 0xff)));
    }

    return result.toString();
  }
}
