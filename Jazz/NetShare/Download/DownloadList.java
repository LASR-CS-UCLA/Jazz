package Jazz.NetShare.Download;

import com.sun.java.util.collections.*;
import com.limegroup.gnutella.Downloader;
import com.limegroup.gnutella.gui.*;

/**
 * This class provides access to the <tt>ArrayList</tt> that stores all of the
 * downloads displayed in the download window.
 */
final class DownloadList implements Comparator {

	/**
	 * Constant for the <tt>ArrayList</tt> that contains all of the data about
	 * downloads.
	 */
	private final ArrayList LIST = new ArrayList();

	
	/**
	 * Variable for whether the list is currently sorted in ascending or
	 * descending order.
	 */
	private int _ascending = 1;

	/**
	 * Stores the current column being sorted.
	 */
	private int _col = 0;



	/**
	 * Returns the size of the enclosed <tt>ArrayList</tt>.
	 *
	 * @return the size of the enclosed <tt>ArrayList</tt>
	 */
	int size() {
		return LIST.size();
	}

	/**
	 * Sorts the list according to the specified column.
	 *
	 * @param col the column to sort by
	 */
	void sort(int col) {
		_ascending = -_ascending;
		_col = col;
		Collections.sort(LIST, this);
	}

	/** 
	 * Adds a new download to the beginning of the list, using the data
	 * in the supplied <tt>Downloader</tt>.
	 *
	 * @param downloader the <tt>Downloader</tt> that provides access to
	 *  data about the download
	 */
	void add(Downloader downloader) {
		LIST.add(0, new DownloadDataLine(downloader));
	}


	/**
	 * Returns the <tt>DownloadDataLine</tt> instance at the specified 
	 * index in the list.
	 *
	 * @param index the index of the desired <tt>DownloadDataLine</tt> instance
	 * @return the <tt>DownloadDataLine</tt> instance stored at the specified
	 *  index
	 */
	DownloadDataLine get(int index) {
		return (DownloadDataLine)LIST.get(index);
	}

	/**
	 * Removes the element at the specified index in the <tt>ArrayList</tt>.
	 *
	 * @param index the index of the element to remove
	 */
	void remove(int index) {
		((DownloadDataLine)LIST.get(index)).shutdown();
		LIST.remove(index);
	}


	/**
	 * Returns the <tt>Object</tt> stored at the specified row and column
	 * in the table.
	 *
	 * @param row the row to access
	 * @param col the column to access
	 * @return the <tt>Object</tt> stored at the requested location, or 
	 *  <tt>null</tt> if it does not exist
	 */
	Object getValueAt(int row, int col) {
		return ((DownloadDataLine)LIST.get(row)).getValueAt(col);
	}

	/** 
	 * Determines if the specified <tt>Downloader</tt> is already in the 
	 * list of downloads.
	 *
	 * @return <tt>true</tt> if the <tt>Downloader</tt> is already in the list,
	 *  <tt>false</tt> otherwise
	 */
	boolean containsDownloader(final Downloader downloader) {
		int end = LIST.size();
		for(int i = 0; i < end; i++) {
			DownloadDataLine dd = (DownloadDataLine)LIST.get(i);
			if(dd.containsDownloader(downloader)) return true;
		}
		return false;
	}

	/**
	 * Returns the index of the specified <tt>Downloader</tt> instance in the
	 * list, or -1 if it is not present.
	 *
	 * @return the index of the specified <tt>Downloader</tt> instance in the
	 * list, or -1 if it is not present
	 */
	int getDownloaderIndex(final Downloader downloader) {
		int end = LIST.size();
		for(int i = 0; i < end; i++) {
			DownloadDataLine dd = (DownloadDataLine)LIST.get(i);
			if(dd.containsDownloader(downloader)) return i;
		}
		return -1;
	}


	/**
	 * Returns a count the active downloads.
	 *
	 * @return the number of active downloads
	 */
	int countActiveDownloads() {
		int size  = LIST.size();
		int count = 0;

		for (int i=0; i<size; i++) {
			DownloadDataLine dd = (DownloadDataLine)LIST.get(i);
			if(!dd.isInactive()) count++;
		}
		return count;
	}

	/**
	 * Returns the currently connected downloads.
	 *
	 * @return the number of current downloads
	 */
	int getCurrentDownloads() {
		int size  = LIST.size();
		int count = 0;

		for (int i=0; i<size; i++) {
			DownloadDataLine dd = (DownloadDataLine)LIST.get(i);
			if(dd.isDownloading()) count++;
		}
		return count;
	}


	/**
	 * Updates the displayed data for the all downloads.
	 */
	void updateConnectionStats() {
		int size = LIST.size();
		boolean inactiveDownloadPresent = false;
		for(int i=0; i<size; i++) {
			DownloadDataLine dd = (DownloadDataLine)LIST.get(i);
			dd.update();
			if(dd.isInactive()) inactiveDownloadPresent = true;
		}
		DownloadMediator.setButtonEnabled(DownloadButtons.CLEAR_BUTTON, 
										  inactiveDownloadPresent);
	}

	/**
	 * Clears all completed downloads from the download list.
	 */
	void clearCompleted() {
		int size = LIST.size();
		size -= 1;
		for(int i=LIST.size()-1; i>=0; i--) {
			DownloadDataLine line = (DownloadDataLine)LIST.get(i);
			if(line.isInactive()) 
				DownloadMediator.removeDownloadAtIndex(i);
		}
		DownloadMediator.setButtonEnabled(DownloadButtons.CLEAR_BUTTON, false);
	}

	/**
	 * Implements the <tt>Comparator</tt> interface, comparing two
	 * <tt>DownloadDataLine</tt> instances.
	 *
	 * @param a the first <tt>Object</tt> to compare
	 * @param a the second <tt>Object</tt> to compare
	 */
	public int compare(Object a, Object b) {
		DownloadDataLine dda = (DownloadDataLine)a;
		DownloadDataLine ddb = (DownloadDataLine)b;

		switch(_col) {
		case 0:
		case 2:
		case 5:
			// handle string
			String value1 = ((String)dda.getValueAt(_col)).toLowerCase();
			String value2 = ((String)ddb.getValueAt(_col)).toLowerCase();
			return value1.compareTo(value2)*_ascending;

		case 1:
			SizeHolder holder1 = (SizeHolder)dda.getValueAt(_col);
			SizeHolder holder2 = (SizeHolder)ddb.getValueAt(_col);
			int sizea = holder1.getSize();
			int sizeb = holder2.getSize();
			return (sizea - sizeb)*_ascending;


		case 3:
			boolean b1 = 
			    ((Boolean)dda.getValueAt(_col)).booleanValue();
			boolean b2 = 
			    ((Boolean)ddb.getValueAt(_col)).booleanValue();

			if(b1 == b2) return 0;
			if(b1 && !b2) return -_ascending;
			return _ascending;

		case 4:
			ProgressBarHolder ph1 = 
			    (ProgressBarHolder)dda.getValueAt(_col);
			ProgressBarHolder ph2 = 
			    (ProgressBarHolder)ddb.getValueAt(_col);
			int int1 = ph1.getValue();
			int int2 = ph2.getValue();
			return (int1 -int2) * _ascending;
		default:
			return -1;

		}
	}
}








