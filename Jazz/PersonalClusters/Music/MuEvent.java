package Jazz.PersonalClusters.Music;



/**
 * Superclass for all the MuEvent types.  These are used to drive the
 * state machine.
 *
 * @author mathiask@cs.ucla.edu 
 */
public abstract class MuEvent { 

  // TODO: Use more specific exception
  public abstract void dispatch(MuStateMachine mach) throws Exception;

}
