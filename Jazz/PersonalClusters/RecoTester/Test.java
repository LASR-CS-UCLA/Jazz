package Jazz.PersonalClusters.RecoTester;

import javax.swing.text.PlainDocument;
import javax.swing.text.Document;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import Jazz.PersonalClusters.RecoTester.gui.*;
import Jazz.PersonalClusters.Reco.*;



/**
 * Main class for the Reco testing tool.
 *
 *
 * @author mathiask@cs.ucla.edu
 */
public class Test implements RecoListener {


  private String _nym;
  private GuiController _controller;
  private RecoAgent _agent;
  


  /**
   * Takes the nym as an argument.
   */
  public static final void main(String[] args) {
    if (args.length < 1) {
      System.err.println("Usage: Test <nym>\n\n");
      System.exit(1);
    }
    try {      
      Test t = new Test(args[0]);
      t.run();
    }
    catch(Exception e) {
      e.printStackTrace();
    }
  }


  public Test(String nym) {
    _nym = nym;
  }


  public void run() throws Exception { 
    // bring up the agent.
    _agent = RecoAgent.getInstance();
    _agent.addRecoListener(_nym, this, true);
    RecoAddress localhost = _agent.getLocalAddress(_nym);

    _controller = new GuiController();
    _controller.init(_agent, localhost);

    _controller.output("Connected to agent.");
  }


  // begin RecoListener interface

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

  public void handleRecoError(RecoError err) 
    throws RecoHandlerException
  {
    _controller.output("SYSTEM ERROR", err);
  }

  public void handleRecoHandlerError(String handler, 
                                     RRMessage msg, 
                                     Throwable err) 
  {
    _controller.output("HANDLER ERROR", msg);
    err.printStackTrace();
  }

  // end RecoListener interface


}
