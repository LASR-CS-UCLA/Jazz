package Jazz.PersonalClusters.Reco;

import java.io.ByteArrayInputStream;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import java.io.InputStream;
import Jazz.Message.Message;
import Jazz.Util.Utilities;



/**
 * This class acts as a message interface between Jazz and Reco.  All
 * messages from reco to jazz (and vice versa) go through it.
 *
 *
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class Envelope {
  

  private static DocumentBuilder _xmlBuilder;
  private static Transformer _xformer;
  private static int _nextid = 1;


  /*
   * Class initialization.  Will throw a runtime exception if no XML
   * builder is available.
   */
  static {
    try {
      _xmlBuilder = XML.createLenientBuilder();
    }
    catch(XML.XMLException e) {
      throw(new RuntimeException("Envelope create error!  No XML builder!"));
    }

    try {
      TransformerFactory fac = TransformerFactory.newInstance();
      _xformer = fac.newTransformer();
    }
    catch(TransformerConfigurationException e) {
      throw(new RuntimeException("Envelope create error!  No XML transformer"));
    }
  }


  private static synchronized int nextEnvelopeID() {
    int id = _nextid;
    if (id >= Integer.MAX_VALUE) {
      id = 1;
    }
    else {
      ++_nextid;
    }
    return(id);
  }




  private String _id;
  private RRMessage _rrmsg;
  private Message _jazzmsg;

  private boolean _notificationHack = false;


  public static Envelope notificationEnvelope() {
    Envelope e = new Envelope();
    e._notificationHack = true;  
    return(e);
  }

  public boolean isNotification() {
    return(_notificationHack);
  }
  

  /**
   * RECO to JAZZ.
   *
   * @param addr the destination address.
   * @param msg the message to send.
   *
   * @return a new envelope ready to be delivered to Jazz.
   *
   * @throws RecoException if something goes wrong with conversion
   * to Jazz format.
   */
  public static Envelope enclose(RecoAddress addr, RRMessage msg)
    throws RecoException
  {
    /* Assert: addr != null */
    if (addr == null) {
      throw(new RuntimeException
            ("Passed null address to Envelope.enclose(r->j)"));
    }

    Envelope env = new Envelope(addr, msg);
    return(env);
  }



  /**
   * JAZZ to RECO
   *
   * @param jazzMessage the jazz message.
   * @return a new envelope ready to be delivered to Reco.
   */
  public static Envelope enclose(Message jazzMessage) throws RecoException {
    return(new Envelope(jazzMessage));
  }


  public String getID() {
    return(_id);
  }


  public Message getJazzMessage() {
    return(_jazzmsg);
  }


  public RRMessage getRRMessage() {
    return(_rrmsg);
  }



  /**
   * Constructor to create an Envelope for a message that
   * is going from RECO to JAZZ.
   *
   * @param addr the destination address
   * @param msg the message for jazz.
   */
  private Envelope(RecoAddress addr, RRMessage msg) throws RecoException 
  {
    init();

    if (_xformer == null) {
      throw(new RecoException
            ("No XML Transformer - Unable to create Jazz payload"));
    }
    synchronized(_xformer) {

      // 
      // Build a jazz message
      //
      _jazzmsg = JazzResourceMessageHandler.createJazzQuery(addr);
      Utilities.status("Envelope: created Jazz message: " + _jazzmsg);
      try {
        byte[] ba = XML.toByteArray(msg.toXML(), _xformer);
        _jazzmsg.addPayload(ba);
      }
      catch(XML.XMLException e) {
        throw(new RecoException
              ("Failed to convert RRMessage to byte array", e));
      }
    }
  }


  /**
   * Constructor to create an Envelope for a message that
   * is going from JAZZ to RECO.
   *
   * @param msg the message for RECO.
   */
  private Envelope(Message jazzMessage) throws RecoException {
    init();

    byte[] payload = jazzMessage.getPayload();
    Document dom = parseXML(payload);    
    Node n = dom.getDocumentElement();

    /*
     * At this point we know the jazz source address, but not the nym
     * since that is encoded in the message and we are pretending we
     * don't know anything about that here.  The parse() method in
     * RRMessage will associate the nym with the address.
     */
    RecoAddress source = 
      RecoResolver.getInstance().lookup(jazzMessage.getSrcAddress());

    RRMessage msg = RRMessage.parse(n, source);

    _rrmsg = msg;
  }



  /**
   * Notification hack.
   */
  private Envelope() {
    init();
  }


  /**
   * Common initializaion routine.
   */
  private void init() {
    _id = "E" + nextEnvelopeID();
  }



  /**
   * Parse XML or throw.
   *
   *
   * @param buf some buffer containing XML.
   * @return XML Document
   */
  private Document parseXML(byte[] buf) 
    throws RecoException
  {
    if (_xmlBuilder == null) {
      throw(new RecoException("No XML Factory - Unable to parse message."));
    }
    InputStream in = new ByteArrayInputStream(buf);
    synchronized(_xmlBuilder) {
      try {
        Document dom = XML.parse(_xmlBuilder, in);
        return(dom);
      }
      catch(XML.XMLException e) {
        e.printStackTrace();
        throw(new RecoException
              ("XML Parse of Jazz payload failed (Envelope.parseXML)", e));
      }
      finally {
        in = null;
      }
    }
  }


  private static final void debug(byte[] arr) {
    StringBuffer buf = new StringBuffer();
    for(int i=0; i < arr.length; ++i) {
      buf.append(Byte.toString(arr[i])).append(" ");
      if ((i % 16) == 0) {
        buf.append("\n");
      }
    }
    System.err.println(buf.toString());
  }

}//end class "Envelope"
