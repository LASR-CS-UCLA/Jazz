package Jazz.NetShare.Options;

import Jazz.NetShare.Options.Panes.*;
import Jazz.NetShare.*;
import com.limegroup.gnutella.util.CommonUtils;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.awt.event.*;

/**
 * This class constructs all of the elements of the options window.  To add
 * a new option, this class should be used.  This class allows for options
 * to be added to already existing panes as well as for options to be added
 * to new panes that you can also add here.  To add a new top-level pane,
 * create a new <tt>OptionsPaneImpl</tt> and call the addOption method.   
 * To add option items to that pane, add options 
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class OptionsConstructor {
	/**
	 * Handle to the top-level <tt>JDialog</tt window that contains all 
	 * of the other GUI components.
	 */
	private final JDialog DIALOG;
	
	/**
	 * Constant for the default width of the options window.
	 */
	private final int OPTIONS_WIDTH = 600;
	
	/**
	 * Constant for the default height of the options window.
	 */
	private final int OPTIONS_HEIGHT = 420;

	/**
	 * Stored for convenience to allow using this in helper methods 
	 * during construction.
	 */
	private OptionsTreeManager _treeManager;
	
	/**
	 * Stored for convenience to allow using this in helper methods 
	 * during construction.
	 */
	private OptionsPaneManager _paneManager;

	/**
	 * The constructor create all of the options windows and their 
	 * components.
	 *
	 * @param treeManager the <tt>OptionsTreeManager</tt> instance to
	 *                    use for constructing the main panels and
	 *                    adding elements
	 * @param paneManager the <tt>OptionsPaneManager</tt> instance to
	 *                    use for constructing the main panels and
	 *                    adding elements
	 */
	public OptionsConstructor(final OptionsTreeManager treeManager, 
							  final OptionsPaneManager paneManager) {
		_treeManager = treeManager;
		_paneManager = paneManager;
		final String title = GUIMediator.getStringResource("OPTIONS_TITLE");
		DIALOG = new JDialog(GUIMediator.getAppFrame(), title, true);

		// make the window non-resizable only for operating systems
		// where we know this will not cause a problem
		if(CommonUtils.isWindows() || CommonUtils.isMacClassic() || 
		   CommonUtils.isMacOSX()) {
			DIALOG.setResizable(false);
		}
		DIALOG.setSize(OPTIONS_WIDTH, OPTIONS_HEIGHT);
		
		// most Mac users expect changes to be saved when the window
		// is closed, so save them
		if(CommonUtils.isAnyMac()) {
		    DIALOG.addWindowListener(new WindowAdapter() {
			    public void windowClosing(WindowEvent e) {
				    try {
				        OptionsMediator.instance().applyOptions();
			        } catch(IOException ioe) {
				        // nothing we should do here.  a message should
				        // have been displayed to the user with more 
				        // information
			        }
			    }
		    });
		}
		
		PaddedPanel mainPanel = new PaddedPanel();
		
		Box splitBox = new Box(BoxLayout.X_AXIS);

		Component treeComponent = _treeManager.getComponent();
		Component paneComponent = _paneManager.getComponent();
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
											  treeComponent, paneComponent);
        splitPane.setDividerLocation(140);
        splitPane.setOneTouchExpandable(true);
		
		splitBox.add(treeComponent);
		splitBox.add(paneComponent);
		mainPanel.add(splitBox);
		
        mainPanel.add(Box.createVerticalStrut(17));
		mainPanel.add(new OptionsButtonPanel().getComponent());
		
		DIALOG.getContentPane().add(mainPanel);
		
		
		// Create the keys for the main panes.  These are used as
		// unique identifiers for the windows as well as for keys
		// for the locale-specific string used to display them
		final String SHARED_KEY           = "OPTIONS_SHARED_MAIN_TITLE";
		final String SAVE_KEY             = "OPTIONS_SAVE_MAIN_TITLE";
		final String SEARCH_KEY           = "OPTIONS_SEARCH_MAIN_TITLE";
		final String SEARCH_SPEED_KEY     = "OPTIONS_SEARCH_SPEED_MAIN_TITLE";
		final String SEARCH_QUALITY_KEY   = "OPTIONS_SEARCH_QUALITY_MAIN_TITLE";
		final String SEARCH_LIMIT_KEY     = "OPTIONS_SEARCH_LIMIT_MAIN_TITLE";
		final String DOWNLOAD_KEY         = "OPTIONS_DOWNLOAD_MAIN_TITLE";
		final String UPLOAD_KEY           = "OPTIONS_UPLOAD_MAIN_TITLE";
		final String UPLOAD_BASIC_KEY     = "OPTIONS_UPLOAD_BASIC_MAIN_TITLE";
		final String UPLOAD_SLOTS_KEY     = "OPTIONS_UPLOAD_SLOTS_MAIN_TITLE";
		final String ADVANCED_KEY         = "OPTIONS_ADVANCED_MAIN_TITLE";
		final String FILTERS_KEY          = "OPTIONS_FILTERS_MAIN_TITLE";
		final String FIREWALL_KEY         = "OPTIONS_FIREWALL_MAIN_TITLE";
		final String PREFERENCING_KEY     = "OPTIONS_PREFERENCING_MAIN_TITLE";
		final String PRIVATE_NET_KEY      = "OPTIONS_PRIVATE_NET_MAIN_TITLE";
		final String TTL_KEY              = "OPTIONS_TTL_MAIN_TITLE";
		final String PORT_KEY             = "OPTIONS_PORT_MAIN_TITLE";
		final String SPEED_KEY            = "OPTIONS_SPEED_MAIN_TITLE";
		final String CHAT_KEY             = "OPTIONS_CHAT_MAIN_TITLE";
		final String PLAYER_KEY           = "OPTIONS_PLAYER_MAIN_TITLE";
		final String BROWSER_KEY          = "OPTIONS_BROWSER_MAIN_TITLE";
		final String RESULTS_KEY          = "OPTIONS_RESULTS_MAIN_TITLE";
		final String MESSAGES_KEY         = "OPTIONS_MESSAGES_MAIN_TITLE";
		final String CONNECTIONS_KEY      = "OPTIONS_CONNECTIONS_MAIN_TITLE";
		final String SHUTDOWN_KEY         = "OPTIONS_SHUTDOWN_MAIN_TITLE";
		
		// Create all of the panes that can be displayed to the user
		OptionsPane savingPane          = new OptionsPaneImpl(SAVE_KEY);
		OptionsPane sharingPane         = new OptionsPaneImpl(SHARED_KEY);
		OptionsPane searchSpeedPane     = new OptionsPaneImpl(SEARCH_SPEED_KEY);
		OptionsPane searchQualityPane   = new OptionsPaneImpl(SEARCH_QUALITY_KEY);
		OptionsPane searchLimitPane     = new OptionsPaneImpl(SEARCH_LIMIT_KEY);
		OptionsPane downloadPane        = new OptionsPaneImpl(DOWNLOAD_KEY);
		OptionsPane uploadBasicPane     = new OptionsPaneImpl(UPLOAD_BASIC_KEY);
		OptionsPane uploadSlotsPane     = new OptionsPaneImpl(UPLOAD_SLOTS_KEY);
		OptionsPane firewallPane        = new OptionsPaneImpl(FIREWALL_KEY);
		OptionsPane preferencingPane    = new OptionsPaneImpl(PREFERENCING_KEY);
		OptionsPane privateNetPane      = new OptionsPaneImpl(PRIVATE_NET_KEY);
		OptionsPane portPane            = new OptionsPaneImpl(PORT_KEY);
		OptionsPane speedPane           = new OptionsPaneImpl(SPEED_KEY);
		OptionsPane chatPane            = new OptionsPaneImpl(CHAT_KEY);
		OptionsPane playerPane          = new OptionsPaneImpl(PLAYER_KEY);
		OptionsPane browserPane         = new OptionsPaneImpl(BROWSER_KEY);
		OptionsPane filtersResultsPane  = new OptionsPaneImpl(RESULTS_KEY);
		OptionsPane filtersMessagesPane = new OptionsPaneImpl(MESSAGES_KEY);
		OptionsPane connectionsPane     = new OptionsPaneImpl(CONNECTIONS_KEY);
		OptionsPane shutdownPane        = new OptionsPaneImpl(SHUTDOWN_KEY);

		// Create all of the pane items that can be placed in any of 
		// the panes.
		PaneItem saveDirItem = 
		    new SaveDirPaneItem("SAVE_DIR");
        PaneItem purgeIncompleteItem = 
            new PurgeIncompletePaneItem("PURGE_INCOMPLETE_TIME");
		PaneItem sharedDirsItem = 
		    new SharedDirPaneItem("SHARED_DIRS");
		PaneItem extensionsItem = 
		    new ExtensionsPaneItem("SHARED_EXTENSIONS");
		PaneItem maxDownloadsItem = 
		    new MaximumDownloadsPaneItem("DOWNLOAD_MAX");
		PaneItem clearDownloadsItem = 
		    new AutoClearDownloadsPaneItem("DOWNLOAD_CLEAR");
		PaneItem perPersonUploadsItem = 
		    new PerPersonUploadsPaneItem("UPLOAD_PER_PERSON");
		PaneItem softMaxUploadsItem = 
		    new SoftMaximumUploadsPaneItem("UPLOAD_SOFT_MAX");
		PaneItem maxUploadsItem = 
		    new MaximumUploadsPaneItem("UPLOAD_MAX");
		PaneItem uploadBandwidthItem = 
		    new UploadBandwidthPaneItem("UPLOAD_BANDWIDTH");
		PaneItem clearUploadsItem = 
		    new AutoClearUploadsPaneItem("UPLOAD_CLEAR");
		PaneItem forcedIPItem = 
		    new ForceIPPaneItem("FORCE_IP");
		//PaneItem connectStringItem = 
		//new ConnectStringPaneItem(CONNECT_STRING_ITEM_KEY);
		PaneItem connectionPrefItem = 
		    new ConnectionPreferencingPaneItem("CONNECT_PREF");
		PaneItem portItem = 
		    new PortPaneItem("PORT");
		PaneItem speedItem = 
		    new SpeedPaneItem("SPEED");
		PaneItem chatActiveItem = 
		    new ChatActivePaneItem("CHAT_ACTIVE");
		PaneItem playerActiveItem = 
		    new PlayerPreferencePaneItem("PLAYER_PREFERENCE");
		PaneItem browserPaneItem = 
		    new BrowserPaneItem("BROWSER_PREFERENCE");
		PaneItem ignoreResultsItem = 
		    new IgnoreResultsPaneItem("IGNORE_RESULTS");
		PaneItem ignoreResultTypesItem = 
		    new IgnoreResultTypesPaneItem("IGNORE_RESULT_TYPES");
		PaneItem ignoreMessagesItem = 
		    new IgnoreMessagesPaneItem("IGNORE_MESSAGES");
		PaneItem allowMessagesItem = 
		    new AllowMessagesPaneItem("ALLOW_MESSAGES");
		PaneItem maxSearchesItem = 
		    new MaximumSearchesPaneItem("SEARCH_MAX");
		PaneItem searchQualityPaneItem = 
		    new SearchQualityPaneItem("SEARCH_QUALITY");
		PaneItem searchSpeedPaneItem = 
		    new SearchSpeedPaneItem("SEARCH_SPEED");
        PaneItem disableSupernodeModePaneItem = 
            new DisableSupernodeModePaneItem("DISABLE_SUPERNODE_MODE");

		PaneItem autoConnectPaneItem =
		    new AutoConnectPaneItem("AUTO_CONNECT");

		//PaneItem useAutoConnectPaneItem = 
		//new AutoConnectActivePaneItem("AUTO_CONNECT_ACTIVE");

		PaneItem connectOnStartupPaneItem = 
		    new ConnectOnStartupPaneItem("CONNECT_ON_STARTUP");
		PaneItem shutdownPaneItem = 
		    new ShutdownPaneItem("SHUTDOWN");

		savingPane.add(saveDirItem);
        savingPane.add(purgeIncompleteItem);
		sharingPane.add(sharedDirsItem);
		sharingPane.add(extensionsItem);
		downloadPane.add(maxDownloadsItem);
		downloadPane.add(clearDownloadsItem);
        
        uploadBasicPane.add(clearUploadsItem);
        uploadBasicPane.add(uploadBandwidthItem);
        uploadSlotsPane.add(perPersonUploadsItem);
		uploadSlotsPane.add(softMaxUploadsItem);
		uploadSlotsPane.add(maxUploadsItem);

		firewallPane.add(forcedIPItem);
		//preferencingPane.add(connectStringItem);
		preferencingPane.add(connectionPrefItem);	
		portPane.add(portItem);
		speedPane.add(speedItem);
        speedPane.add(disableSupernodeModePaneItem);
		chatPane.add(chatActiveItem);
        playerPane.add(playerActiveItem);
		browserPane.add(browserPaneItem);
		filtersResultsPane.add(ignoreResultsItem);
		filtersResultsPane.add(ignoreResultTypesItem);
		filtersMessagesPane.add(ignoreMessagesItem);
		filtersMessagesPane.add(allowMessagesItem);

		searchLimitPane.add(maxSearchesItem);
		searchQualityPane.add(searchQualityPaneItem);
		searchSpeedPane.add(searchSpeedPaneItem);

		connectionsPane.add(connectOnStartupPaneItem);
		connectionsPane.add(autoConnectPaneItem);
		shutdownPane.add(shutdownPaneItem);

		addOption(OptionsMediator.ROOT_NODE_KEY, savingPane);
		addOption(OptionsMediator.ROOT_NODE_KEY, sharingPane);
		addOption(OptionsMediator.ROOT_NODE_KEY, speedPane);
		addOption(OptionsMediator.ROOT_NODE_KEY, downloadPane);

        // add the upload options
		addGroupTreeNode(OptionsMediator.ROOT_NODE_KEY, UPLOAD_KEY);
		addOption(UPLOAD_KEY, uploadBasicPane);
		addOption(UPLOAD_KEY, uploadSlotsPane);

		addOption(OptionsMediator.ROOT_NODE_KEY, connectionsPane);
		addOption(OptionsMediator.ROOT_NODE_KEY, chatPane);
		if (!CommonUtils.isMacClassic())
			addOption(OptionsMediator.ROOT_NODE_KEY, playerPane);
        if (CommonUtils.isUnix()) {
            addOption(OptionsMediator.ROOT_NODE_KEY, browserPane);
		}
		addOption(OptionsMediator.ROOT_NODE_KEY, shutdownPane);

		// add the search options
		addGroupTreeNode(OptionsMediator.ROOT_NODE_KEY, SEARCH_KEY);
		addOption(SEARCH_KEY, searchLimitPane);
		addOption(SEARCH_KEY, searchQualityPane);
		addOption(SEARCH_KEY, searchSpeedPane);

		// add the filter options
		addGroupTreeNode(OptionsMediator.ROOT_NODE_KEY, FILTERS_KEY);
		addOption(FILTERS_KEY, filtersResultsPane);
		addOption(FILTERS_KEY, filtersMessagesPane);
		
		// add the advanced options
		addGroupTreeNode(OptionsMediator.ROOT_NODE_KEY, ADVANCED_KEY);		
		addOption(ADVANCED_KEY, firewallPane);
		addOption(ADVANCED_KEY, preferencingPane);
		addOption(ADVANCED_KEY, portPane);
	}

	/**
	 * Adds a parent node to the tree.  This node serves navigational 
	 * purposes only, and so has no corresponding <tt>OptionsPane</tt>.
	 * This method allows for multiple tiers of parent nodes, not only
	 * top-level parents.
	 *
	 * @param parentKey the key of the parent node to add this parent
	 *                  node to
	 * @param childKey the key of the new parent node that is a child of
	 *                 the <tt>parentKey</tt> argument
	 */
	private final void addGroupTreeNode(final String parentKey, 
										final String childKey) {
		_treeManager.addNode(parentKey, childKey, 
							 GUIMediator.getStringResource(childKey));
	}

	/**
	 * Adds the specified key and <tt>OptionsPane</tt> to current
	 * set of options.  This adds this <tt>OptionsPane</tt> to the set of
	 * <tt>OptionsPane</tt>s the user can select.
	 *
	 * @param parentKey the key of the parent node to add the new node to
	 * @param pane the new pane that also supplies the name of the node
	 *             in the tree
	 */
	private final void addOption(final String parentKey,  
								 final OptionsPane pane) {
		_treeManager.addNode(parentKey, pane.getName(), 
							 GUIMediator.getStringResource(pane.getName()));
		_paneManager.addPane(pane);
	}


	/**
	 * Makes the options window either visible or not visible depending on the
	 * boolean argument.
	 *
	 * @param visible <tt>boolean</tt> value specifying whether the options 
	 *                window should be made visible or not visible
	 */
	public final void setOptionsVisible(boolean visible) {
		if(visible == true) {
			DIALOG.setLocationRelativeTo(GUIMediator.getAppFrame());
			DIALOG.show();
		} else {
			DIALOG.dispose();
		}
	}
	
	
	/**
	 * Returns the main <tt>Component</tt> instance for the options window,
	 * allowing other components to position themselves accordingly.
	 *
	 * @return the main options <tt>Component</tt> window
	 */
	Component getMainOptionsComponent() {
	    return DIALOG;
	}
}
