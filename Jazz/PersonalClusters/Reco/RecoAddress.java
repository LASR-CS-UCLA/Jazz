package Jazz.PersonalClusters.Reco;


/**
 * An opaque data structure used by the RecoAgent to keep track of
 * addresses.
 */
public interface RecoAddress { 


  /**
   * The reco system works with pseudonyms.
   *
   * @return the pseudonmy attached to this address.
   */
  String getPseudonym();


  /**
   * Check if this is the broadcast address.
   *
   * @return true if this is the broadcast address.
   */
  boolean isBroadcast();

}
