/*------------------------------------------------------------------------
 * $Id: FInetNetIntf.java,v 1.12 2003/01/22 04:45:50 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   Overlay/Flapps/FInetNetIntf.java
 * @author Jaideep Dharap <jaideep@cs.ucla.edu>
 * 
 * @brief  Jazz/FLAPPS specialization of JFLAPPS InetNetIntf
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
import org.aero.JFLAPPS.PeerAddress;
import org.aero.JFLAPPS.app_data_tag;
import org.aero.JFLAPPS.FrameNetIntfFactory;
import org.aero.JFLAPPS.ByteArray_input_feed;
import org.aero.JFLAPPS.MsgLogger;
import org.aero.JFLAPPS.invalid_forw_token;
import org.aero.JFLAPPS.null_service_object;

import org.aero.JFLAPPS.Inet.InetNetIntf;
import org.aero.JFLAPPS.Inet.XApplicationForwToken;

import org.aero.JFLAPPS.util.IPDotQuad;
import org.aero.JFLAPPS.timeval;

import Jazz.Util.Instrumenter;

/// Jazz specialization of JFLAPPS InetNetIntf

public class FInetNetIntf
  extends InetNetIntf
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

  /// Instrument when a routing update started
  public void start_send_update()
  {
    Instrumenter.message("intf_route", "start_update");
    super.start_send_update();
  }

  /// Instrument when a routing update was sent
  public synchronized void send_routechunk(byte[] chunk)
  {
    super.send_routechunk(chunk);
    Instrumenter.message("intf_route", "sent|" + chunk.length + "|" + getDestHostDotQuad() +
    			 "/" + Integer.toString(getRoutePort()));
  }

  /// Instrument when a routing update was received
  public synchronized void recv_routechunk(PeerAddress addr, byte[] chunk)
  {
    timeval	ev_start, ev_done;

    ev_start = new timeval();
    ev_done = new timeval();

    ev_start.getTimeOfDay();
    super.recv_routechunk(addr, chunk);
    ev_done.getTimeOfDay();

    String	desthost = getDestHostDotQuad() + "/" + Integer.toString(getRoutePort());
    Instrumenter.message(ev_start, "intf_route", "recv|call|" + chunk.length + "|" + desthost);
    Instrumenter.message(ev_done, "intf_route", "recv|return|" + chunk.length + "|" + desthost);
  }

  /// Instrument when application data was sent
  public synchronized void send_appdata(Service service, ForwardToken out_token, app_data_tag app_data, int hdr_type)
  {
    timeval	ev_start, ev_done;

    ev_start = new timeval();
    ev_done = new timeval();

    ev_start.getTimeOfDay();
    super.send_appdata(service, out_token, app_data, hdr_type);
    ev_done.getTimeOfDay();

    String	req_id_str = ((DemoAppData) app_data).getRequestId().toString();
    String	desthost = getDestHostDotQuad() + "/" + Integer.toString(getForwPort());
    Instrumenter.message(ev_start, "intf_appdata", "send|call|" + req_id_str + "|" + desthost);
    Instrumenter.message(ev_done, "intf_appdata", "send|return|" + req_id_str + "|" + desthost);
  }

  /// Receive application data, demux to appropriate Service object
  public void recv_appdata(XApplicationForwToken token, ByteArray_input_feed byte_feed)
  {
    Instrumenter.message("intf_appdata", "recv_appdata");

    try {
      // Read the forwarding header, returning the FLAPPS header type
      int	header_type = token.recv_forw_header(byte_feed);
      Service	service = (Service) token.get_service();

      if (header_type == ForwardToken.APP_REQUEST) {
	// Read the request, hand off to the Service object

	DemoAppData  app_data = new DemoAppData();

	app_data.unserialize(byte_feed);
	Instrumenter.message("intf_appdata", "recv_request|" + app_data.getRequestId().toString() + "|" + token.name_chain());
	service.recv_request(token, app_data);
      } else if (header_type == ForwardToken.REPLY_HEADER) {
	// Read the reply, hand off to the Service object
	// System.out.println("In FInetIntf recv_appdata : APP_REPLY");

	DemoAppData		app_data = new DemoAppData();

	app_data.unserialize(byte_feed);
	Instrumenter.message("intf_appdata", "recv_reply|" + app_data.getRequestId().toString() + "|" + token.name_chain());
	service.recv_reply(token, app_data);
      } else if (header_type == ForwardToken.ERROR_HEADER) {
	// System.out.println("In FInetIntf recv_appdata : APP_ERROR");

	DemoErrorData	err_data = new DemoErrorData();

	err_data.unserialize(byte_feed);
	Instrumenter.message("intf_appdata", "recv_error|" + err_data.getRequestId().toString() + "|" + token.name_chain());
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
