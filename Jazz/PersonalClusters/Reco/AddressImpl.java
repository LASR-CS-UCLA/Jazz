package Jazz.PersonalClusters.Reco;



/**
 * Placehoder -- until I figure out how to deal with addresses.
 *
 * @author mathiask@cs.ucla.edu
 */
class AddressImpl implements RecoAddress {

  private String _nym;
  private byte[] _jazz;


  /**
   * Placeholder for the broadcast address: I'm not sure yet how
   * addresses will work.
   *
   * This address has to make sense to jazz.
   */
  public static RecoAddress BCAST_ADDR =
    new RecoAddress() {
      public String getPseudonym() {
        return("*");
      }      
      public byte[] getJazzAddress() {
        // What is the jazz b'cast address?
        return(null);
      }
      public void setPseudonym(String s) { }
      public String toString() {
        return(getPseudonym());
      }
    };


  public AddressImpl(byte[] jazzaddr) {
    _jazz = new byte[jazzaddr.length];
    System.arraycopy(jazzaddr, 0, _jazz, 0, _jazz.length);
  }


  public AddressImpl(String nym) {
    _nym = nym;
  }


  public byte[] getJazzAddress() { 
    byte[] tmp = new byte[_jazz.length];
    System.arraycopy(_jazz, 0, tmp, 0, tmp.length);     
    return(tmp);
  }


  public String getPseudonym() {
    return(_nym);
  }


  public String toString() {
    return(getPseudonym());
  }


  public void setPseudonym(String nym) {
    _nym = nym;
  }

    
}//end class "AddressImpl"
