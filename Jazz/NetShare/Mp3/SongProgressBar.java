package Jazz.NetShare.Mp3;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

import com.limegroup.gnutella.Assert;

/**
 * This class handles rendering a JProgressBar (duh.) for playing songs.
 */
public final class SongProgressBar extends JProgressBar {
	
	
	public SongProgressBar() {		
        super();
		super.setFont(new Font(super.getFont().getName(),Font.PLAIN, 9));
		super.setString("");
	}
	/**
	 * Returns the value of the SongProgressBar String
	 *   overridden here because it doesn't change
	 *
	 * @return int
     */
	public int getOrientation() {
		return JProgressBar.HORIZONTAL;
	}
	/**
	 * Returns the value of the SongProgressBar String
	 *   overridden here because we don't need to support all the overhead JProgressBar does
	 *
	 * @return 
	 * @see    #setString
	 */
	public String getString(){
	    return super.progressString;
	}
	/**
	 * Returns true if the progress bar has a border or false if it does not.
	 *  overridden because we always paint our border
	 *
	 * @return whether the progress bar paints its border
	 */
	public boolean isBorderPainted() {
		return true;
	}
	/**
	 * Returns true, SongProgressBar Return whether the receiving component should use a buffer to paint 
	 *  overridden because we always want buffering
	 *
	 * @return true
	 */
	public boolean isDoubleBuffered() {
		return true;
	}
	/**
	 * Returns true, SongProgressBar always paints its contents (sometimes empty "") 
	 *  overridden because we always paint our string
	 *
	 * @return whether the progress bar paints its string
	 */
	public boolean isStringPainted() {
		return true;
	}
	/**
	 * Returns immediately, SongProgressBar never has children
	 *  overridden because we want to return quickly for performance
	 *
	 * @see #paint
	 * @see java.awt.Container#paint
	 */
	protected void paintChildren(Graphics g) {
		
		//Assert.that(super.getComponentCount() == 0, " SongProgressBar acquired children!");
		return;
	}
	
	/**
	 * Sets the value of the SongProgressBar String
	 *   overridden here because we don't need to support all the overhead JProgressBar does
	 *   no need to firePropertyChange events and we always repaint when setting strings
	 *
	 * @param  s       the value of the percent string
	 */
	public void setString(String s){
		
		super.progressString = s;
		repaint();
	}
	/**
	 * Notification from the UIFactory that the L&F has changed. 
	 * overridden to hardcode our UI choice, installed at instantiation
	 *
	 * @see JComponent#updateUI
	 */
	public void updateUI() {
		super.setUI(new javax.swing.plaf.metal.MetalProgressBarUI());
    	//setUI((ProgressBarUI)UIManager.getUI(this));
	}
}
