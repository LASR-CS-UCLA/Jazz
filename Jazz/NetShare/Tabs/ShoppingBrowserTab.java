package Jazz.NetShare.Tabs;

import Jazz.NetShare.*; 
import Jazz.NetShare.Library.LibraryMediator;
import Jazz.NetShare.Mp3.PlayListGUI;  
import com.limegroup.gnutella.util.CommonUtils; 
import javax.swing.*;
import java.awt.*;

/**
 * This class handles access to the tab that contains the shopping browser.
 */
public final class ShoppingBrowserTab extends AbstractTab {

	/**
	 * Constant for the <tt>Component</tt> instance containing the 
	 * elements of this tab.
	 */
	private final JComponent COMPONENT;

	/**
	 * Constructs the elements of the tab.
	 *
	 * @param shoppingView the <tt>ShoppingView</tt> instance 
	 */
	public ShoppingBrowserTab(final ShoppingView shoppingView) {
		super("SHOPPING", GUIMediator.SHOPPING_INDEX);
			COMPONENT = shoppingView;
	}

	public void storeState(boolean visible) {
		SETTINGS.setShoppingViewEnabled(visible);
	}

	public JComponent getComponent() {
		return COMPONENT;
	}
}
