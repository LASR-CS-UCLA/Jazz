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
  private RecoAddress _me;


  public void GuiController() { }


  public void init(RecoAgent agent, RecoAddress localhost) { 
    initGui();
    _agent = agent;
    _me = localhost;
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
    RRData msg = 
      RRMessage.createBroadcast(_me, getDomain());
    msg.setCorpusSize(getCorpusSize());
    try {
      _agent.sendBroadcast(msg);
    }
    catch(RecoException e) {
      append(_outputModel, e.toString());
      e.printStackTrace();
    }
  }

  public void performSendQuery() {
    System.err.println("controller send query");
  }

  // end RecoActionInterface


  private String getDomain() {
    return "";
  }


  private int getCorpusSize() {
    return 0;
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
      System.err.println(str);
    }
    else {
      try {
        Position pos = doc.getEndPosition();
        doc.insertString((pos == null) ? 0 : pos.getOffset(), str, null);
      }
      catch(BadLocationException e) {
        System.err.println(str);
      }
    }
  }


  private void exit() {
    System.exit(0);
  }

}
