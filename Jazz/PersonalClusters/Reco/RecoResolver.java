package Jazz.PersonalClusters.Reco;

import java.util.HashMap;




/**
 * Manages name resolution in the reco system.  The reco system uses
 * pseudonyms, the jazz system uses byte arrays.
 *
 *
 * @author mathiask@cs.ucla.edu 
 */
public class RecoResolver {

  
  private static RecoResolver _instance = null;
  private static final byte[] _lock = new byte[0];

  private static final String DEF_NYM = "*";

  private static HashMap _locals;
  


  /**
   * Get the singleton instance of this class.
   */
  public static RecoResolver getInstance() {
    if (_instance == null) {
      synchronized(_lock) {
        if (_instance == null) {
          _instance = new RecoResolver();
        }
      }
    }
    return(_instance);
  }
    


  /**
   * Get the default local address.
   */
  public RecoAddress getLocalAddress() throws RecoException {
    return(getLocalAddress(DEF_NYM));
  }


  /**
   * Get the default local address with a given pseudonym.
   */
  public RecoAddress getLocalAddress(String nym) throws RecoException {
    RecoAddress addr = null;
    synchronized(_locals) {
      addr = (RecoAddress) _locals.get(nym);
      if (addr == null) {
        addr = new AddressImpl(null, nym);
        _locals.put(nym, addr);
      }
    }
    return(addr);      
  }


  /**
   * Lookup an address based on a pseudonym.  This will return
   * null if the address is unknown.
   *
   * @return a RecoAddress object or null.
   */
  public RecoAddress lookup(String nym) {
    // TODO: Use a table
    return(new AddressImpl(null, nym));    
  }


  /**
   * Lookup an addrres based on a jazz address.  This never returns
   * null; a new address will be created if one is not already present
   * in our table.
   *
   * @return a RecoAddress object.
   */
  public RecoAddress lookup(byte[] jazzAddress) {
    // TODO: Use a table.
    return(new AddressImpl(jazzAddress));
  }



  /**
   * Create an address from an existing address.
   *
   * @param addr the old address.
   * @param nym a nym to associate with the old address.
   *
   * @return a new address (old address plus the new nym).
   */
  public RecoAddress createAddress(RecoAddress addr, String nym) {
    AddressImpl impl = new AddressImpl(addr.getJazzAddress(), nym);
    return(impl);
  }



  /**
   * Private constructor to enforce singleton nature of this class.
   */
  private RecoResolver() {
    _locals = new HashMap(4);
    _locals.put(DEF_NYM, new AddressImpl());
  }




}//end class
