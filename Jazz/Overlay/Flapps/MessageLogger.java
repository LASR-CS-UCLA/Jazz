/*------------------------------------------------------------------------
 * MsgLogger.java
 *
 *----------------------------------------------------------------------*/
/**
 * @author Jaideep Dharap <jaideep@cs.ucla.edu>
 * 
 * @brief  Message logger for FLAPPS messages
 */

package Jazz.Overlay.Flapps;

import java.lang.reflect.InvocationTargetException;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import org.aero.JFLAPPS.MsgLogger;
import Jazz.Util.Utilities;
import Jazz.Util.Instrumenter;

/// Swing text pane logger
/**
 * @ingroup jni_impl
 */

public class MessageLogger extends MsgLogger
{
  static final String	eol_ = System.getProperty("line.separator", "\n");

  /// Default constructor
  public MessageLogger()
  {
  }

  /// Log a message to System.out
  public void logmsg(String msg)
  {
     Utilities.debug(msg);
  }

  /// Continued message output from previous logmsg()
  public void continue_line(String msg)
  {
     Utilities.debug(msg);
  }

  /// Instrumenter/annotator spew
  public void annotate(String ev_type, String ev_data)
  {
    Instrumenter.message(ev_type, ev_data);
  }
}
