package Jazz.PersonalClusters.Music;


import Jazz.PersonalClusters.Reco.RRMessage;
import java.io.IOException;



/**
 * Create a bogus DB from a list of album names.
 *
 * @author mathiask@cs.ucla.edu 
 */
public class MuDBFactory {


  /**
   * Create a database with sample data from the given file.
   */
  public static MuDB createSampleDB(String file, int size) 
    throws IOException 
  {
    return(null);
  }


  /**
   * { ALBUM, GENRE, PREFLEVEL }
   */
  public static MuDB createRawDB(Object[] data) {
    MuDBImpl db = new MuDBImpl();
    for(int i=0; i < (data.length / 3); ++i) {
      db.addEntry(data[i*3].toString(), 
                  data[(i*3)+1].toString(), 
                  (RRMessage.PrefLevel) data[(i*3)+2]);
    }
    return(db);
  }

}
