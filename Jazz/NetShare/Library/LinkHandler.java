package Jazz.NetShare.Library;

import Jazz.NetShare.*;
import com.limegroup.gnutella.util.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.io.*;

/**
 * This class uses a timer to continually switch the hyperlink to one of the LimeWire
 * partners.  The link is displayed in the library window as a standard JLabel with a
 * blue foreground and an overridden paint method to provide underlining
 */
final class LinkHandler {

	/**
	 * Constant array of <tt>LabelURLPair</tt> instances to use on Windows.
	 */
	private final LabelURLPair[] PC_PAIRS = {
		new LabelURLPair(GUIMediator.getStringResource("MUSICMATCH_LINK"), 
						 "http://www.limewire.com/ads/burn/pc.htm"),
		new LabelURLPair(GUIMediator.getStringResource("MOODLOGIC_LINK"),  
						 "http://www.limewire.com/ads/moodlogic/pc.htm")
	};

	/**
	 * Constant array of <tt>LabelURLPair</tt> instances to use on the Mac.
	 */
	private final LabelURLPair[] MAC_PAIRS = {
		new LabelURLPair("Burn CD...", "http://www.limewire.com/ads/burn/mac.htm")
	};

	/**
	 * Constant for the array of <tt>LabelURLPair</tt>s currently in use, 
	 * depending on the platform.
	 */
	private LabelURLPair[] LABELS = {};

	/**
	 * The index of the currently displayed <tt>LabelURLPair</tt> in the array.
	 */
	private int _curLabelIndex = 0;

	/**
	 * Constant handle to the <tt>Timer</tt> that cycles that links if there
	 * are multiple links to cycle through.
	 */
	private Timer TIMER;

	/**
	 * Constant for the <tt>JLabel</tt> instance that displays the link.
	 *
	 * We override the paint method to effeciently provide the look of underline text 
	 */
	private final JLabel LABEL = new JLabel() {
		
		public void paintComponent(Graphics g) {
			super.paintComponent(g); //paint the label's text first

			if (getText() == null)  return;
			
			FontMetrics fm = g.getFontMetrics();
			//current implementation doesn't support icons, but future advertisers 
			// might like the idea of an icon ;)
			int underlineRectX = getIcon() != null ? 
			    getIcon().getIconWidth()+getIconTextGap()+getInsets().left : 
			    getInsets().left;//x + fm.stringWidth(text.substring(0,index));
			g.fillRect(underlineRectX, fm.getAscent()+2, fm.stringWidth(getText()) - 
					   getInsets().right, 1); //X,Y,WIDTH,HEIGHT
		}
	};


	/**
	 * The constructor creates the labels, the <tt>Timer</tt> instance,
	 * and the listeners.
	 */
	LinkHandler() {

		if(CommonUtils.isWindows()) LABELS = PC_PAIRS;
		else if(CommonUtils.isMacClassic() || CommonUtils.isMacOSX()) {
			LABELS = MAC_PAIRS;
		}
		else if(CommonUtils.isLinux()) LABELS = MAC_PAIRS;

		FontMetrics fm = LABEL.getFontMetrics(LABEL.getFont());
  		int width = fm.stringWidth("123456789/123456789/1");
  		//check if any of the current labels are larger than default and adjust
  		//it's quite possible the future labels will vary in length
  		//the layout manager will prevent us from going to large, preferred isn't fixed
  		if (LABELS != null)
	  		for (int i = LABELS.length; --i >= 0; ) 
		  		width = Math.max(width,fm.stringWidth(LABELS[i].getLabel()));
	
  		Dimension dim = new Dimension(width, fm.getHeight());
		LABEL.setForeground(Color.blue); //link color, could grab system attribute as well
  		LABEL.setPreferredSize(dim);
  		LABEL.setMaximumSize(dim);
		
  		//if we don't have labels to show, then don't bother building overhead
		if(LABELS == null || LABELS.length == 0) {
			return;
		}		

  		LABEL.setText(getNextLabelURLPair().getLabel());		
  		LABEL.addMouseListener( new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				LinkHandler.this.handleLinkClick();
			}

			//simulate active cursor, we could choose another cursor though
			public void mouseEntered(MouseEvent e) { 
				e.getComponent().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				//fetching an ad cursor example
				//e.getComponent().setCursor(LABELS[_curLabelIndex].getCursor()); 
			}

			//go back to normal
			public void mouseExited(MouseEvent e) {
				e.getComponent().setCursor(Cursor.getDefaultCursor()); 
			}			
		});
  		
  		//only build and start timer if there are labels to cycle through
  		if (LABELS.length > 1) {
			TIMER = new Timer(30 * 1000, new LabelTimerListener());
			TIMER.start();  		
  		}
	}

	/**
	 * Private class for handling a change in the link/labal pair.
	 */
	private class LabelTimerListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			LinkHandler.this.handleLinkChange();
		}
	}


	/**
	 * This class wraps a label for the link and the url to link to.
	 */
	private static final class LabelURLPair {
	 	 
		/**
		 * Constant for the label string for this pair.
		 */
		private final String LABEL_STRING;

		/**
		 * Constant for the url for this pair.
		 */
		private final String URL;

		/**
		 * Creates a new <tt>LabelURLPair</tt> instance with the 
		 * specified label and url.
		 *
		 * @param label the label for the link
		 * @param url to url to link to
		 */
		private LabelURLPair(final String label, final String url) {
			LABEL_STRING = label;
			URL = url;
		}

		/**
		 * Returns the label's text
		 *  previous implementation returned the text in html format
		 *  to simulate a hyperlink look; the new label provides the
		 *  framework to simulate this work at a substantial reduction
		 *  in memory and processor cost; the jvm treats any html as a
		 *  possible full blown document and sets up the structures to
		 *  process hyper text formatting for just these couple of words
		 *  every 30 seconds (no reuse either). Also, the old html link
		 *  wasn't truly clickable, we use a mouse listener to provide
		 *  mouse clicking action support; <font color=blue>LABEL_STRING</font>
		 *  would have provided the same effect (or affect :)
		 *	previous: return "<html><a href=\"\">"+LABEL_STRING+"</a></html>";
		 *
		 * @return the label
		 */
		private String getLabel() {
			return LABEL_STRING;
		}

		/**
		 * Returns the url to link to.
		 *
		 * @return the url to link to
		 */
		private String getURL() {
			return URL;
		}
	}

	/**
	 * Returns the <tt>Component</tt> that contains all of the hyperlink.
	 *
	 * @return the <tt>Component</tt> the hyperlink
	 */	
	Component getComponent() {
		return LABEL;
	}
	/**
	 * Returns the next <tt>LabelURLPair</tt> in the list.
	 *
	 * @return the next <tt>LabelURLPair</tt> in the list
	 */
	private LabelURLPair getNextLabelURLPair() {
		if(_curLabelIndex == LABELS.length - 1) {
			_curLabelIndex = -1; //reset index
		}
		_curLabelIndex++;
		return LABELS[_curLabelIndex];
	}
	/**
	 * Handle a change in the current <tt>LabelURLPair</tt> pair.
	 */
	private void handleLinkChange() {
		LABEL.setText(getNextLabelURLPair().getLabel());
	}
	/**
	 * Handles a click on the current link by opening the appropriate web 
	 * page.
	 */
	private void handleLinkClick() {
		try {
			GUIMediator.openURL(LABELS[_curLabelIndex].getURL());
		} catch(IOException ioe) {
			// all we can do is try to launch it
		}
	}
}
