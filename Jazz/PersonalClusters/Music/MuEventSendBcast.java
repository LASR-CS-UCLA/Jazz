package Jazz.PersonalClusters.Music;

/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class MuEventSendBcast extends MuEvent { 

  private String _nym;


  public MuEventSendBcast(String nym) {
    _nym = nym;
  }


  public void dispatch(MuStateMachine mach) throws Exception { 
    mach.handleSendBcast(this);
  }


  public String getNym() {
    return(_nym);
  }

}
