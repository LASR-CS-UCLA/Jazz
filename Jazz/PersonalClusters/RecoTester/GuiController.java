package Jazz.PersonalClusters.RecoTester;

import javax.swing.text.PlainDocument;
import javax.swing.text.Document;
import javax.swing.text.Position;
import javax.swing.text.BadLocationException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import Jazz.PersonalClusters.RecoTester.gui.*;



/**
 * @author mathiask@cs.ucla.edu
 */
class GuiController {



  private MainWin _guiMain;
  private RecvWin _guiRecv;


  /* Models */
  private Document _helloModel;
  private Document _nymModel;
  private Document _preflevelModel;
  private Document _domainModel;
  private Document _outputModel;

  

  public void GuiController() { 
    initGui();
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


  private void initGui() {
    // setup models
    _domainModel = new PlainDocument();
    _helloModel = new PlainDocument();
    _nymModel = new PlainDocument();
    _preflevelModel = new PlainDocument();
    _outputModel = new PlainDocument();


    // init gui
    _guiMain = new MainWin(_helloModel,
                           _nymModel,
                           _preflevelModel,
                           _domainModel);    
    _guiMain.addWindowListener
      (new WindowAdapter() {
          public void windowClosed(WindowEvent e) {
            exit();
          }
        });

    _guiRecv = new RecvWin(_outputModel);    
  }

  
  private void append(Document doc, String str) {
    try {
      Position pos = doc.getEndPosition();
      doc.insertString(pos.getOffset(), str, null);
    }
    catch(BadLocationException e) {
      System.err.println(str);
    }
  }


  private void exit() {
    System.exit(0);
  }

}
