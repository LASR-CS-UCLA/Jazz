package Jazz.NetShare.Search;

import Jazz.NetShare.*;
import Jazz.NetShare.SettingsManager;
import Jazz.Message.QueryResponse;

import com.limegroup.gnutella.*;
import com.limegroup.gnutella.util.*;
import com.limegroup.gnutella.downloader.*;
import com.sun.java.util.collections.List;
import com.sun.java.util.collections.LinkedList;
import com.sun.java.util.collections.ArrayList;
import com.sun.java.util.collections.Iterator;
import com.sun.java.util.collections.HashMap;
import com.sun.java.util.collections.Map;
import com.sun.java.util.collections.Set;
import java.util.Properties;
import java.io.*;
import java.net.URL;
import com.limegroup.gnutella.xml.gui.*;
import com.limegroup.gnutella.xml.*;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;

/**
 * This class acts as a mediator between the various search components --
 * the hub that all traffic passes through.  This allows the decoupling of
 * the various search packages and simplfies the responsibilities of the
 * underlying classes.  
 */
public final class SearchMediator {		

    static final String DOWNLOAD_STRING=
        GUIMediator.getStringResource("SEARCH_DOWNLOAD_BUTTON_LABEL");
    static final String KILL_STRING=
        GUIMediator.getStringResource("SEARCH_PUBLIC_KILL_STRING");
    static final String STOP_STRING=
        GUIMediator.getStringResource("SEARCH_PUBLIC_STOP_STRING");
    static final String LAUNCH_STRING=
        GUIMediator.getStringResource("SEARCH_PUBLIC_LAUNCH_STRING");
    static final String BROWSE_STRING=
        GUIMediator.getStringResource("SEARCH_PUBLIC_BROWSE_STRING");
    static final String CHAT_STRING=
        GUIMediator.getStringResource("SEARCH_PUBLIC_CHAT_STRING");
    static final String REPEAT_SEARCH_STRING =
        GUIMediator.getStringResource("SEARCH_PUBLIC_REPEAT_SEARCH_STRING");
    static final String BROWSE_HOST_STRING =
        GUIMediator.getStringResource("SEARCH_PUBLIC_BROWSE_STRING");
    static final String BITZI_LOOKUP_STRING=
        GUIMediator.getStringResource("SEARCH_PUBLIC_BITZI_LOOKUP_STRING");

	/**
	 * The index of the download button in the button row.
	 */
	static final int DOWNLOAD_BUTTON_INDEX = 
		SearchButtons.DOWNLOAD_BUTTON_INDEX;

	/**
	 * The index of the chat button in the button row.
	 */
	static final int CHAT_BUTTON_INDEX = 
		SearchButtons.CHAT_BUTTON_INDEX;

	/**
	 * The index of the buy button in the button row.
	 */
	static final int BUY_BUTTON_INDEX = 
		SearchButtons.BUY_BUTTON_INDEX;

    /**
     * This object is used to synchronize the code that causes a repeat
     * search to be initiated, and the code that adds lines to the resultPanel.
     * <p>
     * If the code in these two blocks are interleaved, the code that initiates
     * a repeatSearch - could clear the grouper, and not the model yet, before
     * another line is added to the grouper.
     * <p> 
     * Therefore the code in ResultPanel.repeatSearch() and the code in 
     * SearchView.handleQueryReplyInternal, have to be atomic with respect to
     * each other. They are both synchronized on this object
     */
    public static final Object REPEAT_SEARCH_LOCK = new Object();

	/**
	 * Variable for the component that handles all search input from the user.
	 */
	private static final SearchInputManager INPUT_MANAGER = 
		new SearchInputManager();

	/**
	 * This instance handles the display of all search results.
	 */
	private static final SearchResultDisplayer RESULT_DISPLAYER =
		new SearchResultDisplayer();

	/**
	 * Constant for the class that receives search results and pipelines them.
	 */
	private static final SearchResultPipeliner RESULT_PIPELINER =
		new SearchResultPipeliner();

	/**
	 * Constructs the UI components of the search result display area of the 
	 * search tab.
	 */
    public SearchMediator() {
        // set the splash screen text...
		final String splashScreenString = 
		    GUIMediator.getStringResource("SPLASH_STATUS_SEARCH_WINDOW");
		GUIMediator.setSplashScreenString(splashScreenString);
    }


	/**
	 * Shows the popup menu that displays various options to the user.
	 *
	 * @param comp the component invoking the command to show the menu
	 * @param x the x position on the screen to diplay the menu 
	 * @param y the y position on the screen to diplay the menu 
	 */
	static void showMenu(Component comp, int x, int y) {
		RESULT_DISPLAYER.showMenu(comp, x, y);
    }

	/**
	 * Returns the Icon object for the selected tab in the JTabbedPane.
	 * @return the Icon for the selected tab.
	 */
	static Icon getSelectedIcon() {
		return RESULT_DISPLAYER.getSelectedIcon();
	}

    /** 
     * Repeats the given search.  type and richQuery may be null.
     * even schemaURI may be null.
    */
    static byte[] repeatSearch(MediaType type, String stext, String richQuery) {
            if (stext.equals(""))
            return null;

        if (validateQueryString(stext) == false)
            return null;

        //1. Update panel with new GUID
        int minSpeed = 0;
        byte [] guidBytes=GUIMediator.instance().getRouter().newQueryGUID();
        final GUID newGuid = new GUID(guidBytes);

		SearchMediator.setSearchString("");

		// new code
		ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();
		rp.setGUID(newGuid);
		GUIMediator.instance().setSearching(true);
		RESULT_DISPLAYER.restartTimer();

        //2. Kick off backend search.
        if (richQuery==null)
            //Normal search
            GUIMediator.instance().getRouter().query(
                guidBytes, stext, minSpeed, type);
        else 
            //XML search
            GUIMediator.instance().getRouter().query(
                guidBytes, stext, richQuery, minSpeed, type);

        return guidBytes;  
    }


    /**
     * Adds the passed search to the GUI, by creating a new Result Tab 
     * for that
     * @param queryText The text of the query to be added
     * @param guid GUID of the search
     * @param isBrowseHost If the tab is going to support browse host
     */
    private static void addSearchInGui(String queryText, GUID guid, 
                                boolean isBrowseHost) {
        if (isBrowseHost)
            addBrowseHostTab(guid, queryText);
        else
            addResultTab(guid, queryText);
    }
     
    /**
 	 * Browses the first selected host. Fails silently if couldn't browse.
 	 */
 	static void doBrowseHost() {
        /* get the appropriate tableline....
 		ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();
 		if(rp == null) return;
 		if(!rp.areRowsSelected()) return;
 		TableLine line = rp.getFirstSelectedTableLine();
 		if(line == null) return;

        // see if it is firewalled
        byte[] serventIDBytes = line.toRemoteFileDesc().getClientGUID();
        final GUID serventID = new GUID(serventIDBytes);

        // get the host's address....
        final String host = line.getBrowseHostEnabledHost();
        final int port = line.getBrowseHostEnabledPort();
        if(host == null || port == -1)
            return;
        
        Thread thread = new Thread() {
                public void run() {
                    doBrowseHost2(host, port, serventID);
                }
            };
        
        thread.setDaemon(true);
        thread.start(); */
 	}
    
    
    /**
     * Allows for browsing of a host from outside of the search package.
     */
    public static void doBrowseHost(final RemoteFileDesc rfd) {
        /* Thread thread = new Thread() {
                public void run() {
                    doBrowseHost2(rfd.getHost(), rfd.getPort(),
                                  new GUID(rfd.getClientGUID())); 
                }
            };
        
        thread.setDaemon(true);
        thread.start(); */
    }

    /**
     * Re-browses the host.  Fails silently if browse failed...
     * TODO: WILL NOT WORK FOR RE-BROWSES THAT REQUIRES A PUSH!!!
     */
    static void reBrowseHost(final String host, final int port, ResultPanel in) {
        /* update the GUID
        final GUID guid = new GUID(GUID.makeGuid());
        in.setGUID(guid);
        final NetShareService backend=GUIMediator.instance().getNetShareService();
        Thread thread = new Thread() {
                public void run() {
                    backend.doBrowseHost(host, port, guid, 
                                         new GUID(GUID.makeGuid()));
                }
            };
        thread.setDaemon(true);
        thread.start(); */
    }
    
    
    /**
 	 * Browses the passed host at the passed port.
     * Fails silently if couldn't browse.
     * @param host The host to browse
     * @param port The port at which to browse
 	 */
    static private void doBrowseHost2(String host, int port, GUID serventID) {
        /*
        //update the GUI
        GUID guid = new GUID(GUID.makeGuid());
        addSearchInGui(host + ":" + port, guid, true);
        //do the actual browse host
        RouterService backend=GUIMediator.instance().getRouter();
        backend.doBrowseHost(host, port, guid, serventID); */
    }
    

    /** Call this when a Browse Host fails.
     * @param guid The guid associated with this Browse. 
     */
    public static void browseHostFailed(GUID guid) {
        //RESULT_DISPLAYER.browseHostFailed(guid);
    }

    /**
     * Triggers a search for the given text.  For testing purposes returns the
     * 16-byte GUID of the search or null if the search didn't happen because it
     * was greedy, etc.  
     */
    public static byte[] triggerSearch(String stext) {
        return triggerSearch();
    }


    private static boolean isGreedy(String search) {
        //Eli filter.
        if (search.equals("*.*"))
            return true;

        //Turns "*.mp3", "*MP3*" to "mp3".
        //This is a quick-and-dirty implementation.
        //TODO: catch a.mp3 as well.
        String canonical=search.toLowerCase().
             replace('*',' ').
                 replace('.',' ').
                     trim();
        return (canonical.equals("mp3") || canonical.equals("mpg")
                || canonical.equals("asf")  || canonical.equals("jpg") 
                || canonical.equals("mpeg") || canonical.equals("gif"));
    }

    /**
     * Triggers a search given the text in the search field.  For testing
     * purposes returns the 16-byte GUID of the search or null if the search
     * didn't happen because it was greedy, etc.  
     */
    static byte[] triggerSearch() {
        //String stext = searchField.getText().trim();
	String stext = INPUT_MANAGER.getSearchString();
        if (stext.equals(""))
            return null;

        if (validateQueryString(stext) == false) return null;
            
        int minSpeed = 0;

        //1. Update GUI.  (Change label, add new table.)
        //byte[] guid=GUIMediator.instance().getRouter().newQueryGUID();
        byte[] quid=GUIMediator.instance().getNetShareService().newQueryID();
        addResultTab(new GUID(quid), stext);

        //2. Start backend.
        //JAI- HACK GUIMediator.instance().getRouter().query(guid, stext, minSpeed, type);
        String contentType = getSelectedMediaToString();
        GUIMediator.instance().getNetShareService().query(quid, stext,contentType);
		
        return quid;
    }


	/**
	 * Triggers an XML search, obtaining the XML data from the specified
	 * <tt>InputPanel</tt> instance.
	 *
	 * @param inputPanel the <tt>InputPanel</tt> instance containing the
	 *  search criteria
	 */
    static byte[] triggerSearchXML(InputPanel inputPanel){
        //In this case we would like to construct the search
        //string from the first rich field populated by the user.
        String regString = inputPanel.getStandardQuery();
        if (regString == null || regString.equals(""))
            return null;//user never entered anything anywhere

        //TODO3: Validate fields of search
        String xmlString = inputPanel.getInput();
        
        System.out.println("Sumeet: " + xmlString);
    
        //other info
        int minSpeed = 0;//just like line 434 of StandardSearchView
        byte[] guidByte=GUIMediator.instance().getRouter().newQueryGUID();

        // try to get a type, we don't want to get irrelevant files for audio,
        // video meta-searches.....
        MediaType type = null;
        String schemaURI = inputPanel.getSchemaURI();
        if ((LimeXMLSchema.getDisplayString(schemaURI)).equals
                                             (XMLStringUtils.AUDIO_SCHEMA_TAG))
            type = MediaType.getAudioMediaType();
        else if ((LimeXMLSchema.getDisplayString(schemaURI)).equals
                                             (XMLStringUtils.VIDEO_SCHEMA_TAG))
            type = MediaType.getVideoMediaType();

        if (xmlString == null){
            //I am going to ignore the 2 letter limit imposed on searches
            GUID guid = new GUID(guidByte);
            addResultTab(guid,regString);
            GUIMediator.instance().getRouter().query(guidByte,
                                                     regString,
                                                     minSpeed,
                                                     type);
        }
        else{            
            //Calls the new overloaded version of RouterService.query(...)
            GUID guid = new GUID(guidByte);
            addResultTab(guid,regString,xmlString,false);
            GUIMediator.instance().getRouter().query(guidByte,
                                                     regString,xmlString,
                                                     minSpeed, type);
        }
        return guidByte;
    }

    private static boolean validateQueryString(String stext) {
        if (stext.length()<=2 && !(stext.length()==2 && 
			 ((Character.isDigit(stext.charAt(0)) && 
               Character.isLetter(stext.charAt(1)))   ||
			  (Character.isLetter(stext.charAt(0)) && 
               Character.isDigit(stext.charAt(1)))))) {
		
			GUIMediator.showError("ERROR_THREE_CHARACTER_SEARCH");
            return false;
        } else if (isGreedy(stext)) {
            int op = JOptionPane.YES_NO_OPTION;
            String msgKey = "ERROR_NETWORK_FLOODING";
			int response = GUIMediator.showYesNoMessage(msgKey);
			if(response != GUIMediator.YES_OPTION) return false;
        }

        return true;
    }

    /**
     * This method has the signature of the old method. The two methods will
     * be called from different places. The idea is that the new method that
     * also takes a LimeXMLSchema as a parameter, should behave a exactly like
     * before if the schema is null. 
     *<p>
     * Otherwise the behaviour is different
     */
    private static ResultPanel addResultTab(GUID guid, String stext){
        return addResultTab(guid,stext,null,false);
    }

    
    private static ResultPanel addBrowseHostTab(GUID guid, String stext) {
        return addResultTab(guid,stext,null,true);
    }

    /** 
     * @modifies tabbed pane, entries
     * @effects adds an entry for a search for stext with GUID guid
     *  to the tabbed pane.  This is used both for normal searching 
     *  and browsing.  Returns the ResultPanel added.
     */
    private static ResultPanel addResultTab(GUID guid, String stext,
                                            String richQuery, 
                                            boolean isBrowseHostTab) {
		return RESULT_DISPLAYER.addResultTab(guid, stext, richQuery,
                                             isBrowseHostTab);
    }

    
    /**
     * If i rp is no longer the i'th panel of this, returns silently. Otherwise
     * adds line to rp under the given group.  Updates the count on the tab in
     * this and restarts the spinning lime.
     *     @requires this is called from Swing thread, group is null or similar
     *      to line and already in rp
     *     @modifies this 
     */
    static void addQueryResult(byte[] replyGUID, TableLine line, TableLine group,
					   ResultPanel rp, int i) {
		RESULT_DISPLAYER.addQueryResult(replyGUID, line, group, rp, i);
    }

	/**
	 * Downloads the selected files in the currently displayed 
	 * <tt>ResultPanel</tt> if there is one.
	 */
	static void doDownload() {
		ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();
		if(rp == null) return;
		if(rp.isEmpty()) {
			SearchMediator.doRequeryDownload();
		}
		else {
			SearchMediator.downloadAll(rp);
		}
	} 

    ///////////////////////////////// Downloads //////////////////////////////

    /** If grouped, downloads ANY of the files, stopping after a single success.
     *  Otherwise, downloads ALL of the files, stopping after all succeed.
     *  There is one exception to the rules: if a group's parent node is selected
     *  ALL of its children will be downloaded by the SAME downloader only. */
    //static void doDownload() {//final boolean grouped) {
        //1. Get selected result panel.
	//ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();        
	//if(rp == null) return;
        //2. Group and download.  The code below makes several assumptions:
        //  +The children of non-leaves are leaves, i.e., no recursive grouping.
        //  +Selected items are yielded in a depth first manner.
        //  +If a parent is selected and expanded, its children are selected.
        //  +For any TableLine t, t.children==null <==> t is a leaf.
        //   TODO: avoid exposing representation of TableLine here!
        //if (grouped)
		//  downloadAny(rp);
        //else
	//downloadAll(rp);
    //}
    
    /** gets the appropriate result panel, closes it, but spawns a
     *  RequeryDownloader to service the 'potential' download.
     */
    private static void doRequeryDownload() {
        ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();
		if(rp == null) return;
        try {
            RouterService router = GUIMediator.instance().getRouter();
            router.requeryDownload(rp.getQuery(),
                                   rp.getRichQuery(),
                                   rp.getGUID(),
                                   rp.getMediaType());
        }
        catch (AlreadyDownloadingException e) {
            //Give up.
			GUIMediator.showError("ERROR_ALREADY_DOWNLOADING",
								  "\""+e.getFilename()+"\".");
        }
    }

	
	/**
	 * This method launches a browser to connect the user with a web page
	 * where they can purchase the selected item.
	 */
    static void buy() {
		ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();   
		if(rp == null) return;

		TableLine line = null;
		synchronized(rp) {
			line = rp.getFirstSelectedTableLine();
			if(line == null) return;
		}

        //OK find out the important info from the line
        String httpReq = "http://www.cs.ucla.edu/~jaideep/NetShare/index.html";
        try {
            GUIMediator.instance().openURL(httpReq);
        } catch(IOException e){//nop
        }
    }       

	/**
	 * Opens a chat session with the first chat-enabled host in the first
	 * selected <tt>TableLine</tt> (either the host for the <tt>TableLine</tt>
	 * itself, or for one of its children if it is a parent).  If niether the
	 * parent nor any of its children are chat-enabled, this method fails
	 * silently.
	 */
	static void doChat() {
		ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();
		if(rp == null) return;
		if(!rp.areRowsSelected()) return;
		TableLine line = rp.getFirstSelectedTableLine();
		if(line == null) return;
		line.doChat();
	}

    /**
	 * Fires the external web browser to the Bitzi info page
     * on the selected file's SHA1 value
	 */
	static void doBitziLookup() {
		ResultPanel rp = RESULT_DISPLAYER.getSelectedResultPanel();
		if(rp == null) return;
		if(!rp.areRowsSelected()) return;
		TableLine line = rp.getFirstSelectedTableLine();
		if(line == null) return;
		line.doBitziLookup();
	}

    private static void downloadAll(ResultPanel rp) {
        List /* of RemoteFileDesc[] */ downloaders=new ArrayList();
        synchronized (rp) {
            //1. Put files in buckets.  Note that children are stuck together if
            //their parent is selected..
            Iterator /* of TableLine */ selected=rp.getSelectedRows();
            while (selected.hasNext()) {
                TableLine line = (TableLine)selected.next();
				
				// the next method can return null
				if(line == null) continue;

                //If non-leaf, add children instead of this. 
                if (line.children!=null) {
                    RemoteFileDesc[] childrenRFDs=
                    new RemoteFileDesc[line.children.size()];
                    for (int i=0; i<childrenRFDs.length; i++) {
                        TableLine child=(TableLine)line.children.get(i);
                        RemoteFileDesc rfd=child.toRemoteFileDesc();
                        childrenRFDs[i]=rfd;
                    }                    
                    downloaders.add(childrenRFDs);
                } 

                //If leaf, add if wasn't already added because of parent.  Note
                //that we only need to look at the last element of downloaders.
                else {
                    RemoteFileDesc rfd=line.toRemoteFileDesc();
                    boolean alreadyAdded=false;
                    if (!downloaders.isEmpty()) {
                        //Peek at last element of downloaders.
                        RemoteFileDesc[] last=
                        (RemoteFileDesc[])downloaders.get(downloaders.size()-1);
                        for (int i=0; i<last.length; i++) {
                            if (last[i].equals(rfd)) {
                                alreadyAdded=true;
                                break;
                            }
                        }
                    }                
                    if (! alreadyAdded)
                        downloaders.add(new RemoteFileDesc[] { rfd });
                }
            }
        }

        //2. Download--one at a time or all at once.
        for (Iterator iter=downloaders.iterator(); iter.hasNext(); ) 
            downloadWithOverwritePrompt((RemoteFileDesc[])iter.next());
    }

    /**
     * Downloads the given files, prompting the user if the file already exists.
     */
    static void downloadWithOverwritePrompt(RemoteFileDesc[] rfd) {
        if (rfd.length<1)
            return;

        if (containsExe(rfd)) {
            if (! userWantsExeDownload())
                return;                
        }
        
        //before proceeding...check if there is an rfd withpure metadata
        //ie no file
        int actLine=0;
        boolean pureFound = false;
        for(; actLine<rfd.length; actLine++){
            if(rfd[actLine].getIndex()==
                                     LimeXMLProperties.DEFAULT_NONFILE_INDEX){
                //we have our line
                //System.out.println("Sumeet:index= "+rfd[actLine].getIndex());
                pureFound = true;
                break;
            }
        }
        if(pureFound){
			LimeXMLDocument doc = rfd[actLine].getXMLDoc();
			String action = doc.getAction();
			if(action!=null && !action.equals("")){//valid action
				try{
					GUIMediator.instance().openURL(action);
				}
				catch(IOException e){
					return;//goodbye
				}
				return;//goodbye
			}			
        }
        //no pure metadata lines found...continue as usual...

        RouterService backend=GUIMediator.instance().getRouter();
        try {
            //Try without overwrite.
            try {
                backend.download(rfd, false);
            } catch (FileExistsException e) {
                String fname=e.getFileName();
                //If there's a problem, ask the user...
				String msgKey = "MESSAGE_OVERWRITE_EXISTING_FILE";
				String msg = "("+fname+")?";
				int response = GUIMediator.showYesNoMessage(msgKey, msg);
				if(response != GUIMediator.YES_OPTION) return;

                //...user wants to overwrite.  Do it again.
                try {
                    backend.download(rfd, true);
                } catch (FileExistsException e2) {
                    Assert.that(false,
                                "download(rfd, true) threw unexpected exception");
                }
            } 
        } catch (AlreadyDownloadingException e) {
            //Give up.
			GUIMediator.showError("ERROR_ALREADY_DOWNLOADING",
								  "\""+e.getFilename()+"\".");
        } catch (java.io.FileNotFoundException fnfe) {
			GUIMediator.showError("ERROR_ACCESSING_SAVE_DIRECTORY");
		} 
    }

    /** Returns true if any of the entries of rfd contains a .exe file. */
    private static boolean containsExe(RemoteFileDesc[] rfd) {
        for (int i=0; i<rfd.length; i++) {
            if (rfd[i].getFileName().toLowerCase().endsWith("exe"))
                return true;
        }
        return false;
    }

    /** Prompts the user if they want to download an .exe file.  Returns true
     *  s/he said yes. Also controls whether this box will be set again
     *  via the PROMPT_EXE_DOWNLOAD property. */
    private static boolean userWantsExeDownload() {
        SettingsManager settings=SettingsManager.instance();
        if (! settings.getPromptExeDownload())
            return true;

		String msg = GUIMediator.getStringResource("SEARCH_VIRUS_MSG_ONE") + 
        " " +  GUIMediator.getStringResource("SEARCH_VIRUS_MSG_TWO") + 
        " " +  GUIMediator.getStringResource("SEARCH_VIRUS_MSG_THREE");
		MultiLineLabel label = GUIUtils.getSizedLabel(msg);
		
        JCheckBox box=
        new JCheckBox(GUIMediator.getStringResource("SEARCH_SHOW_MESSAGE_MSG"), 
                      false);

		box.setForeground((Color)UIManager.get("Label.foreground"));
        JPanel messagePanel=new JPanel();
        messagePanel.setLayout(new BorderLayout());
        messagePanel.add(label, BorderLayout.CENTER);
        messagePanel.add(box, BorderLayout.SOUTH);
		
		// it's ok to use JOptionPane here since everything is 
		// formatted correctly.
        int choice = JOptionPane.showConfirmDialog(SearchMediator.getComponent(),
                                                   messagePanel,
                                                   GUIMediator.getStringResource("SEARCH_DOWNLOAD_DIALOG_CONFIRM"),
                                                   JOptionPane.YES_NO_OPTION);

        SettingsManager.instance().setPromptExeDownload(! box.isSelected());
        return choice==JOptionPane.YES_OPTION;
    }


    ////////////////////////// Other Controls ///////////////////////////

    /**
     * called by ResultPanel when the views are changed. Used to set the
     * tab to indicate the correct number of TableLines in the current
     * view.
     */
    static void setTabDisplayCount(ResultPanel rp){
		RESULT_DISPLAYER.setTabDisplayCount(rp);
    }


    /**
     * package access, called by a resultPanle, when its column config is
     * changed. Basically we have to inform the dummyResultPanel that it's
     * columns need to be updated too
     */
    static void columnsChanged(){
		SearchMediator.getDummyResultPanel().dummyColumnsChanged();
    }
	
    /**
     * package access, called by ResultPanel, when its columns are resized
     * for some reason (user changed or columns were added or removed)
     * This method is called so the dummy panels column widths also get set
     * to the corresponding values
     */
    static void columnSizeChanged(HashMap map){
		SearchMediator.getDummyResultPanel().dummyCommitColumnSizeChanged(map);
    }
	
    static ResultPanel getDummyResultPanel(){
		return RESULT_DISPLAYER.getDummyResultPanel();
    }

    /**
     * @modifies tabbed pane, entries
     * @effects removes the currently selected result window (if any)
     *  from this
     */
    static void killSearch() {
		RESULT_DISPLAYER.killSearch();
    }

    /**
     * @modifies result tab
     * @effects resets the GUID of the result tab so that all future results are
     *  thrown out.  If all searches are stopped, then the Lime stops spinning.
     */
    static void stopSearch() {
		RESULT_DISPLAYER.stopSearch();
    }

	/**
	 * Returns the <tt>ResultPanel</tt> at the specified index.
	 * 
	 * @param index the index of the desired <tt>ResultPanel</tt>
	 * @return the <tt>ResultPanel</tt> at the specified index
	 */
	static ResultPanel getPanelAtIndex(int index) {
		return RESULT_DISPLAYER.getPanelAtIndex(index);
	}

	/**
	 * Returns the index in the list of search panels that corresponds
	 * to the specified guid, or -1 if the specified guid does not
	 * exist.
	 *
	 * @param rguid the guid to search for
	 * @return the index of the specified guid, or -1 if it does not
	 *  exist.
	 */
	static int getIndexForGUID(GUID rguid) {
		return RESULT_DISPLAYER.getIndexForGUID(rguid);
	}

	/**
	 * Returns the currently selected <tt>MediaType</tt> for the search 
	 * tab.
	 *
	 * @return the currently selected <tt>MediaType</tt> for the search 
	 *  tab
	 */
	static MediaType getSelectedMediaType() {
		return INPUT_MANAGER.getSelectedMediaType();
	}
	static String getSelectedMediaToString() {
		String media = INPUT_MANAGER.getSelectedMediaType().toString();
                if (media.equals("*"))
                  media = new String("FileSharing");
                  //media = new String("Any");
                return media;
	}

	/**
	 * Sets the currently displayed string in the search field.
	 *
	 * @param searchString the search string to display
	 */
	static void setSearchString(String searchString) {
		// TODO::shouldn't this take special action in the case where there
		// are multiple search fields??
		INPUT_MANAGER.setSearchString(searchString);
	}


	/**
	 * Notifies the search window of the current connection status,
	 * making any necessary changes as a result, such as the 
	 * enabled/disabled status of the search button.
	 *
	 * @param connected the connected status of the client
	 */
	public static void setConnected(final boolean connected) {
		INPUT_MANAGER.setConnected(connected);
	}

	/**
	 * Returns the search input panel component.
	 *
	 * @return the search input panel component
	 */
	public static JComponent getSearchBoxPanel() {
		return INPUT_MANAGER.getSearchBoxPanel();
    }

	/**
	 * Returns the currently selected <tt>InputPanel</tt> instance.
	 * 
	 * @return  the currently selected <tt>InputPanel</tt> instance
	 */
	public static InputPanel getCurrentInputPanel() {
		return INPUT_MANAGER.getCurrentInputPanel();
	}

	/**
	 * Adds a new query result, offloading the work to the pipliner.
	 *
	 * @param qr the <tt>QueryReply</tt> instance to add
	 */
	public static void handleQueryResult(QueryResponse qr) {
		RESULT_PIPELINER.handleQueryResult(qr);
	}

	/**
	 * Returns the <tt>JComponent</tt> instance containing all of the search
	 * result ui components.
	 *
	 * @return the <tt>JComponent</tt> instance containing all of the search
	 *  result ui components
	 */
	public static JComponent getComponent() {
		return RESULT_DISPLAYER.getComponent();
	}
}


