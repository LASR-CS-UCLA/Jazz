package Jazz.NetShare.Tabs;

import Jazz.NetShare.*; 
import Jazz.NetShare.Library.LibraryMediator;
import Jazz.NetShare.Mp3.PlayListGUI;  
import com.limegroup.gnutella.util.CommonUtils; 
import javax.swing.*;
import java.awt.*;

/**
 * This class handles access to the tab that contains the library
 * as well as the playlist to the user.
 */
public final class LibraryPlayListTab extends AbstractTab {

	/**
	 * Constant for the <tt>Component</tt> instance containing the 
	 * elements of this tab.
	 */
	private final JComponent COMPONENT;

	/**
	 * Constructs the elements of the tab.
	 *
	 * @param LIBRARY_MEDIATOR the <tt>LibraryMediator</tt> instance 
	 * @param PLAYLIST_VIEW the <tt>PlayListView</tt> instance 
	 */
	public LibraryPlayListTab(final LibraryMediator LIBRARY_MEDIATOR,
							  final PlayListGUI PLAYLIST_VIEW) {
		super("LIBRARY", GUIMediator.LIBRARY_INDEX);
		if(!CommonUtils.isMacClassic()) {
			JSplitPane divider = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
												LIBRARY_MEDIATOR.getComponent(), 
												PLAYLIST_VIEW);
			divider.setOneTouchExpandable(true);
			divider.setDividerLocation(300);
			COMPONENT = divider;
		}	
		
		else {
			COMPONENT = LIBRARY_MEDIATOR.getComponent();
		}
	}

	public void storeState(boolean visible) {
		SETTINGS.setLibraryViewEnabled(visible);
	}

	public JComponent getComponent() {
		return COMPONENT;
	}
}
