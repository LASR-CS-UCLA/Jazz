package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.Options.OptionsMediator;
import Jazz.NetShare.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;

/**
 * This class gives the user the option of whether or not to automatically
 * connect to the network when the program first starts.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class DisableSupernodeModePaneItem extends AbstractPaneItem {

	/**
	 * Constant for the key of the locale-specific <tt>String</tt> for the 
	 * check box that allows the user to connect automatically or not
	 */
	private final String CHECK_BOX_LABEL = 
		"OPTIONS_DISABLE_SUPERNODE_MODE_BOX_LABEL";

	/**
	 * Constant for the check box that determines whether or not 
	 * to connect automatically on startup
	 */
	private final JCheckBox CHECK_BOX = new JCheckBox();

	public DisableSupernodeModePaneItem(final String key) {
		super(key);
		LabeledComponent comp = new LabeledComponent(CHECK_BOX_LABEL,
													 CHECK_BOX,
													 LabeledComponent.LEFT_GLUE);
		add(comp.getComponent());
	}

	public void initOptions() {
        CHECK_BOX.setSelected(SETTINGS.getDisableSupernodeMode());
	}

	public void applyOptions() throws IOException {
		SETTINGS.setDisableSupernodeMode(CHECK_BOX.isSelected());
	}
}
