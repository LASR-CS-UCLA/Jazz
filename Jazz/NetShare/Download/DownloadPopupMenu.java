package Jazz.NetShare.Download;

import com.limegroup.gnutella.gui.*;
import javax.swing.*;
import java.awt.*;

/**
 * This class contains the popup menu that is visible on right-click events in
 * the download window.
 */
final class DownloadPopupMenu {
	
	/**
	 * Constant for the <tt>JPopupMenu</tt> that contains all of the menu items.
	 */
	private final JPopupMenu MENU = new JPopupMenu();

	/**
	 * The index of the kill download menu item.
	 */
	static final int KILL_INDEX = 0;

	/**
	 * The index of the resume download menu item.
	 */
	static final int RESUME_INDEX = 1;

	/**
	 * The index of the launch download menu item.
	 */
	static final int LAUNCH_INDEX = 2;

	/**
	 * The index of the chat menu item.
	 */
	static final int CHAT_INDEX = 3;

	/**
	 * The index of the browse menu item.
	 */
	static final int BROWSE_INDEX = 4;


	/**
	 * Constant for the kill download menu item.
	 */
	private final JMenuItem KILL_ITEM = 
		new JMenuItem(GUIMediator.getStringResource("DOWNLOAD_POPUP_MENU_KILL_DOWNLOAD"));

	/**
	 * Constant for the resume download menu item.
	 */
	private final JMenuItem RESUME_ITEM = 
		new JMenuItem(GUIMediator.getStringResource("DOWNLOAD_POPUP_MENU_RESUME"));

	/**
	 * Constant for the launch download file menu item.
	 */
	private final JMenuItem LAUNCH_ITEM =
		new JMenuItem(GUIMediator.getStringResource("DOWNLOAD_POPUP_MENU_LAUNCH"));

	/**
	 * Constant for the chat menu item.
	 */
	private final JMenuItem CHAT_ITEM =
		new JMenuItem(GUIMediator.getStringResource("DOWNLOAD_POPUP_MENU_CHAT"));

	/**
	 * Constant for the browse menu item.
	 */
	private final JMenuItem BROWSE_ITEM =
		new JMenuItem(GUIMediator.getStringResource("DOWNLOAD_POPUP_MENU_BROWSE"));

	/**
	 * The constructor adds listeners to the menu items.
	 */
	DownloadPopupMenu() {
		KILL_ITEM.addActionListener(new KillListener());
		RESUME_ITEM.addActionListener(new ResumeListener());
		LAUNCH_ITEM.addActionListener(new LaunchListener());
		CHAT_ITEM.addActionListener(new ChatListener());
        BROWSE_ITEM.addActionListener(new BrowseListener());
		MENU.add(KILL_ITEM);
		MENU.add(RESUME_ITEM);
		MENU.add(LAUNCH_ITEM);
		MENU.add(CHAT_ITEM);
        MENU.add(BROWSE_ITEM);
	}

	/**
	 * Shows the popup menu in the coordinate space of the specified <tt>Component</tt>.
	 *
	 * @param comp the <tt>Component</tt> in whose coordinate space the menu should
	 *  be shown
	 * @param x the x position to show the menu
	 * @param y the y position to show the menu
	 */
	void show(Component comp, int x, int y) {
		MENU.show(comp, x, y);
	}

	/**
	 * Sets the enabled/disabled state of the menu item at the
	 * specified index.
	 *
	 * @param ITEM_INDEX the index of the menu item to change
	 * @param ENABLED the state to change the menu item to
	 */
	void setItemEnabled(final int ITEM_INDEX, final boolean ENABLED) {
		Component comp = MENU.getComponent(ITEM_INDEX);
		comp.setEnabled(ENABLED);
	}   
}
