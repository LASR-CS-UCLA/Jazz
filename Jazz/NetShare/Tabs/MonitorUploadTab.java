package Jazz.NetShare.Tabs;

import Jazz.NetShare.*; 
import javax.swing.*;
import java.awt.*;

/**
 * This class contains all elements of the tab for the monitor and upload
 * displays.
 */
public final class MonitorUploadTab extends AbstractTab {

	/**
	 * Constant for the <tt>JSplitPane</tt> instance separating the 
	 * monitor from the uploads.
	 */
	private final JSplitPane SPLIT_PANE;

	/**
	 * Constructs the tab for monitors and uploads.
	 *
	 * @param MONITOR_VEEW the <tt>MonitorView</tt> instance containing
	 *  all component for the monitor display and handling
	 * @param UPLOAD_VIEW the <tt>UploadView</tt> instance containing
	 *  all component for the monitor display and handling 
	 */
	public MonitorUploadTab(final MonitorView MONITOR_VEEW, 
							final UploadView UPLOAD_VIEW) {
		super("MONITOR", GUIMediator.MONITOR_INDEX);
		SPLIT_PANE = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
									MONITOR_VEEW, UPLOAD_VIEW);
		SPLIT_PANE.setOneTouchExpandable(true);
		SPLIT_PANE.setDividerLocation(300);	
	}

	public void storeState(boolean visible) {
		SETTINGS.setMonitorViewEnabled(visible);
	}

	public JComponent getComponent() {
		return SPLIT_PANE;
	}
}
