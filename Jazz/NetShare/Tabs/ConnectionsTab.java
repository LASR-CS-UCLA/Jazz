package Jazz.NetShare.Tabs;

import Jazz.NetShare.*; 
import javax.swing.*;

/**
 * This class contains access to the connections tab properties.
 */
public final class ConnectionsTab extends AbstractTab {

	/**
	 * Constant for the <tt>Component</tt> instance containing the 
	 * elements of this tab.
	 */
	private final JComponent COMPONENT;

	/**
	 * Construcs the connections tab.
	 *
	 * @param CONNECTION_VIEW the <tt>ConectionView</tt> instance
	 */
	public ConnectionsTab(final ConnectionView CONNECTION_VIEW) {
		super("CONNECTIONS", GUIMediator.CONNECTIONS_INDEX);
		COMPONENT = CONNECTION_VIEW;
	}

	public void storeState(boolean visible) {
		SETTINGS.setConnectionViewEnabled(visible);
	}

	public JComponent getComponent() {
		return COMPONENT;
	}
}
