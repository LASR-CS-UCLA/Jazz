package Jazz.PersonalClusters.Music;

import Jazz.PersonalClusters.Reco.RRQuery;

/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class MuEventRecvQuery extends MuEvent { 


  private RRQuery _query;

  public MuEventRecvQuery(RRQuery q) {
    _query = q;
  }


  public void dispatch(MuStateMachine mach) throws Exception { 
    mach.handleRecvQuery(this);
  }


  public RRQuery getQuery() {
    return(_query);
  }

}
