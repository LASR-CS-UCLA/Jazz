package Jazz.NetShare.Library;

import com.limegroup.gnutella.FileManager;
import com.limegroup.gnutella.SettingsManager;
import com.limegroup.gnutella.RouterService;
import com.limegroup.gnutella.util.CommonUtils;
import Jazz.NetShare.*;
//import Jazz.NetShare.Mp3.PlayListGUI;

import java.io.*;
import javax.swing.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.event.*;


/**
 * This class functions as an initializer for all of the elements
 * of the library and as a mediator between library objects.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class LibraryMediator {

	/**
	 * Singleton instance of this class.
	 */
	private static final LibraryMediator INSTANCE = new LibraryMediator();
	
	/**
	 * Constant handle to the <tt>SettingsManager</tt>.
	 */
    private final SettingsManager SETTINGS = SettingsManager.instance();
    
    /**
     * Constant handle to the <tt>LibraryTree</tt> library controller.
     */
    private static final LibraryTree  LIBRARY_TREE = new LibraryTree();
    
    /**
     * Constant handle to the <tt>LibraryTable</tt> that displays the files
     * in a given directory.
     */
    private static final LibraryTable LIBRARY_TABLE = new LibraryTable();

    /**
     * Constant handle to the class the constructs the library components.
     */
	private static final LibraryConstructor LIBRARY_CONSTRUCTOR =
		new LibraryConstructor(LIBRARY_TABLE, LIBRARY_TREE);

    /**
     * Constant handle to the class that displays the play list UI.
     */
    //private final PlayListGUI PLAY_LIST = PlayListGUI.instance();
    

	/**
	 * Instance accessor following singleton.  Returns the 
	 * <tt>LibraryView</tt> instance.
	 *
	 * @return the <tt>LibraryView</tt> instance
	 */
	public static LibraryMediator instance() {
		return INSTANCE;
	}

    /** 
	 * Constructs a new <tt>LibraryMediator</tt> instance to manage calls
	 * between library components.
	 */
    private LibraryMediator() {		
		GUIMediator.setSplashScreenString(
		    GUIMediator.getStringResource("SPLASH_STATUS_LIBRARY_WINDOW"));
    }

	/**
	 * Returns the <tt>JComponent</tt> that contains all of the elements of
	 * the library.
	 *
	 * @return the <tt>JComponent</tt> that contains all of the elements of
	 * the library.
	 */
	public JComponent getComponent() {
		return LIBRARY_CONSTRUCTOR.getComponent();
	}

    /**
	 * Tells the library to launch the application associated with the 
	 * selected row in the library. 
	 */
    public void launch() {
		LIBRARY_TABLE.launch();
    }

    /**
	 * Deletes the currently selected rows in the table. 
	 */
    public void deleteLibraryFile() {
        LIBRARY_TABLE.deleteRows();
    }

	/**
	 * Removes the gui elements of the library tree and table.
	 */
	public void clearLibrary() {
		LIBRARY_TREE.clear();
		LIBRARY_TABLE.clear();
	}

	/**
	 * Reloads all file and directories in the library.
	 */
    public void refresh() {
		LIBRARY_TABLE.handleRefresh();
		if(LIBRARY_TREE.incompleteDirectoryIsSelected()) {
			showIncompleteFiles();
		}
		else {
			RouterService r = GUIMediator.instance().getRouter();
            FileManager fm = r.getFileManager();
            fm.loadSettings(false);		   
		}
    }

    /** 
	 * Displays a file chooser for selecting a new folder to share and 
	 * adds that new folder to the settings and FileManager.
	 */
    public void addSharedLibraryFolder() {
		File dir = null;
		if(!CommonUtils.isMacOSX()) {
			JFileChooser fileChooser = GUIMediator.getDirectoryChooser();
			
			if(fileChooser.showOpenDialog(GUIMediator.getAppFrame()) !=
			   JFileChooser.APPROVE_OPTION) return;
			
			dir = fileChooser.getSelectedFile();
		} else {
			FileDialog fileDialog = GUIMediator.getOSXDirectoryChooser();
			fileDialog.setVisible(true);
			String dirStr = fileDialog.getDirectory();
			String fileStr = fileDialog.getFile();
			if((dirStr==null) || (fileStr==null)) return;
			dir = new File(dirStr, fileStr);
		}

		if(!dir.isDirectory() || !dir.canRead()) {
			GUIMediator.showError("ERROR_INVALID_SHARED_DIRECTORY");
			return;
		}
		try {
			SETTINGS.addDirectory(dir);
			// Rescan the directores into the FileManager.  
			// The loadSettings method is non-blocking, 
			// so this is safe to call here.  
			GUIMediator.instance().getRouter().getFileManager().loadSettings(false);
		} catch(IOException ioe) {				
		}			
    }

    /** 
	 * Refreshes the shared directories in the settings manager as well 
	 * as the files in the file manager based on the directories in the
	 * library tree.
	 */
    public void handleRootSharedDirectoryChange() {
        final File[] sharedDirectories = LIBRARY_TREE.getSharedDirectories();
        SETTINGS.setDirectories(sharedDirectories);
        GUIMediator.instance().getRouter().getFileManager().loadSettings(true);
    }

	/**
	 * Adds a shared directory to the library.
	 * 
	 * @param dir     a <tt>File</tt> instance denoting the abstract
	 *                pathname of the shared directory to add
	 *
	 * @param parent  a <tt>File</tt> instance denoting the abstract
	 *                pathname of the shared directory's parent directory
	 */
	public void addSharedDirectory(final File dir, final File parent) {
		LIBRARY_TREE.addSharedDirectory(dir, parent);
	}

	/**
	 * Adds a shared file to the library if its parent directory is
	 * currently selected in the library tree.
	 * 
	 * @param file    a <tt>File</tt> instance denoting the abstract
	 *                pathname of the shared file to add
	 *
	 * @param parent  a <tt>File</tt> instance denoting the abstract
	 *                pathname of the shared file's parent directory
	 *
	 */
	public void addSharedFile(final File file, final File parent) {
		if(LIBRARY_TREE.parentIsSelected(parent))
			LIBRARY_TABLE.addSharedFile(file);
	}

    /**
	 * Adds a new folder to the library. the new folder is a subdirectory 
	 * of the selcected folder. 
	 */
    public void addNewLibraryFolder() {
        LIBRARY_TREE.addNewLibraryFolder();
    }

    /** 
	 * Removesthe selected folder from the shared folder group.. 
	 */
    public void unshareLibraryFolder() {
        LIBRARY_TREE.unshareLibraryFolder();
    }

    /** 
	 * Renames the selected folder in the library. 
	 */
    public void renameLibraryFolder() {
        LIBRARY_TREE.renameLibraryFolder();
    }


    /** call this if you want the playlist to add a file.
    */
    void addFileToPlayList(File toAdd) {
        //PLAY_LIST.addFileToPlayList(toAdd);
    }

    /** call this if you want the specified file to be played.
    */
    void launchSong(File toPlay) {
        //PLAY_LIST.launchSong(toPlay);
    }


    /** 
	 * Obtains the shared files for the given directory and updates the 
	 * table accordingly.
	 *
	 * @param selectedDir the currently selected directory in
	 *        the library
	 */
    void updateTableFiles(File selectedDir) {
		File[] files = 
		    GUIMediator.instance().getRouter().getSharedFiles(selectedDir);
		if(files != null) {
			LIBRARY_TABLE.clear();
			int i = 0;		
			while(i < files.length) {
				LIBRARY_TABLE.addSharedFile(files[i]);
				i++;
			}
		} else {
			LIBRARY_TABLE.clear();
		}				  
    }

	/**
	 * Displays the files in the incomplete directory.
	 */
	void showIncompleteFiles() {
		LIBRARY_TABLE.clear();
  		File incFile = null;
		try {
			incFile = SETTINGS.getIncompleteDirectory();
		} catch(FileNotFoundException fnfe) {
			// we cannot do anything if we could not get the directory,
			// so simply return
			return;
		}
		String[] fileNames = incFile.list();
		if(fileNames != null) {
			String curPath;
			File curFile;
			int i = 0;			
			while(i < fileNames.length) {
				// do not show the download.dat file
				if(!fileNames[i].equals("downloads.dat")) {
					curFile = new File(incFile, fileNames[i]);
					if(curFile.isFile()) {					
						LIBRARY_TABLE.addSharedFile(curFile);
					}
				}
				i++;
			}
		}
	}


	/**
	 * Returns a boolean specifying whether or not a drag and drop event
	 * is currently allowable in the table.
	 *
	 * @return <tt>true</tt> if a drag and drop event is currently 
	 *         allowable, <tt>false</tt> otherwise
	 */
	boolean canDragAndDrop() {
		return LIBRARY_TABLE.canDragAndDrop();
	}

    /**
	 * Sets the flag for whether a muliple selection is active in
     * in the table. 
	 *
	 * @param multiSelection specifies whether or not there are multiple
	 *                       rows currently selected in the table
	 */
    void setMultiSelection(boolean multiSelection) {
        LIBRARY_TABLE.setMultiSelection(multiSelection);
    }

    /** 
	 * Returns a boolean for whether or not the multiple selection flag 
	 * in the table is on. 
	 *
	 * @return <tt>true</tt> if there are currently multiple rows 
	 *         selected in the table, <tt>false</tt> otherwise
	 */
    boolean getTableMultiSelection() {
        return LIBRARY_TABLE.getMultiSelection();
    }


	/**
	 * Handles a potential "drop" event  for files moved to a 
	 * new folder from the table.
	 *
	 * @param mousePoint A <tt>Point</tt> instance specifying
	 *                   the location where the mouse was released.
	 */
	void handleDropToTreePoint(Point mousePoint) {
		File file = LIBRARY_TREE.getFileForPoint(mousePoint);	

		// set the boolean for whether or not we are dropping a file
		// to the Incomplete folder
		boolean droppingToIncomplete 
		= LIBRARY_TREE.droppingToIncompleteFolder(mousePoint);

		// set the boolean for whether or not we are dragging from
		// the incomplete folder to another folder
		boolean draggingFromIncomplete
		= LIBRARY_TREE.incompleteDirectoryIsSelected();
		
		if(file != null) {
			String newFilePath = "";
			try {
				newFilePath = file.getCanonicalPath();
			} catch(IOException ioe) {
				return;
			}
			int[] rows = LIBRARY_TABLE.getSelectedRows();
			int length = rows.length;
			length--;
			File oldFile;
			File newFile;
			// rename the moved files to use their new
			// path values.
			while(length >= 0) {
				oldFile = LIBRARY_TABLE.getFile(rows[length]);					
				newFile = new File(newFilePath, oldFile.getName());
				boolean renamed = oldFile.renameTo(newFile);
				if(renamed) {
					if(droppingToIncomplete) 
						// handle dropping to the incomplete folder,
						// simply unsharing the file
						handleDropToIncomplete(oldFile);
										
					else if(draggingFromIncomplete) 
						// handle dragging from the incomplete to a
						// shared folder, simply adding it to the
						// FileManager
						handleDragFromIncomplete(newFile);
					else 
						// otherwise simple rename the file in the
						// FileManager
						handleStandardDragAndDrop(oldFile, newFile);
				}
				length--;
			}
		}
	}

	/**
	 * Sets the cursor in the tree and the table.
	 *
	 * @param cursor the <tt>Cursor</tt> to set in the tree and the table
	 */
	void setCursors(java.awt.Cursor cursor) {
		LIBRARY_TREE.setCursor(cursor);
		LIBRARY_TABLE.setCursor(cursor);
	}

	/**
	 * Returns the location of the LibraryTable on the screen.
	 *
	 * @return the <tt>Point</tt> instance containing the x,y position
	 *         of the table on the screen
	 */
	Point getTableLocation() {
		return LIBRARY_TABLE.getTableLocation();
	}

	/**
	 * Returns the location of the LibraryTree on the screen.
	 *
	 * @return the <tt>Point</tt> instance containing the x,y position
	 *         of the tree on the screen
	 */
	Point getTreeLocation() {
		return LIBRARY_TREE.getTreeLocation();
	}

	/**
	 * Returns the size of the LibraryTable on the screen.
	 *
	 * @return the <tt>Dimension</tt> instance containing the width and 
	 *         height of table
	 */
	Dimension getTableSize() {
		return LIBRARY_TABLE.getTableSize();
	}

	/**
	 * Returns the size of the LibraryTree on the screen.
	 *
	 * @return the <tt>Dimension</tt> instance containing the width and 
	 *         height of tree
	 */
	Dimension getTreeSize() {
		return LIBRARY_TREE.getTreeSize();
	}

	/**
	 * Shows the popup menu in the table in response to a mouse event.
	 *
	 * @param e the <tt>MouseEvent</tt> producing the popup request
	 */
	void showTablePopupMenu(MouseEvent e) {
		LIBRARY_TABLE.showPopup(e);
	}

    /**
	 * Returns the stored row in the table that could be the next selected row 
	 * depending on various conditions.
	 *
	 * @return The row of the current index candidate
	 */
    int getTableIndexCandidate() {
		return LIBRARY_TABLE.getIndexCandidate();
    }

	/**
	 * Returns the <tt>ListSelectionModel</tt> of the library table.
	 *
	 * @return the <tt>ListSelectionModel</tt> for the library table.
	 */
	ListSelectionModel getTableSelectionModel() {
		return LIBRARY_TABLE.getSelectionModel();
	}

	/**
	 * Handles the drag and drop case when a file is dragged from a shared 
	 * folder to the incomplete folder, simply removing that file from the 
	 * shared files in the FileManager.
	 *
	 * @param draggedFile the <tt>File</tt> instance denoting the abstract
	 *                    path of the file that was dropped to the incomplete
	 *                    directory
	 */
	private void handleDropToIncomplete(File draggedFile) {
		GUIMediator.instance().getRouter().getFileManager().removeFileIfShared(draggedFile);
		updateTableFiles(LIBRARY_TREE.getSelectedDirectory());
	}

	/**
	 * Handles the drag and drop case when a file is dragged from the 
	 * incomplete folder to a shared folder, simply adding that file to the 
	 * list of shared files.
	 *
	 * @param draggedFile the <tt>File</tt> instance denoting the abstract
	 *                    pathname of the file dragged from the incomplete 
	 *                    directory
	 */
	private void handleDragFromIncomplete(File draggedFile) {
		GUIMediator.instance().getRouter().getFileManager().addFileIfShared(draggedFile);
		showIncompleteFiles();
	}

	/**
	 * Handles FileManger interaction when a drag and drop event does not 
	 * involve the incomplete folder.
	 *
	 * @param oldFile the <tt>File</tt> instance denoting the old abstract
	 *                pathname of the file
	 *
	 * @param newFile the <tt>File</tt> instance denoting the new abstract
	 *                pathname of the file
	 */
	private void handleStandardDragAndDrop(File oldFile, File newFile) {
		GUIMediator.instance().getRouter().getFileManager().
		    renameFileIfShared(oldFile, newFile);
		updateTableFiles(LIBRARY_TREE.getSelectedDirectory());
	}
	
	/**
	 * Returns the selected rows in the table.
	 *
	 * @return an array of ints containing the row numbers that are selected
	 */
	int[] getSelectedRows() {
		return LIBRARY_TABLE.getSelectedRows();
	}

	/**
	 * Notifies the table that selected rows should be deleted.
	 */
	void deleteTableRows() {
		LIBRARY_TABLE.deleteRows();
	}

	/**
	 * Returns the <tt>File</tt> instance associated with the specified row
	 * in the table.
	 *
	 * @return the <tt>File</tt> instance associated with the specified
	 *  table row
	 */
	File getTableFile(int index) {
		return LIBRARY_TABLE.getFile(index);
	}

	/**
	 * Notifies the table that it should launch the annotation process 
	 * for selected files.
	 */
	void editMeta() {
		LIBRARY_TABLE.editMeta();
	}

	/**
	 * Forward the request to show an internal error to the user for
	 * debugging.
	 *
	 * @param t the <tt>Throwable</tt> instance to display
	 */
	static void showInternalError(Throwable t) {
		GUIMediator.showInternalError(t);
	}
}
