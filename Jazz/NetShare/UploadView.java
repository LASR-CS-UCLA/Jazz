package Jazz.NetShare;

/**
 * @version 1.0 07/09/2000
 *
 */

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import com.sun.java.util.collections.*;
import java.net.*;
import java.text.*;
import com.limegroup.gnutella.*;
import com.limegroup.gnutella.util.*;


/**
 *  UploadView shows upload activity and allows cancelling of uploads.
 *
 */
public class UploadView extends PaddedPanel implements RefreshListener {
	
	// I'm don't really like these variables, but I am 
	// using them for two reasons.  The first, is becasue
	// I have moved away from the array of objects 
	// implementation that we used to have.  I also want
	// to make sure that when something is referred to, it
	// is always the same in all the data structures.  
	// This masking makes it somewhat independent from 
	// specific integer values.
	public static final int FILE = 0;
	public static final int HOST = 1;
	public static final int SIZE = 2;
	public static final int STATUS = 3;
	public static final int BAR = 4;
	public static final int SPEED = 5;
	public static final int NUMBER_OF_COLUMNS = 6;		
	
    private AbstractTableModel _dataModel;
    private JTable             _tableView;
    private JScrollPane        _scrollpane;
    private JPanel             _tablepane;
    private UploadList         _list;
    private SettingsManager    _settings;
    private int                _totUploads=0;

    UploadView() {
        super(GUIMediator.getStringResource("UPLOAD_TITLE"));
		GUIMediator.setSplashScreenString(
		    GUIMediator.getStringResource("SPLASH_STATUS_UPLOAD_WINDOW"));
		_settings = SettingsManager.instance();
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        _list  = new UploadList();
        _dataModel = new UploadTableModel();
 
        _tableView  = new JTable(_dataModel);
		
        String chatText = 
        GUIMediator.getStringResource("UPLOAD_CHAT_BUTTON_LABEL");
		JMenuItem chatItem   = new JMenuItem(chatText);
		ActionListener chatListener = new ChatListener();
		chatItem.addActionListener(chatListener);
		final JPopupMenu  popupMenu = new JPopupMenu();
		popupMenu.add(chatItem);		

		MouseListener mouseListener = new MouseAdapter() {
			public void mouseClicked(MouseEvent e ) {
				if(SwingUtilities.isRightMouseButton(e)) {
					int[] sel = _tableView.getSelectedRows();
					for(int i = 0; i < sel.length; i++) {
						Upload upload = _list.getUploadAt(sel[i]);
						Uploader uploader = upload.getUploader();
						if (uploader.chatEnabled() ) {
							popupMenu.show(_tableView, e.getX(), e.getY());
						}
					}

				}
			}
		};

		_tableView.addMouseListener(mouseListener);


        // add a little more space for the percentage
        // in the progress bars
        int height = _tableView.getRowHeight();
        _tableView.setRowHeight(height+1);
		_tableView.setShowGrid(false);
        _scrollpane = new JScrollPane(_tableView);
        _tablepane = new JPanel();
        _tablepane.setBackground(Color.white);
	    _scrollpane.getViewport().setBackground(Color.white);	
		_tablepane.setLayout(new BoxLayout(_tablepane, BoxLayout.Y_AXIS));
		_tablepane.add(_scrollpane);

        JTableHeader th = _tableView.getTableHeader(); 

        _tableView.getColumnModel().getColumn(0).setPreferredWidth(180);
        _tableView.getColumnModel().getColumn(1).setPreferredWidth(70);
        _tableView.getColumnModel().getColumn(2).setPreferredWidth(70);
        _tableView.getColumnModel().getColumn(3).setPreferredWidth(180); 

        th.addMouseListener(new ColumnSorter()); 


        add(_tablepane);
        setProgressBarRenderer(); 

        ActionListener killListener = new KillListener();
        ActionListener clearListener = new ClearListener();
      
        String[] buttonLabelKeys = {
			"UPLOAD_KILL_BUTTON_LABEL",
			"UPLOAD_CLEAR_BUTTON_LABEL",
		};
        String[] buttonTipKeys = {
			"UPLOAD_KILL_BUTTON_TIP",
			"UPLOAD_CLEAR_BUTTON_TIP",
		};

        ActionListener[] buttonListeners = {
			killListener,
			clearListener,
		};
        ButtonRow buttons = new ButtonRow(buttonLabelKeys,
                                          buttonTipKeys,
                                          buttonListeners,
                                          ButtonRow.X_AXIS,
                                          ButtonRow.NO_GLUE);
        add(buttons);
        GUIMediator.addRefreshListener(this);
    }

    public void addConnection(Uploader up) {
        _list.addRow(up);
    }

    public int getCurrentUploads() {
        return _list.getCurrentNumUploads();
    }

    /** 
     * Returns the total number of uploads attempted during this session.  This
     * is different from _getCurrentUploads.  Different requests from the same
     * host for the same file count as one upload.  
     */
    public int getTotalUploads() {
        return _totUploads;
    }

    private void setProgressBarRenderer() {
        ProgressBarRenderer pRend = new ProgressBarRenderer(_tableView);
        _tableView.setDefaultRenderer(ProgressBarHolder.class,
									  pRend);
    }

    public void removeConnection(Uploader client) {
		int state = client.getState();
        if ( _settings.getClearCompletedUpload() &&
			 ( state==Uploader.COMPLETE ||
			   state==Uploader.PUSH_FAILED ||
			   state==Uploader.LIMIT_REACHED ||
			   state==Uploader.INTERRUPTED ||
			   state==Uploader.FILE_NOT_FOUND ||
			   state==Uploader.FREELOADER )
			 ) {
            _list.removeConnection(client);
        }
		_dataModel.fireTableDataChanged();
    }

    /**
     *  Update the displayed connection stats for all connected connections
     */
    public void refresh() {
        _list.updateConnectionStats();
    }

    /**
     * changing the uploadview to allow for the sorting
     * of the columns when clicked.
     */
    public void sort(int col) {
        _list.sort(col);
        _dataModel.fireTableDataChanged();
    }


  
	/*****************************************************************
	 *                        LISTENERS
	 *
	 *****************************************************************/

	private class KillListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			// Remove all selected uploads
			int[] sel = _tableView.getSelectedRows();
			for(int i = sel.length-1; i >= 0; i--) {
                Upload up = _list.getUploadAt(sel[i]);
                Uploader uploader = up.getUploader();
                uploader.stop();
				_list.removeRow(sel[i]);
			}
			_dataModel.fireTableDataChanged();
		}
	}
	
	private class ClearListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			_list.clearCompleted();
			_dataModel.fireTableDataChanged();
		}
	}
	

	private class ChatListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			RouterService backend=GUIMediator.instance().getRouter();
			int[] sel = _tableView.getSelectedRows();
			for(int i = sel.length-1; i >= 0; i--) {
				Upload upload = _list.getUploadAt(i);
				Uploader uploader = upload.getUploader();
				if (uploader.chatEnabled() ) {
					String host = uploader.getChatHost();
					int port = uploader.getChatPort();
					backend.createChat(host, port);
				}
			}
		}
	}

	/*****************************************************************
	 *                        PRIVATE CLASSES
	 *
	 *****************************************************************/

	/**
	 * class: UploadTableModel
	 *
	 */ 
    private class UploadTableModel extends AbstractTableModel {
		
		// These methods always need to be implemented.
		public int getColumnCount() { return _list.getNumColumns(); }

		public int getRowCount() { return _list.getNumRows();}

		public Object getValueAt(int row, int col) {
  			if ( ( row >= (_list.getNumRows()) ) 
				 || ( col >= (_list.getNumColumns()) ) ) {
				return new String("");
			}
			return _list.getAt(row, col);
  		}
		
		public String getColumnName(int col) {
			return _list.getColumnName(col);
		}
		public Class getColumnClass(int col) {
			return getValueAt(0,col).getClass();
		}
		public boolean isCellEditable(int row, int col) {
			return false;
		}
		public void setValueAt(Object aValue, int row, int column) {
			if ( row >= _list.getNumRows() )
				return;
			_list.setAt(row, column, aValue);
			fireTableCellUpdated(row, column);
		}
        
	}
	
    /**
     * Hold connection information for the connection table
	 *
     */
    private class UploadList {

        private ArrayList _list;  // Holds instances of the Upload class
        private boolean _ascending;

        public UploadList() {
            _list = new ArrayList();
            _ascending = false;
        }
		
		/**
		 * returns the column name, based on the Upload
		 * final variables
		 */
		public String getColumnName(int i) {
			switch (i) {
			case FILE: 
				return 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_NAME");
			case HOST: 
				return 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_HOST");
			case SIZE:
				return 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_SIZE");
			case STATUS: 
				return 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_STATUS");
			case BAR: 
				return 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_PROGRESS");
			case SPEED:
				return 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_SPEED");
			}
			return new String("");
		}

		/** 
		 * returns the number of rows
		 */
        public int getNumRows() {return _list.size();}
	
		/** 
		 * returns the number of colums
		 */
        public int getNumColumns() {return NUMBER_OF_COLUMNS; }
            
		/**
		 * returns an element stored at the row
		 * and index specified.
		 */
		public Object getAt(int row, int column) {
			Upload up = (Upload)_list.get(row);
			return up.getAt(column);
		}
		
		/**
		 * sets the value stored at a specified
		 * row and column.
		 */
		public void setAt(int row, int column, Object obj) {
			Upload up = (Upload)_list.get(row);
			up.setAt(column, obj);
		}

		/**
		 * Removing a file by Object instead of index
		 */
		public void removeConnection(Uploader c) {

			Upload up;
			Uploader loader;

			for (int i = 0; i < _list.size(); i++) {
				up = (Upload)_list.get(i);
				loader = up.getUploader();
				if (loader == c) {
					removeRow(i);
					break;
				}
			}

        }

		/**
		 * This method makes sure that stop has been called
		 * on the Uploader before it is removed from the 
		 * list.
		 */
        public void removeRow( int row ) {
			try {
				_list.remove(row);
				_dataModel.fireTableRowsDeleted(row, row);
			} catch (IndexOutOfBoundsException e) {}
        }
		
		/**
		 * If the upload is not already in the list, then it is added.
         *  <p> 
         * With HTTP1.1 support, swarm downloads, and chunking, it becomes 
         * important that the GUI should not get updated whenever a little
         * chunk of a file is uploaded.
		 */
        public void addRow( Uploader uploader ) {
            if ( _list.contains(uploader) )
				return;
            
            Iterator iter = _list.iterator();
            for (int i=0; iter.hasNext(); i++) {
                Uploader other =((Upload)iter.next()).getUploader();
                boolean hostMatch = other.getHost().equals(uploader.getHost());
                boolean indexMatch= other.getIndex()==uploader.getIndex();
                boolean notUploading = other.getState()!= Uploader.UPLOADING;
                if(hostMatch && indexMatch && notUploading){
                    Upload u = new Upload(uploader);
                    _list.remove(i);
                    _list.add(i, u);
                    _dataModel.fireTableRowsUpdated(i, i);
                    return;
                }
            }

            //Cound not find an upload to replace? Put it on top
			Upload up = new Upload(uploader);
			_list.add(0, up);
            _dataModel.fireTableRowsInserted(0, 0);
            _totUploads++;
		}

		/**
		 * updates the status and the progress bar
		 */
        public void updateConnectionStats( ) {

            String status;
			int size;
			double rate;
			int percent;

            for ( int i = 0; i < _list.size(); i++ ) {
                Upload up = (Upload) _list.get(i);
				up.update();
				_dataModel.fireTableRowsUpdated(i,i);
            }
        }

		public Upload getUploadAt(int index) {
			return (Upload) _list.get(index);
		}
		
		/**
		 * returns the number of uploads that are currently
		 * in progress (those neither in an error state nor
		 * complete).
		 */
        public int getCurrentNumUploads( ) {
            int count = 0;
            Upload up;
            for ( int i = 0; i < _list.size(); i++ ) {
                up = (Upload)_list.get(i);
                if ( up.getState() == Uploader.UPLOADING )
					count++;
            }
            return count;
        }
		
		/**
		 * removes any uploads that are either complete
		 * or in an error state.
		 */
        public void clearCompleted() {
            Upload up;
			int state;
            for ( int i = _list.size()-1; i >= 0; i--) {
				up = (Upload)_list.get(i);
				state = up.getState();
				if ( state==Uploader.COMPLETE ||
					 state==Uploader.PUSH_FAILED ||
					 state==Uploader.LIMIT_REACHED ||
					 state==Uploader.INTERRUPTED ||
					 state==Uploader.FILE_NOT_FOUND ||
					 state==Uploader.FREELOADER )

					_list.remove(i);
			}
        }

		/**
		 * sorts the order of the list either ascending 
		 * or descending
		 */
        public void sort(int row) {
            Comparator comp;
            if(_ascending) {
				comp = new UploadComp(row,0);
				_ascending = false;
            }
            else {
				comp = new UploadComp(row,1);
				_ascending = true;
            }
            Collections.sort(_list, comp);
        }

    }


	/**
	 * little wrapper class that holds on to the size integer
	 * for a file so that we don't have to read it from disk 
	 * every time while sorting.
	 */
	private class SizeHolder {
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
	
	/**
	 * This private class holds the information on
	 * a particular download.   
	 */ 

	private class Upload {

		private Uploader _uploader;
		private String _fileName;
		private String _hostName;
		private String _status;
		private ProgressBarHolder _progressBar;
		private int _currentSize;
		private int _priorSize;
		// private int _fileSize;
		private String _rate;
		private SizeHolder _size;

		
		public Upload(Uploader up) {
			_uploader = up;
			_fileName = up.getFileName();
			_hostName = up.getHost();
			_progressBar = new ProgressBarHolder();
			_currentSize = 0; 
			_status = getStatus();
			// _fileSize = up.getFileSize();
			_size = new SizeHolder(up.getFileSize());
			_rate = rateToString(getRate());
		}
		
		/**
		 * Simple accessor methods
		 */
		public int getState() {return _uploader.getState();}
		public Uploader getUploader() {return _uploader;}
		public String getFileName() {return _fileName;}
		public String getHostName() {return _hostName;}
		public int getFileSize() {return _size.getSize();}
		public int getCurrentSize() {return _currentSize;}
		public ProgressBarHolder getProgressBar() {return _progressBar;}
		public String getSpeed() {return _rate;}

		private String rateToString(double rate) {
			// float s = this.getRate();
            NumberFormat formatter=new DecimalFormat();
            formatter.setMaximumFractionDigits(1);
			return (formatter.format(rate) + 
                    GUIMediator.getStringResource("UPLOAD_STRING_KBPSEC"));
		}

		/**
		 * I really don't like this method.  Also, I'm 
		 * not sure if it adds to the overhead.  The 
		 * order is totally arbitraty:
		 *   0 = "File";
		 *   1 = "Host";
		 *   2 = "Status";
		 *   3 = "Progress";
		 * This is to sort of simulate the array structure, 
		 * which is no longer implemented.  I'm using the
		 * static variables to ensure that the set and get
		 * correspond.
		 */

		public Object getAt(int i) {
			switch (i) {
			case FILE:
				return _fileName;
			case HOST:
				return _hostName;
			case STATUS:
				return getStatus();
			case BAR:
				return _progressBar;
			case SIZE:
				return _size; //.toString();
				// String size = GUIUtils.toKilobytes(_fileSize);
				// String size = java.lang.String.valueOf(_fileSize) + "KB";
				// return size;
			case SPEED:
				double r = getRate();
				_rate = rateToString(getRate());				
				return _rate;
			}
			// rather than returning null...
			return new String("");
		}
		
		/**
		 * This is the corresponding set method, 
		 * which I also feel is a sort of bad
		 */

		public void setAt(int i, Object obj) {
			switch (i) {
			case FILE:
			    _fileName = (String)obj;
				break;
			case HOST:
				_hostName = (String)obj;
				break;
			case STATUS:
				_status = (String)obj;
				break;
			case BAR:
				_progressBar = (ProgressBarHolder)obj;
				break;
			case SIZE:
				break;
			case SPEED:
				_rate = (String)obj;
				break;
			}
		}
		
		/**
		 * Returns the "status" based on the "state"
		 */
		public String getStatus() {
			int state = _uploader.getState();
			switch (state) {
			case Uploader.CONNECTING:
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_CONNECTING");
				break;
			case Uploader.UPLOADING:
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_UPLOADING");
				break;
			case Uploader.LIMIT_REACHED:
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_LIMITREACHED");
				break;
			case Uploader.FREELOADER:     
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_FREELOADER");
				break;
			case Uploader.PUSH_FAILED:
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_PUSHFAILED");
				break;
			case Uploader.INTERRUPTED:
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_INTERRUPTED");
				break;
			case Uploader.COMPLETE:
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_COMPLETE");
				break;
			case Uploader.FILE_NOT_FOUND:
				_status = 
                GUIMediator.getStringResource("UPLOAD_TABLE_STRING_FNF");
				break;
			default:
				Assert.that(false, "Internal error: upload in unknown state.");
			}
			return _status;
		}
		

		public void update() {
			setCurrentSize();
			setProgressValue(getPercent());
			getRate();
		}

		private double getRate() {
            double retVal=0;
            try{
                retVal = _uploader.getMeasuredBandwidth();
            } catch(InsufficientDataException ide) {
                retVal =0;
            }
            return retVal;
		}
		
		private int getPercent() {
            //guard clause for 0 size or -ve
            if(_size.getSize() <= 0)
                return 100; 
            
            //calculate percentage
			double d = (double)_currentSize/(double)_size.getSize();
			int percent = (int)(d*100); // the percent uploaded
            
            //never return more than 100%
            if(percent > 100)
                percent = 100;
            
            //return the percentage
			return percent;
		}


		private void setCurrentSize() {
			_priorSize = _currentSize;
			_currentSize = _uploader.amountUploaded();
		}

		/**
		 * sets the value of the progress bar
		 */
		private void setProgressValue(int p) {
			_progressBar.setValue(p);
		}		
		
	}
	
	
	/**
	 * class: ColumnsSorter
	 *
	 */ 
	private class ColumnSorter extends MouseAdapter {
        public void mouseClicked(MouseEvent e) {
            TableColumnModel columnModel = _tableView.getColumnModel();
            int col = columnModel.getColumnIndexAtX(e.getX());
            int c = _tableView.convertColumnIndexToModel(col);
            if(e.getClickCount() == 1 && c != -1) 
                sort(c);
        }
    }

	/**
	 * class: UploadComp
	 *
	 */ 
    private class UploadComp implements Comparator {
        private int col_;
        private int mode_;
        private final int ASCENDING = 0;

        public UploadComp(int col, int mode) {
            col_ = col;
            mode_ = mode;
        }

        public int compare(Object a, Object b) {
            int toReturn = 0;

			Upload ua = (Upload)a;
			Upload ub = (Upload)b;

            switch (col_) {
            case FILE:
            case HOST:
            case STATUS:
                String value1 = (String)ua.getAt(col_);
                String value2 = (String)ub.getAt(col_);
                if(mode_ == ASCENDING)
                    toReturn = value2.compareTo(value1);
                else
                    toReturn = value1.compareTo(value2);
                break;
            case BAR:
                ProgressBarHolder ph1 = (ProgressBarHolder)ua.getAt(col_);
                ProgressBarHolder ph2 = (ProgressBarHolder)ub.getAt(col_);
                int inta = ph1.getValue();
                int intb = ph2.getValue();
                if(mode_ == ASCENDING)
                    toReturn = -(inta - intb);
                else
                    toReturn = inta - intb;

                break;
			case SIZE:
				SizeHolder holder1 = (SizeHolder)ua.getAt(col_);
				SizeHolder holder2 = (SizeHolder)ub.getAt(col_);
				int sizea = holder1.getSize();
				int sizeb = holder2.getSize();
                if(mode_ == ASCENDING)
                    toReturn = -(sizea - sizeb);
                else
                    toReturn = sizea - sizeb;
				break;
			case SPEED:
				break;
            }

            return toReturn;
        }
    }
	
}






