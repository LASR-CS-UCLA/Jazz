package Jazz.NetShare.Menu;

import Jazz.NetShare.GUIMediator;
import javax.swing.*;
import java.awt.event.*;
import com.limegroup.gnutella.util.CommonUtils;

/**
 * Contains all of the menu items for the navigation menu.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class NavMenu extends AbstractMenu {

    /** the instance of the MenuItem that is tied to the Search Tab.
     */
    private JMenuItem SEARCH_ITEM = null;

    /** the instance of the MenuItem that is tied to the Monitor Tab.
     */
    private JMenuItem MONITOR_ITEM = null;

    /** the instance of the MenuItem that is tied to the Connections Tab.
     */
    private JMenuItem CONNECTION_ITEM = null;

    /** the instance of the MenuItem that is tied to the Library Tab.
     */
    private JMenuItem LIBRARY_ITEM = null;

    /** the instance of the MenuItem that is tied to the Library Tab.
     */
    private JMenuItem SHOPPING_ITEM = null;

	/**
	 * Creates a new <tt>NavMenu</tt>, using the <tt>key</tt> 
	 * argument for setting the locale-specific title and 
	 * accessibility text.
	 *
	 * @param key the key for locale-specific string resources unique
	 *            to the menu
	 */
	NavMenu(final String key) {
		super(key);
		SEARCH_ITEM = addMenuItem("SEARCH",
                                  GUIMediator.SEARCH_INDEX);
		MONITOR_ITEM = addMenuItem("MONITOR",
                                   GUIMediator.MONITOR_INDEX);
		CONNECTION_ITEM = addMenuItem("CONN", 
                                      GUIMediator.CONNECTIONS_INDEX);
		LIBRARY_ITEM = addMenuItem("LIB", 
                                   GUIMediator.LIBRARY_INDEX);

		// Conditionally add Shopping entry
		if (GUIMediator.shouldShowAds() && CommonUtils.isWindows())
		    SHOPPING_ITEM = addMenuItem("SHOPPING", 
              GUIMediator.SHOPPING_INDEX);
	}

	
	/**
	 * Sets the enabled/disabled state of the navigation menu item
	 * at the specified index.
	 *
	 * @param TAB_INDEX the index of the item to set
	 * @param ENABLED the enabled or disabled state of the item
	 */
	public void setNavMenuItemEnabled(final int TAB_INDEX, 
									  final boolean ENABLED) {
		MENU.getItem(TAB_INDEX).setEnabled(ENABLED);
	}

	/**
	 * Helper method that adds a new menu item that navigates to a new
	 * tab.
	 *
	 * @param key the key for obtaining locale-specific resources for 
	 *            this menu item
	 * @param windowIndex the index of the window that this menu item
	 *                    should navigate to
     * @return a handle to the instance of the new JMenuItem created...
	 */
	private JMenuItem addMenuItem(final String key, 
								  final int windowIndex) {
		String labelKey    = "MENU_NAV_" + key;
		String accessKey   = "MENU_NAV_" + key + "_ACCESSIBLE";
		String mnemonicKey = "MENU_NAV_" + key + "_MNEMONIC";
		String label  = GUIMediator.getStringResource(labelKey);
		String access = GUIMediator.getStringResource(accessKey);
		int mnemonic  = getCodeForCharKey(mnemonicKey);
		JMenuItem menuItem = new JMenuItem(label, mnemonic);
		menuItem.getAccessibleContext().setAccessibleDescription(accessKey);
		menuItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().setWindow(windowIndex);
			}
		});
		
		MENU.add(menuItem);
        return menuItem;
	}
}


















