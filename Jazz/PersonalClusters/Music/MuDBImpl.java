package Jazz.PersonalClusters.Music;


import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;
import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.LinkedList;
import Jazz.PersonalClusters.Reco.RRMessage;
import Jazz.PersonalClusters.Reco.RRMessage.PrefLevel;





/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class MuDBImpl implements MuDB, TableModel {


  private static final String SELF = "*ME*";


  private class Entry implements MuDBEntry {

    private String _album;
    private String _genre;
    private String _recommender;
    private RRMessage.PrefLevel _preflevel;
    private long _timestamp;

    public Entry(String album, 
                 String genre, 
                 RRMessage.PrefLevel level)
    {
      this(album, genre, level, SELF);
    }

    public Entry(String album, 
                 String genre, 
                 RRMessage.PrefLevel level,
                 String recommender)
    {
      _album = album;
      _genre = genre;
      if (level == null) {
        _preflevel = RRMessage.PrefLevel.NOT_VETTED;
      }
      else {
        _preflevel = level;
      }
      _recommender = recommender;
      _timestamp = System.currentTimeMillis();
    }


    /**
     * Copy constructor.
     */
    public Entry(Entry e, 
                 String recommender, 
                 RRMessage.PrefLevel level) 
    {
      _album = e.getAlbumName();
      _genre = e.getGenre();
      _preflevel = level;
      _recommender = recommender;
      _timestamp = System.currentTimeMillis();      
    }


    public String getAlbumName() {
      return(_album);
    }
    public String getGenre() {
      return(_genre);
    }
    public String getRecommender() {
      return(_recommender);
    }
    public String getPrefLevelAsString() {
      return(_preflevel.toPrettyString());
    }
    public RRMessage.PrefLevel getPrefLevel() {
      return(_preflevel);
    }
    public boolean isHighestPrefLevel() {
      return((_preflevel != null) && 
             (_preflevel.equals(RRMessage.PrefLevel.LOVE_IT)));
    }
    public Object getKey() {
      return(_album);
    }
    public String toString() {
      return("Entry: { " + _album + ", " + 
             _genre + ", " + 
             _recommender + ", " + 
             _preflevel + " }");
    }
  }//end class "Entry"



  private static String[] COLUMN_NAMES = 
  {
    "Album", 
    "Genre",
    "Recommender", 
    "Pref Level"
  };



  private AbstractTableModel _model = 
    new AbstractTableModel() {
      public String getColumnName(int col) { 
        return COLUMN_NAMES[col];
      }
      public int getRowCount() { 
        return getDBSize();
      }
      public int getColumnCount() { 
        return COLUMN_NAMES.length; 
      }
      public Object getValueAt(int row, int col) {         
        Entry e = findDBEntryByIndex(row);
        if (e != null) {
          switch(col) {
          case 0:
            return(e.getAlbumName());
          case 1:
            return(e.getGenre());
          case 2:
            return(e.getRecommender());
          case 3:
            return(e.getPrefLevelAsString());
          default:
            return(null);
          }
        }
        return(null);
      }
      public boolean isCellEditable(int row, int col) { 
        return false; 
      }
      public void setValueAt(Object value, int row, int col) {
        //
        // We do not support updating table data via the table model
        // interface.  You must use the DB interface.
        //
        System.err.println("*** BAD CALL TO MuDBImpl.setValueAt() ***");
        //        rowData[row][col] = value;
        //        fireTableCellUpdated(row, col);
      }
    };


  
  private LinkedHashMap _db;




  public MuDBImpl() {
    _db = new LinkedHashMap();
  }




  /* begin MuDB interface */

  public List searchByGenre(String genre) {
    ArrayList result = new ArrayList();
    synchronized(_db) {
      for(Iterator i = _db.entrySet().iterator(); i.hasNext(); ) {
        Map.Entry e = (Map.Entry) i.next();
        Entry ent = (Entry) e.getValue();
        if (ent.getGenre().equals(genre)) {
          result.add(ent);
        }
      }
    }
    return(result);
  }


  /**
   * Popular means: has highest preflevel.
   */
  public List searchForPopular(int max) {
    //
    // Attempt to return the last 'max' items with the highest
    // preflevel from our database.
    //
    LinkedList result = new LinkedList();
    synchronized(_db) {
      for(Iterator i = _db.entrySet().iterator(); i.hasNext(); ) {
        Map.Entry e = (Map.Entry) i.next();
        Entry ent = (Entry) e.getValue();
        if (ent.isHighestPrefLevel()) {
          result.addFirst(ent);
        }
      }
    }
    while(result.size() > max) {
      result.removeLast();
    }
    return(result);
  }


  public MuDBEntry searchForAlbum(String name) {
    synchronized(_db) {
      return((MuDBEntry) _db.get(name));
    }
  }
    

  public MuDBEntry addEntry(String album, 
                            String genre, 
                            RRMessage.PrefLevel preflevel) 
  {
    Entry ent = new Entry(album, genre, preflevel);
    addEntry(ent);
    return(ent);
  }


  public MuDBEntry addEntry(String album, 
                            String genre, 
                            String recommender,
                            RRMessage.PrefLevel preflevel) 
  {
    Entry ent = new Entry(album, genre, preflevel, recommender);
    addEntry(ent);
    return(ent);
  }


  public void updateRecommendation(Object key, 
                                   RRMessage.PrefLevel level) 
  {
    updateRecommendation(key, SELF, level);
  }


  public void updateRecommendation(Object key, 
                                   String name,
                                   RRMessage.PrefLevel level)
  {
    // I know the key is 'album'
    Entry ent = null;
    synchronized(_db) {
      ent = (Entry) _db.get(key);
    }
    if (ent == null) {
      throw(new RuntimeException("Uh oh: Attempt to update an unknown entry"));
    }
    boolean changed = 
      ((ent.getRecommender() == null) ||
       (!ent.getRecommender().equals(name)) ||
       (ent.getPrefLevel() == null) ||
       (!ent.getPrefLevel().equals(level)));


    if (changed) {
      Entry updated = new Entry(ent, name, level);
      replaceEntry(key, updated);
    }
  }


  public MuDBEntry getDBEntryAtRow(int row) {
    return(findDBEntryByIndex(row));
  }


  public String getSelfName() {
    return(SELF);
  }


  public List searchByRecommender(String reconame) {
    ArrayList result = new ArrayList();
    synchronized(_db) {
      for(Iterator i = _db.entrySet().iterator(); i.hasNext(); ) {
        Map.Entry ent = (Map.Entry) i.next();
        Entry entry = (Entry) ent.getValue();
        if (reconame.equals(entry.getRecommender())) {
          result.add(entry);
        }
      }
    }
    return(result);
  }

  /* end MuDB interface */



  /* begin TableModel interface */

  public int getRowCount() {
    return(_model.getRowCount());
  }

  public int getColumnCount() {
    return(_model.getColumnCount());
  }

  public String getColumnName(int columnIndex) {
    return(_model.getColumnName(columnIndex));
  }

  public Class getColumnClass(int columnIndex) {
    return(_model.getColumnClass(columnIndex));
  }

  public boolean isCellEditable(int rowIndex, int columnIndex) {
    return(_model.isCellEditable(rowIndex, columnIndex));
  }

  public Object getValueAt(int rowIndex, int columnIndex) {
    return(_model.getValueAt(rowIndex, columnIndex));
  }

  public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
    _model.setValueAt(aValue, rowIndex, columnIndex);
  }

  public void addTableModelListener(TableModelListener l) {
    _model.addTableModelListener(l);
  }

  public void removeTableModelListener(TableModelListener l) {
    _model.removeTableModelListener(l);
  }
  
  /* end TableModel interface */

  


  private Entry findDBEntryByIndex(int idx) {
    Entry result = null;
    int x = 0;
    synchronized(_db) {
      for(Iterator i = _db.entrySet().iterator(); i.hasNext(); ) {
        Object o = i.next();
        if (x == idx) {
          Map.Entry ent = (Map.Entry) o;
          result = (Entry) ent.getValue();
          break;
        }
        ++x;        
      }
    }
    return(result);
  }


  private int getDBSize() {
    synchronized(_db) {
      return(_db.size());
    }
  }


  private void addEntry(Entry ent) {
    synchronized(_db) {
      _db.put(ent.getKey(), ent);
      _model.fireTableRowsInserted(0, _db.size() - 1);
    }
  }



  private void replaceEntry(Object key, Entry replacement) {
    synchronized(_db) {
      if (_db.containsKey(key)) {
        int x = 0;
        for(Iterator i = _db.entrySet().iterator(); i.hasNext(); ) {
          Map.Entry e = (Map.Entry) i.next();
          if (key.equals(e.getKey())) {
            e.setValue(replacement);
            _model.fireTableRowsUpdated(x, x);
            break;
          }
          ++x;
        }
      }
    }
  }



}
