package Jazz.PersonalClusters.Reco;



/**
 * Placehoder -- until I figure out how to deal with addresses.
 *
 * @author mathiask@cs.ucla.edu
 */
class AddressImpl implements RecoAddress {

  private String _nym;


  public AddressImpl(String nym) {
    _nym = nym;
  }

  public String getPseudonym() {
    return(_nym);
  }

  public String toString() {
    return(getPseudonym());
  }
    
}//end class "AddressImpl"
