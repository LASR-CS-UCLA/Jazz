package Jazz.PersonalClusters.RecoTester;

import javax.swing.text.PlainDocument;
import javax.swing.text.Document;
import javax.swing.text.Position;
import javax.swing.text.BadLocationException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import Jazz.PersonalClusters.RecoTester.gui.*;
import Jazz.PersonalClusters.Reco.*;


/**
 * @author mathiask@cs.ucla.edu
 */
class GuiController implements RecoActionInterface {



  private MainWin _guiMain;
  private RecvWin _guiRecv;


  /* Models */
  private Document _helloModel;
  private Document _nymModel;
  private Document _preflevelModel;
  private Document _domainModel;
  private Document _outputModel;

  private RecoAgent _agent;



  public void GuiController() { }


  public void init(RecoAgent agent) {
    initGui();
    _agent = agent;
  }


  public void output(String msg) {
    append(_outputModel, msg);
    append(_outputModel, "\n");
  }


  public void output(String desc, Object o) {
    append(_outputModel, desc);
    append(_outputModel, o.toString());    
    append(_outputModel, "\n\n");
  }


  // begin RecoActionInterface


  public void performSendBroadcast() {
    /*
    RRData msg = 
      RRMessage.createBroadcast(getMyAddress(), getDomain());
    msg.setCorpusSize(getCorpusSize());
    try {
      _agent.sendBroadcast(msg);
    }
    catch(RecoException e) {
      append(_outputModel, e.toString());
      e.printStackTrace();
    }
    output("SEND_BROADCAST");
    */
  }


  public void performSendQuery() {
    System.err.println("controller send query");
  }

  // end RecoActionInterface


  private RecoAddress getMyAddress() {
    String nym = getNym();
    return(_agent.getLocalAddress(nym));
  }


  private String getNym() {
    return(getText(_helloModel));
  }


  private String getDomain() {
    return(getText(_domainModel));
  }


  private int getCorpusSize() {
    return 0;
  }


  private String getText(Document d) {
    Position start = d.getStartPosition();
    try {
      return(d.getText(start.getOffset(), d.getLength()));
    }
    catch(BadLocationException e) {
      e.printStackTrace();
      throw(new RuntimeException("eek!"));
    }
  }


  private void initGui() {
    // setup models
    _domainModel = new PlainDocument();
    _helloModel = new PlainDocument();
    _nymModel = new PlainDocument();
    _preflevelModel = new PlainDocument();
    _outputModel = new PlainDocument();


    // init gui
    _guiMain = new MainWin(this, 
                           _helloModel,
                           _nymModel,
                           _preflevelModel,
                           _domainModel);    
    _guiMain.addWindowListener
      (new WindowAdapter() {
          public void windowClosed(WindowEvent e) {
            exit();
          }
        });

    _guiRecv = new RecvWin(this, _outputModel);    
  }


  
  private void append(Document doc, String str) {
    if (doc == null) {
      System.err.println("*null doc* " + str);
    }
    else {
      try {
        Position pos = doc.getEndPosition();
        doc.insertString((pos == null) ? 0 : (pos.getOffset() - 1), str, null);
      }
      catch(BadLocationException e) {        
        System.err.println(e.toString() + "\n" + str);
      }
    }
  }


  private void exit() {
    System.exit(0);
  }

}
