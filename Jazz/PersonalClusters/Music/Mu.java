package Jazz.PersonalClusters.Music;



import javax.swing.text.Position;
import javax.swing.text.BadLocationException;
import Jazz.PersonalClusters.Reco.RRMessage;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;


/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class Mu implements MuController {


  private MuGui _gui;
  private MuDBImpl _db;
  private Document _nymModel;
  private Document _statusModel;
  private MuStateMachine _mach;


  public static final void main(String[] args) {
    try {
      Mu m = new Mu();
      m.init();
    }
    catch(Exception e) {
      e.printStackTrace();
    }
  }


  public Mu() {   
    _mach = new MuStateMachine();
    Thread t = new Thread(_mach, "MuStateMachine");
    t.setDaemon(true);
    t.start();    
  }



  public void init() {
    
    _nymModel = new PlainDocument();
    _statusModel = new PlainDocument();

    // 
    // FIX: MyDB maybe should be a TableModel, then I wouldn't have
    // to cast here.
    //
    _db = (MuDBImpl) MuDBFactory.createRawDB
      (new Object[]{
        "Purple Rain", "rock", RRMessage.PrefLevel.LOVE_IT,
        "Push", "jazz", RRMessage.PrefLevel.LOVE_IT,
        "Uuurk", "improv", RRMessage.PrefLevel.LOVE_IT,
        "Rain Dogs", "rock", RRMessage.PrefLevel.LOVE_IT,
        "Unhammerlike", "disco", RRMessage.PrefLevel.LOVE_IT,
      });
        

    _gui = new MuGui("Mu", this, _db, _nymModel, _statusModel);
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
