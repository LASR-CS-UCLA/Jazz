package Jazz.NetShare;

import Jazz.NetShare.Library.LibraryMediator;
import Jazz.NetShare.Options.OptionsMediator;
import Jazz.NetShare.Menu.MenuMediator;
import Jazz.NetShare.Download.DownloadMediator;
import Jazz.NetShare.Search.SearchMediator;
//import Jazz.NetShare.Mp3.PlayListGUI;
import com.limegroup.gnutella.util.CommonUtils;
import Jazz.NetShare.Tabs.*; 

import java.awt.event.*;

import java.io.*;
import java.util.*;
import java.io.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.event.*;
import java.lang.reflect.*;


/**
 * This class constructs the main <tt>JFrame</tt> for the program as well as 
 * all of the other GUI classes.  
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class MainFrame implements ComponentListener, RefreshListener {

	/**
	 * Constant for the default width of the application.
	 */
	private final static int APP_WIDTH = 840;

	/**
	 * Constant for the default height of the application.
	 */
	private final static int APP_HEIGHT = 600;

	/**
	 * Constant handle to the <tt>SettingsManager</tt> for retrieving stored 
	 * settings.
	 */
	private final SettingsManager SETTINGS = 
		SettingsManager.instance();

	/**
	 * Handle to the <tt>JTabbedPane</tt> instance.
	 */
	private final JTabbedPane TABBED_PANE = 
		new JTabbedPane();

	/**
	 * Constant handle to the <tt>SearchMediator</tt> class that is 
	 * responsible for displaying search results to the user.
	 */
	private final SearchMediator SEARCH_MEDIATOR = 
		new SearchMediator();

 	/**
	 * Constant handle to the <tt>DownloadMediator</tt> class that is 
	 * responsible for displaying active downloads to the user.
	 */
	private final DownloadMediator DOWNLOAD_MEDIATOR = 
		new DownloadMediator();

	/**
	 * Constant handle to the <tt>MonitorView</tt> class that is 
	 * responsible for displaying active downloads to the user.
	 */
	private final MonitorView MONITOR_VIEW = 
		new MonitorView();

	/**
	 * Constant handle to the <tt>UploadView</tt> class that is 
	 * responsible for displaying active uploads to the user.
	 */
	private final UploadView UPLOAD_VIEW = 
		new UploadView();

	/**
	 * Constant handle to the <tt>ShoppingView</tt> class that is 
	 * displays a browser and the LimeWire MarketPlace
	 */
	private final ShoppingView SHOPPING_VIEW = 
		new ShoppingView();

	/**
	 * Constant handle to the <tt>ConnectionView</tt> class that is 
	 * responsible for displaying current connections to the user.
	 */
	private final ConnectionView CONNECTION_VIEW = 
		new ConnectionView();

	/**
	 * Constant handle to the <tt>LibraryView</tt> class that is 
	 * responsible for displaying files in the user's repository.
	 */
	private final LibraryMediator LIBRARY_MEDIATOR = 
		LibraryMediator.instance();


	/**
	 * Constant handle to the <tt>PlayListGUI</tt> class that is 
	 * responsible for displaying the user's playlist.
	 */
	//private final PlayListGUI PLAYLIST_VIEW = 
	//	PlayListGUI.instance();

	/**
	 * Constant handle to the <tt>StatisticsView</tt> class that is 
	 * responsible for displaying statistics to the user.
	 */
	private final StatisticsView STATISTICS_VIEW = 
		new StatisticsView();

	/**
	 * Constant handle to the <tt>OptionsMediator</tt> class that is 
	 * responsible for displaying customizable options to the user.
	 */
	private final OptionsMediator OPTIONS_MEDIATOR = 
		OptionsMediator.instance();

	/**
	 * Constant handle to the <tt>DownloadView</tt> class that is 
	 * responsible for displaying the status of the network and 
	 * connectivity to the user.
	 */
	private final StatusLine STATUS_LINE = new StatusLine();


	/**
	 * Handle the <tt>MenuMediator</tt> for use in changing the menu
	 * depending on the selected tab.
	 */
	private final MenuMediator MENU_MEDIATOR = 
		MenuMediator.instance();
	
	/**
	 * The main <tt>JFrame</tt> for the application.
	 */
	private final JFrame FRAME;


    /**
     * JSplitPane that divides Search Results tab and Download View.
     */
    private JSplitPane searchDownloadDivider;


    /** Is the download view currently being shown? 
     */
    private boolean isDownloadViewVisible = false;


	/**
	 * Constant for the <tt>LogoPanel</tt> used for displaying the lime/spinning
	 * lime search status indicator and the logo.
	 */
	private final LogoPanel LOGO_PANEL = new LogoPanel();

	/**
	 * The array of tabs in the main application window.
	 * (Note: Shopping is advertising specific on Windows)
	 */
	private Tab[] TABS = null;

	/** 
	 * Initializes the primary components of the main application window,
	 * including the <tt>JFrame</tt> and the <tt>JTabbedPane</tt> 
	 * contained in that window.
	 */
    MainFrame(JFrame frame) {
		FRAME = frame;

		// Setup the Tabs structure based on advertising mode and Windows
	    buildTabs();

		//FRAME.setSize(APP_WIDTH, APP_HEIGHT);
		TABBED_PANE.setPreferredSize(new Dimension(10000, 10000));
		ImageIcon plugIcon = GUIMediator.getImageResource(GUIConstants.PLUG_ICON);
		FRAME.setIconImage(plugIcon.getImage());

		FRAME.addWindowListener(new WindowAdapter() {
			public void windowDeiconified(WindowEvent e) {
				// Handle reactivation on systems which do not support
				// the system tray.  Windows systems call the 
				// WindowsNotifyUser.restoreApplication()
				// method to restore applications from minimize and 
				// auto shutdown modes.  Non-windows systems restore
				// the application using the following code.
				GUIMediator.restoreView();
			}
			public void windowClosing(WindowEvent e) {
                // save the screen size and location 
                Dimension dim = GUIMediator.getAppSize();
                Point loc = GUIMediator.getAppLocation();
                SETTINGS.setAppWidth(dim.width);
                SETTINGS.setAppHeight(dim.height);
                SETTINGS.setWindowX(loc.x);
                SETTINGS.setWindowY(loc.y);
				SETTINGS.writeProperties();
				GUIMediator.close();
			}
		});

		FRAME.addComponentListener(this);

		FRAME.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		this.setFrameDimensions();

        // add all tabs initially....
		for(int i=0; i<TABS.length; i++) {
			this.addTab(TABS[i]);
		}


		TABBED_PANE.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				JTabbedPane tp = (JTabbedPane)e.getSource();
				GUIMediator.instance().handleTabSelection(
			        getIndex(tp.getSelectedComponent()));
			}
		});

		
		if(!CommonUtils.isMacClassic()) {
			// remove tabs according to Settings Manager...
			if (!SETTINGS.getMonitorViewEnabled())
				this.setTabVisible(GUIMediator.MONITOR_INDEX, false);
			if (!SETTINGS.getConnectionViewEnabled())
				this.setTabVisible(GUIMediator.CONNECTIONS_INDEX, false);
			if (!SETTINGS.getLibraryViewEnabled())
				this.setTabVisible(GUIMediator.LIBRARY_INDEX, false);
			if (!SETTINGS.getShoppingViewEnabled())
				this.setTabVisible(GUIMediator.SHOPPING_INDEX, false);
		}
		
		
		FRAME.setJMenuBar(MENU_MEDIATOR.getMenuBar());
		Container contentPane = FRAME.getContentPane();
		contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));
        contentPane.add(TABBED_PANE);
		contentPane.add(STATUS_LINE);

		JLayeredPane layeredPane = JLayeredPane.getLayeredPaneAbove(TABBED_PANE);
		layeredPane.add(LOGO_PANEL, JLayeredPane.PALETTE_LAYER, 0);
		GUIMediator.addRefreshListener(this);

	    configureMenusforShopping();
    }


	/**
	 *  Decide whether the shopping tab will be shown
	 */
	private boolean shouldShowShoppingTab() {
	    return (GUIMediator.shouldShowAds() && CommonUtils.isWindows());
	}

	/**
	 * Build the Tab Structure based on advertising mode and Windows
	 */
	private void buildTabs() {
		// Setup the Tabs structure based on advertising mode and Windows
	    if ( shouldShowShoppingTab() ) {
	        TABS = new Tab[4];
		      TABS[0]=new SearchDownloadTab(SEARCH_MEDIATOR, DOWNLOAD_MEDIATOR);
			  TABS[1]=new MonitorUploadTab(MONITOR_VIEW, UPLOAD_VIEW);
			  TABS[2]=new ConnectionsTab(CONNECTION_VIEW);
			  //TABS[3]=new LibraryPlayListTab(LIBRARY_MEDIATOR, PLAYLIST_VIEW);
			  TABS[3]=new ShoppingBrowserTab(SHOPPING_VIEW);
		} else {
	        TABS = new Tab[3];
		      TABS[0]=new SearchDownloadTab(SEARCH_MEDIATOR, DOWNLOAD_MEDIATOR);
		      TABS[1]=new MonitorUploadTab(MONITOR_VIEW, UPLOAD_VIEW);
		      TABS[2]=new ConnectionsTab(CONNECTION_VIEW);
		      //TABS[3]=new LibraryPlayListTab(LIBRARY_MEDIATOR, PLAYLIST_VIEW);
	    };
	}	

	/**
	 *  Setup events to change tabs so that menus are not displayed over top
     *  of the Shopping tab.
	 */
	private void configureMenusforShopping() {

		class MenuChangeListener implements MenuListener  {
			public void menuCanceled(MenuEvent e) {}
			public void menuDeselected(MenuEvent e) {}
			public void menuSelected(MenuEvent e) {
		        int size = (MENU_MEDIATOR.getMenuBar()).getMenuCount();
				// Move to another tab if you are on Shopping tab
				if ( size > 1 &&
                     SHOPPING_VIEW != null &&
					 TABBED_PANE.getSelectedComponent() == SHOPPING_VIEW )
				setSelectedIndex(0);
			}
		}

		// Activate the callback on all main menus
	    if ( shouldShowShoppingTab() ) {
		    int size = (MENU_MEDIATOR.getMenuBar()).getMenuCount();
			MenuChangeListener mcl = new MenuChangeListener();
			for (int i=0; i < size; i++)
				(MENU_MEDIATOR.getMenuBar()).getMenu(i).addMenuListener(mcl); 
		}
	}

	
	/**
	 * Adds a tab to the <tt>JTabbedPane</tt> based on the data supplied
	 * in the <tt>Tab</tt> instance.
	 *
	 * @param tab the <tt>Tab</tt> instance containing data for the tab to
	 *  add
	 */
	private void addTab(Tab tab) {
		TABBED_PANE.addTab(tab.getTitle(), tab.getIcon(), 
						   tab.getComponent(), tab.getToolTip()); 
	}

	/**
	 * Inserts a tab in the <tt>JTabbedPane</tt> at the specified index, 
	 * based on the data supplied in the <tt>Tab</tt> instance.
	 *
	 * @param tab the <tt>Tab</tt> instance containing data for the tab to
	 *  add
	 */
	private void insertTab(Tab tab, int index) {
		TABBED_PANE.insertTab(tab.getTitle(), tab.getIcon(), 
							  tab.getComponent(), tab.getToolTip(),
							  index); 
	}

	/**
	 * Sets the selected index in the wrapped <tt>JTabbedPane</tt>.
	 *
	 * @param index the tab index to select
	 */
	final void setSelectedIndex(int index) {
		int i = getTabIndex(index);
		if(i == -1) return;
		TABBED_PANE.setSelectedIndex(i);        
	}

	/**
	 * Sets the x,y location as well as the height and width of the main
	 * application <tt>Frame</tt>.
	 */
	private final void setFrameDimensions() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		int appWidth  = 0;
		int appHeight = 0;

		// set the size and location of our window based on whether or not
		// the user has run the program before, and therefore may have 
		// modified the size and location of the main window.
		if(SETTINGS.getRunOnce()) {
			appWidth  = SETTINGS.getAppWidth();
			appHeight = SETTINGS.getAppHeight();
			FRAME.setLocation(SETTINGS.getWindowX(), SETTINGS.getWindowY());
		}
		else {
			appWidth = Math.min(screenSize.width, APP_WIDTH);

			// compare against a little bit less than the screen size,
			// as the screen size includes the taskbar
			appHeight = Math.min(screenSize.height-40, APP_HEIGHT);
			FRAME.setLocation((screenSize.width - appWidth)/2,
							  (screenSize.height - appHeight)/2);
		}

        FRAME.setSize(new Dimension(appWidth, appHeight));
	}


	/**
	 * Sets the visible/invisible state of the tab associated with the
	 * specified index.  The indeces correspond to the order of the
	 * tabs whether or not they are visible, as specified in 
	 * <tt>GUIMediator</tt>.
	 *
	 * @param TAB_INDEX the index of the tab to make visible or 
	 *  invisible
	 * @param VISIBLE the visible/invisible state to set the tab to
	 */
	void setTabVisible(final int TAB_INDEX, final boolean VISIBLE) {
		if((TAB_INDEX == 0) || (TAB_INDEX > (TABS.length-1)))
			throw new IllegalArgumentException("Invalid tab index: "+TAB_INDEX);

		Tab tab = TABS[TAB_INDEX];
		Component comp = tab.getComponent();
		int tabCount = TABBED_PANE.getTabCount();

		// remove the tab from the tabbed pane
		if(!VISIBLE) {
			for(int i=0; i<tabCount; i++) {
				if(comp.equals(TABBED_PANE.getComponentAt(i))) {
					TABBED_PANE.remove(i);
					break;
				}
			}
		}

		// add the tab to the tabbed pane
		else {
			for(int i=0; i<tabCount; i++) {
				Component comp1 = TABBED_PANE.getComponentAt(i);
				int index = getIndex(comp1);
				if(index == -1) return;
				if((index > TAB_INDEX)) {
					insertTab(TABS[TAB_INDEX], i);
					break;
				}
				else if(i==(tabCount-1)) {
					insertTab(TABS[TAB_INDEX], i+1);
				}
			}
			// don't change the current view
			int selIndex = TABBED_PANE.getSelectedIndex();
			if (selIndex >= TAB_INDEX) {
				TABBED_PANE.setSelectedIndex(++selIndex);
			}
		}
		
		MENU_MEDIATOR.setNavMenuItemEnabled(TAB_INDEX, VISIBLE);
		tab.storeState(VISIBLE);
	}

	/**
	 * This method gets the fixed index for the specified <tt>Component</tt>
	 * instance, or the index as specified by the constants in 
	 * <tt>GUIMediator</tt>.  The component passed in must be the component
	 * for one of the tabs in the main applicaiton window.
	 *
	 * @param comp a <tt>Component</tt> instance for one of the tabs
	 * @return the fixed index for the tab that contains the componennt
	 *  argument, or -1 if the component is not contained in any of the 
	 *  tabs
	 */
	private int getIndex(Component comp) {
		for(int i=0; i<TABS.length; i++) {
			if(comp.equals(TABS[i].getComponent())) {
				return TABS[i].getIndex();
			}
		}
		return -1;
	}

	/**
	 * Returns the index in the tabbed pane of the specified "real" index
	 * argument.  The values for this argument are listed in 
	 * <tt>GUIMediator</tt>.
	 *
	 * @param index the "real" index of the tab, meaning that this index
	 *  is independent of what is currently visible in the tab
	 * @return the index in the tabbed pane of the specified real index,
	 *  or -1 if the specified index is not found
	 */ 
	private int getTabIndex(int index) {
		int tabCount = TABBED_PANE.getTabCount();
		Component comp = TABS[index].getComponent();
		for(int i=0; i<tabCount; i++) {
			Component tabComp = TABBED_PANE.getComponentAt(i);
			if(tabComp.equals(comp)) return i;
		}
		return -1;
	}


    /** Should be called whenever state may have changed, so MainFrame can then
     *  re-layout window (if necessary). 
     */
    public void refresh() {
        // first handle the download view
        if ((DOWNLOAD_MEDIATOR.getActiveDownloads() == 0) &&
            (isDownloadViewVisible)) {
            ((SearchDownloadTab)TABS[GUIMediator.SEARCH_INDEX]).setDividerLocation(1000);
            isDownloadViewVisible = false;
        }
        else if ((DOWNLOAD_MEDIATOR.getActiveDownloads() > 0) &&
                 (!isDownloadViewVisible)) {
            // need to turn it on....
            final int count = DOWNLOAD_MEDIATOR.getActiveDownloads();
            // make sure stuff didn't change on me....
            if (count > 0) {
                final double prop = 1 - (count > 6 ? .4 : .3);
                ((SearchDownloadTab)TABS[GUIMediator.SEARCH_INDEX]).setDividerLocation(prop);
                
                ((SearchDownloadTab)TABS[GUIMediator.SEARCH_INDEX]).
				    getComponent().revalidate();
                TABBED_PANE.revalidate();
                isDownloadViewVisible = true;
            }
        }
    }


	/**
	 * Returns a reference to the <tt>SearchMediator</tt> instance.
	 *
	 * @return a reference to the <tt>SearchMediator</tt> instance
	 */
	final SearchMediator getSearchMediator() {
		return SEARCH_MEDIATOR;
	}

	/**
	 * Returns a reference to the <tt>DownloadMediator</tt> instance.
	 *
	 * @return a reference to the <tt>DownloadMediator</tt> instance
	 */
	final DownloadMediator getDownloadMediator() {
		return DOWNLOAD_MEDIATOR;
	}

	/**
	 * Returns a reference to the <tt>MonitorView</tt> instance.
	 *
	 * @return a reference to the <tt>MonitorView</tt> instance
	 */
	final MonitorView getMonitorView() {
		return MONITOR_VIEW;
	}

	/**
	 * Returns a reference to the <tt>UploadView</tt> instance.
	 *
	 * @return a reference to the <tt>UploadView</tt> instance
	 */
	final UploadView getUploadView() {
		return UPLOAD_VIEW;
	}

	/**
	 * Returns a reference to the <tt>ConnectionView</tt> instance.
	 *
	 * @return a reference to the <tt>ConnectionView</tt> instance
	 */
	final ConnectionView getConnectionView() {
		return CONNECTION_VIEW;
	}


	/**
	 * Returns a reference to the <tt>LibraryMediator</tt> instance.
	 *
	 * @return a reference to the <tt>LibraryMediator</tt> instance
	 */
	final LibraryMediator getLibraryMediator() {
		return LIBRARY_MEDIATOR;
	}

	/**
	 * Returns a reference to the <tt>ShoppingView</tt> instance.
	 *
	 * @return a reference to the <tt>ShoppingView</tt> instance
	 */
	final ShoppingView getShoppingView() {
		return SHOPPING_VIEW;
	}



	/**
	 * Returns a reference to the <tt>StatusLine</tt> instance.
	 *
	 * @return a reference to the <tt>StatusLine</tt> instance
	 */
	final StatusLine getStatusLine() {
		return STATUS_LINE;
	}

	/**
	 * Returns a reference to the <tt>MenuMediator</tt> instance.
	 *
	 * @return a reference to the <tt>MenuMediator</tt> instance
	 */
	final MenuMediator getMenuMediator() {
		return MENU_MEDIATOR;
	}

	/**
	 * Returns a reference to the <tt>OptionsMediator</tt> instance.
	 *
	 * @return a reference to the <tt>OptionsMediator</tt> instance
	 */
	final OptionsMediator getOptionsMediator() {
		return OPTIONS_MEDIATOR;
	}

	/**
	 * Returns a reference to the <tt>StatisticsView</tt> instance.
	 *
	 * @return a reference to the <tt>StatisticsView</tt> instance
	 */
	final StatisticsView getStatisticsView() {
		return STATISTICS_VIEW;
	}

	/**
	 * Sets the searching or not searching status of the application.
	 *
	 * @param searching the searching status of the application
	 */
	final void setSearching(boolean searching) {	
		LOGO_PANEL.setSearching(searching);
	}

	// implements the ComponentListener interface
	public void componentHidden(ComponentEvent e) {}

	// implements the ComponentListener interface
	public void componentMoved(ComponentEvent e) {}

	// implements the ComponentListener interface
	public void componentResized(ComponentEvent e) {
		this.setSearchIconLocation();
	}

	// implements the ComponentListener interface
	public void componentShown(ComponentEvent e) {
		this.setSearchIconLocation();
	}

	/**
	 * Sets the location of the search status icon.
	 */
	private void setSearchIconLocation() {
		LOGO_PANEL.setLocation(FRAME.getSize().width-
                               LOGO_PANEL.getSize().width-12, 
							   MENU_MEDIATOR.getMenuBarHeight());
	}
}

