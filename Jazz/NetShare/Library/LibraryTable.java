package Jazz.NetShare.Library;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import java.io.*;
import java.awt.event.*;
import java.awt.*;
import com.sun.java.util.collections.*;
import java.util.StringTokenizer;
import com.limegroup.gnutella.xml.gui.*;
import com.limegroup.gnutella.xml.*;
import com.limegroup.gnutella.*;
import Jazz.NetShare.GUIMediator;
import com.limegroup.gnutella.util.*;

/**
 * This class wraps the JTable that displays files in the library, 
 * controlling access to the table and the various table properties. 
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class LibraryTable {

	private final LibraryMediator LIBRARY_MEDIATOR = 
		LibraryMediator.instance();

    private final JTable       TABLE = new JTable();;
    private final LibraryList  LIST = new LibraryList();
    private final AbstractTableModel TABLE_MODEL = 
		new LibraryTableModel(TABLE, LIST);

    private final JPopupMenu POPUP_MENU = new JPopupMenu();

    private boolean _shiftPressed;
    private boolean _multiSelection;
    private int _indexCandidate;

    /** 
	 * Constructs the elements of the table, including the underlying data
	 * model, listeners, etc.
	 */
    LibraryTable() {		
		TABLE.setModel(TABLE_MODEL);

		// add the column sorter listener to the table header
        TABLE.getTableHeader().addMouseListener(new ColumnSorter());
        TABLE.getColumnModel().getColumn(0).setPreferredWidth(150);
        TABLE.getColumnModel().getColumn(1).setPreferredWidth(40);
        TABLE.getColumnModel().getColumn(2).setPreferredWidth(30);
        TABLE.getColumnModel().getColumn(3).setPreferredWidth(120);
        TABLE.setColumnSelectionAllowed(false);
        TABLE.setShowGrid(false);
        TABLE.addKeyListener(new LibraryKeyListener());
		ListSelectionModel selectionModel = new LibraryListSelectionModel();
		selectionModel.setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
        TABLE.setSelectionModel(selectionModel);
        TABLE.setDefaultEditor(String.class, new LibraryTableCellEditor(this));

		makePopupMenu();
    }
	
	/**
	 * Adds the mouse listeners to the wrapped <tt>JTable</tt>.
	 *
	 * @param listener the <tt>DragSourceListener</tt> that handles mouse events
	 *                 for the library
	 */
	void addMouseListeners(final DragSourceListener listener) {
        TABLE.addMouseListener(listener);
        TABLE.addMouseMotionListener(listener);
	}

	/**
	 * Adds a new shared file to the underlying data structure.
	 *
	 * @param dir the <tt>File</tt> instance denoting the abstract
	 *            pathname of the new shared file to add to the table 
	 */
	void addSharedFile(final File file) {
		// if the table is editing a cell, cancel the editing so
		// that we do not unitentionally rename a file.
		if(TABLE.isEditing()) {
			CellEditor editor = TABLE.getCellEditor();
			editor.cancelCellEditing();
		}
		LIST.add(file);
		int size = LIST.size() - 1;
		TABLE_MODEL.fireTableRowsInserted(size, size);
	}

    /** 
	 * Generates the popup menu and listeners initiated by a right mouse click. 
	 */
	private void makePopupMenu() {
        final String launchString = 
        GUIMediator.getStringResource("LIBRARY_LAUNCH_BUTTON_LABEL");
        final String deleteString = 
        GUIMediator.getStringResource("LIBRARY_DELETE_BUTTON_LABEL");
        final String refreshString = 
        GUIMediator.getStringResource("LIBRARY_REFRESH_BUTTON_LABEL");
        final String annotateString = 
        GUIMediator.getStringResource("LIBRARY_ANNOTATE_BUTTON_LABEL");
        final String playlistString = 
        GUIMediator.getStringResource("LIBRARY_PLAYLIST_BUTTON_LABEL");
        final String buyString = 
        GUIMediator.getStringResource("SEARCH_BUY_CD_LABEL");
        final String bitziLookupString = 
        GUIMediator.getStringResource("SEARCH_PUBLIC_BITZI_LOOKUP_STRING");
        JMenuItem launchItem = new JMenuItem(launchString);
        JMenuItem deleteItem = new JMenuItem(deleteString);
        JMenuItem refreshItem = new JMenuItem(refreshString);
        JMenuItem annotateItem = new JMenuItem(annotateString);
        JMenuItem playlistItem = new JMenuItem(playlistString);
        JMenuItem bitziLookupItem = new JMenuItem(bitziLookupString);
        JMenuItem buyItem = new JMenuItem(buyString);
        launchItem.addActionListener(new LaunchListener());
        deleteItem.addActionListener(new DeleteListener());
        refreshItem.addActionListener(new RefreshListener());
        annotateItem.addActionListener(new AnnotateListener());
        playlistItem.addActionListener(new AddPLFileListener());
        bitziLookupItem.addActionListener(new BitziLookupListener());
        buyItem.addActionListener(new BuyListener());
        POPUP_MENU.add(launchItem);
        POPUP_MENU.add(deleteItem);
        POPUP_MENU.add(refreshItem);
        POPUP_MENU.add(annotateItem);
        if (!CommonUtils.isMacClassic())
            POPUP_MENU.add(playlistItem);
        POPUP_MENU.add(bitziLookupItem);
        POPUP_MENU.add(buyItem);
		
	}

    /**
	 * Allows the drag source listener to make the popup menu 
	 * appear on a right mouse click. 
	 *
	 * @param e the <tt>MouseEvent</tt> instance that triggered the
	 *          popup menu event
	 */
    void showPopup(MouseEvent e) {
        POPUP_MENU.show(TABLE, e.getX(), e.getY());
    }

    /**
	 * Returns the <tt>File</tt> stored at the specified row in the list. 
	 *
	 * @param row the row of the desired <tt>File</tt> instance in the 
	 *            list
	 *
	 * @return a <tt>File</tt> instance associated with the specified row
	 *         in the table
	 */
    File getFile(int row) {
		return LIST.getFile(row);
    }

    /** 
	 * Sets the flag for whether a muliple selection of rows is active 
	 * in the table.
	 *
	 * @param multiSelection specifies whether there are currently multiple
	 *                       rows selected in the table
	 */
    void setMultiSelection(boolean multiSelection) {
        _multiSelection = multiSelection;
    }

    /**
	 * Accessor for whether or not the multiple selection
	 * flag in the table is on.
	 *
	 * @return <tt>true</tt> if there are currently multiple rows selected
	 *         in the table, <tt>false</tt> otherwise
	 */
    boolean getMultiSelection() {
        return _multiSelection;
    }

    /**
	 * Returns the stored row in the table that could be the next selected row 
	 * depending on various conditions.
	 *
	 * @return The row of the current index candidate
	 */
    int getIndexCandidate() {
		return _indexCandidate;
    }

    /** 
	 * Accessor for the table that this class wraps. 
	 *
	 * @return The <tt>JTable</tt> instance used by the library.
	 */
    JTable getTable() {
        return TABLE;
    }

	/**
	 * Accessor for the <tt>ListSelectionModel</tt> for the wrapped 
	 * <tt>JTable</tt> instance.
	 */
	ListSelectionModel getSelectionModel() {
		return TABLE.getSelectionModel();
	}

    /** 
	 * Removes all of the entries in the table. 
	 */
    void clear() {
		TABLE.getSelectionModel().clearSelection();
        LIST.clear();
		TABLE_MODEL.fireTableRowsDeleted(0,LIST.size());		
    }

	/**
	 * Takes all actions necessary to refresh the table, including clearing
	 * the table entries and notifying the underlying data structure to take
	 * any necessary actions.
	 */
	void handleRefresh() {
		LIST.handleRefresh();
		clear();
	}

    /**
     * shows the user a meta-data for the file(if any) and allow the user
     * to edit it.
     */
    void editMeta(){
        //get the selected file. If there are more than 1 we just use the 
        // last one. 
        int[] rows = TABLE.getSelectedRows();
        int k = rows.length;
        if(k == 0)
            return;
        int index = rows[k-1];//this is the index of the last row selected
        File file = LIST.getFile(index);
        String fullName = "";
        try{
            fullName = file.getCanonicalPath();
        }catch(IOException ee){//if there is an exception return
            return;
        }
        //Now docsOfFile has all LimeXMLDocuments pertainint to selected file
        Frame mainF = GUIMediator.getAppFrame();
        MetaEditorFrame metaEditor = new MetaEditorFrame(fullName,mainF);
        metaEditor.show();
    }

	/**
	 * Performs the Bitzi lookup for the selected files in the library.
	 */
    void doBitziLookup(){
        FileManager fileManager = GUIMediator.instance().getRouter().getFileManager();
        // get the selected file. If there are more than 1 we just use the 
        // last one. 
        int[] rows = TABLE.getSelectedRows();
        int k = rows.length;
        if(k == 0)
            return;
        int index = rows[k-1];//this is the index of the last row selected
        // FileDesc fd = fileManager.getFileDescMatching(LIST.getFile(index).getAbsolutePath(),LIST.getSize(index));
        FileDesc fd = null;
        if (fd==null) {
            // noop
            return;
        }
        String urn = fd.getSHA1Urn().toString();
		if(urn==null) {
            // unable to do lookup -- perhaps SHA1 not calculated yet?; 
            // could show dialog suggesting user try again later but won't for now
            return;
        }
        int hashstart = 1+urn.indexOf(":",4);
        // TODO: grab this lookup URL from a template somewhere
        String lookupUrl = "http://bitzi.com/lookup/"+urn.substring(hashstart)+"?ref=limewire";
        try {
            Launcher.openURL(lookupUrl);
        } catch (IOException ioe) {
            // do nothing
        }
    }


    void buyItem(){
        MetaFileManager mfm = (MetaFileManager)
                           GUIMediator.instance().getRouter().getFileManager();
        //get the selected file. If there are more than 1 we just use the 
        // last one. 
        int[] rows = TABLE.getSelectedRows();
        int k = rows.length;
        if(k == 0)
            return;
        int index = rows[k-1];//this is the index of the last row selected
        File file = LIST.getFile(index);
        String name = LIST.getName(index);
        String schemaURI = "http://www.limewire.com/schemas/audio.xsd";
        //System.out.println("Getting document from mfm");
        LimeXMLDocument doc = mfm.getDocument(schemaURI,file);
        String retString = "";
        if(doc != null){
            //System.out.println("Good Search");
            String artist = doc.getValue("audios__audio__artist__");
            if(artist!= null){
                StringTokenizer t2 = new StringTokenizer(artist);
                while(t2.hasMoreTokens()){
                    retString = retString+"%20"+t2.nextToken();
                }
            }
            String album = doc.getValue("audios__audio__album__");
            if(album!=null){
                retString=retString+"+";
                StringTokenizer t3 = new StringTokenizer(album);
                while(t3.hasMoreTokens()){
                    retString=retString+"%20"+t3.nextToken();
                }
            }
        }
        if (doc== null || retString.equals("")){//video etc. or bad audio data
            //System.out.println("Bad Search");
            StringTokenizer t1 = new StringTokenizer(name,"-_*~ ");
            while (t1.hasMoreTokens())
                retString = retString+"%20"+t1.nextToken();
        }
        retString = retString+"&mode=music";//add the mode
        String httpReq = "http://www.limewire.com/buystuff"+
                                    "?tag=wwwlimewireco-20&keyword="+retString;
        //System.out.println("Sumeet request ="+retString);
        try{
            GUIMediator.instance().openURL(httpReq);
        }catch(IOException e){//nop
        }
    }

        
        //Thadani

    /** 
	 * Deletes the selected rows in the table. 
	 */
	void deleteRows() {
        int[] rows = TABLE.getSelectedRows();
        if(rows.length > 0) {
			String msgKey = "MESSAGE_CONFIRM_FILE_DELETE";
			int response = GUIMediator.showYesNoMessage(msgKey);
            if(response != GUIMediator.YES_OPTION) return;			

			if(TABLE.isEditing()) {
				TableCellEditor editor = TABLE.getCellEditor();
				editor.cancelCellEditing();
			}
			int i = rows.length;
			i--;
			while(i >= 0) {
				File file = LIST.getFile(rows[i]);
				if(file.delete()) {
					LIST.remove(rows[i]);
					TABLE_MODEL.fireTableRowsDeleted(rows[i],rows[i]);
					// make sure the file manager
					// stops sharing the file
					GUIMediator.instance().getRouter().
                                 getFileManager().removeFileIfShared(file);
				}
				else {
					final String key1 = "MESSAGE_UNABLE_TO_DELETE_FILE_START";
					final String key2 = "MESSAGE_UNABLE_TO_DELETE_FILE_END";
					final String msg = "'"+file.getName()+"'.";
					// notify the user that deletion failed
					GUIMediator.showError(key1, msg, key2);
				}
				i--;
			}
			TABLE.getSelectionModel().clearSelection();
		}
    }

    /** 
	 * Launches the associated applications for each selected file 
	 * in the library if it can. 
	 */
	void launch() {
        int[] rows = TABLE.getSelectedRows();
        boolean mp3Launched = false;
		for(int i = 0, l = rows.length; i < l; i++) {
			try {
                File currFile = LIST.getFile(rows[i]);
                if (SettingsManager.instance().getPlayerEnabled() && 
					(CommonUtils.canLaunchFileWithQuickTime(currFile) ||
					 LimeXMLUtils.isMP3File(currFile))) {
                    // start playing the first mp3 you encounter.  everything
                    // else (mp3) is dropped on the floor
                    if (!mp3Launched) {
                        LIBRARY_MEDIATOR.launchSong(currFile);
                        mp3Launched = true;
                    }
                }
                else
                    GUIMediator.launchFile(currFile);
			} catch(IOException ioe) {
				// all we can do is try to launch the file.
			}			
		}
    }

	/**
	 * Handles a name change of one of the files displayed.
	 * 
	 * @param newName The new name of the file
	 *
	 * @return A <tt>String</tt> that is the name of the file
	 *         after this method is called. This is the new name if
	 *         the name change succeeded, and the old name otherwise.
	 */
	String handleNameChange(String newName) {
		int row = TABLE.getEditingRow();
		File oldFile = LIST.getFile(row);
		String parent = oldFile.getParent();
		String nameToReturn = newName;
		newName = newName + "." + LIST.getType(row);
		File newFile = new File(parent, newName);
		if(!(LIST.getName(row)).equals(newName)) {
			boolean b = oldFile.renameTo(newFile);
			if(b) {
				GUIMediator.instance().getRouter().
                       getFileManager().renameFileIfShared(oldFile, newFile);
				LIST.handleFileChangeInternal(row, newFile);
				return nameToReturn;
			}
			else {
				final String key1 = "MESSAGE_UNABLE_TO_RENAME_FILE_START";
				final String key2 = "MESSAGE_UNABLE_TO_RENAME_FILE_END";
				final String msg = "'"+LIST.getName(row)+"'.";
				// notify the user that renaming failed
				GUIMediator.showError(key1, msg, key2);
				return LIST.getName(row);
			}
		}
		return nameToReturn;
	}

	/**
	 * Determines whether or not we can perform a drag and drop based on
	 * whether or not there is a row being edited in the table and 
	 * whether or not there are rows selected in the table.
	 *
     * @return  <tt>true</tt> if a drag and drop is currently allowed,,
     *          <tt>false</tt> otherwise
	 */
	boolean canDragAndDrop() {
		int[] rows = TABLE.getSelectedRows();
		if((rows.length > 0) && (!TABLE.isEditing())) {
			return true;
		}
		return false;
	}

	/**
	 * Sets the cursor in the table.
	 *
	 * @param cursor the <tt>Cursor</tt> to set in the table
	 */
	void setCursor(java.awt.Cursor cursor) {
		TABLE.setCursor(cursor);
	}

	/**
	 * Returns the location of the <tt>JTable</tt> on the screen.
	 *
	 * @return the <tt>Point</tt> instance containing the x,y position
	 *         of the <tt>JTable</tt> on the screen
	 */
	Point getTableLocation() {
		return TABLE.getLocationOnScreen();
	}

	/**
	 * Returns the size of the <tt>JTable</tt> on the screen.
	 *
	 * @return the <tt>Dimension</tt> instance containing the width and 
	 *         height of <tt>JTable</tt>
	 */
	Dimension getTableSize() {
		return TABLE.getSize();
	}

	/**
	 * Returns the selected rows in the table.
	 *
	 * @return an array of integers containing the indices of all selected rows, 
	 *         or an empty array if no row is selected
	 */
	int[] getSelectedRows() {
		return TABLE.getSelectedRows();
	}

    /**
	 * Mouse adaptor class that initiates sorting based on the column 
	 * in the table header
	 */
    private class ColumnSorter extends MouseAdapter {
        public void mouseClicked(MouseEvent me) {
			try {
				if(LIST.size()<2) return;
				TableColumnModel columnModel = TABLE.getColumnModel();
				int col = columnModel.getColumnIndexAtX(me.getX());
				int c = TABLE.convertColumnIndexToModel(col);
				if(me.getClickCount() == 1 && c != -1) {
					Class currentClass = TABLE_MODEL.getColumnClass(c);			
					LIST.sort(c, currentClass);
					TABLE_MODEL.fireTableDataChanged();					
				}
			} catch(Exception e) {
				LibraryMediator.showInternalError(e);
			}
        }
    }

    /**
	 * Class that handles a deletion action from the keyboard as well as 
	 * pressing of the shift key for file selection.
	 */
    private class LibraryKeyListener implements KeyListener {
        public void keyTyped(KeyEvent ke) {
			try {
				if(ke.getKeyChar() != KeyEvent.VK_BACK_SPACE) {
					return;
				}
				deleteRows();
			} catch(Exception e) {
				LibraryMediator.showInternalError(e);
			}
        }

        // sets the flag for whether or not shift
        // is pressed to true.  this is useful
        // for selection handling in the table,
        // as selections are handled differently
        // when shift is held down.
        public void keyPressed(KeyEvent e) {
            if(e.getKeyCode() == KeyEvent.VK_SHIFT)
                _shiftPressed = true;
        }

        // sets the shift key flag to false
        // if shift is released.
        public void keyReleased(KeyEvent e) {
            if(e.getKeyCode() == KeyEvent.VK_SHIFT)
                _shiftPressed = false;
        }
    }


    private class BitziLookupListener implements ActionListener {
        public void actionPerformed(ActionEvent e){
            doBitziLookup();
        }
    }

    private class BuyListener implements ActionListener {
        public void actionPerformed(ActionEvent ae){
			try {
				buyItem();
			} catch(Exception e) {
				LibraryMediator.showInternalError(e);
			}
        }
    }


    private class AddPLFileListener implements ActionListener{
        public void actionPerformed(ActionEvent ae){
			try {
				//get the selected file. If there are more than 1 we add all
				int[] rows = TABLE.getSelectedRows();
				for (int i = 0; i < rows.length; i++) {
					int index = rows[i]; // current index to add
					File file = LIST.getFile(index);
					LIBRARY_MEDIATOR.addFileToPlayList(file);
				}
			} catch(Exception e) {
				LibraryMediator.showInternalError(e);
			}
        }
    }



    /** 
	 * Class that overrides some of the functionality of the
	 * DefaultListSelectionListener class to get around the way it
	 * handles row selection on mouse drag events.
	 */
	private class LibraryListSelectionModel extends DefaultListSelectionModel {

		/**
		 * Overrides method from DefaultListSelectionModel to handle
		 * specialized library behavior.
		 */
		public void setSelectionInterval(int index0, int index1) {
			_indexCandidate = -1;
			if(_multiSelection) {
				_indexCandidate = index0;
			}
			if(!_multiSelection)
				super.setSelectionInterval(index0, index1);
			else if(getMinSelectionIndex() > index0 ||
					getMaxSelectionIndex() < index1)
				super.setSelectionInterval(index0, index1);
			
			else {
				_indexCandidate = index0;
			}
		}
	

		/** 
		 * This method is overridden so that dragging with multiple rows 
		 * selected does not continue selecting new rows/
		 */
		public void setLeadSelectionIndex(int index) {
			if(_shiftPressed) {
				super.setLeadSelectionIndex(index);
			}
		}
	}
}









