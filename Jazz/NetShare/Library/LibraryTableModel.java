package Jazz.NetShare.Library;

import Jazz.NetShare.GUIMediator;
import javax.swing.table.AbstractTableModel;
import javax.swing.*;

/** 
 * this class defines a table model for the table in the library.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|

class LibraryTableModel extends AbstractTableModel {

	/** 
	 * The names of the columns
	 */
	private final String[] COLUMN_NAMES = {
        GUIMediator.getStringResource("LIBRARY_TABLE_NAME"), 
        GUIMediator.getStringResource("LIBRARY_TABLE_SIZE"), 
        GUIMediator.getStringResource("LIBRARY_TABLE_TYPE"), 
        GUIMediator.getStringResource("LIBRARY_TABLE_PATH")
    };

	/**
	 * The underlying list data structure
	 */
	private LibraryList _list;

	/**
	 * The JTable that this is the model for
	 */
	private JTable _table;

	/**
	 * Creates a new <code>LibraryTableModel</code> instance associated with
	 * the <code>table</code> and <code>list</code> arguments.
	 *
	 * @param table the <code>JTable</code> instance to associate with this 
	 *              table model
	 *
	 * @param list  the <code>LibraryList</code> instance holding data for
	 *              this table
	 */
	LibraryTableModel(JTable table, LibraryList list) {
		_table = table;
		_list = list;
	}

	/** 
	 * Returns the number of columns. 
	 *
	 * @return the number of columns in the table
	 */
	public int getColumnCount() {
		return COLUMN_NAMES.length;
	}
	
	/** 
	 * Returns the number of rows. 
	 *
	 * @return the number of rows in the table
	 */
	public int getRowCount() {
		return _list.size();
	}
	
	/** 
	 * Returns the name of the specified column. 
	 *
	 * @param col the column whose name this method returns
	 *
	 * @return a <code>String</code> instance representing the name of the 
	 *         specified column
	 */
	public String getColumnName(int col) {
		return COLUMN_NAMES[col];
	}
	
	/** 
	 * Returns the class of the specified columns. 
	 *
	 * @param col the column whose associated <code>Class</code> this method 
	 *            returns.
	 *
	 * @return the <code>Class</code> associated with the column argument.
	 */
	public Class getColumnClass(int col) {
		return _list.getValueAt(0, col).getClass();
	}
	
	/** 
	 * Returns the objet stored at the specified cell in the table. 
	 *
	 * @param row the row of the cell in the table to access
	 *
	 * @param col the column of the cell in the table to access
	 *
	 * @return the <code>Object</code> stored at the specified location in 
	 *         the table
	 */
	public Object getValueAt(int row, int col) {
		return _list.getValueAt(row, col);
	}
	
	/** 
	 * Sets the <code>Object</code> instance stored at the specified cell 
	 * in the table. 
	 * 
	 * @param value the <code>Object</code> to store at the specified location
	 *
	 * @param row the row of the table to place the <code>value</code> argument
	 *
	 * @param col the column of the table to place the <code>value</code> argument
	 */
	public void setValueAt(Object value, int row, int col) {
		_list.setValueAt(value, row, col);
		fireTableCellUpdated(row,col);
	}
	
	/** 
	 * Returns a boolean specifying whether or not specific cell in the table 
	 * is editable. 
	 *
	 * @param row the row of the table to access
	 *
	 * @param col the column of the table to access
	 *
	 * @return <code>true</code> if the specified cell is editable, 
	 *         <code>false</code> otherwise
	 */
	public boolean isCellEditable(int row, int col) {
		ListSelectionModel selModel = _table.getSelectionModel();
		int min = selModel.getMinSelectionIndex();
		int max = selModel.getMaxSelectionIndex();
		if(min == max && col == 0) {
			if(_table.getSelectedRow() == row) {
				return true;
			}
		}
		return false;
	}
}
