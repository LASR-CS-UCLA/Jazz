package Jazz.PersonalClusters.Music;

import Jazz.PersonalClusters.Reco.RRData;


/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class MuEventRecvBcast extends MuEvent { 

  private RRData _msg;
  
  public MuEventRecvBcast(RRData bcast) {
    _msg = bcast;
  }

  public void dispatch(MuStateMachine mach) throws Exception { 
    mach.handleRecvBcast(this);
  }


  public RRData getBroadcast() {
    return(_msg);
  }

}
