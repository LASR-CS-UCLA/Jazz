/*------------------------------------------------------------------------
 * $Id: Instrumenter.java,v 1.9 2003/01/19 23:53:59 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   Util/Instrument.java
 * @author Scott Michel <scottm@cs.ucla.edu>
 * 
 * @brief  Instrumentation and logging
 */

package Jazz.Util;

import java.net.InetAddress;
import java.net.UnknownHostException;

import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.File;
import java.io.FileFilter;

import java.util.LinkedList;

import org.aero.JFLAPPS.util.IPDotQuad;
import org.aero.JFLAPPS.timeval;

/// Instrumentation logging class
/**
 * This class manages output of instrumentation logging messages,
 * generated internally by FLAPPS (today, but tomorrow, among other
 * classes.)
 *
 * @par
 * The general principle of operation is to call either
 * defaultInstrumenter() or newInstrumenter() to create the internal,
 * globally visible instrumentation object.
 */

public class Instrumenter
{
  /// Default instrumentation logging file prefix
  static public String		DEF_INSTRUMENT_PREFIX = null;


  /// Default instrumentation logging file directory
  static public final String	DEF_INSTRUMENT_DIR = "/tmp";

  /// Globally visible Instrumenter
  public static Instrumenter	instrumenter_ = null;

  /// Logging file output object
  FileOutputStream		log_file_ = null;

  /// Logging file print stream writer
  PrintWriter			log_printer_ = null;

  /// Output log queue
  LinkedList			log_msgs_ = null;

  /// Thread that writes the log queue to the log file
  LogWriter			log_writer_ = null;

  /// Host's name
  String			host_name_ = null;

  //----------------------------------------------------------------------

  static {
    String			user_name = System.getProperty("user.name");

    if (user_name == null)
      user_name = "unknown";

    DEF_INSTRUMENT_PREFIX = "Jazz.instrument-" + user_name + "-";
  }

  //----------------------------------------------------------------------
  /// Log file constructor
  private Instrumenter(String log_file)
    throws FileNotFoundException
  {
    log_file_ = new FileOutputStream(log_file);
    log_printer_ = new PrintWriter(log_file_, true); // flush after println()
    log_msgs_ = new LinkedList();
    log_writer_ = new LogWriter();

    log_writer_.setName("--instrumentation log writing thread--");
    log_writer_.setPriority(Thread.MIN_PRIORITY + 1);

    log_writer_.start();

    InetAddress		local_host_addr;

    try {
      local_host_addr = InetAddress.getLocalHost();
      host_name_ = IPDotQuad.quad_string(local_host_addr.getAddress());
    }

    catch (UnknownHostException exc) {
      host_name_ = "0.0.0.0";
    }

    queueMessage("start", "");
  }

  //----------------------------------------------------------------------
  /// Initialize instrumenter object with default log file
  public static Instrumenter defaultInstrumenter()
    throws FileNotFoundException
  {
    if (instrumenter_ == null) {
      File		logdir = new File(DEF_INSTRUMENT_DIR);
      File[]		logs = logdir.listFiles(new InstrumentFileFilter(DEF_INSTRUMENT_PREFIX));;
      String		logname = null;

      if (logs != null && logs.length != 0) {
	int		max_log = 0;

	for (int i = 0; i < logs.length; ++i) {
	  String	logfn = logs[i].getName();
	  String	last_incr;
	  int		last_dash, dot, incr;

	  last_dash = logfn.lastIndexOf('-');
	  if (last_dash != -1) {
	    dot = logfn.indexOf('.', last_dash);
	    if (dot != -1) {
	      logfn = logfn.substring(last_dash + 1, dot);

	      try {
		incr = Integer.parseInt(logfn);
		if (max_log < incr)
		  max_log = incr + 1;
	      }

	      catch (NumberFormatException exc) { /* ignore it */ }
	    }
	  }
	}

	if (max_log == 0)
	  max_log = 1;

	logname = DEF_INSTRUMENT_DIR + "/" + DEF_INSTRUMENT_PREFIX + Integer.toString(max_log) + ".log";
      }

      if (logname == null)
	logname = DEF_INSTRUMENT_DIR + "/" + DEF_INSTRUMENT_PREFIX + "1.log";

      System.out.println("logname = " + logname);

      instrumenter_ = new Instrumenter(logname);
    }

    return instrumenter_;
  }

  //----------------------------------------------------------------------
  /// Initialize instrumenter object with a specific log file name
  public static Instrumenter newInstrumenter(String log_file)
    throws FileNotFoundException
  {
    if (instrumenter_ == null) {
      if (log_file == null)
	return defaultInstrumenter();

      instrumenter_ = new Instrumenter(log_file);
    }

    return instrumenter_;
  }

  //----------------------------------------------------------------------
  /// Get the instrumenter object
  public static Instrumenter instrumenter()
  {
    return instrumenter_;
  }

  //----------------------------------------------------------------------
  /// Queue an instrumentation message, static context
  public static void message(String type, String msg)
  {
    if (instrumenter_ != null) {
      instrumenter_.queueMessage(type, msg);
    }
  }

  //----------------------------------------------------------------------
  /// Queue an instrumentation message, static context
  public static void message(timeval time, String type, String msg)
  {
    if (instrumenter_ != null) {
      instrumenter_.queueMessage(time, type, msg);
    }
  }

  //----------------------------------------------------------------------
  
  void queueMessage(timeval time, String type, String msg)
  {

    synchronized(log_msgs_) {
      boolean		notify_thread = (log_msgs_.size() == 0);
      log_msgs_.addLast(new LogMessage(time, type, msg));

      if (notify_thread)
	log_msgs_.notify();	// Wakeup the log_writer_ thread
    }
  }

  //----------------------------------------------------------------------
  
  void queueMessage(String type, String msg)
  {

    synchronized(log_msgs_) {
      boolean		notify_thread = (log_msgs_.size() == 0);
      log_msgs_.addLast(new LogMessage(type, msg));

      if (notify_thread)
	log_msgs_.notify();	// Wakeup the log_writer_ thread
    }
  }

  //----------------------------------------------------------------------
  /// The instrumentation log writing thread object
  class LogWriter
    extends Thread
  {
    /// Default constructor
    public LogWriter()
    {
    }

    /// Thread run method
    public void run()
    {
      while (!interrupted()) {
	synchronized(log_msgs_) {
	  // Wait for a message to show up
	  if (log_msgs_.size() == 0) {
	    try {
	      log_msgs_.wait();
	    }

	    catch (InterruptedException irq_exc) { /* ignored */ }
	  }
	}

	// Process the queue:
	while (log_msgs_.size() > 0) {
	  LogMessage	lmsg;

	  synchronized(log_msgs_) {
	    lmsg = (LogMessage) log_msgs_.removeFirst();
	  }

	  log_printer_.println(host_name_ + " " + lmsg.queue_time_ + " [" +
			       lmsg.msg_type_ + "] " + lmsg.msg_);
	}
      }
    }
  }

  //----------------------------------------------------------------------
  class LogMessage
  {
    /// The system time when the message was queued
    public timeval	queue_time_;
    /// The message type
    public String	msg_type_;
    /// The actual message
    public String	msg_;

    /// Constructor
    public LogMessage(String type, String msg)
    {
      queue_time_ = new timeval();
      queue_time_.getTimeOfDay();
      msg_type_ = type;
      msg_ = msg;
    }

    /// Constructor
    public LogMessage(timeval time, String type, String msg)
    {
      queue_time_ = time;
      msg_type_ = type;
      msg_ = msg;
    }
  }
}

//------------------------------------------------------------------------

class InstrumentFileFilter
  implements FileFilter
{
  String		template_;

  public InstrumentFileFilter(String template_name)
  {
    template_ = template_name;
  }

  public boolean accept(File pathname)
  {
    return pathname.getName().startsWith(template_);
  }
}
