/*------------------------------------------------------------------------
 * DemoProperties.java
 *
 * (c) 2000-2002 Scott Michel and The Aerospace Corporation
 * All Rights Reserved.
 *
 * Licensing of this source code is not yet determined. Copying,
 * publication, or redistribution in any form is strictly prohibited.
 *
 * $Id: DemoProperties.java,v 1.2 2003/01/10 05:34:53 scottm Exp $
 *----------------------------------------------------------------------*/
/**
 * @file   jni/example/DemoProperties.java
 * @author Scott Michel <scottm@cs.ucla.edu>
 * @date   Sun May 26 22:57:39 2002
 * @ingroup jni_impl
 * 
 * @brief  Demo application's properties class
 */

package Jazz.Overlay.Flapps;

import java.lang.Integer;
import java.lang.NumberFormatException;

import java.util.Properties;

import java.io.IOException;
import java.io.InputStream;

/**
 * Demo application properties object
 * @ingroup jni_impl
 */

public class DemoProperties
{
  /// The default properties for the demo
  static Properties		def_props_;
  /// The non-default properties
  static Properties		props_;

  /// Demo object's boolean GUI flag
  public static final String	DEMO_GUI_FLAG = "Demo.gui";
  /// Demo object's total runtime property (integer seconds)
  public static final String	DEMO_TOTAL_RUNTIME = "Demo.total_runtime";
  /// Demo object's listen-only flag (boolean)
  /**
   * This sets the Layer object's listen-only flag, which puts all created peer
   * network interfaces into a listen-only mode. Thus, the interfaces will only
   * receive routing updates but never send any.
   */
  public static final String	DEMO_LISTEN_ONLY = "Demo.listenOnly";
  /// The instrumenter's log file
  public static final String	DEMO_INSTRUMENT_LOG = "Demo.instrumentLog";
  /// Service debug flags property name
  public static final String	SERVICE_DEBUG = "DemoService.debug";
  /// Topology construction manager's debug flags property name
  public static final String	TOPOMGR_DEBUG = "TopoManager.debug";
  /// Enable StaticTopoCon as topology construction protocol (boolean)
  public static final String	ENABLE_STATIC_TOPOCON = "TopoManager.enableStatic";
  /// Enable BeepTopoCon as topology construction protocol (boolean)
  public static final String	ENABLE_BEEP_TOPOCON = "TopoManager.enableBEEP";
  /// Enable passive clustering as topology construction protocol (boolean)
  public static final String	ENABLE_PASVCLUSTER_TOPOCON = "TopoManager.enablePasvCluster";
  /// Routing protocol manager's debug flags property name
  public static final String	RTMGR_DEBUG = "RouteManager.debug";
  /// Distance-vector protocol's default debug flags property name
  public static final String	DVPROTO_DEF_DEBUG = "DVProto.defaultDebug";
  /// InetNetIntf's default debugging flags
  public static final String	INETNETINTF_DEF_DEBUG = "InetNetIntf.defaultDebug";
  /// StaticTopoCon's default control port number
  public static final String	STATIC_TOPOCON_PORT = "StaticTopoCon.port";
  /// StaticTopoCon interface name list
  public static final String	STATIC_TOPOCON_INTERFACES = "StaticTopoCon.interfaces";
  /// StaticTopoCon interface prefix
  public static final String	STATIC_TOPOCON_INTF = "StaticTopoCon.interface";
  /// StaticTopoCon debug flag (boolean)
  public static final String	STATIC_TOPOCON_DEBUG = "StaticTopoCon.debug";
  /// BeepTopoCon peer configuration file
  public static final String	BEEP_PEER_CONFIG = "BeepTopoCon.peerConfig";
  /// BeepNetIntf's default debugging flags
  public static final String	BEEPNETINTF_DEF_DEBUG = "BeepNetIntf.defaultDebug";
  /// DemoService's resource name list property
  public static final String	DEMOSERVICE_RESOURCES = "DemoService.resources";
  /// DemoService's resource spec prefix
  public static final String	DEMOSERVICE_RES = "DemoService.resource";
  /// DemoService's static route name list property
  public static final String	DEMOSERVICE_STATIC_ROUTES = "DemoService.static_routes";
  /// DemoService's static route spec prefix
  public static final String	DEMOSERVICE_STATIC_ROUTE = "DemoService.static_route";
  /// DemoService's alias list property
  public static final String	DEMOSERVICE_ALIASES = "DemoService.aliases";
  /// DemoService's alias spec prefix
  public static final String	DEMOSERVICE_ALIAS = "DemoService.alias";
  /// The Alias forwarding behavior's default debug flags
  public static final String	ALIASFORW_DEBUG = "Alias.defaultDebug";
  /// DemoService's load factor list property
  public static final String	DEMOSERVICE_LOAD_FACTORS = "DemoService.load_factors";
  /// DemoService's load factor spec prefix
  public static final String	DEMOSERVICE_LOAD_FACTOR = "DemoService.load_factor";
  /// The load factor forwarding behavior's default debug flags
  public static final String	LFACTORFORW_DEBUG = "LoadFactor.defaultDebug";
  /// DemoService's reforwarder list property
  public static final String	DEMOSERVICE_REFORWARDERS = "DemoService.reforwarders";
  /// The reforwarder spec prefix
  public static final String	DEMOSERVICE_REFORWARD = "DemoService.reforward";
  /// The reforwarder default debug flags
  public static final String	REFORWARD_DEBUG = "Reforward.defaultDebug";
  /// Path latency routing protocol's default debug flags
  public static final String	PATHLATENCY_DEF_DEBUG = "PathLatencyProto.defaultDebug";
  /// Path latency forwarding behavior's default debug flags
  public static final String	PATHLATENCY_FORW_DEF_DEBUG = "PathLatencyForw.defaultDebug";
  /// Load latency routing protocol's default debug flags
  public static final String	LOADLATENCY_DEF_DEBUG = "LoadLatencyProto.defaultDebug";
  /// Load latency forwarding behavior's default debug flags
  public static final String	LOADLATENCY_FORW_DEF_DEBUG = "LoadLatencyForw.defaultDebug";
  /// Turn a passive clustering peer into an "ordinary only" participant (boolean)
  public static final String	PASVCLUSTER_ORDINARY_ONLY = "PasvCluster.ordinaryOnly";
  /// Cluster protocol's power level [mcast TTL scope] (double)
  public static final String	PASVCLUSTER_POWER_LEVEL = "PasvCluster.powerLevel";
  /// Show passive clustering's control messages (boolean)
  public static final String	PASVCLUSTER_DEBUG_CONTROL = "PasvCluster.debugControl";
  /// Show passive clustering's control message contents (ADUs) (boolean)
  public static final String	PASVCLUSTER_DEBUG_ADU = "PasvCluster.debugADU";
  /// Show passive clustering's ignored messages (boolean)
  public static final String	PASVCLUSTER_DEBUG_IGNORED = "PasvCluster.debugIgnored";
  /// Show passive clustering's connection establishment (boolean)
  public static final String	PASVCLUSTER_DEBUG_CONNECTION = "PasvCluster.debugConnection";
  /// The C++ passive clustering's debug flag
  public static final String	PASVCLUSTER_DEBUG_FLAG = "PasvCluster.debugFlag";

  /// Static version of Properties.load()
  public static void load(InputStream stream)
    throws IOException
  {
    props_.load(stream);
  }

  /// Get a string-valued property
  public static String getStringProperty(String prop_name)
  {
    return props_.getProperty(prop_name);
  }

  /// Get an integer-valued property
  public static int getIntegerProperty(String prop_name)
  {
    Integer	retval = new Integer(-1);
    String	prop_val;

    prop_val = props_.getProperty(prop_name);
    if (prop_val != null) {
      try {
	retval = Integer.decode(prop_val);
      }

      catch (NumberFormatException exc) { /* ignored */ }
    }

    return retval.intValue();
  }

  /// Get an integer-valued option property
  /**
   * @note
   *
   * This method differs from getIntegerProperty() in that it will return 0
   * instead of -1 if the property doesn't exist.
   */
  public static int getIntegerOption(String prop_name)
  {
    Integer	retval = new Integer(0);
    String	prop_val;

    prop_val = props_.getProperty(prop_name);
    if (prop_val != null) {
      try {
	retval = Integer.decode(prop_val);
      }

      catch (NumberFormatException exc) { /* ignored */ }
    }

    return retval.intValue();
  }

  /// Get a long-valued property
  public static long getLongProperty(String prop_name)
  {
    Long	retval = new Long(-1);
    String	prop_val;

    prop_val = props_.getProperty(prop_name);
    if (prop_val != null) {
      try {
	retval = Long.decode(prop_val);
      }

      catch (NumberFormatException exc) { /* ignored */ }
    }

    return retval.longValue();
  }

  /// Get a long-valued option
  /**
   * @note
   *
   * This method differs from getLongProperty() in that it will return 0
   * instead of -1 if the property doesn't exist.
   */
  public static long getLongOption(String prop_name)
  {
    Long	retval = new Long(0);
    String	prop_val;

    prop_val = props_.getProperty(prop_name);
    if (prop_val != null) {
      try {
	retval = Long.decode(prop_val);
      }

      catch (NumberFormatException exc) { /* ignored */ }
    }

    return retval.longValue();
  }

  /// Get a boolean property
  /**
   * @return null if property doesn't exist or has an unrecognized
   * value, otherwise true or false depending on property's value.
   *
   * Extracts a boolean property, where true is indicated by the
   * strings "y", "yes", "1", "true" (case insensitive), false by "n",
   * "no", "0", "false".
   */
  public static Boolean getBooleanProperty(String prop_name)
  {
    String	prop_val;

    prop_val = props_.getProperty(prop_name);
    if (prop_val != null) {
      if (prop_val.equalsIgnoreCase("y")
	  || prop_val.equalsIgnoreCase("yes")
	  || prop_val.equalsIgnoreCase("true")
	  || prop_val.equalsIgnoreCase("1"))
	return Boolean.TRUE;
      else if (prop_val.equalsIgnoreCase("n")
	       || prop_val.equalsIgnoreCase("no")
	       || prop_val.equalsIgnoreCase("false")
	       || prop_val.equalsIgnoreCase("0"))
	return Boolean.FALSE;
      else
	return null;
    } else
      return null;
  }

  /// Get a double value property
  /**
   * @return null if property doesn't exist or has an unrecognized value,
   * otherwise Double object.
   */

  public static Double getDoubleProperty(String prop_name)
  {
    Double	retval = null;
    String	prop_val;

    prop_val = props_.getProperty(prop_name);
    if (prop_val != null) {
      try {
	retval = new Double(prop_val);
      }

      catch (NumberFormatException exc) {
	retval = null;
      }
    }

    return retval;
  }

  /// Static initializer
  /**
   * Initializes default properties
   */
  static {
    String			def_prop_strings[] =
    {
      DVPROTO_DEF_DEBUG, 	"0x2",
      STATIC_TOPOCON_PORT,	"10542",
    };

    int				i;

    def_props_ = new Properties();

    for (i = 0; i < def_prop_strings.length; i += 2) {
      def_props_.setProperty(def_prop_strings[i], def_prop_strings[i+1]);
    }

    props_ = new Properties(def_props_);
  }
}
