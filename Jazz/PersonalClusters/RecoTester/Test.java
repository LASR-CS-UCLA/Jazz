package Jazz.PersonalClusters.RecoTester;

import javax.swing.text.PlainDocument;
import javax.swing.text.Document;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import Jazz.PersonalClusters.RecoTester.gui.*;
import Jazz.PersonalClusters.Reco.*;
import Jazz.Resource.ResourceAgent;


/**
 * Main class for the Reco testing tool.
 *
 *
 * @author mathiask@cs.ucla.edu
 */
public class Test implements RecoListener {


  private GuiController _controller;
  private RecoAgent _agent;
  


  /**
   * Main entry point, takes a single arg: The name of the reco
   * resource to load (should match a properties file name).
   */
  public static final void main(String[] args) {
    if (args.length < 1) {
      System.err.println("Usage: Test <resource> (eg: Test reco)\n");
      System.exit(2);
    }
    try {      
      Test t = new Test();
      t.run(args[0]);
    }
    catch(Exception e) {
      e.printStackTrace();
    }
  }


  public Test() { }


  /**
   * Start the reco test using the given resource name.  The resource
   * name is used to find a properties file.  The properties file
   * should be called: <tt>~/.jazz-hostname/name.properties</tt>,
   * where <tt>name</tt> is replaced with the name arg passed into
   * this method.
   *
   *
   * @param name the resource name which is used to find the proper
   * properties file. 
   */
  public void run(String name) throws Exception { 
    // bring up the agent.
    _agent = RecoAgent.getInstance();

    // connect agent to jazz.
    ResourceAgent ra = ResourceAgent.create(name);
    if (ra == null) {
      throw(new RuntimeException("Unable to load reco_agent Jazz interface"));
    }

    _agent.setMessageHandler(ra.getMessageHandler());
    

    _controller = new GuiController(name);
    _controller.init(_agent);

    _agent.addRecoListener("*", this);
    _controller.output("Connected to agent.");
  }


  // begin RecoListener interface
  // Messages from the reco layer bubble up to here.

  public void handleRecoReply(RRData reply)
    throws RecoHandlerException
  {
    _controller.output("REPLY", reply);
  }

  public void handleRecoBroadcast(RRData bcast) 
    throws RecoHandlerException
  {
    _controller.output("BROADCAST", bcast);
  }

  public void handleRecoQuery(RRQuery query) 
    throws RecoHandlerException
  {
    _controller.output("QUERY", query);
  }

  public void handleClusterDetect() throws RecoHandlerException { }

  // end RecoListener interface


}
