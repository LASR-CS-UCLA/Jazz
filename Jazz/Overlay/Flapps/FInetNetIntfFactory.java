/*------------------------------------------------------------------------
 * FInetNetIntfFactory.java
 *
 * (c) 2000-2002 Scott Michel and The Aerospace Corporation
 * All Rights Reserved.
 *
 * Licensing of this source code is not yet determined. Copying,
 * publication, or redistribution in any form is strictly prohibited.
 *
 * $Id: FInetNetIntfFactory.java,v 1.1.1.1 2003/01/09 22:51:11 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   jni/example/FInetNetIntfFactory.java
 * @author Scott Michel <scottm@cs.ucla.edu>
 * @date   Sun May 26 22:57:39 2002
 * @ingroup jni_impl
 * 
 * @brief  Internet protocol FLAPPS NetIntf factory class
 */

package Jazz.Overlay.Flapps;

import java.net.DatagramSocket;
import java.net.InetAddress;

import org.aero.JFLAPPS.Layer;
import org.aero.JFLAPPS.AbsNetIntf;
import org.aero.JFLAPPS.NetIntf;
import org.aero.JFLAPPS.FrameNetIntf;
import org.aero.JFLAPPS.FrameNetIntfFactory;
import org.aero.JFLAPPS.MsgLogger;

/// Internet protocol FLAPPS NetIntf factory class
/**
 * @ingroup jni_impl
 */
public class FInetNetIntfFactory extends FrameNetIntfFactory
{
  /// Message logging object
  /**
   * The factory doesn't actually use this object, but merely passes it
   * along to the newly created interfaces.
   */
  MsgLogger		logger_;

  /// Default constructor

  public FInetNetIntfFactory()
  {
    super();
  }

  /// Set the message logging object
  public void setLogger(MsgLogger logger)
  {
    logger_ = logger;
  }

  /// Create a new FLAPPS FrameNetIntf (FInetNetIntf) peer network interface
  /**
   * This method should simly create the new underlying (and
   * specialized) derived class, leaving other parts of initialization
   * until later.
   *
   * @note
   * This method is upcalled from C++, so trying to get around it with
   * more specialized versions isn't going to work.
   */
  public FrameNetIntf create(Layer layer, long affinity, long fmtstyle)
  {
    FInetNetIntf		retval;

    retval = new FInetNetIntf(layer, this, affinity, fmtstyle);
    setIntfDebug(retval);
    retval.setLogger(logger_);

    return retval;
  }

  /// Restore a FLAPPPS FrameNetIntf (FInetNetIntf) peer network interface
  public FrameNetIntf restore_intf_create(Layer layer, int intf_id, long affinity, long fmtstyle)
  {
    FInetNetIntf		retval;

    retval = new FInetNetIntf(layer, this, intf_id, affinity, fmtstyle);
    setIntfDebug(retval);
    retval.setLogger(logger_);

    return retval;
  }

  /// Dispose of a FLAPPS NetIntf
  /**
   * Does nothing. Java does garbage collection
   */
  public void dispose(AbsNetIntf intf)
  {
  }
}
