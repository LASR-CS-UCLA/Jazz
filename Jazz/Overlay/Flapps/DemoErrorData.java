/*------------------------------------------------------------------------
 * DemoErrorData.java
 *
 * (c) 2000-2002 Scott Michel and The Aerospace Corporation
 * All Rights Reserved.
 *
 * Licensing of this source code is not yet determined. Copying,
 * publication, or redistribution in any form is strictly prohibited.
 *
 * $Id: DemoErrorData.java,v 1.1.1.1 2003/01/09 22:51:11 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   jni/example/DemoErrorData.java
 * @author Scott Michel <scottm@cs.ucla.edu>
 * @date   Sun May 26 22:57:39 2002
 * @ingroup jni_impl
 * 
 * @brief  Demo error data
 *
 * This is the error data sent when a forwarding error occurs.
 *
 * @see FLAPPS::ErrorData
 */

package Jazz.Overlay.Flapps;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

import org.aero.JFLAPPS.ErrorData;
import org.aero.JFLAPPS.output_feed_tag;
import org.aero.JFLAPPS.input_feed_tag;
import org.aero.JFLAPPS.forward_exception;
import org.aero.JFLAPPS.ByteArray_input_feed;
import org.aero.JFLAPPS.ByteArray_output_feed;

/**
 * Demo application data
 * @ingroup jni_impl
 */

public class DemoErrorData extends ErrorData
{
  /// Request identifier
  /**
   * The offending request's identifier
   */
  DemoReqId		req_id_;

  /// Default constructor
  public DemoErrorData()
  {
    super(forward_exception.UNKNOWN_REASON);
    req_id_ = null;
  }

  /// Full constructor
  public DemoErrorData(int code, DemoReqId req_id)
  {
    super(code);
    req_id_ = req_id;
  }

  /// Get the request identifier
  public DemoReqId getRequestId()
  {
    return req_id_;
  }

  /// Application data length method
  public long appdata_length()
  {
    //--------------------------------------------------------------------
    // request identifier's length + 1, size of int
    //--------------------------------------------------------------------
    return (req_id_.getByteArray().length + 1) + 4;
  }

  /// Serialize error data to a generic output feed
  /**
   * This method merely casts out_feed to ByteArray_output_feed, the more
   * specific method.
   */
  public void serialize(output_feed_tag out_feed)
  {
    try {
      serialize((ByteArray_output_feed) out_feed);
    }

    catch (ClassCastException exc) {
      System.out.println("DemoAppData.serialize(): output feed is not ByteArray_output_feed");
      System.out.println("");
      System.out.println("-- Internal error: Should not see this exception raised.");
    }
  }

  /// Serialize error data to an InetNetIntf output feed
  public void serialize(ByteArray_output_feed byte_feed)
  {
    try {
      DataOutputStream	data_stream = new DataOutputStream(byte_feed.getOutputStream());
      byte[]		req_id_bytes = req_id_.getByteArray();
      
      data_stream.writeInt(getErrorCode());
      data_stream.writeByte((byte) req_id_bytes.length);
      data_stream.write(req_id_bytes, 0, req_id_bytes.length);
    }

    catch (UnsupportedEncodingException encode_exc) {
      System.out.println("DemoAppData.serialize(): " + encode_exc);
    }

    catch (IOException io_exc) {
      // What shall we actually do with this exception? For now, yap about it.

      System.out.println("DemoAppData.serialize(): " + io_exc);
    }
  }

  /// Unserialize error data from a generic input feed
  public void unserialize(input_feed_tag in_feed)
  {
    try {
      unserialize((ByteArray_input_feed) in_feed);
    }

    catch (ClassCastException exc) {
      System.out.println("DemoAppData.unserialize(): input feed is not ByteArray_input_feed");
      System.out.println("");
      System.out.println("-- Internal error: Should not see this exception raised.");
    }
  }

  /// Unserialize error data from a ByteArray_input_feed
  public void unserialize(ByteArray_input_feed byte_feed)
  {
    ByteArrayInputStream	byte_stream = byte_feed.getRecvStream();
    DataInputStream		data_stream = new DataInputStream(byte_stream);

    try {
      int			err_code = data_stream.readInt();

      setErrorCode(err_code);

      byte			id_len = data_stream.readByte();
      byte[]			req_id_bytes = new byte[id_len];

      data_stream.readFully(req_id_bytes);
      req_id_ = new DemoReqId(req_id_bytes);
    }

    catch (IOException exc) {
      setErrorCode(forward_exception.UNKNOWN_REASON);
    }
  }

  /// Translate reason code to string
  public String reasonString()
  {
    if (getErrorCode() == forward_exception.STATIC_ENTRY)
      return "No such resource on remote peer";
    else
      return forward_exception.reasonString(getErrorCode());
  }
}
