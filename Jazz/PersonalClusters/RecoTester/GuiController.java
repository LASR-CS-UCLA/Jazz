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

  private String _title;

  private RecoAgent _agent;

  private MainWin _guiMain;
  private RecvWin _guiRecv;


  /* Models */
  private Document _helloModel;
  private Document _addrModel;
  private Document _domainModel;
  private Document _preflevelModel;
  private Document _xpreflevelModel;

  private Document _sourceModel;
  private Document _xsourceModel;
  private Document _sourcePreflevelModel;
  private Document _xsourcePreflevelModel;
  private Document _artistModel;

  private Document _songModel;


  private Document _outputModel;




  public GuiController(String title) {
    _title = title;
  }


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
    try {
      RRData d = new RRData(getMyNym(), getDomain());
      d.addRecommendation(RRMessage.PrefLevel.parse(getPrefLevel()),
                          "music:song",
                          "<music:song>\n" +
                          "<artist>" + getArtist() + "</artist>\n" +
                          "<song>" + getSong() + "</song>\n" +
                          "</music:song>");

      _agent.sendBroadcast(d);
    }
    catch(RecoException e) {
      append(_outputModel, e.toString());
      e.printStackTrace();
    }
  }


  public void performSendQuery() {
    try {
      RRQuery q = new RRQuery(getMyNym(), getDomain());
      if (isPrefLevelSpecified()) {
        q.addPrefLevel(RRMessage.PrefLevel.parse(getPrefLevel()));
      }
      if (isXPrefLevelSpecified()) {
        q.addPrefLevel(RRMessage.PrefLevel.parse(getXPrefLevel()), false);
      }
      if (isSourceSpecified()) {
        q.addSource(getSource());
      }
      if (isXSourceSpecified()) {
        q.addSource(getXSource(), false);
      }
      if (isSourcePrefLevelSpecified()) {
        q.addSourcePrefLevel(RRMessage.PrefLevel.parse(getSourcePrefLevel()));
      }
      if (isXSourcePrefLevelSpecified()) {
        q.addSourcePrefLevel
          (RRMessage.PrefLevel.parse(getXSourcePrefLevel()), false);
      }
      output("SEND_QUERY");

      RecoAddress addr = RecoResolver.getInstance().lookup(getAddress());
      _agent.sendQuery(q, addr);
    }
    catch(RecoException e) {
      append(_outputModel, e.toString());
      e.printStackTrace();
    }
  }

  // end RecoActionInterface



  private String getMyNym() {
    return(getText(_helloModel));
  }

  private String getAddress() {
    return(getText(_addrModel));
  }


  private String getDomain() {
    return(getText(_domainModel));
  }

  private boolean isPrefLevelSpecified() {
    return(!isEmpty(_preflevelModel));
  }

  private String getPrefLevel() {
    return(getText(_preflevelModel));
  }

  private boolean isXPrefLevelSpecified() {
    return(!isEmpty(_xpreflevelModel));
  }

  private String getXPrefLevel() {
    return(getText(_xpreflevelModel));
  }

  private boolean isSourceSpecified() {
    return(!isEmpty(_sourceModel));
  }

  private String getSource() {
    return(getText(_sourceModel));
  }

  private boolean isXSourceSpecified() {
    return(!isEmpty(_xsourceModel));
  }

  private String getXSource() {
    return(getText(_xsourceModel));
  }

  private boolean isSourcePrefLevelSpecified() {
    return(!isEmpty(_sourcePreflevelModel));
  }

  private String getSourcePrefLevel() {
    return(getText(_sourcePreflevelModel));
  }

  private boolean isXSourcePrefLevelSpecified() {
    return(!isEmpty(_xsourcePreflevelModel));
  }

  private String getXSourcePrefLevel() {
    return(getText(_xsourcePreflevelModel));
  }

  private String getArtist() {
    return(getText(_artistModel));
  }

  private String getSong() {
    return(getText(_songModel));
  }

  private int getCorpusSize() {
    return 0;
  }


  private boolean isEmpty(Document d) {
    return(d.getLength() <= 0);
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
    _helloModel = new PlainDocument();
    _addrModel = new PlainDocument();
    _domainModel = new PlainDocument();
    _preflevelModel = new PlainDocument();
    _xpreflevelModel = new PlainDocument();

    _sourceModel = new PlainDocument();
    _xsourceModel = new PlainDocument();
    _sourcePreflevelModel = new PlainDocument();
    _xsourcePreflevelModel = new PlainDocument();
    _artistModel = new PlainDocument();

    _songModel = new PlainDocument();

    _outputModel = new PlainDocument();


    // init gui
    _guiMain = new MainWin(this, 
                           _title,
                           _helloModel,
                           _addrModel,
                           _domainModel,
                           _preflevelModel,
                           _xpreflevelModel,
                           _sourceModel,
                           _xsourceModel,
                           _sourcePreflevelModel,
                           _xsourcePreflevelModel,
                           _artistModel,
                           _songModel);

    _guiMain.addWindowListener
      (new WindowAdapter() {
          public void windowClosed(WindowEvent e) {
            exit();
          }
        });

    _guiRecv = new RecvWin(this, _title, _outputModel);    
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
