package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.Options.OptionsMediator;
import Jazz.NetShare.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;

/**
 * This class defines the panel in the options window that allows the user
 * to change the maximum number of dowloads to allow at any one time.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class AutoConnectActivePaneItem extends AbstractPaneItem {

	/**
	 * Constant for the key of the locale-specific <tt>String</tt> for the 
	 * auto-connect enabled check box label in the options window.
	 */
	private final String CHECK_BOX_LABEL = 
		"OPTIONS_AUTO_CONNECT_ACTIVE_CHECK_BOX_LABEL";

	/**
	 * Constant for the check box that determines whether or not 
	 * auto-connect should be used.
	 */
	private final JCheckBox CHECK_BOX = new JCheckBox();

	public AutoConnectActivePaneItem(final String key) {
		super(key);
		LabeledComponent comp = new LabeledComponent(CHECK_BOX_LABEL,
													 CHECK_BOX,
													 LabeledComponent.LEFT_GLUE);
		add(comp.getComponent());
	}

	public void initOptions() {
        CHECK_BOX.setSelected(SETTINGS.getUseQuickConnect());
	}

	public void applyOptions() throws IOException {
		//SETTINGS.setUseQuickConnect(CHECK_BOX.isSelected());
	}
}
