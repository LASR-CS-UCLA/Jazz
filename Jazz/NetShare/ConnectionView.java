
package Jazz.NetShare;

/**
 *
 *
 * @version 1.0 07/09/2000
 * @author Greg Bildson
 */

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.text.Document;
import java.awt.event.*;
import java.awt.*;
import com.sun.java.util.collections.Iterator;
import java.util.StringTokenizer;
import com.sun.java.util.collections.*;
import java.net.*;
import java.text.*;

import com.limegroup.gnutella.Assert;
import com.limegroup.gnutella.Connection;
import com.limegroup.gnutella.ManagedConnection;
import com.limegroup.gnutella.util.ArrayListUtil;
import com.limegroup.gnutella.BadConnectionSettingException;
import com.limegroup.gnutella.Assert;
import com.limegroup.gnutella.Endpoint;

/**
 *  ConnectionView shows connection activity and allows additions and removal
 *  of connections.
 *
 *  @author Greg Bildson
 */
public class ConnectionView extends JPanel implements RefreshListener {
    private static final int COLUMNS=8;
    private static final int HOST_COL=0;
    private static final int TYPE_COL=1;
    private static final int MESSAGES_COL=2;
    private static final int BANDWIDTH_COL=3;
    private static final int DROP_COL=4;
    private static final int HORIZON_COL=5;
    private static final int HOST_INFO = 6;
    private static final int VENDOR_COL = 7;

    private int                    rowNum;
    private JButton                addButton;
    private JButton                removeButton;
    private JTextField             hostname;
    private JTextField             port;
    private JTextField             minConnections;
    //private JTextField             minInConnections;
    private AbstractTableModel     dataModel;
    private JTable                 tableView;
    private JScrollPane            scrollpane;
    private JPanel                 tablepane;
    private JTabbedPane            tabbedPane;
    private ConnectionList         list;
    private boolean                disableRemoteRemove = false;
    private SettingsManager        settings;
    private boolean                disableKeepAliveValidate = false;
    private KeepAliveDocumentListener keepAliveDocumentListener;
    private JButton                options;

	//private HostCatcherPanel       hostCatcherPanel;

    /** The left most panel containing the connect[ed]/disconnect[ed] icons
     *  and buttons.  Switcher lets you toggle between the two. */
    private JPanel 				   switchedPanel;
    private CardLayout 			   switcher;
	//private GUIMediator 		   mediator;
    
    private JLabel minLabel;
    NumberFormat formatter;    

    public ConnectionView() {

		GUIMediator.setSplashScreenString(
		    GUIMediator.getStringResource("SPLASH_STATUS_CONNECTION_WINDOW"));  
		//mediator=GUIMediator.instance();
		setLayout(new BorderLayout());

		// Create the connect/disconnect toggle buttons
        //createConnectButtons();

		// Create main connect window

        String title = GUIMediator.getStringResource("CV_PANEL_TITLE");
		PaddedPanel connectionPanel = new PaddedPanel(title);
		settings = SettingsManager.instance();

        rowNum = 0;
        final String[] names = {
            GUIMediator.getStringResource("CV_COLUMN_HOST"),
            GUIMediator.getStringResource("CV_COLUMN_STATUS"),
            GUIMediator.getStringResource("CV_COLUMN_MESSAGE"),
            GUIMediator.getStringResource("CV_COLUMN_BANDWIDTH"),
            GUIMediator.getStringResource("CV_COLUMN_DROPPED"),
            GUIMediator.getStringResource("CV_COLUMN_HOSTS"),
            GUIMediator.getStringResource("CV_COLUMN_PROTOCOL"),
            GUIMediator.getStringResource("CV_COLUMN_VENDOR")
        };
        list = new ConnectionList();

        // Create a quick and dirty model of the data.
        dataModel = new AbstractTableModel() {
            // These methods always need to be implemented.
            public int getColumnCount() { return names.length; }
            public int getRowCount() { return list.size();}
            public Object getValueAt(int row, int col) {
				if ( row < list.size() )
				return( list.get(row).displayed[col] );
				else
				return("");				
            }

            public String getColumnName(int column) {return names[column];}
            public Class getColumnClass(int col) {return getValueAt(0,col).getClass();}
            public boolean isCellEditable(int row, int col) {return (false);}
            public void setValueAt(Object aValue, int row, int column) {
				if ( row >= list.size() )
				return;
				list.get(row).displayed[column] = aValue;
				fireTableCellUpdated(row, column);
            }
		};

        tableView  = new JTable(dataModel);
		tableView.setShowGrid(false);
        scrollpane = new JScrollPane(tableView);
        scrollpane.setPreferredSize(new Dimension(440, 120));
        tablepane = new JPanel();
        tablepane.setLayout(new BorderLayout());
        tablepane.setBackground(Color.white);
		scrollpane.getViewport().setBackground(Color.white); 
        tablepane.add(scrollpane, BorderLayout.CENTER);

        tableView.getColumnModel().getColumn(HOST_COL).setPreferredWidth(100);
        tableView.getColumnModel().getColumn(TYPE_COL).setPreferredWidth(45);
        tableView.getColumnModel().getColumn(HORIZON_COL).setPreferredWidth(15);
        connectionPanel.add(tablepane);

        //Add sort listener
        tableView.getTableHeader().addMouseListener(
            new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    TableColumnModel columnModel = tableView.getColumnModel();
                    int col = columnModel.getColumnIndexAtX(e.getX());
                    int c = tableView.convertColumnIndexToModel(col);
                    if(e.getClickCount() == 1 && c != -1) 
                        sort(c);
                }
            }
        );                                                 

		// Fill in the connection controlls
        JPanel p = new JPanel();
        p.setLayout(new FlowLayout());
        String rbText = GUIMediator.getStringResource("CV_BUTTON_REMOVE");
        String rbToolTip =
        GUIMediator.getStringResource("CV_BUTTON_TOOLTIP_REMOVE");
        String abText = GUIMediator.getStringResource("CV_BUTTON_ADD");
        String abToolTip =
        GUIMediator.getStringResource("CV_BUTTON_TOOLTIP_ADD");
        removeButton = new JButton(rbText);
        removeButton.setToolTipText(rbToolTip);
        addButton    = new JButton(abText);
        addButton.setToolTipText(abToolTip);
        hostname     = new JTextField(20);
        port         = new WholeNumberField(6346,4);
        p.add(removeButton);
        p.add(addButton);
        p.add(hostname);
        p.add(port);
        connectionPanel.add(p);


		// Fill in bottom controls
        JPanel keepPanel = new JPanel();
        keepPanel.setLayout(new FlowLayout());
        String minLabelBeginText = 
        GUIMediator.getStringResource("CV_LABEL_KEEP_BEGIN");
        String minLabelEndTest = 
        GUIMediator.getStringResource("CV_LABEL_KEEP_END");
        minLabel  = new JLabel(minLabelBeginText + " ");
        minConnections = new WholeNumberField(0,2);
        JLabel minInLabel = new JLabel(" " + minLabelEndTest);
        keepPanel.add(minLabel);
        keepPanel.add(minConnections);        
        keepPanel.add(minInLabel);
        keepPanel.add(Box.createHorizontalStrut(10));
        connectionPanel.add(keepPanel);

        removeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				/* Adam, Why did you feel it was safe to remove the sort?
				// If you select up rather than select down this won't work
				// I believe.   --Greg
				//int[] sel = tableView.getSelectedRows();
				//int counter = sel.length;
				//counter--;
				//while(counter >= 0) {
					//ManagedConnection c = list.get(sel[counter]).connection;
					//disableRemoteRemove = true;
					//mediator.getRouter().removeConnection(c);
					//disableRemoteRemove = false;
					//list.removeRow(sel[counter]);
					//counter--;
				//}

				// Get the selected rows, sort and delete in reverse.
				int       row;
				int []    sel   = tableView.getSelectedRows();
				ArrayList slist = ArrayListUtil.buildArray(sel);
				Collections.sort(slist,
								 ArrayListUtil.integerComparator());
				int       n     = sel.length;
				for (int i=n-1; i>=0; i--) {
					row = ((Integer)slist.get(i)).intValue();

					// Only operate on valid rows
					if ( row < 0 || row >= list.size() )
						continue;

					ManagedConnection c    = list.get(row).connection;
					disableRemoteRemove   = true;
					GUIMediator.instance().getRouter().removeConnection(c);
					disableRemoteRemove   = false;
					list.removeRow(row);
				}

				validate();  // Hey, this is needed!! */
			} 
		});
        addButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String hostnamestr = hostname.getText();
				String portstr     = port.getText();
				int    portnum     = -1;
				try {
					portnum = Integer.parseInt(portstr);
				} catch (Exception ee) {
					portnum = 6346;
				}
				if ( !hostnamestr.equals("") )
					tryConnection(hostnamestr, portnum);
			}
		});

		hostname.addActionListener(new ActionListener() {        
			public void actionPerformed(ActionEvent e) {
				String hostnamestr = hostname.getText();
				String portstr     = port.getText();
				int    portnum     = -1;
				try {
					portnum = Integer.parseInt(portstr);
				} catch (Exception ee) {
					portnum = 6346;
				}
				if ( !hostnamestr.equals("") )
					tryConnection(hostnamestr, portnum);
			}
		});


        // Handle the input of the keep alive field with a special
        // textfield and a document handler
        keepAliveDocumentListener = new KeepAliveDocumentListener();
        minConnections.getDocument().addDocumentListener(
            keepAliveDocumentListener);
        setKeepAliveText(Integer.toString(settings.getKeepAlive()));

        //JPanel connSouthPanel = new JPanel();
        //connSouthPanel.setLayout(new BorderLayout());

        // Create QuickConnect and Host Catcher Panels
        //JPanel connSouthPanelCenter=new JPanel();
        //connSouthPanelCenter.setLayout(new GridLayout(1,2));
        //JPanel quickConnectCheckPanel = new QuickConnectPanels.QCCheckPanel();
        //JPanel quickConnectEditor = new QuickConnectPanels.QCEditor();
        //int width=quickConnectEditor.getPreferredSize().width;
        //quickConnectEditor.setPreferredSize(new Dimension(width, 20));

		//hostCatcherPanel = new HostCatcherPanel();
        //connSouthPanelCenter.add(quickConnectEditor);
        //connSouthPanelCenter.add(hostCatcherPanel);
        //connSouthPanel.add(connSouthPanelCenter, BorderLayout.CENTER);
        //connSouthPanel.add(quickConnectCheckPanel, BorderLayout.SOUTH);


		BoxPanel connectPanel = new BoxPanel(BoxPanel.X_AXIS);
		add(connectionPanel, BorderLayout.CENTER);
        //add(connSouthPanel, BorderLayout.SOUTH);

        formatter=new DecimalFormat();
        formatter.setMaximumFractionDigits(1);
        GUIMediator.addRefreshListener(this);
    }


	//--------------------------  Connect Toggle Code -------------------


	/** 
	 * tells the host catcher to initialize its list of hosts. 
	 */
	//void initHosts() {
		//hostCatcherPanel.initHosts();
	//}

    private class KeepAliveDocumentListener implements DocumentListener {
        public void insertUpdate(DocumentEvent e) {
            processKeepAliveChange(source(e));
        }
        public void removeUpdate(DocumentEvent e) {
            processKeepAliveChange(source(e));
        }
        public void changedUpdate(DocumentEvent e) {
        }

        private JTextField source(DocumentEvent e) {
            Document doc=e.getDocument();

            if (doc==minConnections.getDocument())
                return minConnections;
            else {
                Assert.that(false, "Unknown connection property");
                return null;
            }
        }
    }

    public void processKeepAliveChange(final JTextField source) {
        String val = source.getText();
        if ( val == null || val.equals("") || disableKeepAliveValidate )
            return;

        int n=Integer.parseInt(val);
        if (source==minConnections) {
            try {
                //validate and set the keep alive
                GUIMediator.instance().getRouter().setKeepAlive(n);
                //store it in the settings also, for persistence
                settings.setKeepAlive(n);
            } catch (BadConnectionSettingException e) {
                int reason=e.getReason();
                if (reason==e.TOO_HIGH_FOR_SPEED) 
                    showMessage("ERROR_KEEP_ALIVE");
                else if (reason==e.TOO_LOW_FOR_ULTRAPEER)
                    showMessage("ERROR_TOO_LOW_FOR_ULTRAPEER");
                else if (reason==e.TOO_HIGH_FOR_LEAF)
                    showMessage("ERROR_TOO_HIGH_FOR_LEAF");
                processKeepAliveSuggestion(source, e);
            }
        } 
		else {
            Assert.that(false, "Unknown connection property");
        }
    }

    /** 
	 * Called when user's keepAlive/maxIncoming values didn't work. 
	 */
    private void processKeepAliveSuggestion(
        final JTextField source, BadConnectionSettingException e) {        
        //Update incoming/outgoing values to suggestion.  Order does
        //not matter here since these values are not validated.
        final int outgoing=e.getSuggestedOutgoing();
        settings.setKeepAlive(outgoing);
  
        //Update the display.  Unfortunately we can't just call setText directly
        //because IllegalStateException will be thrown.  So invoke it later.
        //This is potentially a race condition, but it's not a fatal one.
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                disableKeepAliveValidate=true;
                minConnections.setText(String.valueOf(outgoing));
                disableKeepAliveValidate=false;
            }
        });        
        
        //adjust the connection fetchers
        GUIMediator.instance().getRouter().forceKeepAlive(outgoing);
    }


    /** 
     * @requires val can be parsed as a number
     * @modifies GUI
     * sets the text for the max number of outgoing connections
     */
    public void setKeepAliveText(String val) {
        disableKeepAliveValidate = true;
        minConnections.setText( val );
        disableKeepAliveValidate = false;
    }

	// YES we really want to override Container.validate() here!!
	// Thanks --Greg
    public void validate()
    {
        //dataModel.fireTableRowsUpdated(0, list.size());
        dataModel.fireTableRowsUpdated(0, 10000);
        tablepane.validate();
        scrollpane.validate();
    }



    private void tryConnection(String hostname, int portnum) {
        GUIMediator.instance().getRouter().connectToHostAsynchronously(hostname, portnum);
    }

    /**
     *  Clear the connections visually
     */
    public void clearConnections() {
		list.clear();
		setKeepAliveText("0");
    }

    /** 
     * @modifies this
     * if c is a ManagedConnection, adds c to this as
     * a connecting connection.     
     */
    public void addConnection(Connection c) {
        if (! (c instanceof ManagedConnection))
            return;            
        list.addRow((ManagedConnection)c);
        dataModel.fireTableRowsInserted(0, 0);
		validate();
		//hostCatcherPanel.removeHost(c.getOrigHost(), c.getOrigPort());
    }

    /** 
     * @requires c initialized
     * @modifies this
     * displays the resolved name for c
     */
    public void renameConnection(Connection c) {
        list.renameConnection(c);
		validate();
    }

    /**
     * @modifies this
     * marks that c is initialized
     */
    public void updateConnection(Connection c) {
        list.updateConnection(c);
		validate();
    }

    /**
     * @modifies this
     * removes c from this
     */
    public void removeConnection(Connection c) {
		// are we sure we need to do this????? -- adam
        // Suppress events during a GUI remove
        if (disableRemoteRemove)
            return;

        list.removeConnection(c);
		validate();
    }

    public void sort(int column) {
        list.sort(new RowComparator(column));
        validate();  //Could also fireModelX...
    }

    private final class RowComparator implements Comparator {
        private int column;

        public RowComparator(int column) {
            this.column=column;
        }

        public int compare(Object row1, Object row2) {
            Row r1=(Row)row1;
            Row r2=(Row)row2;
            ManagedConnection c1=(ManagedConnection)r1.connection;
            ManagedConnection c2=(ManagedConnection)r2.connection;
            
            //Use lexical sort for host and incoming/outgoing.  The call to
            //toString() is redundant now, but it allows us to store different
            //types in these columns in the future.
            if (column==HOST_COL) 
                return r1.displayed[HOST_COL].toString().compareTo(
                           r2.displayed[HOST_COL].toString());
            else if (column==TYPE_COL)
                return r1.displayed[TYPE_COL].toString().compareTo(
                           r2.displayed[TYPE_COL].toString());
            //Use specialized sort methods for remaining columns
            else if (column==MESSAGES_COL)
                return compareMessages(c1, c2);
            else if (column==BANDWIDTH_COL)
                return compareBandwidth(c1, c2);
            else if (column==HORIZON_COL)
                return compareHorizon(c1, c2);
            else if (column==DROP_COL)
                return compareDropped(c1, c2);
            else if (column==HOST_INFO)
                return compareHostInfo(c1, c2);
            else if (column==VENDOR_COL)
                return compareVendor(c1, c2);
            //Shouldn't happen, but we can recover robustly in case columns
            //change
            else
                return 0;

        }

        private int compareMessages(ManagedConnection c1,
                                    ManagedConnection c2) {
            //Sort by sum of incoming and outgoing
            int m1=c1.getNumMessagesReceived()
                  +c1.getNumMessagesSent();
            int m2=c2.getNumMessagesReceived()
                  +c2.getNumMessagesSent();
            return m2-m1;
        }

        private int compareBandwidth(ManagedConnection c1,
                                     ManagedConnection c2) {
            //Sort by sum of incoming and outgoing
            float b1=c1.getMeasuredDownstreamBandwidth()
                    +c1.getMeasuredUpstreamBandwidth();
            float b2=c2.getMeasuredDownstreamBandwidth()
                    +c2.getMeasuredUpstreamBandwidth();           
            return compareFloats(b2, b1);
        }

        private int compareDropped(ManagedConnection c1,
                                   ManagedConnection c2) {
            //Can't call getPercentReceivedDropped/getPercentSentDropped since
            //it resets values.  So we calculate cumulative drop rates instead.
            //That's useful too.
            return compareFloats(totalFractionDropped(c2),
                                 totalFractionDropped(c1));
        }

        private float totalFractionDropped(ManagedConnection c) {
            long total=c.getNumMessagesSent()
                      +c.getNumMessagesReceived();
            long bad = c.getNumSentMessagesDropped()
                      +c.getNumReceivedMessagesDropped();
            //+1 prevents divide-by-zero error
            return (float)bad/((float)total+1.0f);
        }

        private int compareFloats(float f1, float f2) {
            if (f1<f2)
                return -1;
            else if (f2<f1)
                return 1;
            else 
                return 0;
        }

        private int compareHorizon(ManagedConnection c1,
                                   ManagedConnection c2) {
            //A shielded leaf->ultrapeer connection is assumed to have infinite
            //horizon, more than any other connection except another
            //leaf->ultrapeer.
            if (c1.isClientSupernodeConnection() 
                    && c2.isClientSupernodeConnection()) 
                return 0;
            else if (c1.isClientSupernodeConnection())
                return -1;
            else if (c2.isClientSupernodeConnection())
                return 1;
            //Unrouted connnections use simple numeric comparison.
            else
                return (int)(c2.getNumHosts()-c1.getNumHosts());
        }

        private int compareHostInfo(ManagedConnection c1,
                                    ManagedConnection c2) {
            //Put high-bandwidth types first
            return weightHostInfo(c2)-weightHostInfo(c1);
        }

        private int weightHostInfo(ManagedConnection c) {
            //Assign weight based on bandwidth:
            //4. ultrapeer->ultrapeer
            //3. old-fashioned (unrouted)
            //2. ultrapeer->leaf
            //1. leaf->ultrapeer
            if (c.isSupernodeConnection()) {
                if (c.isClientSupernodeConnection())
                    return 1;
                else
                    return 4;                
            } else if (c.isSupernodeClientConnection()) {
                return 2;
            }
            return 3;
        }

        private int compareVendor(ManagedConnection c1,
                                  ManagedConnection c2) {
            String vendor1=c1.getUserAgent();
            if (vendor1==null)
                vendor1="";
            String vendor2=c2.getUserAgent();
            if (vendor2==null)
                vendor2="";
            //Puts unknown connections at the bottom.  Also happens to
            //put LimeWire at the top of the list. ;-)
            return vendor2.compareTo(vendor1);
        }
    } //end class RowComparator


    /**
     *  Update the displayed connection stats for all connected connections
     */
    public void refresh() {
        list.updateConnectionStats();
		validate();
    }

    /** 
     * A single row.  Consists of the displayed part (array of Objects) and the
     * underlying Connection.
     */
    private static class Row {            
        /** The COLUMNS columns displayed: 
         *      host/port, type, status, horizon   */
        Object[] displayed;            
        /** The underlying connection. */
        ManagedConnection connection;
        
        Row(Object[] displayed, ManagedConnection connection) {
            this.displayed=displayed;
            this.connection=connection;
        }
    }
    
    
    /**
     *  Hold connection information for the connection table
     */
    private class ConnectionList {
        /** The list of all rows. */
        private ArrayList /* of Row */ list;
        private NumberFormat formatter;
        private final String CONNECTING_STRING = 
            GUIMediator.getStringResource("CV_TABLE_STRING_CONNECTING");

        public ConnectionList() {
            list = new ArrayList();
            formatter=NumberFormat.getInstance();
            formatter.setMinimumFractionDigits(3);
            formatter.setMaximumFractionDigits(3);
        }

		public void clear() {
			list.clear();
			tableView.clearSelection();
			dataModel.fireTableRowsDeleted(0, size());
		}

        /**
         *  The size of the list
         */
        public int size() {
            return list.size();
        }

        public void removeRow(int row) {
            list.remove(row);
            dataModel.fireTableRowsDeleted(row, row);
        }

        public int findRow(Connection c) {
            int row = -1;
			int size = list.size();
            for(int i = 0; i < size; i++) {
                Row line = (Row) list.get(i);
                if (line.connection == c) {
                    row = i;
                    break;
                }
            }
            return row;
        }

        public void addRow( ManagedConnection c) {
            // A connection row should only be added once
            Assert.that(findRow(c) < 0);

            String hostport;

            if(c.isOutgoing()) {
                String hostname = c.getOrigHost();

				// Display router connections as public pong cache
				if ( hostname.equals(SettingsManager.DEDICATED_LIMEWIRE_ROUTER))
					hostname = SettingsManager.DEFAULT_LIMEWIRE_ROUTER;
                hostport = hostname+":"+String.valueOf(c.getOrigPort());
            } else
                hostport = c.getOrigHost();

            Object line[] = new Object[COLUMNS];
            line[HOST_COL] = hostport;
            line[TYPE_COL] = CONNECTING_STRING;
            line[MESSAGES_COL] = "";     //"0 / 0";
            line[BANDWIDTH_COL] = "";    //"0 / 0";
            line[DROP_COL] = "";         //" 0% / 0%";
            line[HORIZON_COL] = "";      //"0";            
            line[HOST_INFO] = getHostInfo(c);
            line[VENDOR_COL] = "";
            list.add(0, new Row(line, c) );
        }

        /**
         * @return meta information about the
         * connection
         */
        private String getHostInfo(Connection c){
            //Is this an improper core/gui dependency?
            if (c instanceof ManagedConnection) {
                ManagedConnection mc=(ManagedConnection)c;
                if(mc.isSupernodeClientConnection())
                    return GUIMediator.getStringResource("CV_TABLE_STRING_LEAF");
                else if (mc.isSupernodeConnection())
                    return GUIMediator.getStringResource("CV_TABLE_STRING_ULTRAPEER");
            }

            return GUIMediator.getStringResource("CV_TABLE_STRING_STANDARD");
        }
        
        public void updateConnection(Connection c) {
            int row = findRow(c);
            if (row == -1) {
                return;
            }

            Object line[] = ((Row)list.get(row)).displayed;
            line[TYPE_COL] = c.isOutgoing() ? 
            GUIMediator.getStringResource("CV_TABLE_STRING_OUTGOING") : 
            GUIMediator.getStringResource("CV_TABLE_STRING_INCOMING") ;
            line[HOST_INFO] = getHostInfo(c);
        }

        public void renameConnection(Connection c) {
            String ipport;
            if(c.isOutgoing())
                ipport = c.getInetAddress().getHostAddress() + ":" +
                         c.getOrigPort();
            else
                ipport = c.getInetAddress().getHostAddress();
            int row = findRow(c);
            if(row == -1) 
                return;
            
            Object line[] = ((Row)list.get(row)).displayed;
			// Change the name to the ip/port for everything but router connect
			if ( !((String)line[HOST_COL]).startsWith(
				   SettingsManager.DEFAULT_LIMEWIRE_ROUTER) )
                line[HOST_COL] = ipport;
        }

        public void removeConnection(Connection c) {
            int row = findRow(c);
            if (row == -1) 
                return;            
            removeRow(row);
        }

        /** 
		 * Returns the displayed portion of the given row. 
		 */
        public Row get(int row) {
            if ( row >= list.size() || row < 0 )
                return( null );
            return (Row)list.get(row);
        }

        /** 
         * Sorts this with the given comparator, which must accept Row's as
         * arguments. 
         */
        public void sort(Comparator comp) {
            Collections.sort(list, comp);
        }

		/**
		 *  Updates connections statistics displayed.
		 */
        public void updateConnectionStats() {
            
            //anu Hack
            //display node status
            //JAI-getRouter() - minLabel.setText((GUIMediator.instance().getRouter().isSupernode() ?
            //    GUIMediator.getStringResource("CV_STRING_ULTRAPEER") : GUIMediator.getStringResource("CV_STRING_CLIENT")) + "      " + GUIMediator.getStringResource("CV_LABEL_KEEP_BEGIN"));
                
            for (int i = 0; i < list.size(); i++) {
                Row row = (Row)list.get(i);
                Object line[] = row.displayed;
                ManagedConnection c = row.connection;

                //Don't update unconnected connections.  This is a bit of a hack.
                if(line[TYPE_COL].equals(CONNECTING_STRING)) 
                    continue;

                //Update send/receive statistics
                line[MESSAGES_COL]= c.getNumMessagesReceived()
				                    +" / "
				                    +c.getNumMessagesSent();

                line[BANDWIDTH_COL]=
                    formatter.format(c.getMeasuredDownstreamBandwidth())
                   +" / "
                   +formatter.format(c.getMeasuredUpstreamBandwidth())
                   +GUIMediator.getStringResource("CV_TABLE_STRING_KBPSEC");

                //Update drop rate statistics
                int recvDropped=Math.min(100, 
                                         (int)c.getPercentReceivedDropped());
                int sendDropped=Math.min(100, 
                                         (int)c.getPercentSentDropped());
                line[DROP_COL]=recvDropped+"% / "+sendDropped+"%";

                //Update horizon statistics.  Because we don't have accurate
                //statistics for leaf nodes, we put a "?" there to avoid
                //undercounting and confusing users.
                if (! c.isClientSupernodeConnection())
                    line[HORIZON_COL] = String.valueOf(c.getNumHosts());   
                else
                    line[HORIZON_COL] = "?";
                //Update Host Info
                line[HOST_INFO] = getHostInfo(c);
                String vendor=c.getUserAgent();
                if (vendor!=null)
                    line[VENDOR_COL]=vendor;
            }
        }
    }

    /** 
	 * Displays message as an informational dialog.  This method can be
     * called from a non-Swing thread. 
	 */
    private void showMessage(final String message) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                GUIMediator.showError(message);
            }
        });         
    }

}
