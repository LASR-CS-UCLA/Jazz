package Jazz.NetShare.Download;

import com.limegroup.gnutella.gui.mp3.*;
import com.limegroup.gnutella.gui.*;
import com.limegroup.gnutella.*;
import com.limegroup.gnutella.downloader.*;
import com.limegroup.gnutella.util.*;
import com.limegroup.gnutella.xml.*;
import com.limegroup.gnutella.gui.search.SearchMediator;
import javax.swing.event.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.event.*;
import java.awt.*;
import com.sun.java.util.collections.*;
import java.io.*;

/**
 * This class acts as a mediator between all of the components of the 
 * download window.  It also constructs all of the download window 
 * components.
 */
public final class DownloadMediator implements RefreshListener {
	
	/**
	 * Constant handle to the <tt>SettingsManager</tt>.
	 */
	private static final SettingsManager SETTINGS = 
		SettingsManager.instance();

	/**
	 * Constant handle to the <tt>JPanel</tt> that contains all of the
	 * elements of the download window.
	 */
	private static final JPanel MAIN_PANEL = 
		new PaddedPanel(GUIMediator.getStringResource("DOWNLOAD_TITLE"));

	/**
	 * Constant handle to the list that contains the data for the table model.
	 */
	private static final DownloadList LIST = new DownloadList();

	/**
	 * Constant handle to the <tt>AbstractTableModel</tt> that contains the
	 * data for the downloads.
	 */
	private static final AbstractTableModel DATA_MODEL = 
		new DownloadTableModel(LIST);

	/**
	 * Constant handle to the underlying <tt>JTable</tt> instance.
	 */
	private static final JTable TABLE = new JTable(DATA_MODEL);

	/**
	 * Constant for the <tt>DownloadPopupMenu</tt> that handles the
	 * popup menu for the download window.
	 */
	private static final DownloadPopupMenu POPUP_MENU = 
		new DownloadPopupMenu();

	/**
	 * Constant for the buttons in the download window.
	 */
	private static final DownloadButtons BUTTONS = new DownloadButtons();;
	
	/**
	 * Variable for the total number of downloads that have been added in this
	 * session.
	 */
	private static int _totalDownloads = 0;

	/**
	 * Flag for whether or not an mp3 file has been launched from the download
	 * window.
	 */
    private static boolean _mp3Launched = false;

	/**
	 * Constructs all of the elements of the download window, including
	 * the table, the buttons, etc.
	 */
	public DownloadMediator() {
		GUIMediator.setSplashScreenString(
            GUIMediator.getStringResource("SPLASH_STATUS_DOWNLOAD_WINDOW"));
		TABLE.addMouseListener(new DownloadMouseListener());

        // add a little more space for the percentage
        // in the progress bar
        int height = TABLE.getRowHeight();
		TABLE.setRowHeight(height+1);
		TABLE.setShowGrid(false);
		ListSelectionListener selectionListener = 
		    new DownloadSelectionListener();
		TABLE.getSelectionModel().addListSelectionListener(selectionListener);
        JTableHeader th = TABLE.getTableHeader();
        th.addMouseListener(new DownloadHeaderMouseListener());
        JScrollPane scrollPane = new JScrollPane(TABLE);
        JPanel tablePane = new JPanel();

        TABLE.getColumnModel().getColumn(0).setPreferredWidth(150);
        TABLE.getColumnModel().getColumn(1).setPreferredWidth(15);
        TABLE.getColumnModel().getColumn(2).setPreferredWidth(120);
        TABLE.getColumnModel().getColumn(3).setPreferredWidth(35);
        TABLE.getColumnModel().getColumn(4).setPreferredWidth(15);
        ProgressBarRenderer pRend = new ProgressBarRenderer(TABLE);
        TABLE.setDefaultRenderer(ProgressBarHolder.class, pRend);
        TABLE.setDefaultRenderer(ChatHolder.class, new ChatRenderer());
        tablePane.setLayout(new BoxLayout(tablePane, BoxLayout.Y_AXIS));
        tablePane.setBackground(Color.white);
        scrollPane.getViewport().setBackground(Color.white);
        tablePane.add(scrollPane);

        MAIN_PANEL.add(tablePane);
        MAIN_PANEL.add(BUTTONS.getComponent());
        MAIN_PANEL.setMinimumSize(new Dimension(0,0));
		handleNoRowsSelected();
		GUIMediator.addRefreshListener(this);
	}

	/**
	 * Returns the total number of downloads that have occurred in this session.
	 *
	 * @return the total number of downloads that have occurred in this session
	 */
    public static int getTotalDownloads() {
        return _totalDownloads;
    }

 	/**
	 * Returns the total number of current downloads.
	 *
	 * @return the total number of current downloads
	 */
    public static int getCurrentDownloads() {
        return LIST.getCurrentDownloads();
    }

 	/**
	 * Returns the total number of active downloads.
     * This includes anything that is still viewable in the download view.
	 *
	 * @return the total number of active downloads
	 */
    public static int getActiveDownloads() {
        return LIST.size();
    }

    /** 
	 * Adds a new download to the list of downloads, obtaining the necessary
	 * information from the supplied <tt>Downloader</tt>.
	 *
	 * @param downloader the <tt>Downloader</tt> containing the data for the
	 *  download to add to the list
	 */
    public static void addDownload(Downloader downloader) {
        if ( !LIST.containsDownloader(downloader) ) {
            _totalDownloads++;
			clearSelection();
            LIST.add(downloader);
			DATA_MODEL.fireTableRowsInserted(0,0);
        }
    }

	/**
	 * Removes a download from the list if the user has configured their system 
	 * to automatically clear completed downloads and if the download is 
	 * complete.
	 *
	 * @param downloader the <tt>Downloader</tt> to remove from the list if it is
	 *  complete.
	 */
    public static void removeDownload(Downloader downloader) {
		if(SETTINGS.getClearCompletedDownload()
		   && downloader.getState() == Downloader.COMPLETE) {
			int index = LIST.getDownloaderIndex(downloader);
			if(index != -1) {
				removeDownloadAtIndex(index);
			}
		}
    }

	/**
	 * Removes the download at the specified index in the download window.
	 *
	 * @param index the index of the download to remove in the array of
	 *  downloads
	 */
	static void removeDownloadAtIndex(int index) {
		LIST.remove(index);
		DATA_MODEL.fireTableRowsDeleted(index, index);
	}

    /** 
	 * Updates all statistics for currently downloading files.
	 */
    public static void refreshStats() {
        LIST.updateConnectionStats();
        DATA_MODEL.fireTableRowsUpdated(0, LIST.size());
    }
    
    public void refresh() {
    	DownloadMediator.refreshStats();
    }

	/**
	 * Returns the <tt>JComponent</tt> that contains all of the elements of the
	 * download window.
	 *
	 * @return the <tt>JComponent</tt> that contains all of the elements of the
	 *  download window
	 */
	public static JComponent getComponent() {
		return MAIN_PANEL;
	}

	/** 
	 * Launches the selected files in the <tt>Launcher</tt> or in the built-in
	 * media player.
	 */
	static void launchSelectedDownloads() {
		final int[] rows = TABLE.getSelectedRows();
		int i = 0;
		int length = rows.length;
		String path = "";
        _mp3Launched = false;
		while(i < length) {
            final int iLocal = i;
            (new Thread() {
                public void run() {
                    DownloadDataLine dd = (DownloadDataLine)LIST.get(rows[iLocal]);
                    Downloader downloader=dd.getDownloader();
                    File toLaunch = downloader.getDownloadFragment();
					if (toLaunch == null) return;
					if (SettingsManager.instance().getPlayerEnabled() &&
						!_mp3Launched && 
						(CommonUtils.canLaunchFileWithQuickTime(toLaunch) ||
						 LimeXMLUtils.isMP3File(toLaunch))) {
						PlayListGUI.instance().launchSong(toLaunch);
						_mp3Launched = true;
					}
					else {
						try {
							GUIMediator.launchFile(toLaunch);
						}
						catch (IOException ignored) {}
						catch (SecurityException ignored) {}
					}                    
                }
            }).start();
            i++;
		}
	} 
  
	/**
	 * Removes the selected downloads from the download list, making the call
	 * to the backend to close each connection.
	 */
	static void killSelectedDownloads() {
		int[] sel = TABLE.getSelectedRows();				
		int counter = sel.length;
		counter--;
		while(counter >= 0) {
			int i = sel[counter];
			LIST.remove(i); 
			DATA_MODEL.fireTableRowsDeleted(i, i);
			counter--;
		}	
		clearSelection();
	}

	/**
	 * Forces the selected downloads in the download window to resume.
	 */
	static void resumeSelectedDownloads() {
		int[] sel = TABLE.getSelectedRows();
		for(int i=0; i<sel.length; i++) {
			DownloadDataLine dd=LIST.get(sel[i]);
			Downloader downloader=dd.getDownloader();
			try {
				downloader.resume();                    
			} catch (AlreadyDownloadingException e2) {
				GUIMediator.showError("ERROR_ALREADY_DOWNLOADING",
									  "\""+e2.getFilename()+"\".");
			}
		}
	}

	/**
	 * Opens up a chat session with the selected hosts in the download
	 * window.
	 */
	static void chatWithSelectedDownloads() {
		RouterService backend=GUIMediator.instance().getRouter();
		int[] sel = TABLE.getSelectedRows();				
		for (int i =0; i<sel.length; i++) {
			DownloadDataLine dd=LIST.get(sel[i]);
			Downloader downloader=dd.getDownloader();
			Endpoint end = downloader.getChatEnabledHost();
			if (end!=null)
				backend.createChat(end.getHostname(), end.getPort());
		}			   				
	}

	/**
	 * Opens up a browse session with the selected hosts in the download
	 * window.
	 */
	static void browseSelectedDownloads() {
		RouterService backend=GUIMediator.instance().getRouter();
		int[] sel = TABLE.getSelectedRows();				
		for (int i =0; i<sel.length; i++) {
			DownloadDataLine dd=LIST.get(sel[i]);
			Downloader downloader=dd.getDownloader();
			RemoteFileDesc end = downloader.getBrowseEnabledHost();
            if (end != null)
                SearchMediator.doBrowseHost(end);
		}			   				
	}

	/**
	 * Clears the downloads in the download window that have completed.
	 */
	static void clearCompletedDownloads() {
		LIST.clearCompleted();
		clearSelection();
	}

	/**
	 * Handles a right-click event at the specified x,y location.
	 *
	 * @param x the x position of the mouse event
	 * @param y the y position of the mouse event
	 */
	static void handleRightMouseClick(int x, int y) {
		POPUP_MENU.show(TABLE, x, y);
	}

	/**
	 * Handles a double-click event in the table.
	 */
	static void handleMouseDoubleClick() {
		launchSelectedDownloads();
	}		

	/**
	 * Handles a mouse click on a column header at position x.
	 *
	 * @param x the x position of the click, used to determine the column
	 *  that was clicked on
	 */
	static void handleColumnHeaderClick(int x) {
		TableColumnModel columnModel = TABLE.getColumnModel();
		int col = columnModel.getColumnIndexAtX(x);
		int c = TABLE.convertColumnIndexToModel(col);
		if(c != -1) {
			LIST.sort(c);
			DATA_MODEL.fireTableDataChanged();
		}
		clearSelection();
	}

	/**
	 * Handles the selection of the specified row in the download window,
	 * enabling or disabling buttons and chat menu items depending on
	 * the values in the row.
	 *
	 * @param row the selected row
	 */
	static void handleRowSelection(final int row) {

		DownloadDataLine dataLine = LIST.get(row);
		boolean chatEnabled = dataLine.getChatEnabled();
        boolean browseEnabled = dataLine.getBrowseEnabled();

		POPUP_MENU.setItemEnabled(DownloadPopupMenu.KILL_INDEX, true);
		POPUP_MENU.setItemEnabled(DownloadPopupMenu.RESUME_INDEX, true);
		POPUP_MENU.setItemEnabled(DownloadPopupMenu.LAUNCH_INDEX, true);
		POPUP_MENU.setItemEnabled(DownloadPopupMenu.CHAT_INDEX, chatEnabled);
        POPUP_MENU.setItemEnabled(DownloadPopupMenu.BROWSE_INDEX, browseEnabled);

		BUTTONS.setButtonEnabled(DownloadButtons.KILL_BUTTON, true);
		BUTTONS.setButtonEnabled(DownloadButtons.RESUME_BUTTON, true);
		BUTTONS.setButtonEnabled(DownloadButtons.LAUNCH_BUTTON, true);
		BUTTONS.setButtonEnabled(DownloadButtons.CHAT_BUTTON, chatEnabled);
	}

	/**
	 * Handles the deselection of all rows in the download table,
	 * disabling all necessary buttons and menu items.
	 */
	static void handleNoRowsSelected() {
		BUTTONS.setButtonEnabled(DownloadButtons.KILL_BUTTON, false);
		BUTTONS.setButtonEnabled(DownloadButtons.RESUME_BUTTON, false);
		BUTTONS.setButtonEnabled(DownloadButtons.LAUNCH_BUTTON, false);
		BUTTONS.setButtonEnabled(DownloadButtons.CHAT_BUTTON, false);
		BUTTONS.setButtonEnabled(DownloadButtons.CLEAR_BUTTON, false);
		POPUP_MENU.setItemEnabled(DownloadPopupMenu.KILL_INDEX, false);
		POPUP_MENU.setItemEnabled(DownloadPopupMenu.RESUME_INDEX, false);
		POPUP_MENU.setItemEnabled(DownloadPopupMenu.LAUNCH_INDEX, false);
		POPUP_MENU.setItemEnabled(DownloadPopupMenu.CHAT_INDEX, false);
        POPUP_MENU.setItemEnabled(DownloadPopupMenu.BROWSE_INDEX, false);
	}
	
	/**
	 * Allows classes within this package to set the enabled or disabled state
	 * of specific buttons in the row of buttons for the download window.
	 *
	 * @param BUTTON_INDEX the index of the button to change
	 * @param ENABLED the enabled/disabled state that the button should be set to
	 */
	static void setButtonEnabled(final int BUTTON_INDEX, final boolean ENABLED) {
		BUTTONS.setButtonEnabled(BUTTON_INDEX,ENABLED);
	}

	/**
	 * Clears the selection in the table, setting the appropriate state
	 * of the buttons and menu items.
	 */
	private static void clearSelection() {
		TABLE.clearSelection();
		handleNoRowsSelected();
	}
}












