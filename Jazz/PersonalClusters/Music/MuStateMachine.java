package Jazz.PersonalClusters.Music;

import java.util.List;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.HashSet;
import Jazz.PersonalClusters.Reco.RecoAgent;
import Jazz.PersonalClusters.Reco.RRData;
import Jazz.PersonalClusters.Reco.RRMessage;
import Jazz.PersonalClusters.Reco.Recommendation;
import Jazz.PersonalClusters.Reco.RRQuery;
import Jazz.PersonalClusters.Reco.RecoException;
import Jazz.PersonalClusters.Reco.RecoHandlerException;
import Jazz.PersonalClusters.Reco.RecoListener;
import Jazz.PersonalClusters.Reco.RecoAddress;
import Jazz.PersonalClusters.Reco.XML;
import Jazz.Resource.ResourceAgent;
import org.w3c.dom.Node;



/**
 * Single threaded state machine for the Music app.  This runs on
 * MuEvent objects.
 *
 *
 * @author mathiask@cs.ucla.edu 
 */
public class MuStateMachine implements Runnable, RecoListener {


  /**
   * Private MuEvent class as we are the only class from which a query
   * can originate.
   */
  private class MuEventSendQuery extends MuEvent {
    private String __targnym;
    private RecoAddress __targ;

    public MuEventSendQuery(String targetNym,
                            RecoAddress targetAddress) 
    {
      __targnym = targetNym;
      __targ = targetAddress;
    }
    public void dispatch(MuStateMachine mach) throws Exception {
      mach.handleSendQuery(this);
    }
    public String getTargetNym() {
      return(__targnym);
    }
    public RecoAddress getTargetAddress() {
      return(__targ);
    }
  }//end class "MuEventSendQuery"


  private static final String DOMAIN = "music";
  private static final String TYPE_ID = "music:album";


  //
  // How long to wait before querying someone twice.
  //
  // 10 mins 
  private static final long TIMEOUT = 600000;


  private LinkedList _eventQ;
  private RecoAgent _reco;
  private MuDB _db;
  private String _nym;

  // maps nyms to Longs (time of last query)
  private HashMap _contacts;




  public MuStateMachine(String resourceName, String nym) {
    _eventQ = new LinkedList();
    _nym = nym;
    _contacts = new HashMap();
    _reco = RecoAgent.getInstance();

    // connect reco to jazz.
    ResourceAgent ra = ResourceAgent.create(resourceName);
    if (ra == null) {
      throw(new RuntimeException("Unable to load reco_agent Jazz interface"));
    }

    _reco.setMessageHandler(ra.getMessageHandler());

    _reco.addRecoListener(DOMAIN, this);
  }



  public void run() {
    try {
      while(true) {
        MuEvent evt = null;
        synchronized(_eventQ) {
          if (_eventQ.isEmpty()) {
            _eventQ.wait();
          }
          if (!_eventQ.isEmpty()) {
            evt = (MuEvent) _eventQ.removeFirst();
          }
        }
        if (evt != null) {
          try {
            evt.dispatch(this);
          }
          catch(Exception e) {
            // TODO: report to user
            debug("Dispatch error!");
            e.printStackTrace();
          }
        }
      }
    }
    catch(Exception e) {
      e.printStackTrace();
    }
  }



  public void setDatabaseReference(MuDB db) {
    _db = db;
  }    


  public void fireEvent(MuEvent e) {
    synchronized(_eventQ) {
      _eventQ.addLast(e);
      _eventQ.notify();
    }
  }


  

  /**
   * This should only be called by our private dispatch thread via the
   * dispatch method in MuEvent.
   */
  public void handleSendQuery(MuEventSendQuery e) throws Exception {
    //
    // Extract nym to send to from param.
    // Ask RecoAgent to send a query.
    // Update query time in our contact list.  Or maybe we should
    // do that when we get a reply?
    //
    

    // FIX: What is the proper way to know my nym?
    RRQuery q = new RRQuery(_nym, DOMAIN);
    q.addPrefLevel(RRMessage.PrefLevel.LOVE_IT);
    q.addPrefLevel(RRMessage.PrefLevel.KINDA_LIKE_IT);


    //
    // Now we query the database for all album reviewed by 
    // the SELF entity, and see what genre is popular.
    //
    String genre = null;
    HashMap genres = new HashMap();
    List results = 
      getDatabase().searchByRecommender(getDatabase().getSelfName());
    for(Iterator i = results.iterator(); i.hasNext(); ) {
      MuDBEntry ent = (MuDBEntry) i.next();
      genre = ent.getGenre();
      if (genre == null) {
        continue;
      }
      Integer count = (Integer) genres.get(ent.getGenre());
      if (count == null) {
        count = new Integer(0);
      }
      count = new Integer(count.intValue() + 1);
      genres.put(genre, count);
    }
    
    int max = 0;
    genre = null;
    for(Iterator itr = genres.keySet().iterator(); itr.hasNext(); ) {
      String k = (String) itr.next();
      if (genre == null) {
        genre = k;
        max = ((Integer) genres.get(k)).intValue();
      }
      else {
        int i = ((Integer) genres.get(k)).intValue();
        if (i > max) {
          max = i;
          genre = k;
        }
      }
    }

    debug("Determined most popular genre to be: " + genre);


    // 
    // Now configure the query
    //
    q.setIncludeXML("<music:genre>" + genre + "</music:genre>\n");
    
    _reco.sendQuery(q, e.getTargetAddress());
    noteQuerySent(e.getTargetAddress().getPseudonym());
  }


  /**
   * This should only be called by our private dispatch thread via the
   * dispatch method in MuEvent.
   */
  public void handleRecvQuery(MuEventRecvQuery e) throws Exception {
    //
    // If the nym in 'e' is "ours" (or has this already been checked?)
    // Search our database for proper entries
    // Generate a return message
    // Tell RecoAgent to send return message
    //

    RRQuery query = e.getQuery();


    //
    // This should be a node we created in sendQuery
    //
    Node node = query.getIncludePayload();
    String genre = XML.getTagValue(node);
    if (genre == null) {
      debug("Null genre in query, ignoring query.");
    }
    else {
      List results = getDatabase().searchByGenre(genre);
      if (results.isEmpty()) {
        debug("Query returned no results");
      }        
      for(Iterator i = results.iterator(); i.hasNext(); ) {
        MuDBEntry entry = (MuDBEntry) i.next();
        if (query.isDesiredPrefLevel(entry.getPrefLevel())) {
          RRData reply = new RRData(_nym, DOMAIN);
          StringBuffer xml = new StringBuffer();
          xml.append("<album>\n");
          xml.append("<name>").append(entry.getAlbumName()).append("</name>\n");
          xml.append("<genre>").append(entry.getGenre()).append("</genre>\n");
          xml.append("</album>");
          reply.addRecommendation(entry.getPrefLevel(), TYPE_ID, xml.toString());
          debug("Sending reply...");
          _reco.sendReply(query, reply);        
        }
      }
    }    
  }
  

  /**
   * This should only be called by our private dispatch thread via the
   * dispatch method in MuEvent.
   *
   * <P>
   *
   * The user has requested a brodcast to be sent.  
   */
  public void handleSendBcast(MuEventSendBcast e) throws Exception {

    List pop = getDatabase().searchForPopular(5);
    debug("Got " + pop.size() + " items to broadcast from database");

    //
    // Due to limit in UDP packet length (we think to 1024 bytes)
    // I'll just send each item one by one.
    //
    for(Iterator i = pop.iterator(); i.hasNext(); ) {
      RRData bcast = new RRData(_nym, DOMAIN);
      MuDBEntry ent = (MuDBEntry) i.next();
      StringBuffer xml = new StringBuffer();
      xml.append("<album>\n");
      xml.append("<name>").append(ent.getAlbumName()).append("</name>\n");
      xml.append("<genre>").append(ent.getGenre()).append("</genre>\n");
      xml.append("</album>");
      bcast.addRecommendation(ent.getPrefLevel(), TYPE_ID, xml.toString());
      _reco.sendBroadcast(bcast);
    }
  }


  /**
   * This should only be called by our private dispatch thread via the
   * dispatch method in MuEvent.
   *
   * <p>
   *
   *
   */
  public void handleRecvReply(MuEventRecvReply e) throws Exception {
    //
    // TODO: did we really send a query?
    //
    debug("Received a reply");
    RRData reply = e.getReply();
    addToContacts(reply.getNym());
    consumeData(reply);
  }



  /**
   * This should only be called by our private dispatch thread via the
   * dispatch method in MuEvent.
   *
   * <p>
   *
   * This deals with a broadcast.  We note the nym of the sender, and
   * if we haven't queried it lately, we will schedule a query to the
   * sender.  We also check the broadcast data, and update or add
   * entries to our database.
   *
   */
  public void handleRecvBcast(MuEventRecvBcast e) throws Exception {

    RRData bcast = e.getBroadcast();
    String nym = bcast.getNym();
    addToContacts(nym);

    consumeData(bcast);
    
    if (shouldQueryContact(nym)) {
      //
      // TODO: Should not send multiple queries.
      //
      MuEvent evt = new MuEventSendQuery(nym, 
                                         bcast.getSourceAddress());
      fireEvent(evt);
    }
    else {
      debug("Already queried " + nym + ", skipping...");
    }
  }




  private void consumeData(RRData data) {
    debug("Processing data recieved in message");
    String nym = data.getNym();
    for(int i=0; i < data.getListSize(); ++i) {
      Recommendation meta = data.getRecommendation(i);
      if (isNotVetted(meta.getPrefLevel())) {
        debug("Skipping recommendation since it has not been vetted");
        continue;
      }
      
      //
      // This is a node that was created above in handleSendData, or
      // in RecvQuery
      //
      Node n = data.getDomainObjectByID(meta.getObjectID());
      String albumName = XML.getTagValue(n, "name");
      String genre = XML.getTagValue(n, "genre");

      if ((albumName == null) || (genre == null)) {
        debug("Malformed domain XML: album or genre is null");
        continue;
      }

      MuDBEntry entry = getDatabase().searchForAlbum(albumName);
      if (entry != null) {
        //
        // It is already in our database, update it if the recommendation
        // is higher than what we have.
        //
        if (meta.getPrefLevel().isHigherThan(entry.getPrefLevel())) {
          debug("Updating db info for: " + albumName);
          getDatabase().updateRecommendation(entry.getKey(), 
                                             nym, 
                                             meta.getPrefLevel());
        }
      }
      else {
        //
        // It is not in our database, add it.
        //
        debug("Adding entry to db: " + albumName);
        getDatabase().addEntry(albumName, genre, nym, meta.getPrefLevel());
      }
    }
  }





  /* begin RecoListener interface */

  public void handleRecoReply(RRData reply) throws RecoHandlerException {
    if (isMyNym(reply.getNym())) {
      debug("Discarding message I sent");
    }
    else {
      debug("We have a reply message from RECO");
      MuEvent event = new MuEventRecvReply(reply);
      fireEvent(event);
    }
  }

  public void handleRecoBroadcast(RRData bcast) throws RecoHandlerException {
    if (isMyNym(bcast.getNym())) {
      debug("Discarding broadcast I sent");
    }
    else {
      debug("Broadcast message recieved from RECO");
      MuEvent event = new MuEventRecvBcast(bcast);
      fireEvent(event);
    }
  }

  public void handleRecoQuery(RRQuery query) throws RecoHandlerException {
    if (isMyNym(query.getNym())) {
      debug("Discarding query I sent");
    }
    else {
      debug("Query recieved from RECO");
      MuEvent event = new MuEventRecvQuery(query);
      fireEvent(event);
    }
  }

  public void handleClusterDetect() throws RecoHandlerException {
    debug("Cluster detect alarm from RECO");
    MuEvent evt = new MuEventSendBcast(_nym);
    fireEvent(evt);
  }

  /* end RecoListener interface */




  private MuDB getDatabase() {
    if (_db == null) {
      throw
        (new RuntimeException("Error: Must set database before calling this"));
    }
    return(_db);
  }


  private boolean isMyNym(String nym) {
    return(_nym.equals(nym));
  }




  private void debug(String msg) {
    System.out.println("MuStateMachine: " + msg);
  }


  /** 
   * Add the nym to the contact list if it is not there already.
   */
  private void addToContacts(String nym) {
    synchronized(_contacts) {
      if (! _contacts.containsKey(nym)) {
        _contacts.put(nym, new Long(0));
      }
    }
  }


  /**
   * Check the contact list to see if we should query this 
   * nym.
   */
  private boolean shouldQueryContact(String nym) {
    long now = System.currentTimeMillis();
    synchronized(_contacts) {
      Long time = (Long) _contacts.get(nym);
      return((now - time.longValue()) > TIMEOUT);
    }
  }

  private void noteQuerySent(String nym) {
    long now = System.currentTimeMillis();
    synchronized(_contacts) {
      debug("Updating contact time for " + nym);
      _contacts.put(nym, new Long(now));
    }
  }


  private boolean isNotVetted(RRMessage.PrefLevel level) {
    return(level.equals(RRMessage.PrefLevel.NOT_VETTED));
  }



}//end class
