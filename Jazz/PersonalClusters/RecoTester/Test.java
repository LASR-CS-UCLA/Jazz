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
   * Main entry point.  Takes no args.
   */
  public static final void main(String[] args) {
    try {      
      Test t = new Test();
      t.run();
    }
    catch(Exception e) {
      e.printStackTrace();
    }
  }


  public Test() { }


  public void run() throws Exception { 
    // bring up the agent.
    _agent = RecoAgent.getInstance();

    // connect agent to jazz.
    ResourceAgent ra = ResourceAgent.create("reco_agent");
    if (ra == null) {
      throw(new RuntimeException("Unable to load reco_agent Jazz interface"));
    }

    _agent.setMessageHandler(ra.getMessageHandler());
    

    _controller = new GuiController();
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

  // end RecoListener interface


}
