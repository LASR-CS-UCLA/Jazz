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

  byte[] getJazzAddress();

  void setPseudonym(String nym);

}
