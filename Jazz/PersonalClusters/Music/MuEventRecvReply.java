package Jazz.PersonalClusters.Music;

import Jazz.PersonalClusters.Reco.RRData;


/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class MuEventRecvReply extends MuEvent { 

  private RRData _msg;
  
  public MuEventRecvReply(RRData reply) {
    _msg = reply;
  }

  public void dispatch(MuStateMachine mach) throws Exception { 
    mach.handleRecvReply(this);
  }


  public RRData getReply() {
    return(_msg);
  }

}
