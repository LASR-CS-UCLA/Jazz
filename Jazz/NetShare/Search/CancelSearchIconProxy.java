package Jazz.NetShare.Search;

import Jazz.NetShare.GUIMediator;
import java.awt.*;
import javax.swing.*;
import java.net.*;

/**
 * This class acts as a wrapper around the "kill" icon displayed in the
 * search tabs.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class CancelSearchIconProxy implements Icon {
	
	/**
	 * The <tt>ImageIcon</tt> for our cancel image.
	 */
	private final Icon _cancelIcon;

	/**
	 * The width of the icon in pixels.
	 */
	private final int _width;

	/**
	 * The height of the icon in pixels.
	 */
	private final int _height;

	/**
	 * The x position of the icon within its tab.
	 */
	private int _x;

	/**
	 * The y position of the icon within its tab.
	 */
	private int _y;

    /**
     * If this is a combined image, then the closing cross
     * is on the left half of the image.
     */
    private final boolean _combinedImage;

	/**
	 * the constructor loads the image icon and stores the location
	 * and dimensions.
	 */
	CancelSearchIconProxy() {
		_cancelIcon = GUIMediator.getImageResource("kill.gif");
		_width  = _cancelIcon.getIconWidth();
		_height = _cancelIcon.getIconHeight();
		_x = 0;
		_y = 0;
		_combinedImage = false;
	}

    /**
     * A new constructor that deals with combined images. When this 
     * constructor is called we know we are dealing with a combined image
     * @param icon The combined image. 
     */
    CancelSearchIconProxy(Icon icon){
        _cancelIcon = icon;
        _width = _cancelIcon.getIconWidth();
        _height = _cancelIcon.getIconHeight();
        _x=0;
        _y=0;
		_combinedImage = true;
    }
    

    /**
	 * implements Icon interface.
     * Gets the width of the icon.
	 * 
     * @return the width in pixels of this icon
     */
    public int getIconWidth() {
		return _width;
    }

    /**
	 * implements Icon interface.
     * Gets the height of the icon.
	 *
     * @return the height in pixels of this icon
     */
    public int getIconHeight() {
		return _height;
    }

	/**
	 * implements Icon interface.
	 * forwards the call to the proxied Icon object and stores the
	 * x and y coordinates of the icon.
	 */
	public void paintIcon(Component c, Graphics g, int x, int y) {
		_x = x;
		_y = y;
		_cancelIcon.paintIcon(c, g, x, y);
	}

	/**
	 * Determines whether or not a click at the given x, y position
	 * is a "hit" on the kill search icon.
	 * 
	 * @param x the x location of the mouse event
	 *
	 * @param y the y location of the mouse event
	 *
	 * @return <tt>true</tt> if the mouse event occurred within the 
	 *         bounding rectangle of the icon, <tt>false</tt> otherwise.
	 */
	boolean shouldKill(int x, int y){        
		int xMax;
        int yMax;
        if(!_combinedImage){
            xMax= _x + _width;
            yMax = _y + _height;
        }
        else{//combined image. Use approx half of width and height
            xMax= _x + 16;//the width of the closing x
            yMax = _y + 13;//the height of the closing x
        }
		if(!((x >= _x) && (x <= xMax))) return false;
		if(!((y >= _y) && (y <= yMax))) return false;
	
		return true;
	}
}

