package Jazz.NetShare.Library;

import Jazz.NetShare.GUIUtils;
import com.sun.java.util.collections.Comparator;
import com.sun.java.util.collections.Collections;
import com.sun.java.util.collections.ArrayList;
import javax.swing.*;
import java.io.File;
import java.io.IOException;

/** 
 * This class acts as a wrapper for the list data structure in the library.
 * It performs auxiliary functions on the list, such as sorting.
 */

//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|

class LibraryList implements Comparator {

	/**
	 * Constant for the column with the name of the file.
	 */
	private final int NAME_COL = 0;

	/**
	 * Constant for the column storing the size of the file.
	 */
	private final int SIZE_COL = 1;

	/**
	 * Constant for the column storing the file type (extension or more 
	 * more general type) of the file.
	 */
	private final int TYPE_COL = 2;

	/**
	 * Constant for the column storing the path (without file name) 
	 * of the file.
	 */
	private final int PATH_COL = 3;

	/**
	 * Constant for the column storing the file object associated with
	 * the given line in the table.
	 */
	private final int FILE_COL = 4;


	/** 
	 * The underlying ArrayList data structure.
	 */
	private ArrayList _arrayList;

	/**
	 * Boolean for determining whether or not the list is currently sorted
	 * in ascending or descending order.
	 */
	private boolean _ascending;
		
	/** 
	 * Specifies whether or not we should consider the list as having been 
	 * sorted, and its sort order toggled.
	 */
	private boolean _listOrderToggled;

	/**
	 * Maintains a reference to the current column.
	 */
	private int _sortColumn = 0;

	/**
	 * Handle to the class of the currently selected column.
	 */
	private Class _sortColumnClass = String.class;

	LibraryList() {
		_arrayList = new ArrayList();
		_ascending = true;
		_listOrderToggled = false;
	}

	/**
	 * Implements comparator interface.
	 *
	 * Compares <code>String</code> and <code>SizeHolder</code> object in the
	 * table.
	 *
	 * @param a  the first <code>Object</code> instance to compare
	 *
	 * @param b  the second <code>Object</code> instance to compare
	 *
	 * @return the value <code>0</code> if <code>a</code> and <code>b</code> 
	 *         evaluate to the same value, either lexicographically or numerically,
	 *         a value less than <code>0</code> if <code>a</code> is considered less
	 *         than <code>b</code>, and a value greater than zero if <code>a</code> is 
	 *         "greater than" <code>b</code>.
	 */
	public int compare(Object a, Object b) {	
		int toReturn;
		Object[] obj1 = (Object[])a;
		Object[] obj2 = (Object[])b;		
		if(_sortColumnClass == String.class) {
			String value1 = ((String)obj1[_sortColumn]).toLowerCase();
			String value2 = ((String)obj2[_sortColumn]).toLowerCase();
			if(_ascending) return value1.compareTo(value2); 
			else return value2.compareTo(value1);
		} else if(_sortColumnClass == SizeHolder.class) {
			int inta = ((SizeHolder)obj1[_sortColumn]).getSize();
			int intb = ((SizeHolder)obj2[_sortColumn]).getSize();
			if(_ascending) return -(inta - intb);
			else return (inta - intb); 
		} else return -1;			
	}


	/** 
	 * Adds a new file object to the table, accessing the necessary data 
	 * from it to display it in the table.
	 *
	 * @param file  The <code>File</code> instance denoting the abstract
	 *              pathname of the file to add to the list.
	 */
	void add(File file) {
		try {
			String fullPath = file.getCanonicalPath();
			String name     = file.getName();
			String type     = "";
			int index       = name.lastIndexOf(".");
			int index2      = fullPath.lastIndexOf(File.separator);
			String path     = fullPath.substring(0,index2);
			if(index != -1 && index != 0) {
				type = name.substring(index+1);
				name = name.substring(0, index);
			}
			Long l          = new Long(file.length());
			SizeHolder size = new SizeHolder(l.intValue());
			Object[] objs = {name,size,type,path,file};
			_arrayList.add(objs);
			//int	row = binarySearch(objs);
				
			// if the file is not already present, add it.
			//if(row != -1) {
			//_arrayList.add(row,objs);				
			// notify the table model of the change
			//_tableModel.fireTableRowsInserted(row, row);  
			//}
		} catch(IOException ioe) {
		}
	}

	/**
	 * this method implements a slightly modified binary search
	 * to insert new values into their sorted positions in the
	 * table.
	 * @return the index where we should insert the new value
	 *  into the list. returns -1 if the value is already present
	 *  NOTE: THIS SHOULD NEVER HAPPEN
	 */
	//  		int binarySearch(Object newObjKey) {
//  			int low = 0;
//  			int high = _arrayList.size()-1;
//  			int mid = 0;
//  			Object curObj = null;
//  			while(low <= high) {
//  				mid = (low + high)/2;
//  				int c = compareFullName(newObjKey, _arrayList.get(mid));
//  				if(c < 0) high = mid - 1;
				
//  				else if(c > 0) {
//  					low = mid + 1;
//  					if(low > high) return low;
//  				}

//  				// this means that it has found a file with the
//  				// same name -- this should never happen, 
//  				// return -1.
//  				else return -1;
//  			}
//  			return mid;
//  		}

	/** 
	 * Handles a change to the File object stored in the given row.
	 *
	 * @param row   The row of the File reference to change
	 *
	 * @param file  The new <code>File</code> instance to store at the
	 *              specified row
	 */
	void handleFileChangeInternal(int row, File file) {
		setValueAt(file, row, FILE_COL);
	}

	/** 
	 * Removes an element from the list and notifies the table model
	 *
	 * @param row  The index of the row to remove
	 */
	void remove(int row) {
		_arrayList.remove(row);
	}

	/** 
	 * Returns the size of the array list.
	 *
	 * @return  The number of rows in the list
	 */
	int size() {
		return _arrayList.size();
	}

	/** 
	 * Returns the object stored in the specified cell in the table.
	 *
	 * @param row  The row of the cell to access
	 * @param col  The column of the cell to access
	 * 
	 * @return  The <code>Object</code> stored at the specified "cell" in
	 *          the list
	 */
	Object getValueAt(int row, int col) {
		Object[] objs = (Object[])_arrayList.get(row);
		return objs[col];
	}

	/** 
	 * Sets the object stored at the specified cell in the table.
	 * 
	 * @param value  The new <code>Object</code> to store at the specified
	 *               "cell" in the list
	 *
	 * @param row    The row where the new value should be stored
	 *
	 * @param col    The column where the new value should be stored
	 */
	void setValueAt(Object value, int row, int col) {
		Object[] objs = (Object[])_arrayList.get(row);
		objs[col] = value;
	}

	/** 
	 * Returns the file extension for the given row.
	 * 
	 * @param row  The row of the file
	 *
	 * @return  A <code>String</code> object containing the file extension
	 */
	String getType(int row) {
		Object[] objs = (Object[])_arrayList.get(row);
		return (String)objs[TYPE_COL];
	}
		
	/** 
	 * Returns the file object stored in the given row.
	 * 
	 * @param row  The row of the file
	 *
	 * @return  The <code>File</code> object stored at the specified row
	 */
	File getFile(int row) {
		Object[] objs = (Object[])_arrayList.get(row);
		return (File)objs[FILE_COL];
	}

	/** 
	 * Returns the name of the file at the given row.
	 * 
	 * @param row  The row of the file
	 *
	 * @return  A <code>String</code> object containing the name of the file
	 */
	String getName(int row) {
		Object[] objs = (Object[])_arrayList.get(row);
		return (String)objs[NAME_COL];
	}

 	/** 
	 * Returns the name of the file at the given row.
	 * 
	 * @param row  The row of the file
	 *
	 * @return  A <code>String</code> object containing the name of the file
	 */
	int getSize(int row) {
		Object[] objs = (Object[])_arrayList.get(row);
		return ((SizeHolder)objs[SIZE_COL]).getSize();
	}

	/** 
	 * Initiates the sorting operation on the specified column.
	 *
	 * @param col the column to sort by
	 *
	 * @param currentClass the class of the object stored in the current column
	 */
	void sort(int col, Class currentClass) {
		_sortColumn = col;
		_sortColumnClass = currentClass;
		Collections.sort(_arrayList, this);
		_listOrderToggled = true;
		if(_ascending) _ascending = false;
		else _ascending = true;
	}

	/** 
	 * Clears the data in the list
	 */
	void clear() {
		_arrayList.clear();
	}

	/** 
	 * Handles a call to refresh the library.  Works around the ascending 
	 * variable having been toggled through checking a flag.
	 */
	void handleRefresh() {
		if(_listOrderToggled) {
			if(_ascending) _ascending = false;
			else _ascending = true;
		}
		_listOrderToggled = false;
	}

	/**
	 * Wrapper class that holds on to the size integer for a file so that 
	 * we don't have to read it from disk every time while sorting.
	 */
	class SizeHolder {
		String _string;
		int _size;
		private SizeHolder(int size) {
			_string = GUIUtils.toKilobytes(size);
			_size = size;
		}
		public String toString() {
			return _string;
		}
		private int getSize() {
			return _size;
		}
	}
}  
