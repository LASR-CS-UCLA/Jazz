/*------------------------------------------------------------------------
 * Overlay.FlappsInterface
 *
 *----------------------------------------------------------------------*/
/**
 * @file   Overlay/OverlayConnect.java
 * @author Jaideep Dharap <jaideep@cs.ucla.edu>
 * @date   Sun Sep 14 12:37:39 2002
 * 
 * @brief Overlay Connection for Resolvers  
 */

package Jazz.Overlay.Flapps;

import java.io.UnsupportedEncodingException;
import java.io.FileNotFoundException;

import java.util.LinkedList;

//Import FLAPPS classes
import org.aero.JFLAPPS.Layer;
import org.aero.JFLAPPS.Inet.FrameInetLayer;
import org.aero.JFLAPPS.Service;
import org.aero.JFLAPPS.TopoManager;
import org.aero.JFLAPPS.RouteManager;
import org.aero.JFLAPPS.NetIntf;
import org.aero.JFLAPPS.DVRouteProto;
import org.aero.JFLAPPS.RawDVRProtoFactory;
import org.aero.JFLAPPS.AbsRProtoFactory;
import org.aero.JFLAPPS.RawDVExtFmtFactory;
import org.aero.JFLAPPS.already_attached;
import org.aero.JFLAPPS.Inet.StaticTopoCon;
import org.aero.JFLAPPS.Inet.PasvClusterTopoCon;
import org.aero.JFLAPPS.MsgLogger;
import org.aero.JFLAPPS.NSpaceChain;
import org.aero.JFLAPPS.AbsForwardToken;
import org.aero.JFLAPPS.ForwardToken;
import org.aero.JFLAPPS.DefForwDirective;
import org.aero.JFLAPPS.ForwDirective;
import org.aero.JFLAPPS.LeastLoadForwDirective;
import org.aero.JFLAPPS.PropLoadForwDirective;
import org.aero.JFLAPPS.LeastLatencyForwDirective;
import org.aero.JFLAPPS.PropLatencyForwDirective;
import org.aero.JFLAPPS.PropLoadLatencyForwDirective;
import org.aero.JFLAPPS.forward_exception;
import org.aero.JFLAPPS.LFactorProtoCustom;
import org.aero.JFLAPPS.missing_forw_behavior;
import org.aero.JFLAPPS.timeval;

import Jazz.LocalArea.MessageHandler;
import Jazz.Util.Utilities;
import Jazz.Util.Instrumenter;

/// FlappsInterface 

public class FlappsInterface extends FrameInetLayer
{
  /// Terminate flag
  boolean		terminate_;
  /// Message logging object
  MessageLogger		logger_;
  /// The service object
  FService		fService;
  /// Peer network/Topology construction manager
  TopoManager		topo_mgr_;
  /// Point-to-point topology construction protocol
  StaticTopoCon		static_topo_;
  /// Passive cluster topology construction
  PasvClusterTopoCon		pasvcluster_topo_;

  /// Network interface factory
  FInetNetIntfFactory	intf_factory_;
  /// Routing protocol manager
  RouteManager		rt_mgr_;
  /// The distance-vector routing protocol
  RawDVRProtoFactory	dv_proto_;
  /// The raw binary distance-vector external formatter
  RawDVExtFmtFactory	dv_rawext_;

  // Jazz Resolver using this FLapps class
  Jazz.LocalArea.MessageHandler jazzHandler;

  // Forwarding behaviours
  public final int	USE_DEFAULT_DIRECTIVE = 0;
  public final int	USE_LEAST_LOAD = 1;
  public final int	USE_PROP_LOAD = 2;
  public final int	USE_LEAST_LATENCY = 3;
  public final int	USE_PROP_LATENCY = 4;
  public final int	USE_PROP_LOADLAT = 5;

  static final String	directive_names[] = {
    "DefForwDirective",			// 0
    "LeastLoadForwDirective",		// 1
    "PropLoadForwDirective",		// 2
    "LeastLatencyForwDirective",	// 3
    "PropLatencyForwDirective",		// 4
    "PropLoadLatencyForwDirective"	// 5
  };

  /// Currently selected forwarding and reforwarding directive
  int			selected_directive = 0;

  /// Queries waiting to be propagated
  LinkedList		prop_queries_ = null;

  /// Propagated queries worker thread
  PropQueryWorker	prop_q_worker_ = null;

  /// The constructor
  public FlappsInterface(Jazz.LocalArea.MessageHandler msgHandler)
    throws already_attached, UnsupportedEncodingException
  {
    // We're a subclass of Layer, which'll pull in the FLAPPS shared
    // libraries, but it's considered good form to call our super's ctor:

    super();

    // We're running, not terminated
    terminate_ = false;

    // Create a message logging object

    logger_ = new MessageLogger();

    // Create the demo's service object, that sits atop the Layer

    jazzHandler = msgHandler;
    fService = new FService(this,jazzHandler);
    fService.logger(logger_);

    // Initialize the instrumenter object

    if (Instrumenter.instrumenter() == null) {
      String		instrument_file = Utilities.getProperty("InstrumentLog");

      try {
	Instrumenter.newInstrumenter(instrument_file);
      }

      catch (FileNotFoundException fnf_exc) {
	System.out.println("Could not open instrumentation file");
	System.out.println(fnf_exc);
	System.exit(1);
      }
    }

    // Acquire the layer's topology construction manager, set
    // debugging verbosity

    topo_mgr_ = (TopoManager) topology_mgr();
    topo_mgr_.logger(logger_);

    // Acquire the layer's routing protocol manager

    rt_mgr_ = (RouteManager) route_mgr();
    rt_mgr_.logger(logger_);


    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Layer method that instantiates the distance-vector routing protocol
    // using raw external format:
    //
    // NOTE: You need at LEAST one routing protocol (and it just to happens
    // that distance-vector is the only one right now!)
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    useDistanceVectorRawFormat(logger_, 2);

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Layer method that instantiates the alias (renaming) routing
    // customization and forwarding behavior, using raw external
    // format:
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    useAliasCustomizationRawFormat(logger_, 0);

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Layer method that instantiates the load factor customization and
    // forwarding behavior, using raw external format:
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    useLoadFactorCustomizationRawFormat(logger_, 0);

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Layer method that instantiates the path latency customization and
    // forwarding behavior, using raw external format:
    //
    // NOTE: Path latency is actually two pieces, a routing protocol
    // that does measurements and the routing customization/forwarding
    // behavior. Thus, it's possible to see what the routing protocol
    // is exchanging between peers by setting the first debugging
    // flags. The second debugging flags control the forwarding
    // behavior's output.
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    usePathLatencyCustomizationRawFormat(logger_, 0, 0);

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Layer method that instantiates the load x latency pseudo routing
    // protocol
    //
    // NOTE: Load x latency is a pseudo routing protocol that listens for
    // changes to both load factor and path latency routing protocols. There
    // is no external formatter. This routing protocol is relatively light
    // weight.
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    useLoadLatency(logger_, 0,0);

    intf_factory_ = new FInetNetIntfFactory();
    intf_factory_.setLogger(logger_);
    String topoConProtocol = Utilities.getProperty("OverlayTopoConProtocol");
    if(topoConProtocol.equalsIgnoreCase("StaticTopoCon"))  
	enableStaticTopo();
    if(topoConProtocol.equalsIgnoreCase("PasvClusteringTopoCon"))  
	enablePassiveClustering();
    int forwDirectiveType = Utilities.getIntProperty("ForwardingDirective",0);
    setForwardingDirective(forwDirectiveType);

    // Start the query propagation worker thread:

    prop_queries_ = new LinkedList();
    prop_q_worker_ = new PropQueryWorker();

    prop_q_worker_.setName("PropagateQuery worker thread");
    prop_q_worker_.start();
  }

  /// Finalize method
  /**
   * Disassociate all of the member variables, attempt to run garbage
   * collection, see what bugs (if any) show up.
   */
  protected void finalize()
  {
    logger_ = null;
    fService = null;
    topo_mgr_ = null;
    static_topo_ = null;
    intf_factory_ = null;
    rt_mgr_ = null;
    dv_proto_ = null;
    dv_rawext_ = null;

    Runtime		theRT = Runtime.getRuntime();

    //theRT.gc();
    //theRT.runFinalization();
  }

  /// Set the termination flag
  public void setTerminate(boolean val)
  {
    synchronized(this) {
      terminate_ = val;
      notify();
    }
  }

  /// Get the service object
  /**
   * @todo
   * Might want to rethink how this is done. Would rather like to
   * enumerate all services registered with the current Layer object, but
   * right now this is only one service.
   */

  public FService getFService()
  {
    return fService;
  }

  /// Get the topology construction manager object
  public TopoManager getTopoManager()
  {
    return topo_mgr_;
  }

  /// Get the route manager
  public RouteManager getRouteManager()
  {
    return rt_mgr_;
  }

  /// Get the MessageLogger object
  public MessageLogger getLogger()
  {
    return logger_;
  }

  /* Get the static topology construction protocol object
     JAI - commented out to match with superclass
  public org.aero.JFLAPPS.Inet.StaticTopoCon getStaticTopoCon()
  {
    return static_topo_;
  }
  */

  /// Get the FInetNetIntfFactory object
  public FInetNetIntfFactory getFInetNetIntfFactory()
  {
    return intf_factory_;
  }

  /// Get the D-V protocol factory object
  //public RawDVRProtoFactory getDVProtoFactory()
  public AbsRProtoFactory getDVProtoFactory()
  {
    return dv_proto_;
  }

  public void propogateResource(String resourceName){
    NSpaceChain decompName = null;

    try {
      decompName = fService.decompose(resourceName);
      fService.addResource(decompName);
    }

    catch(Exception e){
	Utilities.error("FlappsInterface exception : " + e);
    }

    finally {
      if (decompName != null)
	decompName.delete();
    }
  }

  /// "Add Static Route" action method
  public void actionStaticRoute(String route)
  {
    NSpaceChain	decomp_name;

    decomp_name = fService.decompose(route);
    insert_static(fService, decomp_name, Service.default_context); 
    // Put an initial load factor in for this name
    LFactorProtoCustom.add_load_factor(this, fService, decomp_name, Service.default_context, 0.0);
    decomp_name.delete();
  }

  public void connectPeer(String desthost, int destport) {
     try {
	  static_topo_.connectPeer(desthost,destport);
     }
     catch(Exception e){
	   Utilities.error("FlappsInterface.connectPeer exception : " + e);
     }
  }
  
  // Send request
  public void propogateQuery(String request, byte[] msg)
  {
    prop_queries_.addLast(new PropQueryRequest(request, msg));
    if (prop_queries_.size() == 1) {
      synchronized(prop_queries_) {
	prop_queries_.notify();		// Kick the thread
      }
    }
  }

  /// Return forwading directive object specified by selected_directive
  public ForwDirective getForwardingDirective()
  {
    ForwDirective	directive = null;

    switch (selected_directive) {
    case USE_DEFAULT_DIRECTIVE:
      directive = new DefForwDirective();
      break;
    case USE_LEAST_LOAD:
      directive = new LeastLoadForwDirective(Service.default_context);
      break;

    case USE_PROP_LOAD:
      directive = new PropLoadForwDirective(Service.default_context);
      break;

    case USE_LEAST_LATENCY:
      directive = new LeastLatencyForwDirective(Service.default_context);
      break;

    case USE_PROP_LATENCY:
      directive = new PropLatencyForwDirective(Service.default_context);
      break;

    case USE_PROP_LOADLAT:
      directive = new PropLoadLatencyForwDirective(Service.default_context);
      break;
    }

    return directive;
  }

  public void setForwardingDirective(int type)
  {
	selected_directive = type;
  }

  /// Return pretty printed name of forwarding directive
  public String getForwardingDirectiveName()
  {
    if (selected_directive >= USE_DEFAULT_DIRECTIVE && selected_directive <= USE_PROP_LOADLAT)
      return directive_names[selected_directive];
    else
      return "--unknown--";
  }

  //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
  // Passive cluster topology construction
  //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
  private void enablePassiveClustering()
  { 
    Utilities.debug("Enablng Passive Clustering Topology Construction");
    try {
	pasvcluster_topo_ = enablePassiveClusterTopoCon("__jazz__", PasvClusterTopoCon.DEF_TOPO_GROUP, logger_, intf_factory_,fService);
    }
    catch (Exception exc) {
	System.out.println("-- Got java.io.IOException initializing JPasvClusterTopoCon");
	System.out.println(exc);
	System.exit(1);
    }

      // Set "ordinary only", if requested
    boolean bvalue = Utilities.getBooleanProperty("ClusterHead");
    if (bvalue != false)
      pasvcluster_topo_.ordinaryOnly(bvalue);

      // Set "power level", if requested

    Double		dvalue;
    dvalue = Utilities.getDoubleProperty("MCastTTL");
    if (dvalue != null)
	pasvcluster_topo_.setPowerLevel(dvalue.doubleValue());
    pasvcluster_topo_.setDebugConnection(Utilities.debug);
 }
  
 //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 // Static topology construction
 //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 private void enableStaticTopo()
 { 
    Utilities.debug("Enablng Static Topology Construction");
    try { 
	static_topo_ = enableStaticTopoCon("__jazz__",logger_,intf_factory_,fService);
	static_topo_.setDebugFlag(true);
     }
     catch (Exception exc) {
	System.out.println("-- Got java.io.IOException initializing JPasvClusterTopoCon");
	System.out.println(exc);
	System.exit(1);
     }
     Utilities.debug("\n Instantiated Static Topology Construction");
   // initialize localized overlay from properties file
     int connections = Utilities.getIntProperty("StaticConnections",0);
     for(int i=0;i<connections;i++){
	 String nodeNumber= new String("Node" + new Integer(i+1).toString());
	 String hostname = Utilities.getProperty(nodeNumber);
	 int defaultPort = Utilities.getIntProperty("StaticTopoPort",10542);
	 connectPeer(hostname,defaultPort);
     }
  }

  //----------------------------------------------------------------------

  class PropQueryRequest
  {
    public String	req_;
    public byte[]	msg_;

    public PropQueryRequest(String request, byte[] msg)
    {
      req_ = request;
      msg_ = msg;
    }
  }

  //----------------------------------------------------------------------

  class PropQueryWorker
    extends Thread
  {
    public PropQueryWorker()
    {
    }

    public void run()
    {
      while (!interrupted()) {
	if (prop_queries_.size() == 0) {
	  synchronized(prop_queries_) {
	    try {
	      prop_queries_.wait();
	    }

	    catch (InterruptedException irq) { /* ignored */ }
	  }
	}

	while (prop_queries_.size() > 0) {
	  String	request;
	  byte[]	msg;

	  synchronized(prop_queries_) {
	    PropQueryRequest	pq_req;

	    pq_req = (PropQueryRequest) prop_queries_.removeFirst();

	    request = pq_req.req_;
	    msg = pq_req.msg_;
	  }

	  NSpaceChain		decomp_name = null;
	  AbsForwardToken	forw_token = null;
	  DemoAppData		message = new DemoAppData(msg);
	  ForwDirective		directive = getForwardingDirective();
	  String		directive_name = getForwardingDirectiveName();
	  String		req_id_str = message.getRequestId().toString();

	  //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	  // This is where the application sends a request. First, the resource
	  // name is decomposed. Then, a forwarding token is generated via the
	  // Service's get_forwardtoken() method. The token's send_appdata() method
	  // actually figures out which interfaces over which the request gets sent
	  // and calls the interface's send_appdata() method on our behalf.
	  //
	  // Should probably make sure that the token isn't null, but it should
	  // be sufficient to catch the exception that'll get raised instead.
	  //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	  try {
	    decomp_name = fService.decompose(request);

	    //++DEBUG++
	    // System.out.println("forwarding using decomposed name " + decomp_name);
	    // fService.dump();
	    //++DEBUG++

	    timeval	svc_prop_start, svc_prop_end;
	    timeval	svc_app_start, svc_app_end;

	    svc_prop_start = new timeval();
	    svc_prop_end = new timeval();
	    svc_app_start = new timeval();
	    svc_app_end = new timeval();

	    svc_prop_start.getTimeOfDay();
	    forw_token = fService.get_forwardtoken(decomp_name, Service.default_context, directive);
	    svc_prop_end.getTimeOfDay();

	    svc_app_start.getTimeOfDay();
	    forw_token.send_appdata(fService, message, ForwardToken.APP_REQUEST);
	    svc_app_end.getTimeOfDay();

	    Instrumenter.message(svc_prop_start, "service", "propogate_query|get_forwardtoken|call|" + directive_name + "|" + req_id_str + "|" + decomp_name.toString());
	    Instrumenter.message(svc_prop_end, "service", "propogate_query|get_forwardtoken|return|" + directive_name + "|" + req_id_str + "|" + decomp_name.toString());
	    Instrumenter.message(svc_app_start, "service", "propogate_query|send_appdata|call|" + directive_name + "|" + req_id_str + "|" + decomp_name.toString());
	    Instrumenter.message(svc_app_end, "service", "propogate_query|send_appdata|return|" + directive_name + "|" + req_id_str + "|" + decomp_name.toString());
	  }

	  catch (forward_exception forw_exc) {
	    System.out.println("Cannot send request coz " + forw_exc.toString());
	  }

	  catch (missing_forw_behavior behav_exc) {
	    System.out.println("Cannot send request coz " + behav_exc.toString());
	  }

	  catch (Throwable java_exc) {
	    System.out.println("Cannot send request coz " + java_exc.toString());
	  }

	  finally {
	    if (forw_token != null)
	      forw_token.delete();

	    if (decomp_name != null)
	      decomp_name.delete();
	  }
	}
      }
    }
  }
}
