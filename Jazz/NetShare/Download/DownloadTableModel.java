package Jazz.NetShare.Download;

import com.limegroup.gnutella.gui.*;
import javax.swing.table.*;

/**
 * This class is the table model for the download window,
 * providing access to the column classes, cell values, etc.
 */
final class DownloadTableModel extends AbstractTableModel {

	/**
	 * Constant for the class that contains the actual download 
	 * data for each line.
	 */
	private final DownloadList LIST;

	/**
	 * Constant for the array of names for the columns.
	 */
	private final String[] COLUMN_NAMES = {
		GUIMediator.getStringResource("DOWNLOAD_NAME_COLUMN"),
		GUIMediator.getStringResource("DOWNLOAD_SIZE_COLUMN"),
		GUIMediator.getStringResource("DOWNLOAD_STATUS_COLUMN"),
		GUIMediator.getStringResource("DOWNLOAD_CHAT_COLUMN"),
		GUIMediator.getStringResource("DOWNLOAD_PROGRESS_COLUMN"),
		GUIMediator.getStringResource("DOWNLOAD_SPEED_COLUMN")
	};

	/**
	 * Array of classes for the columns.
	 */
	private final Class[] COLUMN_CLASSES = {
		String.class,
		SizeHolder.class,
		String.class,
		ChatHolder.class,
		ProgressBarHolder.class,
		String.class
	};

	/**
	 * Constructs a new <tt>DownloadTableModel</tt> instance,
	 * setting the <tt>LIST</tt> constant.
	 *
	 * @param list the <tt>DownloadList</tt> containing the data
	 *  for each download
	 */
	DownloadTableModel(DownloadList list) {
		LIST = list;
	}

	public int getColumnCount() {
		return COLUMN_NAMES.length;
	}
	
	public int getRowCount() {
		return LIST.size();
	}
	
	public String getColumnName(int col) {
		return COLUMN_NAMES[col];
	}
	
	public Class getColumnClass(int col){
		return COLUMN_CLASSES[col];
	}
	
	public Object getValueAt(int row, int col) {
		return LIST.getValueAt(row, col);
	}
}
