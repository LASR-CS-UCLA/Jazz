package Jazz.NetShare.Menu;

import Jazz.NetShare.GUIMediator;
import com.limegroup.gnutella.util.CommonUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Handles all of the contents of the file menu in the menu bar.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class FileMenu extends AbstractMenu {

	/** 
	 * <tt>JMenuItem</tt> for closing the application.
	 */
	private JMenuItem _close;

	/** 
	 * <tt>JMenuItem</tt> for connecting to the selected group.
	 */
	//private JMenuItem _connectToGroup;

	/** 
	 * <tt>JMenuItem</tt> for logging out from the current group.
	 */
	//private JMenuItem _logoutGroup;

	/** 
	 * <tt>JMenuItem</tt> for adding a shared folder to the library.
	 */
	private JMenuItem _addFolder;

	/** 
	 * <tt>JMenuItem</tt> for adding a new folder to the library. 
	 */
	private JMenuItem _newFolder;

	/** 
	 * <tt>JMenuItem</tt> for unsharing the selected folder from 
	 * the library.
	 */
	private JMenuItem _unshareFolder;

	/** 
	 * <tt>JMenuItem</tt> for renaming the selected folder in the
	 * library.
	 */
	private JMenuItem _rename;

	/** 
	 * <tt>JMenuItem</tt> for deleting a file in the library.
	 */
	private JMenuItem _deleteFile;

	/** 
	 * <tt>JMenuItem</tt> for launching a file in the library.
	 */
	private JMenuItem _launchFile;

	/** 
	 * <tt>JMenuItem</tt> for refreshing the library.
	 */
	private JMenuItem _refresh;

	private JMenuItem _connect;

	private JMenuItem _disconnect;

	private boolean _connected = false;
	
	/**
	 * Creates a new <tt>FileMenu</tt>, using the <tt>key</tt> 
	 * argument for setting the locale-specific title and 
	 * accessibility text.
	 *
	 * @param key the key for locale-specific string resources unique
	 *            to the menu
	 */
	FileMenu(final String key) {
		super(key);

		ActionListener closeListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.close();
			}
		};

		ActionListener addFolderListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().addSharedLibraryFolder();
			}
		};

		ActionListener newFolderListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().addNewLibraryFolder();
			}
		};

		ActionListener unshareFolderListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().unshareLibraryFolder();
			}
		};

		ActionListener renameFolderListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().renameLibraryFolder();
			}
		};

		ActionListener launchFileListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().launchLibraryFile();
			}
		};

		ActionListener deleteFileListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().deleteLibraryFile();
			}
		};

		ActionListener refreshListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().refreshLibrary();
			}
		};

		ActionListener connectListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().connect();
			}
		};

		ActionListener disconnectListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().disconnect();
			}
		};

		_close =
		    getMenuItem("MENU_FILE_CLOSE", 
						closeListener);
		_connect =
		    getMenuItem("MENU_FILE_CONNECT", 
						connectListener);		
		_disconnect =
		    getMenuItem("MENU_FILE_DISCONNECT",	
						disconnectListener);		
		_addFolder = 
		    getMenuItem("MENU_FILE_LIBRARY_ADD_SHARED_FOLDER", 
						addFolderListener);
		_newFolder = 
		    getMenuItem("MENU_FILE_LIBRARY_NEW_FOLDER", 
						newFolderListener);
		_unshareFolder = 
		    getMenuItem("MENU_FILE_LIBRARY_UNSHARE_FOLDER", 
						unshareFolderListener);
		_rename = 
		    getMenuItem("MENU_FILE_LIBRARY_RENAME_FOLDER", 
						renameFolderListener);
		_launchFile = 
		    getMenuItem("MENU_FILE_LIBRARY_LAUNCH_FILES", 
						launchFileListener);
		_deleteFile = 
		    getMenuItem("MENU_FILE_LIBRARY_DELETE_FILES", 
						deleteFileListener);
		_refresh = 
		    getMenuItem("MENU_FILE_LIBRARY_REFRESH", 
						refreshListener);

		setConnected(_connected);

		MENU.add(_connect);
		MENU.add(_disconnect);
        if(!CommonUtils.isMacOSX()) {
            MENU.addSeparator();
            MENU.add(_close);
        }
	}

	/**
	 * Returns a new <tt>JMenuItem</tt> instance with all of the characteristics 
	 * specified in the arguments.
	 *
	 * @param key the key for obtaining locale-specific strings for both the
	 *  label and the accessible description of the menu item -- the key for the
	 *  accessible description is obtained by appending "_ACCESSIBLE" to the
	 *  end of the key for the label
	 * @param listener the <tt>ActionListener</tt> to use to respond to clicks on
	 *  the menu item
	 * @return the new <tt>JMenuItem</tt> with the customized characteristics
	 *  specified in the arguments
	 */
	private JMenuItem getMenuItem(final String key, ActionListener listener) {
		String label = GUIMediator.getStringResource(key);
		String accessibleLabel = GUIMediator.getStringResource(key + "_ACCESSIBLE");
		int mnemonic = getCodeForCharKey(key+"_MNEMONIC");
		JMenuItem menuItem = new JMenuItem(label, mnemonic);
		menuItem.getAccessibleContext().setAccessibleDescription(accessibleLabel);
		menuItem.addActionListener(listener);
		return menuItem;
	}

	/**
	 * Rearranges the file menu in response to a selection of 
	 * the library tab. 
	 */
	void handleLibrarySelection() {
		MENU.removeAll();	
		MENU.add(_connect);
		MENU.add(_disconnect);
		MENU.addSeparator(); 
		MENU.add(_addFolder);
		MENU.add(_newFolder);
		MENU.add(_rename);
		MENU.add(_unshareFolder);
		MENU.addSeparator();
		MENU.add(_launchFile);
		MENU.add(_deleteFile);
		MENU.addSeparator();
		MENU.add(_refresh);
        if(!CommonUtils.isMacOSX()) {
            MENU.addSeparator();
            MENU.add(_close);
        }
		setConnected(_connected);
	}

	/**
	 * Rearranges the file menu in response to a selection of 
	 * the community tab. 
	 */
//  	void handleCommunitySelection() {
//  		MENU.removeAll();
//  		MENU.add(_connectToGroup);
//  		MENU.add(_logoutGroup);
//    		MENU.addSeparator();
//  		MENU.add(_close);
//  	}
	
	/** 
	 * Rearranges the file menu in response to the selection of a tab
	 * requiring no specialized menu.
	 */
	void handleStandardSelection() {
  		if(MENU.getItemCount() > 1) {
  			MENU.removeAll();
			MENU.add(_connect);
			MENU.add(_disconnect);
            if(!CommonUtils.isMacOSX()) {
                MENU.addSeparator(); 
                MENU.add(_close);
            }
			setConnected(_connected);
  		}
	}

	/**
	 * Sets whether or not we are currently connected or disconnected 
	 * from the network, enabling or disabling the correct menu items.
	 *
	 * @param connected specifies our connection status
	 */
	void setConnected(boolean connected) {
		_connected = connected;
		_connect.setEnabled(!connected);
		_disconnect.setEnabled(connected);
	}
}
















