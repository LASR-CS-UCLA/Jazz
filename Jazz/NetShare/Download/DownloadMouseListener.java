package Jazz.NetShare.Download;

import java.awt.event.*;
import javax.swing.*;

/**
 * This class handles mouse input to the download window.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class DownloadMouseListener implements MouseListener {

    /**
     * Invoked when the mouse has been clicked on a component.
	 *
	 * @param event the <tt>MouseEvent</tt> that triggered this call
     */
    public void mouseClicked(MouseEvent event) {
		if (SwingUtilities.isRightMouseButton(event)) 
			DownloadMediator.handleRightMouseClick(event.getX(), event.getY());
		else if(event.getClickCount() >= 2) {
			DownloadMediator.handleMouseDoubleClick();
		}
	}

    /**
     * Invoked when a mouse button has been pressed on a component.
	 *
	 * @param event the <tt>MouseEvent</tt> that triggered this call
     */
    public void mousePressed(MouseEvent event) {}

    /**
     * Invoked when a mouse button has been released on a component.
	 *
	 * @param event the <tt>MouseEvent</tt> that triggered this call
     */
    public void mouseReleased(MouseEvent event) {}

    /**
     * Invoked when the mouse enters a component.
	 *
	 * @param event the <tt>MouseEvent</tt> that triggered this call
     */
    public void mouseEntered(MouseEvent event) {}

    /**
     * Invoked when the mouse exits a component.
	 *
	 * @param event the <tt>MouseEvent</tt> that triggered this call
     */
    public void mouseExited(MouseEvent event) {}
}
