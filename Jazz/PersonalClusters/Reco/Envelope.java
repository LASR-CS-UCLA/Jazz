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



/**
 * This class acts as a message interface between Jazz and Reco.  All
 * messages from reco to jazz (and vice versa) go through it.
 *
 *
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class Envelope {
  

  private static DocumentBuilder _xmlBuilder = null;
  private static Transformer _xformer = null;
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

    if (_xmlBuilder == null) {
      throw(new RecoException
            ("No XML Transformer - Unable to create Jazz payload"));
    }
    synchronized(_xformer) {

      // 
      // Build a jazz message
      //
      _jazzmsg = new Message();
      try {
        _jazzmsg.addPayload(XML.toByteArray(msg.toXML(), _xformer));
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
    RecoAddress source = new AddressImpl(jazzMessage.getSrcAddress());
    RRMessage msg = RRMessage.parse(n, source);

    _rrmsg = msg;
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
        throw(new RecoException("XML Parse of Jazz payload failed", e));
      }
      finally {
        in = null;
      }
    }
  }

}//end class "Envelope"
