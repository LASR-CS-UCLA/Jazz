package Jazz.NetShare.Menu;

import Jazz.NetShare.GUIMediator;
import com.limegroup.gnutella.util.CommonUtils;
import javax.swing.*;
import java.awt.event.*;

/**
 * Contains all of the menu items for the tools menu.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class ToolsMenu extends AbstractMenu {

	/**
	 * Creates a new <tt>ToolsMenu</tt>, using the <tt>key</tt> 
	 * argument for setting the locale-specific title and 
	 * accessibility text.
	 *
	 * @param key the key for locale-specific string resources unique
	 *            to the menu
	 */
	ToolsMenu(final String key) {
		super(key);
		ActionListener optionsListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().showOptionsWindow();
			}
		};

		ActionListener statsListener = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GUIMediator.instance().showStatisticsWindow();
			}
		};

        if(!CommonUtils.isMacOSX()) {
		    addMenuItem("TOOLS_OPTIONS", optionsListener);
		}
		addMenuItem("TOOLS_STATISTICS", statsListener);
	}
}
