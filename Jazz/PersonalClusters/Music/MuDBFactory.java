package Jazz.PersonalClusters.Music;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Random;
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
    MuDBImpl db = null;
    BufferedReader in = null;
    try {
      in = new BufferedReader(new FileReader(file));
      String line = null;
      db = new MuDBImpl();
      Random rand = new Random();
      int count = 0;
      while((line = in.readLine()) != null) {
        if (rand.nextBoolean()) {
          db.addEntry(line.trim(), 
                      pickGenre(rand.nextInt()), 
                      pickPrefLevel(rand.nextInt()));
          ++count;
        }
        if (count > size) {
          break;
        }
      }
    }
    catch(IOException e) {
      throw(e);
    }
    finally {
      if (in != null) {
        try {
          in.close();
        }
        catch(Exception ignore) { }
      }
    }
    return(db);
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


  private static final String pickGenre(int r) {
    switch(Math.abs(r) % 6) {
    case 0:
      return("jazz");
    case 1:
      return("rock");
    case 2:
      return("disco");
    case 3: 
      return("black metal");
    case 4:
      return("mariachi");
    default:
      return("improv");
    }
  }

  private static final RRMessage.PrefLevel pickPrefLevel(int r) {
    switch(Math.abs(r) % 3) {
    case 0:
      return(RRMessage.PrefLevel.NOT_VETTED);
    case 1:
      return(RRMessage.PrefLevel.KINDA_LIKE_IT);
    default:
      return(RRMessage.PrefLevel.LOVE_IT);
    }
  }

}
