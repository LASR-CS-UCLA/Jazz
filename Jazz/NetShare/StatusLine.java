package Jazz.NetShare;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import com.limegroup.gnutella.Assert;
import com.limegroup.gnutella.util.CommonUtils;
import com.sun.java.util.collections.LinkedList;

// for playing....
//import Jazz.NetShare.Mp3.*;
import java.io.*;

/**
 * The status line.  Has information like number of hosts, whether
 * I'm connected, and various eye candy.
 */
public class StatusLine extends JPanel implements SwitchBannerAds {
    /** The left most panel containing the connect[ed]/disconnect[ed] icons
     *  and buttons.  Switcher lets you toggle between the two. */
    private JPanel switchedPanel;
    private CardLayout switcher;

    /** The label with number of files being shared statistics. */
    private JLabel sharingLabel;

    /** The guy to notify when I've adjusted the keep alive. */
    private ConnectionView connectionView;

	/** Is the horizon label available for statistics */
	private boolean  labelAvailable = true;

    /** is set to this in order to allow static access
     */
    private static StatusLine myInstance = null;

	/** Hold an ad banner if active.
	 */
	private static Component cbanner;

	/** The CBanner container
	 */
    private JPanel centerPanel = null;

    /** Takes care of all the MediaPlayer Stuff.
     */
    //private static MediaPlayerComponent myMPC;

    /**
     * Creates a new status line in the disconnected state.
     *
     * @param configView the panel to notify when I've connected and
     *  disconnected. configView must be non-null.
     */
    public StatusLine() {
        // i'm a BoxPanel
        super(new BorderLayout());

		GUIMediator.setSplashScreenString(
		    GUIMediator.getStringResource("SPLASH_STATUS_STATUS_WINDOW"));  

        // -- GUI STUFF -- BEGIN

        //Make components
        createConnectButtons();
        sharingLabel  = new JLabel("           ");
        sharingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // i don't want the label to clip...
        sharingLabel.setMinimumSize(new Dimension(20,3));
        String toolTip = 
        GUIMediator.getStringResource("STATISTICS_SHARING_TOOLTIP");
        sharingLabel.setToolTipText(toolTip);
        setStatistics(0l,0l,0l,0);
        setConnected(false);

        //Tweak appearance
        this.setBorder(BorderFactory.createLoweredBevelBorder());


        //Put them together.
        centerPanel = null;
        JPanel leftPanel   = null;
        if (GUIMediator.shouldShowAds()) {
            leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 15));
            centerPanel = new JPanel();
            BoxLayout bl = new BoxLayout(centerPanel,
                                         BoxLayout.X_AXIS);
        }
        else {
            leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            centerPanel = new BoxPanel(BoxPanel.X_AXIS);
        }

        // add connect icon and sharing label...		
        leftPanel.add(switchedPanel);
        leftPanel.add(sharingLabel);
        this.add(leftPanel, BorderLayout.WEST);

        // perhaps i'll show an ad....
		if (GUIMediator.shouldShowAds()) {
		    if (CommonUtils.isWindows())
			    cbanner = new CBanner(this);
			else
			    cbanner = new NonWindowsCBanner().getComponent();
        	centerPanel.add(cbanner);
            this.add(centerPanel, BorderLayout.CENTER);
		}

        // -- GUI STUFF -- BEGIN

        myInstance = this;
    }


	/**
	 *  Switch the AD display process to our own home grown banners
	 */
	public void switchToHomeGrownBanners() {
        centerPanel.remove(cbanner);
		cbanner = new NonWindowsCBanner().getComponent();
        centerPanel.add(cbanner);
		centerPanel.validate();
	}

	/**
	 * Reloads the ads displayed to the user.
	 */
	static void reloadAds() {
		try {
			NonWindowsCBanner.loadAds();
		} catch(IOException ioe) {
			// ads file could not be found, so they won't change
		}
	} 

	/**
	 * Cleanup some nasty stuff related to ads
	 */
	static void cleanup() {
		if (GUIMediator.shouldShowAds()  && CommonUtils.isWindows()) {
			if(cbanner instanceof CBanner)
				((CBanner)cbanner).cleanup();
		}
	}

    /**
     * @modifies switchedPanel, switcher
     * @effects sets up switchedPanel and switcher so you have
     *  connect/disconnect icons and buttons.
     */
    private void createConnectButtons() {
        switchedPanel = new JPanel();
        switcher=new CardLayout();
        switchedPanel.setLayout(switcher);

        //1. Create connected mode stuff
        JPanel connectedPanel = new JPanel();
        connectedPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
		Icon connectedIcon = GUIMediator.getImageResource("connected.gif");
        connectedPanel.add(new JLabel(connectedIcon));
        switchedPanel.add("connect", connectedPanel);

        //2. Create disconnected mode stuff
        JPanel disconnectedPanel=new JPanel();
        disconnectedPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
		Icon disconnectedIcon = GUIMediator.getImageResource("disconnected.gif");
        disconnectedPanel.add(new JLabel(disconnectedIcon));
        switchedPanel.add("disconnect",disconnectedPanel);

        if (GUIMediator.shouldShowAds()) 
            ;
        else 
            switchedPanel.setMaximumSize(new Dimension(60,30));

    }

    /**
     * @modifies this
     * @effects notifies this that we're connected.
     */
    public void setConnected(final boolean connected) {
		if(connected) {
			synchronized(switchedPanel) {
				switcher.first(switchedPanel);
				//setMessage("Connected to network");
			}
		} 
		else {
			synchronized(switchedPanel) {
				switcher.last(switchedPanel);
				//setMessage("Not connected to network");
			}
		}
	}

    /**
     * @modifies this
     * @effects notifies this that we're not connected.
     */
//      public void setDisconnected() {
//          synchronized(switchedPanel) {
//              switcher.last(switchedPanel);
//              //setMessage("Not connected to network");
//          }
//      }

    /** The String for part of the stats string, ie "available" .
     */
    private String STATS_AVAILABLE_STRING = 
        GUIMediator.getStringResource("STATISTICS_AVAILABLE");;
    /** The String for part of the stats string, ie "files" .
     */
    private String STATS_FILE_STRING = 
        GUIMediator.getStringResource("STATISTICS_FILES");
    /** The String for part of the stats string, ie "no files..." .
     */
    private String STATS_DISCONNECTED_STRING =             
        GUIMediator.getStringResource("STATISTICS_DISCONNECTED");
    /** The String for part of the stats string, ie "no files..." .
     */
    private String STATS_SHARING_STRING =             
        GUIMediator.getStringResource("STATISTICS_SHARING");



    /**
     * @modifies this
     * @effects sets the horizon statistics for this.
     * @return A displayable Horizon string.
     */
    public String setStatistics(long hosts, long files, long kbytes, int share) {
        //Shorten with KB/MB/GB/TB as needed.
        String txt;

        if (hosts == 0)
            txt = STATS_DISCONNECTED_STRING;
        else
            txt = suffix(files,false) + " " + STATS_FILE_STRING + " / "
            + suffix(kbytes*1000,true) + " " + STATS_AVAILABLE_STRING;

        sharingLabel.setText(STATS_SHARING_STRING + " " + 
                             String.valueOf(share) + 
                             " " + STATS_FILE_STRING);
        if (share == 0)
            sharingLabel.setForeground(new Color(208, 0, 5));
        else
            sharingLabel.setForeground((Color)UIManager.get("Label.foreground"));

        return txt;
    }



	/**
	 *  Set status and boolean for locking out changes
	 */
	public void setStatus( String status, boolean labelLock ) {
	}


    public static void songDoubleClicked() {
        if (myInstance != null) {
        }
    }



    public static void launchSong(File toPlay) {
        if ((myInstance != null) && (toPlay != null)) {
        }
    }


    private final boolean debugOn = false;
    private void debug(String out) {
        if (debugOn)
            System.out.println(out);
    }


    ///////////////////// Utilities for Displaying Numbers ///////////////////


    static final long[]    VALUES   ={1000000000000l, 1000000000l, 1000000l, 1000l};
    static final long[]    BVALUES  ={1099511627776l, 1073741824l, 1048576l, 1024l};
    /** Trillion, billion, million, thousand */
    static final String[] SUFFIXES={"T",           "B",        "M",     "K"};
    /** Terabyte, gigabyte, megabyte, kilobyte */
    static final String[] BSUFFIXES={" TB",       " GB",      " MB",   " KB"};

    private static String suffix(long n, boolean isBytes) {
        long[]   values  =isBytes ? BVALUES   : VALUES;
        String[] suffixes=isBytes ? BSUFFIXES : SUFFIXES;

        if (n<values[values.length-1])
            return isBytes ? (n+ " bytes") : (n+"");

        //Find i s.t. values[i] < n <= values[i+1]
        int i=values.length-1;
        for ( ; i>=0 ; i--) {
            if (n<values[i])
            break;
        }
        i++;

        Assert.that(i>=0);
        Assert.that(n>=values[i]);
        if (i>0)
            Assert.that(n<values[i-1]);

        return (n/values[i])+suffixes[i];
    }

//      public static void main(String args[]) {
//      String s;

//      s=suffix(1, true);
//      Assert.that(s.equals("1 bytes"),s);
//      s=suffix(1, false);
//      Assert.that(s.equals("1"),s);

//      s=suffix(1024, true);
//      Assert.that(s.equals("1 KB"),s);
//      s=suffix(1000, false);
//      Assert.that(s.equals("1K"),s);
//      s=suffix(1025, true);
//      Assert.that(s.equals("1 KB"),s);
//      s=suffix(1001, false);
//      Assert.that(s.equals("1K"),s);

//      s=suffix(1048576, true);
//      Assert.that(s.equals("1 MB"),s);
//      s=suffix(1000000, false);
//      Assert.that(s.equals("1M"),s);

//      s=suffix(1099511627776l, true);
//      Assert.that(s.equals("1 TB"),s);
//      s=suffix(1000000000000l, false);
//      Assert.that(s.equals("1T"),s);
//      }
}
