package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.*;
import com.limegroup.gnutella.util.CommonUtils;
//import com.limegroup.gnutella.FileManager;
import Jazz.NetShare.FileManager;
import java.awt.event.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.util.StringTokenizer;

/**
 * This class defines the panel in the options window that allows the user
 * to change the directory that are shared.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class SharedDirPaneItem extends AbstractPaneItem {

	/**
	 * Constant handle to the <tt>StandardListEditor</tt> that adds and removes
	 * remove hosts to aumotically connect to.
	 */
	private final StandardListEditor DIR_LIST = 
		new StandardListEditor(new SelectSharedDirectoryListener());

	/**
	 * Boolean for whether or not the directories in the list have
	 * changed.
	 */
	private boolean _directoryAdded = false;

	/**
	 * The constructor constructs all of the elements of this 
	 * <tt>AbstractPaneItem</tt>.
	 *
	 * @param key the key for this <tt>AbstractPaneItem</tt> that the
	 *            superclass uses to generate strings
	 */
	public SharedDirPaneItem(final String key) {
		super(key);
		add(DIR_LIST.getComponent());
	}

    /** 
	 * Adds a directory to the string of shared directories,
     * checking to make sure that the directory is not already 
	 * contained in the shared directory String. 
	 *
	 * @param dir a <tt>File</tt> instance denoting the 
	 *            abstract pathname of the new shared directory
	 */
    private void addDirectory(File dir) {
		if(!dir.isDirectory()) return;

		boolean addIt = true;
		
		File[] dirs = DIR_LIST.getDataAsFileArray();

		String newPath = "";
		try {newPath = dir.getCanonicalPath();}
		catch(IOException ioe) {return;}

		for(int i=0; i<dirs.length; i++) {
			File file = dirs[i];
			String name = "";
			try {name = file.getCanonicalPath();}
			catch(IOException ioe) {continue;}
			if(name.equals(newPath)) {
				addIt = false;
				break;
			}
		}
		
		if(addIt) {
			DIR_LIST.addFile(dir);
			_directoryAdded = true;
		}
    }

	/** 
	 * This class  shows the <tt>JFileChooser</tt> when the user presses 
	 * the button to add a new directory to the shared directories.  It
	 * adds the directory only if does not already exist in the list.
	 */
  	private class SelectSharedDirectoryListener implements ActionListener {	   
  		public void actionPerformed(ActionEvent ae) {
			try {
				File dir = null;
				if(!CommonUtils.isMacOSX()) {
					JFileChooser fileChooser = MEDIATOR.getDirectoryChooser();
					int result = 
  		            fileChooser.showOpenDialog(
											   MEDIATOR.getMainOptionsComponent());
					if(result != JFileChooser.APPROVE_OPTION) return;
					dir = fileChooser.getSelectedFile();
					
				} else {
					FileDialog fileDialog = MEDIATOR.getOSXDirectoryChooser();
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
				SharedDirPaneItem.this.addDirectory(dir);
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}
  		}
  	}

	/**
	 * Handles the case where the save directory is not shared,
	 * prompting the user for whether or not they would like
	 * to share it if it is not already shared.
	 */
	private void handleSaveDirectory() {	
		boolean saveDirChanged = MEDIATOR.getSaveDirectoryChanged();

		if(!saveDirChanged) return;

		String msg = "MESSAGE_SHARE_SAVE_DIR";
		int response = GUIMediator.showYesNoMessage(msg);
		if(response == GUIMediator.YES_OPTION) {

			// we're relying on the new save directory already
			// having been set here...bad, bad, bad, but easier!
			try {
				File saveDirectory = SETTINGS.getSaveDirectory();
				addDirectory(saveDirectory);
			} catch(FileNotFoundException fnfe) {
				// don't want to add it if it's not there, but this
				// should not happen
			}
		}
	}


	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Sets the options for the fields in this <tt>PaneItem</tt> when the 
	 * window is shown.
	 */
	public void initOptions() {
		File[] dirs = SETTINGS.getDirectories();
		DIR_LIST.setListData(dirs);
		DIR_LIST.resetList();
		_directoryAdded = false;
	}

	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Applies the options currently set in this window, displaying an
	 * error message to the user if a setting could not be applied.
	 *
	 * @throws IOException if the options could not be applied for some reason
	 */
	public void applyOptions() throws IOException {

		handleSaveDirectory();
		
        // Handle a change to the shared directories or list of extensions.
        // The loadSettings method is non-blocking, so threads are needed.
        if(DIR_LIST.getListChanged() || _directoryAdded) {
			DIR_LIST.resetList();
			_directoryAdded = false;
			SETTINGS.setDirectories(DIR_LIST.getDataAsFileArray());
			
			Thread loadFileManagerSettings = new Thread() {
				public void run() {
					FileManager fm = 
					    GUIMediator.instance().getNetShareService().getFileManager();
					fm.loadSettings(true);                    
				}
			};
			loadFileManagerSettings.setDaemon(true);
			loadFileManagerSettings.start();
		}
	}
}
