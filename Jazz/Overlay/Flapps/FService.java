/*------------------------------------------------------------------------
 * FService.java
 *----------------------------------------------------------------------*/

package Jazz.Overlay.Flapps;

import java.lang.Comparable;

import java.util.StringTokenizer;
import java.util.TreeMap;
import java.util.LinkedList;
import java.util.Iterator;
import java.util.Set;

import org.aero.JFLAPPS.Layer;
import org.aero.JFLAPPS.Service;
import org.aero.JFLAPPS.MsgLogger;
import org.aero.JFLAPPS.AbsNSpaceChain;
import org.aero.JFLAPPS.NSpaceChain;
import org.aero.JFLAPPS.AbsNSpaceElem;
import org.aero.JFLAPPS.NSpaceElem;
import org.aero.JFLAPPS.DefForwDirective;
import org.aero.JFLAPPS.StringComponent;
import org.aero.JFLAPPS.input_feed_tag;
import org.aero.JFLAPPS.BaseOutput_feed_tag;
import org.aero.JFLAPPS.BaseInput_feed_tag;
import org.aero.JFLAPPS.oframestream;
import org.aero.JFLAPPS.framebuf_counter_mark;
import org.aero.JFLAPPS.iframestream;
import org.aero.JFLAPPS.name_representation;
import org.aero.JFLAPPS.AbsForwardToken;
import org.aero.JFLAPPS.ForwardToken;
import org.aero.JFLAPPS.Inet.XApplicationForwToken;
import org.aero.JFLAPPS.app_data_tag;
import org.aero.JFLAPPS.ErrorData;
import org.aero.JFLAPPS.forward_exception;
import org.aero.JFLAPPS.missing_forw_behavior;
import org.aero.JFLAPPS.null_service_object;
import org.aero.JFLAPPS.null_appdata_object;
import org.aero.JFLAPPS.LFactorProtoCustom;
import org.aero.JFLAPPS.ForwDirective;
import org.aero.JFLAPPS.timeval;

import Jazz.LocalArea.MessageHandler;

import Jazz.Util.Instrumenter;

/// FService object
/**
 * @ingroup jni_impl
 */

public class FService extends Service
{
  /// The service's namespace
  public static final String NAMESPACE = "__demo__";
  /// The default string delimeter character
  String	tok_delimeter_;
  /// The default wildcard string
  String	tok_wildcard_;
  /// The resource collection
  TreeMap	resources_;
  /// Outstanding request queue
  TreeMap	requests_;

  // Jazz Handler
  Jazz.LocalArea.MessageHandler jazzHandler;

  /// Load factor decay thread
  LFactorThread		lfactor_;

  /// Constructor
  /**
   * The constructor initializes the default delimeter, used for
   * tokenizing names via StringTokenizer, to ".", and the default
   * wildcard to "*".
   */
  public FService(Layer layer)
  {
    super(layer, NAMESPACE);

    // Set the default delimeter and wildcard
    tok_delimeter_ = ".";
    tok_wildcard_ = "*";

    // Create empty resource map
    resources_ = new TreeMap();
    // Create empty request queue
    requests_ = new TreeMap();

    // Create the decay thread
    lfactor_ = new LFactorThread();
    lfactor_.start();
  }

  public FService(Layer layer,Jazz.LocalArea.MessageHandler msgHandler)
  {
    this(layer);
    jazzHandler = msgHandler;
  }

  /// Add resources from DemoProperties
  public boolean addResources()
  {
    boolean		retval = true;
    String		resources = DemoProperties.getStringProperty(DemoProperties.DEMOSERVICE_RESOURCES);

    // No interfaces to build? Ok...
    if (resources == null) {
      // System.out.println("no " + DemoProperties.DEMOSERVICE_RESOURCES + " property.");
      return retval;
    }

    StringTokenizer	res_names = new StringTokenizer(resources);

    // Property name but no name list? Ok...
    if (res_names.countTokens() == 0) {
	System.out.println("Empty " + DemoProperties.DEMOSERVICE_RESOURCES + " name list.");
      return retval;
    }

    while (res_names.hasMoreTokens()) {
      String		res_prop = DemoProperties.DEMOSERVICE_RES + "." + res_names.nextToken();
      String		res_name = DemoProperties.getStringProperty(res_prop);

      // System.out.println("res_name = " + res_name);

      if (res_name != null) {
	try {
	  addResource(decompose(res_name));
	}
	catch (no_wildcard exc) {
	  String	msg =  "Wildcards not permitted in resource names";
	  System.out.println(msg);
	}
      } 

    }
    return retval;
  }

  /// Add static routes from DemoProperties
  public boolean addStaticRoutes()
  {
    boolean		retval = true;
    String		routes = DemoProperties.getStringProperty(DemoProperties.DEMOSERVICE_STATIC_ROUTES);

    // No interfaces to build? Ok...
    if (routes == null) {
      // System.out.println("no " + DemoProperties.DEMOSERVICE_STATIC_ROUTES + " property.");
      return retval;
    }

    StringTokenizer	route_names = new StringTokenizer(routes);

    // Property name but no names? Ok...
    if (route_names.countTokens() == 0){
	System.out.println("Empty " + DemoProperties.DEMOSERVICE_STATIC_ROUTES + " property.");
      return retval;
    }

    while (route_names.hasMoreTokens()) {
      String		route_prop = DemoProperties.DEMOSERVICE_STATIC_ROUTE + "." + route_names.nextToken();
      String		route_name = DemoProperties.getStringProperty(route_prop);

      // System.out.println("route_name = " + route_name);

      if (route_name != null) {
	Layer		layer = (Layer) layer();
	NSpaceChain	decomp_name = decompose(route_name);
	String		status_msg, decomp_str;

	decomp_str = decomp_name.toString();
	status_msg = decomp_str;
	logger_.logmsg("Decomposition yields " + decomp_str);

	if (layer.insert_static(this, decomp_name, Service.default_context)) {
	  status_msg = status_msg + " inserted.";
	} else
	  status_msg = status_msg + " not inserted.";

	logger_.logmsg(status_msg);

        LFactorProtoCustom.add_each_load_factor(layer(),this,decomp_name,null,0.0);
      }
    }

    return retval;
  }
  /// Add the load factors
  /**
   * This method is similar to addStaticRoutes(), except LFactor
   * routing customization protocol notes are added instead of static
   * resource names and prefixes.
   */

  public boolean addLoadFactors()
  {
    boolean		retval = true;
    String		prop_list = DemoProperties.getStringProperty(DemoProperties.DEMOSERVICE_LOAD_FACTORS);

    // No interfaces to build? Ok...
    if (prop_list == null) {
      // System.out.println("no " + DemoProperties.DEMOSERVICE_ALIASES + " property.");
      return retval;
    }

    StringTokenizer	spec_list = new StringTokenizer(prop_list);

    // Property name but no names? Ok...
    if (spec_list.countTokens() == 0) {
      String		msg = "Empty " + DemoProperties.DEMOSERVICE_LOAD_FACTORS + " property.";

      System.out.println(msg);
      return retval;
    }

    while (spec_list.hasMoreTokens()) {
      String		prop = DemoProperties.DEMOSERVICE_LOAD_FACTOR + "." + spec_list.nextToken();
      String		spec = DemoProperties.getStringProperty(prop);

      // System.out.println("wfactor prop = " + prop);
      // System.out.println("wfactor spec = " + spec);

      if (spec != null) {
	StringTokenizer	toks = new StringTokenizer(spec);

	if (toks.countTokens() != 2) {
	  String	msg;

	  msg = "Invalid load factor specification: " + spec;
	  System.out.println(msg);
	} else {
	  try {
	    Layer		layer = layer();
	    NSpaceChain		decomp_name;
	    double		lfactor;

	    decomp_name = decompose(toks.nextToken());
	    lfactor = Double.parseDouble(toks.nextToken());

	    if (LFactorProtoCustom.add_load_factor(layer, this, decomp_name, Service.default_context, lfactor)) {
	      logger_.logmsg("Load factor " + lfactor + " associated with " + decomp_name);
	    } else {
	      logger_.logmsg("FAILED: Load factor " + lfactor + " for name " + decomp_name);
	    }
	  }

	  catch (NumberFormatException num_exc) {
	    String		msg = "Load factor constant should be a valid double precision value";

	    System.out.println(msg);
	  }

	  catch (Exception generic_exc) {
	    String		msg;

	    msg = "Caught exception processing load factor spec " + prop + "\n" + generic_exc;

	    System.out.println(msg);
	  }
	}
      }
    }

    return retval;
  }

  /// Name decomposition function
  /**
   * This method must be provided by the Service-derived
   * object. However, as is the case for FService, it's easier to
   * convert the name to a string and then decompose the string.
   */

  public NSpaceChain decompose(name_representation name)
    throws ClassCastException
  {
    try {
      return decompose(((StringComponent) name).toString());
    }

    catch (ClassCastException exc) {
      System.out.println("Could not convert name (name_representation) to String type.");
      System.out.println("Name was " + name);
      throw exc;
    }
  }

  /// The String-based name composition function.
  public NSpaceChain decompose(String name)
  {
    NSpaceChain		decomp_name;
    StringTokenizer	stok;

    decomp_name = new NSpaceChain();
    stok = new StringTokenizer(name, tok_delimeter_);

    while (stok.hasMoreTokens()) {
      String		tok;
      NSpaceElem	component;

      tok = stok.nextToken();
      if (tok.compareTo(tok_wildcard_) == 0) {
	component = new NSpaceElem(NSpaceElem.DEFAULT_WILDCARD_COLOR);
      } else {
	component = new NSpaceElem(new StringComponent(tok));
      }

      decomp_name.add(component);
    }

    return decomp_name;
  }

  /// Name serialization method
  /**
   * @param ofeed The Java proxy object for an output I/O feed
   * @param decom_name The decomposed name, coming from C++
   */
  public void serialize(BaseOutput_feed_tag ofeed, AbsNSpaceChain decomp_name)
  {
    AbsNSpaceElem	comp;
    oframestream	oframe = (oframestream) ofeed;
    framebuf_counter_mark n_comps;

    // Put a counter marker in the output frame stream to track
    // the number of components written:

    n_comps = oframe.begin_counter();

    // Get the C++ head of the decomposed name's NSpaceElem list
    comp = (AbsNSpaceElem) decomp_name.head();

    // While the C++ pointer isn't NULL...
    while (comp != null) {
      if (comp.is_wildcard()) {
	// Output wildcard and wildcard "color"
	oframe.output_str(tok_wildcard_);
	oframe.output_int(comp.wildcard_color());
      } else {
	// Here's a righteous kludge: We know that we stored Java-paired
	// objects into the underlying C++ framework initially, however, ALL of
	// the type information gets lost when FLAPPS cooks up a C++
	// NSpaceChain for the routing protocol update. AbsNSpaceElem does have
	// a method called component() that attempts to convert the stored
	// component to the C++ ShadowName_representation type, which is paired
	// with a Java object.

	oframe.output_str(((StringComponent) comp.component()).toString());
      }

      // Increment the counter marker
      n_comps.incr();

      // Pad to 2^1 alignment in output frame
      oframe.pad_align(1);

      // Get the parent name component
      comp = (AbsNSpaceElem) comp.parent();
    }

    // We've written everything out, so finalize the counter
    oframe.end_counter(n_comps);
  }

  /// Name serialization method (2)
  /**
   * @param decom_name The decomposed name, coming from C++
   *
   * This method outputs a String version of the decomposed name that
   * decompose() [vide supra] will handle.
   */
  public String serialize(AbsNSpaceChain decomp_name)
  {
    AbsNSpaceElem	comp;
    StringBuffer	result = new StringBuffer();

    // Get the C++ head of the decomposed name's NSpaceElem list
    comp = (AbsNSpaceElem) decomp_name.tail();

    // While the C++ pointer isn't NULL...
    while (comp != null) {
      if (comp.is_wildcard()) {
      	// Append the wildcard delimeter
	// Note: Only the default wildcard color is supported.

	result.append(tok_wildcard_);
      } else {
	// Here's a righteous kludge: We know that we stored Java-paired
	// objects into the underlying C++ framework initially, however, ALL of
	// the type information gets lost when FLAPPS cooks up a C++
	// NSpaceChain for the routing protocol update. AbsNSpaceElem does have
	// a method called component() that attempts to convert the stored
	// component to the C++ ShadowName_representation type, which is paired
	// with a Java object.

	result.append(((StringComponent) comp.component()).toString());
      }

      // Get the parent name component
      comp = (AbsNSpaceElem) comp.child();

      if (comp != null)
      	result.append(tok_delimeter_);
    }

    return result.toString();
  }

  /// Name unserialization method
  public AbsNSpaceChain unserialize(BaseInput_feed_tag ifeed)
  {
    NSpaceChain		retval;
    iframestream	iframe = (iframestream) ifeed;
    long		n_comps = iframe.read_counter();

    retval = new NSpaceChain();

    while (n_comps > 0) {
      String		comp;

      comp = iframe.read_str();
      if (comp.equals(tok_wildcard_)) {
	int		color;

	color = iframe.read_int();
	retval.push(new NSpaceElem(color));
      } else {
	retval.push(new NSpaceElem(new StringComponent(comp)));
      }

      iframe.eat_align(1);
      --n_comps;
    }

    return retval;
  }

  //------------------------------------------------------------------------
  /// Request sending method
  /**
   * This method is synthetic to FService, it is not specified by FLAPPS.
   *
   * @par
   *
   * This is where the application sends a request. First, the resource
   * name is decomposed. Then, a forwarding token is generated via the
   * Service's get_forwardtoken() method. The token's send_appdata() method
   * actually figures out which interfaces over which the request gets sent
   * and calls the interface's send_appdata() method on our behalf.
   *
   * @par
   *
   * Should probably make sure that the token isn't null, but it should
   * be sufficient to catch the exception that'll get raised instead.
   */

  public void send_request(String res_name, byte []msg)
    throws forward_exception, missing_forw_behavior
  {
    //++DEBUG++
    // Dump service's routing and forwarding store:
    // dump();
    //++DEBUG++

    // Decompose the resource name
    NSpaceChain		decomp_name = decompose(res_name);
    // Create the DemoAppData request
    DemoAppData		request = new DemoAppData(msg);
    DemoReqId		req_id = request.getRequestId();
    String		req_id_str = req_id.toString();

    // Acquire the forwarding token required to send the request
    AbsForwardToken	forw_token = null;

    try {
      timeval		getforw_start, getforw_end;
      timeval		setapp_start, setapp_end;

      getforw_start = new timeval();
      getforw_end = new timeval();
      setapp_start = new timeval();
      setapp_end = new timeval();

      getforw_start.getTimeOfDay();
      forw_token = get_forwardtoken(decomp_name, Service.default_context, new DefForwDirective());
      getforw_end.getTimeOfDay();

      setapp_start.getTimeOfDay();
      forw_token.send_appdata(this, request, ForwardToken.APP_REQUEST);
      setapp_end.getTimeOfDay();

      Instrumenter.message(getforw_start, "service", "send_request|get_forwtoken|call|DefForwDirective|" + req_id_str);
      Instrumenter.message(getforw_end, "service", "send_request|get_forwtoken|return|DefForwDirective|" + req_id_str);
      Instrumenter.message(setapp_start, "service", "send_request|send_appdata|call|" + req_id.toString());
      Instrumenter.message(setapp_end, "service", "send_request|send_appdata|return|" + req_id.toString());

      // Dispose of forwarding token, now that it's no longer needed
      forw_token.dispose();

      // Add the request to the service's outstanding request map,
      // expecting a reply in the future. Local outstanding requests and
      // remote outstanding requests are disambiguated by a null
      // vs. non-null forwarding token.

      //requests_.put(req_id, new OutstandingRequest(request, null));

      /*
	System.out.println("Sent request ID:");
	HexDump.dump(System.out, req_id.getByteArray());
      */
    }

    catch (null_service_object svc_exc) {
      System.out.println("Caught unexpected null_service_object exception.");
    }

    catch (null_appdata_object appdata_exc) {
      System.out.println("Caught unexpected null_appdata_object exception.");
    }

    finally {
      if (forw_token != null)
	forw_token.dispose();
    }
  }

  //------------------------------------------------------------------------
  /// Request receiver method

  public synchronized void recv_request(ForwardToken in_token, app_data_tag request)
  {
    DemoAppData		app_data = (DemoAppData) request;
    String		req_id_str = app_data.getRequestId().toString();

    if (logger_ != null) {
      in_token.dump(logger_, 0);
      logger_.continue_line("DemoAppData payload: '" + app_data.getMessage() + "'");
    }

    ServiceResource	res;
    NSpaceChain		decomp_name = (NSpaceChain) in_token.name_chain();

    res = lookupResource(decomp_name);
    if (res != null) {
      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
      // Request's resource name belongs to the local peer's collection
      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
      
      if (logger_ != null) {
	logger_.continue_line("Resource belongs to local peer, sending reply.");
        logger_.continue_line("DemoAppData payload: '" + app_data.getMessage() + "'");
      }

      jazzHandler.overlayUpCall(app_data.getMessage());
    
      LoadFactorState	lfstate;
      double		load_factor;
      timeval		timeval_now = new timeval();
      double		now;

      lfstate = res.getLoadFactor(Service.default_context);
      if (lfstate == null)
	lfstate = res.addLoadFactor(Service.default_context);

      now = timeval.getTimeOfDayDouble();
      lfstate.query_arrived(now);
      
/*--------------------------
      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
      // Clone the input (recv-side) token, convert it to a reply token:
      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

      ForwardToken	reply_token = (ForwardToken) in_token.clone();

      reply_token.reply_token(in_token);

      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
      // Set the DemoAppData reply flag
      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

      app_data.setReplyFlag();

      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
      // Send the reply to original sender
      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

      try {
	timeval		ev_start, ev_done;

	ev_start = new timeval();
	ev_done = new timeval();

	ev_start.getTimeOfDay();
	reply_token.send_appdata(this, app_data, ForwardToken.REPLY_HEADER);
	ev_done.getTimeOfDay();

	Instrumenter.message(ev_start, "service", "send_reply|send_appdata|call|" + req_id_str);
	Instrumenter.message(ev_done, "service", "send_reply|send_appdata|return|" + req_id_str);

	  DemoReqId		req_id = app_data.getRequestId();

	  System.out.println("Sent reply for request ID:");
	  HexDump.dump(System.out, req_id.getByteArray());
      }

      catch (null_service_object svc_exc) {
	System.out.println("Caught unexpected null_service_object exception.");
      }

      catch (null_appdata_object appdata_exc) {
	System.out.println("Caught unexpected null_appdata_object exception.");
      }
--------------------------*/
    } else {
      //++DEBUG++
      // Dump routing and forwarding store before we reforward:
      // dump();
      //++DEBUG++

      AbsForwardToken	forw_token = null;

      try {
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// Reforward a resource that isn't the local peer's
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	ForwDirective	directive = ((FlappsInterface) layer()).getForwardingDirective();
	String		directive_name = ((FlappsInterface) layer()).getForwardingDirectiveName();
	timeval		reforward_start, reforward_done, sendapp_start, sendapp_done;

	reforward_start = new timeval();
	reforward_done = new timeval();
	sendapp_start = new timeval();
	sendapp_done = new timeval();

	reforward_start.getTimeOfDay();
	forw_token = reforward(decomp_name, in_token, Service.default_context, directive);
	reforward_done.getTimeOfDay();

	sendapp_start.getTimeOfDay();
	forw_token.send_appdata(this, app_data, ForwardToken.APP_REQUEST);
	sendapp_done.getTimeOfDay();

	Instrumenter.message(reforward_start, "service", "reforward|call|" + directive_name + "|" + req_id_str + "|" + decomp_name.toString());
	Instrumenter.message(reforward_done, "service", "reforward|return|" + directive_name + "|" + req_id_str + "|" + decomp_name.toString());
	Instrumenter.message(sendapp_start, "service", "reforward|send_appdata|call|" + req_id_str + "|" + decomp_name.toString());
	Instrumenter.message(sendapp_done, "service", "reforward|send_appdata|return|" + req_id_str + "|" + decomp_name.toString());

	if (logger_ != null) {
	  logger_.continue_line("Not a local peer resource, reforwarding");
	}

/*-------------------------
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// Put reforwarded request into the requests_ map for later reply,
	// creating the reply forwarding token to prevent later work.
	//
	// N.B.: The DemoAppData request ID is generated during
	// forw_token.send_appdata(). Otherwise, it will be invariant null.
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	XApplicationForwToken	reply_token = (XApplicationForwToken) in_token.clone();
	DemoReqId	req_id = app_data.getRequestId();

	reply_token.reply_token(in_token);
	requests_.put(app_data.getRequestId(), new OutstandingRequest(app_data, reply_token));
-------------------------*/

	/*
	System.out.println("Stored request ID:");
	HexDump.dump(System.out, req_id.getByteArray());
	*/
      }

      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
      // Got a forward_exception: Send error data back to sender
      //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

      catch (forward_exception forw_exc) {
	if (logger_ != null) {
	  logger_.continue_line("Forwarding exception: " + forw_exc);
	  logger_.continue_line("Error data message sent.");
	}

	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// Clone the receive token, turn it around as a reply token:
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	XApplicationForwToken	err_token = (XApplicationForwToken) in_token.clone();

	err_token.reply_token(in_token);

	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// Send the error message back:
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	DemoErrorData	err_data = new DemoErrorData(forw_exc.reasonCode(), app_data.getRequestId());

	try {
	  timeval	ev_start, ev_done;

	  ev_start = new timeval();
	  ev_done = new timeval();

	  ev_start.getTimeOfDay();
	  err_token.send_appdata(this, err_data, ForwardToken.ERROR_HEADER);
	  ev_done.getTimeOfDay();

	  Instrumenter.message(ev_start, "service", "error|send_appdata|call|" + req_id_str);
	  Instrumenter.message(ev_done, "service", "error|send_appdata|return|" + req_id_str);
	}

	catch (null_service_object svc_exc) {
	  System.out.println("Caught unexpected null_service_object exception.");
	}

	catch (null_appdata_object appdata_exc) {
	  System.out.println("Caught unexpected null_appdata_object exception.");
	}

	finally {
	  // No longer needed, return to factory.
	  err_token.dispose();
	}
      }

      catch (Throwable java_exc) {
	if (logger_ != null) {
	  logger_.continue_line("Failed to reforward request: " + java_exc);
	}
      }

      finally {
	if (forw_token != null) {
	  forw_token.dispose();
	}
      }
    }
  }

  //------------------------------------------------------------------------
  /// Reply receiver method
  public synchronized void recv_reply(ForwardToken in_token, app_data_tag app_data)
  {
/*-------------------------
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    // Got a reply back from someone: is it a local request or remote
    // request?
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    DemoAppData		request = (DemoAppData) app_data;
    DemoReqId		req_id = request.getRequestId();
-------------------------*/

    /*
    System.out.println("Reply request ID:");
    HexDump.dump(System.out, req_id.getByteArray());
    */

/*-------------------------
    OutstandingRequest	outstanding = (OutstandingRequest) requests_.get(req_id);

    if (outstanding != null) {
      DemoAppData		reply_data = outstanding.getRequest();
      XApplicationForwToken	reply_token = outstanding.getReplyToken();

      if (reply_token == null) {
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// Reply was sent for a local request
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	if (logger_ != null) {
	  logger_.logmsg("Reply received for locally originated request");
	  logger_.continue_line("DemoAppData payload: '" + reply_data.getMessage() + "'");
	}

	requests_.remove(request.getRequestId());
      } else {

	if (logger_ != null) {
	  logger_.logmsg("Reply received for remotely originated request, sending reply");
	}

	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// Set the DemoAppData reply flag
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	reply_data.setReplyFlag();

	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// Send the reply to original sender
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	try {
	  reply_token.send_appdata(this, reply_data, ForwardToken.REPLY_HEADER);


	  //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	  // Remove request from the outstanding request queue
	  //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	  requests_.remove(req_id);
	}

	catch (null_service_object svc_exc) {
	  System.out.println("Caught unexpected null_service_object exception.");
	  requests_.remove(req_id);
	}

	catch (null_appdata_object appdata_exc) {
	  System.out.println("Caught unexpected null_appdata_object exception.");
	  requests_.remove(req_id);
	}
      }
    } else {
      if (logger_ != null) {
	//logger_.logmsg("Reply received, but not found in oustanding request map.");
      }
    }
-------------------------*/

    System.out.println("FService.recv_reply invoked by accident.");
  }

  //------------------------------------------------------------------------
  /// FLAPPS error receiver method

  public synchronized void recv_error(ForwardToken in_token, ErrorData err_data)
  {
/*-------------------------
    DemoErrorData		derr_data = (DemoErrorData) err_data;
    DemoReqId			req_id = derr_data.getRequestId();
    OutstandingRequest		out_req;

    out_req = (OutstandingRequest) requests_.get(req_id);
    if (out_req != null) {
      // Remove from requests_ map
      requests_.remove(req_id);

      ForwardToken		err_token = out_req.getReplyToken();

      if (err_token == null) {
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// locally originated request, and we got the error:
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	if (logger_ != null) {
	  String		res_name = serialize((AbsNSpaceChain) in_token.name_chain());

	  logger_.logmsg("Error reply received for request for " + res_name + ": ");
	  logger_.continue_line("-- " + derr_data.reasonString());
	}
      } else {
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
	// remotely originated request, propagate the error message
	//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

	try {
	  err_token.send_appdata(this, derr_data, ForwardToken.ERROR_HEADER);

	  if (logger_ != null) {
	    String		res_name = serialize((AbsNSpaceChain) in_token.name_chain());

	    logger_.logmsg("Error reply received for request for " + res_name + ": ");
	    logger_.continue_line("-- " + derr_data.reasonString());
	    logger_.continue_line("-- Returning to sender.");
	  }
	}

	catch (null_service_object svc_exc) {
	  String	msg = "FService.recv_error caught unexpected null_service_object exception";

	  if (logger_ != null) {
	    logger_.logmsg(msg);
	  } else {
	    System.out.println(msg);
	  }
	}

	catch (null_appdata_object appdata_exc) {
	  String	msg = "FService.recv_error caught unexpected null_appdata_object exception";

	  if (logger_ != null) {
	    logger_.logmsg(msg);
	  } else {
	    System.out.println(msg);
	  }
	}
      }
    } else {
      if (logger_ != null) {
	String		res_name = serialize((AbsNSpaceChain) in_token.name_chain());
	  
	logger_.logmsg("Error reply received for request for " + res_name + ": ");
	logger_.continue_line("-- " + derr_data.reasonString());
	logger_.continue_line("-- Unable to return to sender.");
      }
    }
-------------------------*/

    System.out.println("FService.recv_error invoked accidentally");
  }

  //------------------------------------------------------------------------
  /// Add decomposed resource names to the resource set
  public synchronized void addResource(NSpaceChain decomp_name)
    throws no_wildcard
  {
    NSpaceElem		elem;
    ServiceResource	res;

    // Second pass: Add to cascading tree maps:

    elem = (NSpaceElem) decomp_name.tail();
    res = null;

    while (elem != null) {
      String		key;
      if (!elem.is_wildcard())
	key = ((StringComponent) elem.component()).toString();
      else
	key = "__*|" + Integer.toString(elem.wildcard_color());

      if (res != null) {
	res = res.addResource(key);
      } else {
	if (!resources_.containsKey(key)) {
	  res = new ServiceResource();
	  resources_.put(key, res);
	} else {
	  res = (ServiceResource) resources_.get(key);
	}
      }

      elem = (NSpaceElem) elem.child();
    }
  }

  /// Lookup a decomposed name, see if it's in the resource set
  /**
   * @returns null if decomposed name is in the resource set, otherwise
   * the ServiceResource object corresponding to the last name component.
   */
  public ServiceResource lookupResource(NSpaceChain decomp_name)
  {
    NSpaceElem		elem;
    ServiceResource	res;

    elem = (NSpaceElem) decomp_name.tail();
    res = null;

    while (elem != null) {
      String		key;
      if (!elem.is_wildcard())
	key = ((StringComponent) elem.component()).toString();
      else
	key = "__*|" + Integer.toString(elem.wildcard_color());

      // Precondition: res == null -> lookup in resources_,
      //               res != null -> lookup in ServiceResource's children_
      // res == null only on the first time through the loop.

      if (res != null) {
	res = res.lookupResource(key);
      } else {
	if (resources_.containsKey(key)) {
	  res = (ServiceResource) resources_.get(key);
	}
      }

      // Postcondition: res == null happens iff key not in the associated
      // TreeMap (either resources_ or ServiceResource's children_)

      if (res == null)
	return null;

      elem = (NSpaceElem) elem.child();
    }

    return res;
  }

  /// Set the tokenizer's delimeter
  /**
   * @note
   *
   * This delimeter is used by StringTokenizer, so there can be
   * multiple delimeters. However, StringTokenizer will elide multiple
   * delimeters together, as is the default.
   */
  public void setDelimeter(String delim)
  {
    tok_delimeter_ = delim;
  }

  /// Set the name decomposer's wildcard character
  public void setWildcard(String wildcard)
  {
    tok_wildcard_ = wildcard;
  }

  /// Get the current delimeter
  public String getDelimeter()
  {
    return tok_delimeter_;
  }

  /// Get the current wildcard
  public String getWildcard()
  {
    return tok_wildcard_;
  }

  //--------------------------------------------------------------------

  void update_load_factors()
  {
    timeval	timeval_now = new timeval();

    timeval_now.getTimeOfDay();
    update_load_xx(resources_, new NSpaceChain(), timeval_now, timeval_now.toDouble());
  }

  /// Walk through resources_ map, decaying load factors as they are found

  void update_load_xx(TreeMap childmap, NSpaceChain decomp_name, timeval timeval_now, double now)
  {
    Set				childnames = childmap.keySet();
    Iterator			iter;

    for (iter = childnames.iterator(); iter.hasNext(); /* empty */) {
      String			name = (String) iter.next();
      StringComponent		scomp;
      NSpaceElem		component;
      ServiceResource		res = (ServiceResource) childmap.get(name);

      if (!name.startsWith("__*|")) {
	scomp = new StringComponent(name);
	component = new NSpaceElem(scomp);
      } else {
	int			wcard_color;

	try {
	  wcard_color = Integer.parseInt(name.substring(4));
	}

	catch (NumberFormatException exc) {
	  wcard_color = NSpaceElem.DEFAULT_WILDCARD_COLOR;
	}

	component = new NSpaceElem(wcard_color);
      }

      decomp_name.add(component);

      if (res.children_ != null)
	update_load_xx(res.children_, decomp_name, timeval_now, now);

      if (res.decay_contexts_ != null) {
	synchronized(res.decay_contexts_) {
	  Iterator		d_iter;

	  for (d_iter = res.decay_contexts_.iterator(); d_iter.hasNext(); /* empty */) {
	    LoadFactorState	lfstate = (LoadFactorState) d_iter.next();
	    double		old_load_factor, load_factor;
	    String		event;

	    old_load_factor = lfstate.load_factor();
	    load_factor = lfstate.compute_load(now);

	    LFactorProtoCustom.update_load_factor(layer(), this , decomp_name, lfstate.context_, load_factor);

	    if (load_factor > old_load_factor)
	      event = "update|";
	    else
	      event = "decay|";

	    event = event + Double.toString(load_factor) + "|" + decomp_name.toString();
	    Instrumenter.message(timeval_now, "qload", event);
	  }
	}
      }

      decomp_name.rmv();
    }
  }

  //--------------------------------------------------------------------

  class LFactorThread
    extends Thread
  {
    /// Sleep time between scans
    static final long	sleep_time_ = 1000;	// ms

    /// Venerable constructor
    public LFactorThread()
    {
    }

    /// The Thread run method
    public void run()
    {
      double		now = timeval.getTimeOfDayDouble();
      double		end_epoch;
      long		sleep_intvl;

      sleep_intvl = sleep_time_;
      while (true) {
	try {
	  sleep(sleep_intvl);
	}

	catch (InterruptedException irq) { /* ignored */ }

	/* All of this silliness is due to the crappy clocks on PCs,
	   where ntp corrects the clock but the time interval appears
	   to be less than one second. */

	end_epoch = timeval.getTimeOfDayDouble();
	if (end_epoch - now >= 1.0) {
	  end_epoch = now;
	  now = timeval.getTimeOfDayDouble();
	  update_load_factors();
	} else
	  sleep_intvl = (int) Math.ceil((end_epoch - now) * 1000.0);
      }
    }
  }
}

//----------------------------------------------------------------------
/// FService resources
/**
 * @ingroup jni_impl
 */

class ServiceResource
{
  /// Subsidiary resource tree
  TreeMap		children_ = null;

  /// LoadFactorStates linked list
  LinkedList		decay_contexts_ = null;

  /// Default constructor
  public ServiceResource()
  {
    children_ = new TreeMap();
  }

  /// Add a resource to our set
  public ServiceResource addResource(String key)
  {
    ServiceResource	retval;

    if (!children_.containsKey(key)) {
      retval = new ServiceResource();
      children_.put(key, retval);
    } else {
      retval = (ServiceResource) children_.get(key);
    }

    return retval;
  }

  /// Remove a resource from our set
  /**
   * FIXME!
   */

  /// Lookup remainder of NSpaceChain, determine if resource is in our set
  public ServiceResource lookupResource(String key)
  {
    if (children_.containsKey(key))
      return (ServiceResource) children_.get(key);
    else
      return null;
  }

  public TreeMap children()
  {
    return children_;
  }

  /// Get a resource's load factor
  public LoadFactorState getLoadFactor(String context)
  {
    LoadFactorState	lfstate = null;

    if (decay_contexts_ != null) {
      synchronized(decay_contexts_) {
	Iterator		iter;

	for (iter = decay_contexts_.iterator(); iter.hasNext() && lfstate == null; /* empty */) {
	  LoadFactorState	item = (LoadFactorState) iter.next();

	  if (item.context_ == context)
	    lfstate = item;
	}
      }
    }

    return lfstate;
  }

  /// Add load factor state to a name
  public LoadFactorState  addLoadFactor(String context)
  {
    if (decay_contexts_ == null)
      decay_contexts_ = new LinkedList();

    LoadFactorState	retval;

    retval = new LoadFactorState(context);
    decay_contexts_.addLast(retval);
    return retval;
  }
}

//------------------------------------------------------------------------

class LoadFactorState
{
  public String		context_;
  int			n_queries;
  double		load_factor_;
  double		first_query_;
  double		epoch_;

  /// EWMA multiplier (w[t] = (1-alpha) w[t-1] + alpha W)
  static final double 	alpha = 0.075;
  static final double	one_alpha = (1.0 - alpha);
  static final double	alpha_decay = Math.log(one_alpha);

  public LoadFactorState(String context)
  {
    context_ = context;
    n_queries = 0;
    load_factor_ = 0.0;
    first_query_ = 0.0;
    epoch_ = timeval.getTimeOfDayDouble();
  }

  public synchronized void query_arrived(double now)
  {
    if (++n_queries == 1)
      first_query_ = now;
  }

  public synchronized double compute_load(double now)
  {
    if (now - epoch_ > 1.0) {
      double		decay_time, query_time;

      // Add new queries to load factor
      // w_n = (1 - alpha) w_{n-1} + w(t)
      if (n_queries > 0) {
	query_time = n_queries / (now - first_query_);
	load_factor_ = one_alpha*load_factor_ + alpha * query_time;
      } else {
	// Compute load factor decay first
	// w_n = ((1 - alpha)^(t)) w_{n-1}, where t is the time spent
	// idle.
	decay_time =  now - epoch_ + first_query_;
	if (decay_time > 1.0) {
	  load_factor_ = Math.exp(decay_time * alpha_decay) * load_factor_;
	  if (load_factor_ < 1.0e-4)
	    load_factor_ = 0.0;
	}
      }

      n_queries = 0;
      first_query_ = 0.0;
      epoch_ = now;
    }

    return load_factor_;
  }

  public synchronized double load_factor()
  {
    return load_factor_;
  }
}

//--------------------------------------------------------------------------
/// Outstanding request container
/**
 * @ingroup jni_impl
 *
 * This class is a container for holding on to the forwarding token
 * and the application data originally sent.
 */

class OutstandingRequest
{
  /// The request
  DemoAppData		request_;

  /// The reply forwarding token
  XApplicationForwToken		reply_token_;

  /// Default constructor
  public OutstandingRequest(DemoAppData req, XApplicationForwToken reply_token)
  {
    request_ = req;
    reply_token_ = reply_token;
  }

  /// Get the request
  public DemoAppData getRequest()
  {
    return request_;
  }

  /// Get the forwarding token
  public XApplicationForwToken getReplyToken()
  {
    return reply_token_;
  }
}
