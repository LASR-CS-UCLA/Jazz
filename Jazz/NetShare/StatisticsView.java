package Jazz.NetShare;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import com.limegroup.gnutella.RouterService;

/**
 * This class creates the statistics window and contains the timer that 
 *  updates all of the statistics in the relevant classes.
 *
 * This class can easily hold more label views on new panels. Use the
 *  commented out FUTUREPanel code as a guide.
 * @author ctmoore@gottapee.com & previous Dialog off which this was modeled
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|

public final class StatisticsView extends JDialog 
	implements ActionListener, RefreshListener {

	/**
	 * constant for the width of the statistics dialog window.
	 */
	private final int STATISTICS_WIDTH = 440;

	/**
	 * constant for the height of the statistics dialog window.
	 */
	private final int STATISTICS_HEIGHT = 195;

	/**
	 * constant used to convert numeric values to String text
	 * @see StatisticsView#toCommaDelimitedStringHelper
	 */
	private final static char[] DIGIT_TO_CHAR_MAP = {
		'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
	
    /**
	 * GUI widgets
	 */
	private JLabel _numConnLabel		= new JLabel("0"); //"0" is static
    private JLabel _numUploadLabel		= new JLabel("0"); //reuse unnecessary
    private JLabel _numDownloadLabel	= new JLabel("0");
	private JLabel _numHostsLabel		= new JLabel("0");
    private JLabel _numFilesLabel		= new JLabel("0");
    private JLabel _numKBLabel			= new JLabel("0");
    
    private JLabel _numMessagesText		= new JLabel("0");
    private JLabel _numSearchesText		= new JLabel("0");
    private JLabel _numRoutingErrorText	= new JLabel("0");
    private JLabel _numDroppedMsgsText	= new JLabel("0");
    private JLabel _numDownloadText		= new JLabel("0");
    private JLabel _numUploadText		= new JLabel("0");

    private JButton _updateButton; //TODO:?? make this button Close??
    
    /**
     * updates the statistic fields while the gui is visible
     */
	private Timer   _updateStatsTimer;
	/**
	 * Creates all the gui widgets necessary to display this dialog
	 *  also establishes a timer to update itself, that doesn't start
	 *  until this dialog is visible
	 */
	public StatisticsView() {		
		super(GUIMediator.getAppFrame(), 
					GUIMediator.getStringResource("STATS_TITLE"));
		
		JPanel infoPanels = new JPanel(new GridLayout(0, 2, 2, 2));		
		//create a reusable grid bag, a gridbag is used so text descriptors
		// can align on the left while their values align on the right, the
		// gridbag will dynamically adjust component sizes as values change
        GridBagLayout gb = new GridBagLayout();
        GridBagConstraints grid = new GridBagConstraints();
        infoPanels.add( createNetInfo(gb, grid) ); //Network Infomation Panel
        infoPanels.add( createNetStats(gb, grid) ); //Network Statistics Panel
        //infoPanels.add( createFUTUREPanel(gb, grid) ); // comment 
        
        
        _updateButton  = new JButton(GUIMediator.getStringResource
                                     		("STATS_BUTTON_LABEL"));
        _updateButton.setMaximumSize(new Dimension(75,25)); //prevent stretching

        //reduce class overhead and reuse me as the listener
        _updateButton.addActionListener(this); 
		//TODO:  _updateStatsTimer = new javax.swing.Timer(1000, this);
		
        Container content = super.getContentPane(); //reuse the frames panel
		content.add(infoPanels, BorderLayout.CENTER);
        content.add(_updateButton, BorderLayout.SOUTH);
        super.setSize(STATISTICS_WIDTH, STATISTICS_HEIGHT);
        GUIMediator.addRefreshListener(this);

        /* Layout scheme of this dialog:
   		 *
   		 *  A more advanced GridBagLayout could replace this scheme, however it
   		 *   would be difficult to maintain and comprehend for open source code.
   		 *  BorderLayout used so the gui will stretch as the user resizes
   		 *  GridLayout used so the dialog doesn't relayout during stats updates
   		 *  GridBagLayout used for alignment and accomdates changing stats width
   		 *
   		 *				 		(CENTER)--> infoPanels:GridLayout
   		 *  content:BorderLayout
   		 *				 		(SOUTH)--> _updateButton
		 *
		 *
   		 *			 			 (COLUMN1)--> createNetInfo():GridBagLayout
   		 *			 			 
   		 *  infoPanels:GridLayout(COLUMN2)--> createNetStats():GridBagLayout
   		 *
   		 *				 		 (COLUMN3)--> createFuture():GridBagLayout
		 *
		 *
		 *			 					 (COLUMN1)--> description:JLabel
   		 *  createNetInfo():GridBagLayout
   		 *				 				 (COLUMN2)--> value:JLabel
		 *
   	     *	 
		 *			 					  (COLUMN1)--> description:JLabel
   		 *  createNetStats():GridBagLayout
   		 *				 				  (COLUMN2)--> value:JLabel
   		 *
   		 * @author ctmoore@gottapee.com
		 */
	}
	/**
	 * StatisticsView serves as the ActionListener for its buttons and timer.
	 * this method performs the action according to the source of the event.
	 */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == _updateStatsTimer) {
			this.refresh();
		}
		else if (e.getSource() == _updateButton) {
			try { //wrap in try catch so we don't blow SwingEventThread
				
			//JAI-getRouter: GUIMediator.instance().getRouter().updateHorizon();

			}catch (Throwable t) { 
				GUIMediator.showInternalError(t);
			} 
		}
		//else if (e.getSource() == _FUTUREButton) {
		//	//FUTURE action
		//}
	}
	/**
	 * here as a template for future use, compiler will throw out
	 */
	private JPanel createFUTUREPanel(GridBagLayout gb, GridBagConstraints grid) {

		return null; //remove  ;)
		
		/* set up the panel
		JPanel Panel = new JPanel(gb);

        Panel.setBorder(BorderFactory.createTitledBorder(
                GUIMediator.getStringResource("STATS_*_TITLE")));
        */

        /* set up stats holders
        _Label.setHorizontalAlignment(SwingConstants.TRAILING);
        ...
        */

        /* set up the grid
        grid.gridx = 0; //reset in case previous user had different settings
		grid.gridy = 0;
		grid.weightx = .6;
		grid.weighty = 1;
		grid.anchor = GridBagConstraints.WEST;
		grid.fill = GridBagConstraints.NONE;
		grid.ipadx = 2;
		*/

		/* add the description labels
        Panel.add( new JLabel(GUIMediator.getStringResource
	        								("STATS_*")), grid );
        grid.gridy++;
        Panel.add( new JLabel(GUIMediator.getStringResource
	    								("STATS_*")), grid );
        ...
        */

        /* reset the grid
        grid.gridx = 1;  //adjust grid for right aligned data row
		grid.gridy = 0;
		grid.weightx = .4;
		grid.anchor = GridBagConstraints.EAST;
		*/

		/* add the value labels
        Panel.add( _numLabel1, grid );
        grid.gridy++;
        Panel.add( _numLabel2, grid );
        ...
		*/

		/* return result
        return Panel;
        */
    }
	/**
	 *
	 */
	private JPanel createNetInfo(GridBagLayout gb, GridBagConstraints grid) {
        
        JPanel netInfoPanel2 = new JPanel(gb);
		
        netInfoPanel2.setBorder(
            BorderFactory.createTitledBorder(GUIMediator.getStringResource
                                             ("STATS_NETWORK_INFO_TITLE")));

        //mark these labels as Right aligning their text contents
        //simply doing this doesn't gurantee a right aligned 'view' because
        //components are added to containers and placed on the left edge, thus
        //a right text aligned label placed on the left edge of a panel will
        //not look right aligned; solution:grid.anchor=GridBagConstraints.EAST;
        _numMessagesText.setHorizontalAlignment(SwingConstants.TRAILING);
        _numSearchesText.setHorizontalAlignment(SwingConstants.TRAILING);
        _numRoutingErrorText.setHorizontalAlignment(SwingConstants.TRAILING);
        _numDroppedMsgsText.setHorizontalAlignment(SwingConstants.TRAILING);
        _numDownloadText.setHorizontalAlignment(SwingConstants.TRAILING);
        _numUploadText.setHorizontalAlignment(SwingConstants.TRAILING);
        
		grid.gridx = 0;  //reset in case previous user had different settings
		grid.gridy = 0;
		grid.weightx = .6;
		grid.weighty = 1;
		grid.anchor = GridBagConstraints.WEST;
		grid.fill = GridBagConstraints.NONE;
		grid.ipadx = 2;
		
		//add description labels in column 1; increment row pos. after each add
        netInfoPanel2.add( new JLabel(GUIMediator.getStringResource
                                  ("STATS_TOTAL_MESSAGES")), grid );
        grid.gridy++;
		netInfoPanel2.add( new JLabel(GUIMediator.getStringResource
                                  ("STATS_LOCAL_SEARCHES")), grid );
        grid.gridy++;
		netInfoPanel2.add( new JLabel(GUIMediator.getStringResource
                                  ("STATS_ROUTING_ERRORS")), grid );
        grid.gridy++;
		netInfoPanel2.add( new JLabel(GUIMediator.getStringResource
                                  ("STATS_DROPPED_MESSAGES")), grid );
        grid.gridy++;
		netInfoPanel2.add( new JLabel(GUIMediator.getStringResource
                                  ("STATS_DOWNLOAD_COUNT")), grid );
        grid.gridy++;
		netInfoPanel2.add( new JLabel(GUIMediator.getStringResource
                                  ("STATS_UPLOAD_COUNT")) , grid );

		
        grid.gridx = 1; //adjust grid for right aligned data row
		grid.gridy = 0;
		grid.weightx = .4;
		grid.anchor = GridBagConstraints.EAST;
		
        //add value labels in column 2; increment row position after each add
        netInfoPanel2.add( _numMessagesText , grid );
        grid.gridy++;
		netInfoPanel2.add( _numSearchesText , grid );
        grid.gridy++;
		netInfoPanel2.add( _numRoutingErrorText, grid );
		grid.gridy++;
		netInfoPanel2.add( _numDroppedMsgsText , grid );
        grid.gridy++;
		netInfoPanel2.add( _numDownloadText , grid );
        grid.gridy++;
		netInfoPanel2.add( _numUploadText , grid );

		
		return netInfoPanel2;
	}
	/**
	 *
	 */
	private JPanel createNetStats(GridBagLayout gb, GridBagConstraints grid) {
   
		JPanel statOnlyPanel = new JPanel(gb);

        statOnlyPanel.setBorder(BorderFactory.createTitledBorder(
                GUIMediator.getStringResource("STATS_NETWORK_TITLE")));

        //mark these labels as Right aligning their text contents
        //simply doing this doesn't gurantee a right aligned 'view' because
        //components are added to containers and placed on the left edge, thus
        //a right text aligned label placed on the left edge of a panel will
        //not look right aligned; solution:grid.anchor=GridBagConstraints.EAST;
        _numHostsLabel.setHorizontalAlignment(SwingConstants.TRAILING);
        _numFilesLabel.setHorizontalAlignment(SwingConstants.TRAILING);
        _numKBLabel.setHorizontalAlignment(SwingConstants.TRAILING);
        _numConnLabel.setHorizontalAlignment(SwingConstants.TRAILING);
        _numUploadLabel.setHorizontalAlignment(SwingConstants.TRAILING);
        _numDownloadLabel.setHorizontalAlignment(SwingConstants.TRAILING);
        
        grid.gridx = 0; //reset in case previous user had different settings
		grid.gridy = 0;
		grid.weightx = .6;
		grid.weighty = 1;
		grid.anchor = GridBagConstraints.WEST;
		grid.fill = GridBagConstraints.NONE;
		grid.ipadx = 2;

		//add description labels in column 1; increment row pos. after each add
        statOnlyPanel.add( new JLabel(GUIMediator.getStringResource
	        								("STATS_NET")), grid );
        grid.gridy++;
        statOnlyPanel.add( new JLabel(GUIMediator.getStringResource
	    								("STATS_UPLOADS")), grid );
        grid.gridy++;
        statOnlyPanel.add( new JLabel(GUIMediator.getStringResource
	    								("STATS_DOWNLOADS")), grid );
		grid.gridy++;
        statOnlyPanel.add( new JLabel(GUIMediator.getStringResource
	        								("STATS_HOSTS")), grid );
        grid.gridy++;
		statOnlyPanel.add( new JLabel(GUIMediator.getStringResource
											("STATS_FILES")), grid );
        grid.gridy++;
		statOnlyPanel.add( new JLabel(GUIMediator.getStringResource
										("STATS_FILE_SIZE")), grid );

        grid.gridx = 1;  //adjust grid for right aligned data row
		grid.gridy = 0;
		grid.weightx = .4;
		grid.anchor = GridBagConstraints.EAST;

		//add value labels in column 2; increment row position after each add
        statOnlyPanel.add( _numConnLabel, grid );
        grid.gridy++;
        statOnlyPanel.add( _numUploadLabel, grid );
        grid.gridy++;
        statOnlyPanel.add( _numDownloadLabel, grid );
        grid.gridy++;
		statOnlyPanel.add( _numHostsLabel, grid );
        grid.gridy++;
		statOnlyPanel.add( _numFilesLabel, grid );
        grid.gridy++;
		statOnlyPanel.add( _numKBLabel, grid );

		
        return statOnlyPanel;
    }
	/**
	 * Fast helper to display stats values in their text format with commas
	 *  I won't format negative values
	 * Synapsis: continually loop over the number, starting at the right
	 *  dividing it by 10 and converting the single digit remainder to a char,
	 *  then adding the char to a buffer in the same order; every 4th digit from
	 *  the right gets a comma inserted behind it; once the result is 0
	 *  (no more remainders exist) the char bufferis used to create a String;
	 *  the buffer was created to hold the maximum possible result and is
	 *  truncated at String creation time to exclude unused spots
	 *
	 * @author chance moore
	 * @see Jazz.NetShare.StatisticsView#DIGIT_TO_CHAR_MAP
	 * @see java.lang.Integer#toString(int)
	 * @param number long  The value to convert, may be a int expanded to long
	 * @param isTrueLong boolean  Helper so we can perform faster int functions
	 */
	private static String toCommaDelimitedStringHelper(long number, 
													   boolean isTrueLong) {

		if (number < 0)  return String.valueOf(number); //don't do negatives!

		//MaxInt = 2,147,483,647(13 spots) 
		//MaxLong = 9,223,372,036,854,775,807(25 spots)
		int charPos = isTrueLong ? 25 : 13; 
		int quicknum = (int)number; //here early for better opcode
		int comma = 4; //4 initially to handle frontmost check, 3 therafter
		final char[] buf = new char[charPos];
		
		if (isTrueLong) { //helper test so we can use faster int operations

			do {
			   if (--comma == 0) { //prevents extra leading commma:  ,987,654
				   buf[--charPos] = ',';
				   comma = 3;
			   }
			   buf[--charPos] = DIGIT_TO_CHAR_MAP[ (int)(number%10) ]; //mod 1st!
			   number /= 10;
			} while(number != 0);

		}
		else {

			do {
			   if (--comma == 0) { //prevents extra leading commma:  ,987,654
				   buf[--charPos] = ',';
				   comma = 3;
			   }
			   buf[--charPos] = DIGIT_TO_CHAR_MAP[ quicknum%10 ];
			   quicknum /= 10;
			} while(quicknum != 0);
		}
	
		//create String from buffer only using the filled spots	
		return new String(buf, charPos, (isTrueLong ? 25-charPos : 13-charPos));
	}
	/**
	 * update all of the statistic labels in the statistics gui
	 */
	public void refresh() {

		//wrapped by try/catch so we don't blow the stack of SwingEventThread
		//updating statistics is not critical so errors should be ignored
		try {
			
		//these ints can be inlined on Label.setText() below; left 4 readability
		//reuse on GUIMediator.instance() is not needed, it's fairly static call
		RouterService rs = GUIMediator.instance().getRouter();// um, like reuse!
        int totUploads = GUIMediator.instance().getTotalUploads();
        int currUploads = GUIMediator.instance().getCurrentUploads();
        int totDownloads = GUIMediator.instance().getTotalDownloads();
        int currDownloads = GUIMediator.instance().getCurrentDownloads();
        /* JAI - routerservice :
        int numTot = rs.getTotalMessages();
        int numLocalSearch = rs.getNumLocalSearches();
        int totDropped = rs.getTotalDroppedMessages();
        int totRouteError = rs.getTotalRouteErrors();
        int numConn = rs.getNumConnections();
        int numHosts = (int)rs.getNumHosts();
        long numFiles = rs.getNumFiles();
        long totSize = rs.getTotalFileSize();
       
        _numMessagesText.setText(
	        	toCommaDelimitedStringHelper(numTot, false));
        _numSearchesText.setText(
	        	toCommaDelimitedStringHelper(numLocalSearch, false));
        _numRoutingErrorText.setText(
	        	toCommaDelimitedStringHelper(totRouteError, false));
        _numDroppedMsgsText.setText(
	        	toCommaDelimitedStringHelper(totDropped, false));
        _numDownloadText.setText(
	        	toCommaDelimitedStringHelper(totDownloads, false));
        _numUploadText.setText(
	        	toCommaDelimitedStringHelper(totUploads, false));

        _numConnLabel.setText(
	        	toCommaDelimitedStringHelper(numConn, false));
        _numUploadLabel.setText(
	        	toCommaDelimitedStringHelper(currUploads, false));
        _numDownloadLabel.setText(
	        	toCommaDelimitedStringHelper(currDownloads, false));        
        _numHostsLabel.setText(
	        	toCommaDelimitedStringHelper(++numHosts, false)); //include me
        _numFilesLabel.setText(
	        	toCommaDelimitedStringHelper(numFiles, true));
        // updates less than 1 MB (extreme rarity), will show 0
        _numKBLabel.setText(
	        	toCommaDelimitedStringHelper(totSize/1024, true));
        */  

		} catch (Throwable t) { 
			GUIMediator.showInternalError(t);
		} //error reporting??
	}
}

