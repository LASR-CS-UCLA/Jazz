package Jazz.NetShare;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.event.*;
import java.net.URL;
import java.io.*;
import java.util.Properties;

/**
 * This class handles the display of ads on non windows platforms.
 * It uses the lib/ads directory for its source of image files/urls in ads.props
 * The image files (as gif/jpg) should also be in this directory.
 * Any war file containing ads will be unpacked by the loadAds() method.
 */
final class NonWindowsCBanner {

	/**
	 * Constant for the array of <tt>ImageURLPair</tt>s currently in use, 
	 * depending on the platform.
	 */
	private static ImageURLPair[] _images = {};

	/**
	 * The index of the currently displayed <tt>ImageURLPair</tt> in the array.
	 */
	private static int _curImageIndex = 0;

	/**
	 * Variable for the current <tt>ImageURLPair</tt> instance.
	 */
	private static ImageURLPair _currentImageURLPair;

	/**
	 * Constant handle to the <tt>Timer</tt> that cycles that links if there
	 * are multiple links to cycle through.
	 */
	private static final Timer TIMER =
		 new Timer(60 * 1000, new ImageTimerListener());
    
    /**
	 * The <tt>CardLayout</tt> instance for the ads.
	 */
	private static final CardLayout CARD_LAYOUT = new CardLayout();
    
    /**
     * Constant for the main panel for the ads.
     */
    private static final JPanel MAIN_PANEL = new JPanel();

    NonWindowsCBanner() {
        MAIN_PANEL.setLayout(CARD_LAYOUT);
		try {
			loadAds();
		} catch(IOException ioe) {
			// the ad file could not be found, so return
			// without starting the timer
			return;
		}

		MouseAdapter linkImageListener = new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				NonWindowsCBanner.handleLinkClick();
			}
		};
	    MAIN_PANEL.addMouseListener(linkImageListener);		
		TIMER.start();	
	}


	/**
	 * Loads all of the ads from standard ads directories.
	 */
	static void loadAds() throws IOException {
		try {
			ResourceManager.unpackWarFiles();
		} catch(NullPointerException npe) {
			// the war files could not be unpacked, so return
		}

		// Load the ads properties file 
		Properties props = new Properties();
		try {
			File propsFile = new File(
 			  System.getProperty("user.dir")+
              "/lib/ads/ads.props");		   
			
			FileInputStream fis = new FileInputStream(propsFile);	
			props.load(fis);	
		} catch(FileNotFoundException fnfe) {
			throw new IOException();
		} catch(IOException ioe) {
			GUIMediator.showInternalError(ioe);
			return;
		}

		// Get the ad id for this bundle of ads
		// This is what needs to be compared to updates
		String sAdID = props.getProperty("AD_ID");
	   
		SettingsManager.instance().setAdVersion(sAdID);

		// Get how many ads should be here
		String sAdCount = props.getProperty("AD_COUNT");
		int    adCount  = 0;
		try {
		    adCount  = Integer.parseInt(sAdCount);
		} catch(Exception e) {};

		// Process all the image/url pairs
	    ImageURLPair[] timages = new ImageURLPair[adCount];
		String img;
		String url;
		for( int i=0; i < adCount; i++ ) {
		    img        = props.getProperty("AD_IMG"+i);
		    url        = props.getProperty("AD_URL"+i);
			timages[i] = new ImageURLPair(img, url);
            MAIN_PANEL.add(timages[i].getComponent(), timages[i].getKey());
		}
		// Is this safe?  Does it need to be volatile or sync?
		_images = timages;

		// Display the current ad
		if(_images.length > 0) {
			_currentImageURLPair = _images[0];
			//if(_currentImageURLPair != null) 
			//this.setIcon(_currentImageURLPair.getImage());
		}
	}

	/**
	 * Accesses the button icons.
	 * 
	 * @return the Icon object specified in the param string
	 * @param imageName the name of the icon to return
	 */
  	private static ImageIcon getImageResource(String imageName) {        
        return new ImageIcon(Toolkit.getDefaultToolkit().getImage("lib/ads/"+imageName));
  	}

	/**
	 * Handle a change in the current <tt>ImageURLPair</tt> pair.
	 */
	private static void handleLinkChange() {
		_currentImageURLPair = getNextImageURLPair();
        CARD_LAYOUT.show(MAIN_PANEL, _currentImageURLPair.getKey());
	}

	/**
	 * Handles a click on the current link by opening the appropriate web 
	 * page.
	 */
	private static void handleLinkClick() {
		try {
			GUIMediator.openURL(_currentImageURLPair.getURL());
		} catch(IOException ioe) {
			// all we can do is try to launch it
		}
	}

	/**
	 * Returns the next <tt>ImageURLPair</tt> in the list.
	 *
	 * @return the next <tt>ImageURLPair</tt> in the list
	 */
	private static ImageURLPair getNextImageURLPair() {
		if(_curImageIndex == _images.length - 1) {
			_curImageIndex = 0;
			return _images[_curImageIndex];
		}
		_curImageIndex++;
		return _images[_curImageIndex];
	}
    
    
	/**
	 * Private class for handling a change in the link/image pair.
	 */
	private static class ImageTimerListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			NonWindowsCBanner.handleLinkChange();
		}
	}

	/**
	 * This class wraps a label for the link and the url to link to.
	 */
	private static final class ImageURLPair {

		/**
		 * Constant for the url for this pair.
		 */
		private final String URL;
        
        /**
         * Constant for the <tt>JLabel</tt>.
         */
        private final JLabel LABEL;
        
        /**
         * Constant for the name of the image file -- also used for the key
         * for this <tt>ImageURLPair</tt> in the <tt>CardLayout</tt>.
         */
        private final String IMAGE_NAME;

		/**
		 * Creates a new <tt>ImageURLPair</tt> instance with the 
		 * specified gif file and url.
		 *
		 * @param image the gif file for the link
		 * @param url to url to link to
		 */
		private ImageURLPair(final String imageName, final String url) {
            IMAGE_NAME = imageName;
            LABEL = new JLabel(getImageResource(imageName));
			URL = url;
		}

        /**
         * Returns the <tt>Component</tt> instance containing the image for
         * this <tt>ImageURLPair</tt>.
         *
         * @return the <tt>Component</tt> instance containing the image for
         * this <tt>ImageURLPair</tt>
         */
        private Component getComponent() {
            return LABEL;
        }
        
        /**
         * Returns the unique identifying key for this <tt>ImageURLPair</tt>.
         * 
         * @return the unique identifying key for this <tt>ImageURLPair</tt>
         */
        private String getKey() {
            return IMAGE_NAME;
        }
        

		/**
		 * Returns the url to link to.
		 *
		 * @return the url to link to
		 */
		private String getURL() {
			return URL;
		}
        
        /**
         * Overrides toString, returning a string with the data for this
         * <tt>ImageURLPair</tt>.
         */
        public String toString() {
            return "IMAGE_NAME: "+IMAGE_NAME+"\n"+
                    "URL: "+URL+"\n";
        }
	}

	/**
	 * Returns the <tt>Component</tt> that should actually be added to
	 * any <tt>Container</tt> that might want to add this.
	 *
	 * @return the contained <tt>Component</tt> object
	 */
	Component getComponent() {
		return MAIN_PANEL;
	}
}

