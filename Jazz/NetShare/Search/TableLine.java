package Jazz.NetShare.Search;

import com.sun.java.util.collections.*;
import java.util.StringTokenizer;
import com.limegroup.gnutella.*;
import Jazz.NetShare.*;
import com.limegroup.gnutella.util.*;
import com.limegroup.gnutella.xml.*;
import java.io.IOException;

/** 
 * The underlying model for one line of a result table. These are also nodes in
 * the JTree backing the JTreeTable.  Leaf nodes represent a single result from
 * a single host.  Non-leaf nodes represent groups of similar results.  A
 * special non-leaf node also exists to represent the root of all searches.<p>
 *
 * Design note: this class has a minimal set of methods and package access
 * variables.  This is intentional.  Because ResultTableModel must implement
 * many TreeModel methods like getChild(Object node, int i), it made sense to 
 * put all such methods in that class.  So if the representation of TableLine
 * changes, the changes will be localized in ResultTableModel.<p>
 *
 * <b>This class is not thread-safe.  A TableLine should only be used by
 * one thread.</b>
 */
public class TableLine {
    ///////////////////////  Invisible Properties ///////////////////////
    Integer size;
    byte[] clientGUID;
    Long index;

    /** The processed version of the filename used for approximate matching.
     *  Not allocated until a match must be done.  The assumption here is that
     *  all matches will use the same ApproximateMatcher.  TODO3: when we move
     *  to Java 1.3, this should be a weak reference so the memory is reclaimed
     *  after GC. */
    private String processedFilename=null;

    /** If children==null, this has no children.  Otherwise its children are
     *  similar TableLine's.  Also, the top-most result node has a list of all
     *  children.  */
    volatile List /* of TableLine */ children;
    /** 
     * If this is not root, then this is the childName'th child of its parent, 
     *  i.e., parent.getChildAt(childName)==this. */
    int childName=0;


    ////////////////////////  Visible Properties ///////////////////////
    //Assumption: we don't need to distinguish "a." from "a"
    String filenameWithoutExtension;
    String extension;
    String sizeString;
    ResultSpeed speed;
    Integer score;
    Integer quality;
    /** The location.  A special value represents multiple locations. */
    CachingEndpoint location;
	
	Boolean chatEnabled;
    Boolean browseHostEnabled;

    List xmlDocuments;
    
	/**
	 * The <tt>Set</tt> of <tt>URN<tt> instances for the file.
	 */
    final Set urns;

	/**
	 * Constant for an empty, unmodifiable <tt>Set</tt>.  This is necessary
	 * because Collections.EMPTY_SET is not serializable in the collections
	 * 1.1 implementation.
	 */
	private static final Set EMPTY_SET = 
		Collections.unmodifiableSet(new HashSet());


    /** Creates a root TableLine.  This should not be displayed. */
    TableLine() {
        this.children=new ArrayList();
		urns = EMPTY_SET;
    }   

    /** Creates a standard TableLine to represent one result (no children).
     * This may be upgraded to multiple results later.  The childName is 
     * undefined. 
     * @param isMeasuredSpeed true iff the speed was measured, not
     * set by user.  (This is determined by looking at QHD.)
     */
    TableLine(String filename, Integer size, Integer speed, 
			  String host, Integer port, byte[] clientGUID, 
			  Long index, Integer quality, Integer score, 
			  boolean isMeasuredSpeed,boolean chatEnabled, List xmlDocs,
              boolean browseHostEnabled, Set urns) {
        this.speed=new ResultSpeed(speed.intValue(), isMeasuredSpeed);
        this.size=size;
        this.clientGUID=clientGUID;
        this.index=index;
        this.children=null;
        this.score = score;
        this.quality = quality;
		this.chatEnabled = new Boolean(chatEnabled);
        this.xmlDocuments = xmlDocs;
		if(urns == null) {
			this.urns = EMPTY_SET;
		} else{
			this.urns = Collections.unmodifiableSet(urns);
		}
        this.browseHostEnabled = new Boolean(browseHostEnabled);

        int i=filename.lastIndexOf('.');
        if (i==-1) {
            this.filenameWithoutExtension=filename;
            this.extension="";
        } else {
            this.filenameWithoutExtension=filename.substring(0,i);
            //Ideally we'd like to canonicalize the file extension, but then
            //we can't reconstruct the original file name unless we store more
            //information.  Not a problem, however, since sorting ignores case.
            this.extension=filename.substring(i+1);
        }
        
        this.sizeString=GUIUtils.toKilobytes(size.intValue());        
		//this.sizeString=size.toString();

        this.location=new CachingEndpoint(host, port.intValue());
    }

    /** Replaces the shallow copy constructor. Creates a new table line 
     * that SHARES all of this state EXCEPT this' childName and children.  
     * The new TableLine  has no children and an undefined childName.  
     * <p>
     * Changed from copy constructor to  clone because, we wanted to 
     * be able to dynamically clone an XMLTable line when we have one, which
     * is not possible with a copy constructor.
     */
    TableLine createClone() {
        return new TableLine(this.getFilename(), this.size, 
             new Integer(this.speed.intValue()),
             this.location.getHostname(), 
             new Integer(this.location.getPort()), this.clientGUID, 
             this.index, this.quality, this.score,this.speed.isMeasured(),
             this.chatEnabled.booleanValue(), this.xmlDocuments,
             this.browseHostEnabled.booleanValue(), this.urns);
    }

    /** 
     * @requires 0<=field<=5
     * @effects creates a new comparator that compares TableLines by the
     *  give field.  I.e., if field==1, they are compared by size.
     */
    static Comparator newComparator(final Pair pair, boolean ascending) {
        return new TableLineComparator(pair, ascending);
    }
    
    /**
     * @modifies this
     * @effects sets this speed, both real and displayed.  
     */
    void setSpeed(ResultSpeed speed) {
        this.speed=speed;
    }

    /**
     * returns the LimeXMLDocument at the specified index. Returns null if 
     * there is no Document at that index
     * <p>
     * package access
     */
    LimeXMLDocument getDocumentAt(int index){
        if(xmlDocuments == null)
            return null;
        if(index < xmlDocuments.size())
            return (LimeXMLDocument)xmlDocuments.get(index);
        return null;
    }
    
    List getDocuments(){
        return xmlDocuments;
    }

    /** Returns this' speed.  From the returned ResultSpeed object, you can find
     *  out the numerical speed and whether it was measured. */
    ResultSpeed getSpeed() {
        return speed;
    }

    /**
     * @modifies this
     * @effects sets this quality, both real and displayed
     */
    void setQuality(int quality) {
        this.quality = new Integer(quality);
    }

    /** Returns this' quality as an int. */
    int getQuality() {
        return quality.intValue();
    }

	/** 
	 * Returns <tt>true</tt> if chat is enabled for this <tt>TableLine</tt>,
	 * <tt>false</tt> otherwise.
	 *
	 * @return <tt>true</tt> if chat is enabled for this <tt>TableLine</tt>,
	 *  <tt>false</tt> otherwise
	 */
	final boolean getChatEnabled() {
		return chatEnabled.booleanValue();
	}
    
    /** 
	 * Returns <tt>true</tt> if browse host feature is enabled 
     * for this <tt>TableLine</tt>, <tt>false</tt> otherwise.
	 * @return <tt>true</tt> if browse host feature is enabled 
     * for this <tt>TableLine</tt>, <tt>false</tt> otherwise.
	 */
	final boolean getBrowseHostEnabled() {
		return browseHostEnabled.booleanValue();
	}

	/** 
	 * Sets whether or not chat should be enabled for this <tt>TableLine</tt>.
	 *
	 * @param chatEnabled specifies whether or not chat should be enabled
	 *  for this line
	 */
	final void setChatEnabled(boolean enabled) {
		this.chatEnabled = new Boolean(enabled);
	}

    /**
     * Returns this filename, as passed to the constructor.  Limitation:
     * if the original filename was "a.", the returned value will be
     * "a".
     */
    String getFilename() {
        if (extension.equals(""))
            return this.filenameWithoutExtension;
        else
            return this.filenameWithoutExtension+"."+extension;
    }
    
    /**
     * Return SHA1 URN, if available
     */
    String getSHA1() {
        if (urns==null) return null;
        Iterator iter = urns.iterator(); 
        while(iter.hasNext()) {
            URN urn = (URN)iter.next();
            if(urn.isSHA1()) {
                return urn.toString();
            }
        }
        return null;
    }

    /**
     * The new way of getting a value. The responsibility of determining
     * what object to return based on the index of the column now 
     * lies on the TableLine. This (basic) version of TableLine
     * decided what obect to return based in the value of the column index,
     * based on the assumption that the result Panel is displaying 
     * results for a search that is NOT rich
     * <p>
     * The XMLTableLine class overrides this method only, and returns 
     * Objects based on the schema of the search for which this TableLine
     * was constrcuted. 
     */
    public Object getValue(LimeXMLSchema schema, int index){
        if(schema == null){
            switch (index) {
            case DisplayManager.NAME_COL: return filenameWithoutExtension;
            case DisplayManager.EXTENSION_COL: return extension;
            case DisplayManager.SIZE_COL: return sizeString;
            case DisplayManager.SPEED_COL: return getSpeed();
            case DisplayManager.SCORE_COL: return score;
            case DisplayManager.LOCATION_COL: return location;
            case DisplayManager.QUALITY_COL: return quality;
            case DisplayManager.CHAT_COL: return chatEnabled;
            case DisplayManager.GROUP_COUNT: return 
                   (location.numLocations()>1 ? ""+location.numLocations():"");
            default:
                Assert.that(false, "Bad column in table");
                return null;
            }
        }
        else if(xmlDocuments == null)//valid schema...check we have valid doc
            return "";
        else{
            Iterator iter = xmlDocuments.iterator();
            LimeXMLDocument doc= null;
            int schemaIndex = 0;
            while(iter.hasNext()){
                doc = (LimeXMLDocument)iter.next();
                if (doc.getSchemaURI().equals(schema.getSchemaURI()))
                    break;
                doc = null;
            }
            if(doc==null)//schema not found return ""
                return "";
            //OK. get the index'th field.
            List fields = schema.getCanonicalizedFields();
            String fieldName =
            ((SchemaFieldInfo)fields.get(index)).getCanonicalizedFieldName();
            String ret = doc.getValue(fieldName);
            if (ret==null)
                return "";
            return ret;
        }
    }

    String getRequest() {
        String retString = "";//initialize 
        LimeXMLSchemaRepository rep=LimeXMLSchemaRepository.instance();
        LimeXMLSchema schema = null;
        //1. try audio
        final String audioURI="http://www.cs.ucla.edu/~jaideep/NetShare/schemas/audio.xsd";
        schema= rep.getSchema(audioURI);
        if(schema!=null){
            String artist = (String)getValue(schema,1);//artist
            String album = (String)getValue(schema,2);//album
            if(artist!=null && !artist.equals(""))
                retString += breakString(artist);
            if(album !=null && !album.equals("")){
                retString +="+";
                retString += breakString(album);
            }
            if(!retString.equals(""))
                return (retString+"&mode=music");            
        }
        //2. No luck with Audio? Try video
        final String vidURI="http://www.cs.ucla.edu/~jaideep/NetShare/schemas/video.xsd";
        schema = rep.getSchema(vidURI);
        if(schema!=null){
            String title = (String)getValue(schema,0);
            if(title != null && !title.equals(""))
                retString+=breakString(title);
            if(!retString.equals(""))
                return (retString + "mode=vhs");
        }
        //3. No luck...just use the TableLine and assume audio
        retString += breakString(filenameWithoutExtension);
        return retString+"&mode=music";//normal lines get music as category
    }

    private String breakString(String compositeStr){
        String sep = "-_*~ ";//commonly used sepatators
        StringTokenizer tok=new StringTokenizer(compositeStr,sep);
        String retString="";
        while(tok.hasMoreTokens()){
            retString = retString+"%20"+tok.nextToken();//spaces between words
        }
        return retString;
    }        



    /** 
     * Compares this against o approximately:
     * <ul>
     *  <li> Returns 0 if o is similar to this. 
     *  <li> Returns 1 if they have non-similar extensions.
     *  <li> Returns 2 if they have non-similar sizes.
     *  <li> Returns 3 if they have non-similar names.
     * <ul>
     *
     * Design note: this takes an ApproximateMatcher as an argument so that many
     * comparisons may be done with the same matcher, greatly reducing the
     * number of allocations.<b>
     *
     * <b>This method is not thread-safe.</b>
     */
    int match(TableLine o, final ApproximateMatcher matcher) {
        return matchInternal(o,matcher);
    }

    protected int matchInternal(TableLine o, final ApproximateMatcher matcher){

        //Pre-process this' name and o's name if not already done.
        if (this.processedFilename==null)
            this.processedFilename=matcher.process(
                this.filenameWithoutExtension);
        if (o.processedFilename==null)
            o.processedFilename=matcher.process(
                o.filenameWithoutExtension);
            
        //Same file type?
        if (! this.extension.equals(o.extension))
            return 1;


		float floatSizeThis = (float)this.size.intValue();
		float floatSizeNew  = (float)o.size.intValue();

        //Similar file size (within 60k)?  This value was determined empirically
        //to optimize grouping aggressiveness with minimal performance cost.
        float sizeDiff=Math.abs(floatSizeThis - floatSizeNew);
        if (sizeDiff > 60000) 
            return 2;
        //Filenames close?  This is the most expensive test, so it should go
        //last.  Allow 5% edit difference in filenames or 4 characters,
        //whichever is smaller.
        int allowedDifferences=Math.round(Math.min(
             0.10f*((float)this.filenameWithoutExtension.length()),
             0.10f*((float)o.filenameWithoutExtension.length())));
        allowedDifferences=Math.min(allowedDifferences, 4);
        if (! matcher.matches(this.processedFilename, 
                              o.processedFilename,
                              allowedDifferences))
            return 3;

        return 0;
    }

    /** Returns a new RemoteFileDesc with this name, port, etc. */
    public RemoteFileDesc toRemoteFileDesc() {
		return new RemoteFileDesc(this.location.getHostname(),
								  this.location.getPort(),
								  this.index.longValue(),
								  this.getFilename(),
								  this.size.intValue(),
								  this.clientGUID,
								  this.speed.intValue(),
								  this.chatEnabled.booleanValue(),
								  this.getQuality(),
								  this.browseHostEnabled.booleanValue(),
								  xmlDocuments != null && 
								  xmlDocuments.size() > 0 ? 
								  (LimeXMLDocument)xmlDocuments.get(0) :
								  null,
								  urns);
    }

    public String toString() {
        return filenameWithoutExtension;   //needed for TableCellRenderer
    }

	/**
	 * Returns whether or not this <tt>TableLine</tt> has children.
	 *
	 * @return <tt>true if this <tt>TableLine</tt> has children,
	 *  <tt>false</tt> otherwise
	 */
	final boolean hasChildren() {
		return (children != null);
	}

	/**
	 * Chats with the host for this table line if they are chat-enabled
	 * and chats with the first chat-enabled host in the group if this
	 * is a parent node.  If no host related to this <tt>TableLine</tt>
	 * is chat enabled, then the chat will fail silently.
	 */
	final void doChat() {
		if(!this.getChatEnabled()) return;
		String host = this.getChatEnabledHost();
		if(host == null) return;
		int port = this.getChatEnabledPort();
		if(port == -1) return;
		RouterService backend=GUIMediator.instance().getRouter();
		backend.createChat(host, port);
	}
    
    /**
	 * Opens external web browser to Bitzi info page for
     * selected files' SHA1 value
	 */
	final void doBitziLookup() {
        String urn = getSHA1();
		if(urn==null) return;
        int hashstart = 1+urn.indexOf(":",4);
        // TODO: this url could come from a template set elsewhere
        String lookupUrl = "http://bitzi.com/lookup/"+urn.substring(hashstart)+"?ref=limewire";
        try {
            Launcher.openURL(lookupUrl);
        } catch (IOException ioe) {
            // do nothing
        }
	}


	/**
	 * Obtains the ip address string of the first chat-enabled host for
	 * this <tt>TableLine</tt>, returning the ip address stored in this
	 * <tt>TableLine</tt> if it is not a parent, and the first chat-enabled
	 * host among its children if it is a parent.  If no host related to
	 * this <tt>TableLine</tt> is chat-enabled, this method returns 
	 * <tt>null</tt>.
	 *
	 * @return the ip address string of the first chat-enabled host related
	 *  to this <tt>TableLine</tt> instance (stored either in this 
	 *  <tt>TableLine</tt> or in one of its children if it is a parent),
	 *  and <tt>null</tt> if their is no chat-enabled host
	 */
	private final String getChatEnabledHost() {
		if(!getChatEnabled()) return null;
		if(!hasChildren()) return location.getHostname();		
		for(int i=0; i<children.size(); i++) {
			TableLine child = (TableLine)children.get(i);
			if(child.getChatEnabled()) return child.location.getHostname();
		}
		return null;
	}

    /**
     * package access, that returns the string of all the metadata
     */
    String[] getMetaText(){
        if (xmlDocuments == null)
            return new String[0];
        ArrayList retList = new ArrayList();
        LimeXMLSchemaRepository rep = LimeXMLSchemaRepository.instance();
        Iterator docIter = xmlDocuments.iterator();
        DisplayManager dispMan = DisplayManager.instance();
        while(docIter.hasNext() ) {
            LimeXMLDocument currDoc=(LimeXMLDocument)docIter.next();
            LimeXMLSchema schema=rep.getSchema(currDoc.getSchemaURI());
            if(schema != null) {
                Iterator fieldIter=schema.getCanonicalizedFields().iterator();
                while(fieldIter.hasNext()){
                    SchemaFieldInfo sf = (SchemaFieldInfo)fieldIter.next();
                    String fieldName = sf.getCanonicalizedFieldName();
                    String value = currDoc.getValue(fieldName);
                    if(value!=null && !value.equals("") )
                        retList.add(dispMan.getDisplayName
                                    (fieldName,schema.getSchemaURI())
                                    +": "
                                    +value);
                }//end of inner while
			}
        }//end of outer while
        String[] retArray = new String[retList.size()];
        retList.toArray(retArray);
        return retArray;        
        //return filenameWithoutExtension+"\n"+sizeString;
    }

    
    /**
	 * Obtains the ip address string of the first browse-host-enabled host for
	 * this <tt>TableLine</tt>, returning the ip address stored in this
	 * <tt>TableLine</tt> if it is not a parent, and the first 
     * browse-host-enabled
	 * host among its children if it is a parent.  If no host related to
	 * this <tt>TableLine</tt> is browse-host-enabled, this method returns 
	 * <tt>null</tt>.
	 *
	 * @return the ip address string of the first 
     * browse-host-enabled host related
	 * to this <tt>TableLine</tt> instance (stored either in this 
	 * <tt>TableLine</tt> or in one of its children if it is a parent),
	 * and <tt>null</tt> if their is no browse-host-enabled host
	 */
	final String getBrowseHostEnabledHost() {
		if(!getBrowseHostEnabled()) return null;
		if(!hasChildren()) return location.getHostname();		
		for(int i=0; i<children.size(); i++) {
			TableLine child = (TableLine)children.get(i);
			if(child.getBrowseHostEnabled()) return child.location.getHostname();
		}
		return null;
	}


	/**
	 * Obtains the port of the first chat-enabled host for this 
	 * <tt>TableLine</tt>, returning the port stored in this
	 * <tt>TableLine</tt> if it is not a parent, and the port of the 
	 * first chat-enabled host among its children if it is a parent.  
	 * If no host related to this <tt>TableLine</tt> is chat-enabled, 
	 * this method returns -1.
	 *
	 * @return the port of the first chat-enabled host related
	 *  to this <tt>TableLine</tt> instance (stored either in this 
	 *  <tt>TableLine</tt> or in one of its children if it is a parent),
	 *  and returns -1 if their is no chat-enabled host
	 */
	private final int getChatEnabledPort() {
		if(!getChatEnabled()) return -1;
		if(!hasChildren()) return location.getPort();
		for(int i=0; i<children.size(); i++) {
			TableLine child = (TableLine)children.get(i);
			if(child.getChatEnabled()) return child.location.getPort();
		}
		return -1;
	}
    
    /**
	 * Obtains the port of the first browse-host-enabled host for this 
	 * <tt>TableLine</tt>, returning the port stored in this
	 * <tt>TableLine</tt> if it is not a parent, and the port of the 
	 * first browse-host-enabled host among its children if it is a parent.  
	 * If no host related to this <tt>TableLine</tt> is browse-host-enabled, 
	 * this method returns -1.
	 *
	 * @return the port of the first browse-host-enabled host related
	 *  to this <tt>TableLine</tt> instance (stored either in this 
	 *  <tt>TableLine</tt> or in one of its children if it is a parent),
	 *  and returns -1 if their is no browse-host-enabled host
	 */
	final int getBrowseHostEnabledPort() {
		if(!getBrowseHostEnabled()) return -1;
		if(!hasChildren()) return location.getPort();
		for(int i=0; i<children.size(); i++) {
			TableLine child = (TableLine)children.get(i);
			if(child.getBrowseHostEnabled()) return child.location.getPort();
		}
		return -1;
	}
    
}

class TableLineComparator implements Comparator {
    int offset;
    boolean ascending;
    LimeXMLSchema schema;

    TableLineComparator(Pair pair, boolean ascending) {
        this.offset = pair.getKey();
        this.schema = (LimeXMLSchema)pair.getElement();
        this.ascending=ascending;
    }

    public int compare(Object a, Object b) {
        TableLine atl=(TableLine)a;
        TableLine btl=(TableLine)b;
        int factor = ascending ? 1 : -1;
        if(schema == null){
            switch (offset) {
            case DisplayManager.NAME_COL:
                return factor * StringUtils.compareIgnoreCase(
                                    atl.filenameWithoutExtension,
                                    btl.filenameWithoutExtension);
            case DisplayManager.GROUP_COUNT:
                return factor * -(atl.location.numLocations() - 
                                  btl.location.numLocations());
            case DisplayManager.EXTENSION_COL:
                return factor * StringUtils.compareIgnoreCase(atl.extension,
                                                              btl.extension);
            case DisplayManager.SIZE_COL:
                return factor * -(atl.size.intValue() - btl.size.intValue());
            case DisplayManager.SPEED_COL:
                return factor * -(atl.speed.compareTo(btl.speed));
            case DisplayManager.SCORE_COL:
                return factor * -(atl.score.intValue() - btl.score.intValue());
            case DisplayManager.QUALITY_COL:
                return factor * -(atl.quality.intValue() 
                                  - btl.quality.intValue());
            case DisplayManager.CHAT_COL:
                boolean b1 = atl.chatEnabled.booleanValue();
                boolean b2 = btl.chatEnabled.booleanValue();
                if(b1 == b2) return 0;
                if(b1 && !b2) return -factor;			
                if(!b1 && b2) return factor;			
            case DisplayManager.LOCATION_COL:            
                //First key: number of locations
                //Secondary key: isPrivate
                //Third key: IP address
                CachingEndpoint ea=atl.location;             
                CachingEndpoint eb=btl.location;
                int cmp=factor * (eb.numLocations()-ea.numLocations());  
                if (cmp!=0)                                  //primary key
                    return cmp;
                boolean aIsPrivate=ea.isPrivateAddress();
                boolean bIsPrivate=eb.isPrivateAddress();            
                if (aIsPrivate!=bIsPrivate)                  //secondary key
                    return factor * (aIsPrivate ? 1 : -1);            
                return factor * StringUtils.compareIgnoreCase(
                                               atl.location.getHostname(),
                                               btl.location.getHostname());
            default:
                return 0; //don't sort
            }
        }
        else{//schema column sort
            List fields = schema.getCanonicalizedFields();
            SchemaFieldInfo sf = (SchemaFieldInfo)fields.get(offset);
            Class compClass = sf.getJavaType();//used to figure out how to comp
            String aStr = (String)atl.getValue(schema,offset);
            String bStr = (String)btl.getValue(schema,offset);
            if(compClass.equals(String.class)){//String class
                return factor * StringUtils.compareIgnoreCase(aStr,bStr);
            }
            else if(compClass.equals(Integer.class)){//Integer class
                int aVal;
                int bVal;
                try{
                    aVal = (new Integer(aStr)).intValue();
                }catch (Exception e1){
                    aVal = 0;
                }
                try{
                    bVal = (new Integer(bStr)).intValue();
                }catch(Exception e2){
                    bVal = 0;
                }
                return factor * -(aVal - bVal);
            }
            else{//this means a Double class
                double aVal; 
                double bVal;
                try{
                    aVal = (new Double(aStr)).doubleValue();
                }catch(Exception e3){
                    aVal = 0;
                }
                try{
                    bVal= (new Double(bStr)).doubleValue();
                }catch (Exception e4){
                    bVal = 0;
                }
                return (int)(factor * -(aVal - bVal));
            }
        }
    }
    
    public boolean equals(Object o) {
        //TODO: why the hell did I do this?  Was it just for testing?
        return false;
    }
}



