package Jazz.PersonalClusters.Music;



import javax.swing.text.Position;
import javax.swing.text.BadLocationException;
import Jazz.PersonalClusters.Reco.RRMessage;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;
import java.io.IOException;

/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class Mu implements MuController {


  private MuGui _gui;
  private MuDBImpl _db;
  private String _nym;
  private Document _statusModel;
  private Document _nymModel; // not used.
  private MuStateMachine _mach;


  /**
   * Requires two command line args: a resource name, and the name of
   * a file that holds a list of album names, one per line.
   */
  public static final void main(String[] args) {
    if (args.length < 3) {
      System.err.println("Usage: java Mu <nym> <rsrcName> <filename>");
      System.exit(1);
    }
    try {
      Mu m = new Mu(args[0], args[1]);
      m.init(args[2]);
    }
    catch(Exception e) {
      e.printStackTrace();
    }
  }


  public Mu(String nym, String rsrcName) {   
    _mach = new MuStateMachine(rsrcName, nym);
    Thread t = new Thread(_mach, "MuStateMachine");
    t.setDaemon(true);
    t.start();    
    _nym = nym;
  }



  public void init(String albumFile) throws IOException {
    
    _nymModel = new PlainDocument();
    _statusModel = new PlainDocument();

    // 
    // FIX: MyDB maybe should be a TableModel, then I wouldn't have
    // to cast here.
    //
    _db = (MuDBImpl) MuDBFactory.createSampleDB(albumFile, 25);
    _mach.setDatabaseReference(_db);

    _gui = new MuGui("Mu:" + _nym, this, _db, _nymModel, _statusModel);
  }




  /* begin MuController interface */

  public void performSendBroadcast() {    
    MuEvent evt = new MuEventSendBcast(getText(_nymModel));
    _mach.fireEvent(evt);
  }


  public void performPermutePreflevel(int row) {
    
    // FIX: And another reason to make MyDB a TableModel:
    MuDBEntry ent = _db.getDBEntryAtRow(row);
    if (ent == null) {
      System.err.println("*** Mu: BAD ROW " + row);
    }
    else {
      RRMessage.PrefLevel level = ent.getPrefLevel();
    
      if (level == null) {
        level = RRMessage.PrefLevel.NOT_VETTED;
      }
      else if (level.equals(RRMessage.PrefLevel.NOT_VETTED)) {
        level = RRMessage.PrefLevel.KINDA_LIKE_IT;
      }
      else if (level.equals(RRMessage.PrefLevel.KINDA_LIKE_IT)) {
        level = RRMessage.PrefLevel.LOVE_IT;
      }
      else if (level.equals(RRMessage.PrefLevel.LOVE_IT)) {
        level = RRMessage.PrefLevel.NOT_VETTED;
      }
    
      _db.updateRecommendation(ent.getKey(), level);
    }
  }

  /* end MuController interface */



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

}
