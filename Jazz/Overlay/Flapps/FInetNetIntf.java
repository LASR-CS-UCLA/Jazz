/*------------------------------------------------------------------------
 * InetNetIntf.java
 *
 * (c) 2000-2002 Scott Michel and The Aerospace Corporation
 * All Rights Reserved.
 *
 * Licensing of this source code is not yet determined. Copying,
 * publication, or redistribution in any form is strictly prohibited.
 *
 * $Id: FInetNetIntf.java,v 1.1.1.1 2003/01/09 22:51:11 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   jni/example/InetNetIntf.java
 * @author Scott Michel <scottm@cs.ucla.edu>
 * @date   Sun May 26 22:57:39 2002
 * @ingroup jni_impl
 * 
 * @brief  Internet protocol FLAPPS NetIntf class
 */

package Jazz.Overlay.Flapps;

import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.Socket;
import java.net.InetAddress;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;

import java.util.LinkedList;

import org.aero.JFLAPPS.Layer;
import org.aero.JFLAPPS.Service;
import org.aero.JFLAPPS.ForwardToken;
import org.aero.JFLAPPS.app_data_tag;
import org.aero.JFLAPPS.input_feed_tag;
import org.aero.JFLAPPS.output_feed_tag;
import org.aero.JFLAPPS.Inet.InetNetIntf;
import org.aero.JFLAPPS.Inet.InetPeerAddress;
import org.aero.JFLAPPS.Inet.InetPeerAddrFactory;
import org.aero.JFLAPPS.FrameNetIntfFactory;
import org.aero.JFLAPPS.ByteArray_input_feed;
//import org.aero.JFLAPPS.Inet.XApplicationForwTokenFactory;
import org.aero.JFLAPPS.Inet.XApplicationForwToken;
import org.aero.JFLAPPS.MsgLogger;
import org.aero.JFLAPPS.invalid_forw_token;
import org.aero.JFLAPPS.null_service_object;

/// Internet protocol FLAPPS NetIntf class
/**
 * @ingroup jni_impl
 */

public class FInetNetIntf extends InetNetIntf
{
  /// Public default constructor
  public FInetNetIntf(Layer layer, FrameNetIntfFactory factory, long affinity, long fmtstyle)
  {
    super(layer, factory, affinity, fmtstyle);
  }

  /// Restore constructor
  /**
   * This is not used in the FLAPPS demo code. In fact, this method
   * only really exists for the ns-2 simulator, where restoring
   * interfaces in a particular order with the same interface
   * identifier is necessary. Not normally used in practice.
   */
  public FInetNetIntf(Layer layer, FrameNetIntfFactory factory, int intf_id, long affinity, long fmtstyle)
  {
    super(layer, factory, intf_id, affinity, fmtstyle);
  }

  /// Receive application data, demux to appropriate Service object
  public void recv_appdata(XApplicationForwToken token, ByteArray_input_feed byte_feed) {
        System.out.println("In FInetIntf recv_appdata : Start");
	try {
	  // Read the forwarding header, returning the FLAPPS header type
	  int	header_type = token.recv_forw_header(byte_feed);
	  Service service = (Service) token.get_service();

	  if (header_type == ForwardToken.APP_REQUEST) {
        	// Read the request, hand off to the Service object

		DemoAppData  app_data = new DemoAppData();

         	app_data.unserialize(byte_feed);
                System.out.println("In FInetIntf recv_appdata : APP_REQUEST");
		service.recv_request(token, app_data);
          } else if (header_type == ForwardToken.REPLY_HEADER) {
          // Read the reply, hand off to the Service object

              DemoAppData		app_data = new DemoAppData();

	      app_data.unserialize(byte_feed);
              System.out.println("In FInetIntf recv_appdata : APP_REPLY");
	      service.recv_reply(token, app_data);
	  } else if (header_type == ForwardToken.ERROR_HEADER) {

              DemoErrorData	err_data = new DemoErrorData();

	      err_data.unserialize(byte_feed);
              System.out.println("In FInetIntf recv_appdata : APP_ERROR");
	      service.recv_error(token, err_data);
	  }
	}

        catch (null_service_object null_exc) {
          MsgLogger logger = getLogger();
          if (logger != null) {
	    logger.logmsg("Invalid or unknown service name space");
	    System.out.println("Invalid or unknown service name space");
	  }
        }
  }

}
