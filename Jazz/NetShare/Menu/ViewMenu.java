package Jazz.NetShare.Menu;

import com.limegroup.gnutella.SettingsManager;
import Jazz.NetShare.GUIMediator;
import com.limegroup.gnutella.util.CommonUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import com.limegroup.gnutella.util.CommonUtils;

/**
 * This class manages the "view" menu that allows the user to dynamically select
 * which tabs should be viewable at runtime.
 */
final class ViewMenu extends AbstractMenu {

    /** Instance of the CheckBoxMenuItem for the Monitor Tab.
     */
    private JCheckBoxMenuItem MONITOR_ITEM = null;
    /** Instance of the CheckBoxMenuItem for the Connections Tab.
     */
    private JCheckBoxMenuItem CONNECTIONS_ITEM = null;
    /** Instance of the CheckBoxMenuItem for the Library Tab.
     */
    private JCheckBoxMenuItem SHOPPING_ITEM = null;
    /** Instance of the CheckBoxMenuItem for the Shopping Tab.
     */
    private JCheckBoxMenuItem LIBRARY_ITEM = null;
    
    /** Instance of the RadioButtonMenuItem for the Monitor tab, used to
     * work around a bug on OS X when using the screen menu bar.
     */
    private JRadioButtonMenuItem OSX_MONITOR_ITEM = null;
    /** Instance of the RadioButtonMenuItem for the Connections tab, used to
     * work around a bug on OS X when using the screen menu bar.
     */
    private JRadioButtonMenuItem OSX_CONNECTIONS_ITEM = null;
    /** Instance of the RadioButtonMenuItem for the Library tab, used to
     * work around a bug on OS X when using the screen menu bar.
     */
    private JRadioButtonMenuItem OSX_LIBRARY_ITEM = null;
    

    /**
     * Constructs all of the elements of the <tt>ViewMenu</tt>, in particular
     * the check box menu items and listeners for the various tabs displayed
     * in the main window.
     *
     * @param key the key allowing the <tt>AbstractMenu</tt> superclass to
     *  access the appropriate locale-specific string resources
     */
    ViewMenu(final String key) {
        super(key);
        SettingsManager sm = SettingsManager.instance();
        if(!CommonUtils.isMacOSX()) {
            MONITOR_ITEM = 
                addCheckBoxMenuItem("VIEW_MONITOR",  
                                    new ViewListener(GUIMediator.MONITOR_INDEX), 
                                    sm.getMonitorViewEnabled());
            CONNECTIONS_ITEM = 
                addCheckBoxMenuItem("VIEW_CONNECTIONS", 
                                    new ViewListener(GUIMediator.CONNECTIONS_INDEX), 
                                    sm.getConnectionViewEnabled());
            LIBRARY_ITEM = 
                addCheckBoxMenuItem("VIEW_LIBRARY", 
                                    new ViewListener(GUIMediator.LIBRARY_INDEX), 
                                    sm.getLibraryViewEnabled());

			// Conditionally add Shopping Entry
			if (GUIMediator.shouldShowAds() && CommonUtils.isWindows())	
            	SHOPPING_ITEM = 
                	addCheckBoxMenuItem("VIEW_SHOPPING", 
                  	  new ShoppingViewListener(GUIMediator.SHOPPING_INDEX), 
                  	  sm.getShoppingViewEnabled());

        } else {
            // use the workaround for OSX
            OSX_MONITOR_ITEM = 
                addRadioButtonMenuItem("VIEW_MONITOR",
                                    new ViewListener(GUIMediator.MONITOR_INDEX), 
                                    sm.getMonitorViewEnabled());
            OSX_CONNECTIONS_ITEM = 
                addRadioButtonMenuItem("VIEW_CONNECTIONS", 
                                    new ViewListener(GUIMediator.CONNECTIONS_INDEX), 
                                    sm.getConnectionViewEnabled());
            OSX_LIBRARY_ITEM = 
                addRadioButtonMenuItem("VIEW_LIBRARY", 
                                    new ViewListener(GUIMediator.LIBRARY_INDEX), 
                                    sm.getLibraryViewEnabled());
        }
    }


	/**
	 * Adds a menu item (of type JRadioButtonMenuItem) to this menu, 
     * using the <tt>key</tt> argument to obtain locale-specific resources.
     * This method is used to get around the JCheckBoxMenuItem bug when 
     * using the Mac screen menu bar.
	 *
	 * @param key the key to use for obtaining locale-specific resources
	 * @param mnemonic the mnemonic for the key accelerator
	 * @param listener the <tt>ActionListener</tt> to add to this menu 
	 *                 item
	 */
	private JRadioButtonMenuItem addRadioButtonMenuItem(final String key, 
														final ActionListener listener,
														boolean enabled) {
		String labelKey    = "MENU_" + key;
		String accessKey   = "MENU_" + key + "_ACCESSIBLE";
		String mnemonicKey = "MENU_" + key + "_MNEMONIC";
		String label  = GUIMediator.getStringResource(labelKey);
		String access = GUIMediator.getStringResource(accessKey);
		int mnemonic  = getCodeForCharKey(mnemonicKey);
		JRadioButtonMenuItem menuItem = new JRadioButtonMenuItem(label, enabled);
        menuItem.setMnemonic(mnemonic);
		menuItem.getAccessibleContext().setAccessibleDescription(access);
		menuItem.addActionListener(listener);
		MENU.add(menuItem);
        return menuItem;
	}
    
	/**
	 * Adds a menu item (of type JCheckBoxMenuItem) to this menu, 
     * using the <tt>key</tt> argument to obtain locale-specific resources.
	 *
	 * @param key the key to use for obtaining locale-specific resources
	 * @param mnemonic the mnemonic for the key accelerator
	 * @param listener the <tt>ActionListener</tt> to add to this menu 
	 *                 item
	 */
	private JCheckBoxMenuItem addCheckBoxMenuItem(final String key, 
                                                  final ActionListener listener,
                                                  boolean enabled) {
		String labelKey    = "MENU_" + key;
		String accessKey   = "MENU_" + key + "_ACCESSIBLE";
		String mnemonicKey = "MENU_" + key + "_MNEMONIC";
		String label  = GUIMediator.getStringResource(labelKey);
		String access = GUIMediator.getStringResource(accessKey);
		int mnemonic  = getCodeForCharKey(mnemonicKey);
		JCheckBoxMenuItem menuItem = new JCheckBoxMenuItem(label, enabled);
        menuItem.setMnemonic(mnemonic);
		menuItem.getAccessibleContext().setAccessibleDescription(access);
		menuItem.addActionListener(listener);
		MENU.add(menuItem);
        return menuItem;
	}


	/**
	 * Listener for the checking/unchecking of the menu buttons, making
	 * the associated tabs visible or invisible.
	 */
    private static class ViewListener implements ActionListener {
		
		/**
		 * The fixed index for the associated tab (see GUIMediator tab 
		 * indeces).
		 */
		private final int INDEX;

		/**
		 * Constructs a new <tt>ViewListener</tt> with the specified fixed
		 * index.
		 *
		 * @param INDEX the fixed index for the associated tab
		 */
		private ViewListener(final int INDEX) {
			this.INDEX = INDEX;			
		}

        public void actionPerformed(ActionEvent ae) {
			try {
				AbstractButton button = (AbstractButton)ae.getSource();
				GUIMediator.instance().setTabVisible(INDEX, button.isSelected());
			    GUIMediator.instance().setWindow(INDEX);	
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}
        }
    }
	/**
	 * Listener for the checking/unchecking of the menu buttons, making
	 * the associated tabs visible or invisible.
	 */
    private static class ShoppingViewListener implements ActionListener {
		
		/**
		 * The fixed index for the associated tab (see GUIMediator tab 
		 * indeces).
		 */
		private final int INDEX;

		/**
		 * Constructs a new <tt>ViewListener</tt> with the specified fixed
		 * index.
		 *
		 * @param INDEX the fixed index for the associated tab
		 */
		private ShoppingViewListener(final int INDEX) {
			this.INDEX = INDEX;			
		}

        public void actionPerformed(ActionEvent ae) {
			try {
				AbstractButton button = (AbstractButton)ae.getSource();
				GUIMediator.instance().setTabVisible(INDEX, button.isSelected());
			    GUIMediator.instance().setWindow(INDEX);	
			    GUIMediator.instance().wakeupShoppingView();
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}
        }
    }
}







