package Jazz.NetShare.Menu;

import Jazz.NetShare.GUIMediator;
import javax.swing.*;
import java.awt.event.*;
import java.lang.reflect.*;

/**
 * Provides a skeletal implementation of the <tt>Menu</tt> interface to 
 * minimize the necessary work in classes that extend <tt>AbstractMenu</tt>.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
abstract class AbstractMenu implements Menu {

	/**
	 * Constant handle to the <tt>JMenu</tt> instance for this 
	 * <tt>AbstractMenu</tt>.
	 */
	protected final JMenu MENU = new JMenu();

	/**
	 * Cache the <tt>KeyEvent</tt> class to avoid looking it up every time.
	 */
	private static Class _keyEventClass = null;

	/**
	 * Creates a new <tt>AbstractMenu</tt>, using the <tt>key</tt> 
	 * argument for setting the locale-specific title and 
	 * accessibility text.
	 *
	 * @param key the key for locale-specific string resources unique
	 *            to the menu
	 */
	protected AbstractMenu(final String key) {
		String titleKey = "MENU_" + key + "_TITLE";
		String titleMnemonicKey = titleKey + "_MNEMONIC";;
		String title = GUIMediator.getStringResource(titleKey);
		MENU.setText(GUIMediator.getStringResource(titleKey));
		if(_keyEventClass == null) {
			try {
				_keyEventClass = 
				    Class.forName("java.awt.event.KeyEvent");
			} catch(ClassNotFoundException e) {
				e.printStackTrace();
			}
		}
		MENU.setMnemonic(getCodeForCharKey(titleMnemonicKey));
	}

	/**
	 * Returns the <tt>JMenu</tt> instance for this <tt>AbstractMenu</tt>.
	 * 
	 * @return the <tt>JMenu</tt> instance for this <tt>AbstractMenu</tt>	
	 */
	public JMenu getMenu() {
		return MENU;
	}

	/**
	 * Adds a menu item to this menu, using the <tt>key</tt> argument
	 * to obtain locale-specific resources.
	 *
	 * @param key the key to use for obtaining locale-specific resources
	 * @param listener the <tt>ActionListener</tt> to add to this menu 
	 *                 item
	 */
	protected void addMenuItem(final String key,
							   final ActionListener listener) {
		String labelKey    = "MENU_" + key;
		String accessKey   = labelKey + "_ACCESSIBLE";
		String mnemonicKey = labelKey + "_MNEMONIC";
		String label  = GUIMediator.getStringResource(labelKey);
		String access = GUIMediator.getStringResource(accessKey);
		int mnemonic  = getCodeForCharKey(mnemonicKey);
		JMenuItem menuItem = new JMenuItem(label, mnemonic);
		menuItem.getAccessibleContext().setAccessibleDescription(access);
		menuItem.addActionListener(listener);
		MENU.add(menuItem);
	}

	/**
	 * Adds a separator to the <tt>JMenu</tt> instance.
	 */
	protected void addSeparator() {
		MENU.addSeparator();
	}

	/**
	 * Using a little reflection here for a lack of any better way 
	 * to access locale-specific char codes for menu mnemonics.
	 * We could at least defer this in the future.
	 *
	 * @param str the key for the locale-specific char resource to
	 *  look up -- the key as it appears in the locale-specific
	 *  properties file
	 * @return the code for the passed-in key as defined in 
	 *  <tt>java.awt.event.KeyEvent</tt>, or -1 if no key code
	 *  could be found
	 */
	protected int getCodeForCharKey(String str) {
		int charCode = -1;
		String charStr = 
		    GUIMediator.getStringResource(str).toUpperCase();
		if(charStr.length()>1) return -1;
		try {
			Field charField = _keyEventClass.getField("VK_"+charStr);
			charCode = charField.getInt(_keyEventClass);
		} catch (NoSuchFieldException e) {
			System.out.println(e);
		} catch (SecurityException e) {
			System.out.println(e);
		} catch (IllegalAccessException e) {
			System.out.println(e);
		}
		return charCode;
	}
}
