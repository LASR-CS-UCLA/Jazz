package Jazz.NetShare.Tabs;

import Jazz.NetShare.*; 
import Jazz.NetShare.SettingsManager; 
import com.limegroup.gnutella.*; 
import java.lang.reflect.*;
import javax.swing.*;
import java.awt.*;

/**
 * This class provided a rudimentary implementation of key functions for
 * any tab in the primary window.  
 */
abstract class AbstractTab implements Tab {
	
	/**
	 * Constant for the title of this tab.
	 */
	private final String TITLE;
	
	/**
	 * Constant for the tool tip for this tab.
	 */
	private final String TOOL_TIP;

	/**
	 * Constant for the <tt>Icon</tt> instance to use for this tab.
	 */
	private final Icon ICON;

	/**
	 * Constant for the unique key for the specific tab instance.
	 */
	private final String KEY;

	/**
	 * Constant for the index of this tab.
	 */
	protected final int INDEX;

	/**
	 * Constant for the <tt>SettingsManager</tt> instance for storing
	 * application settings.
	 */
	protected final SettingsManager SETTINGS = SettingsManager.instance();

	/**
	 * Constructs the elements of the tab.
	 */
	AbstractTab(final String KEY, final int INDEX) {
		this.KEY      = KEY;
		this.INDEX    = INDEX;
		this.TITLE    = GUIMediator.getStringResource(KEY+"_TITLE");
		this.TOOL_TIP = GUIMediator.getStringResource(KEY+"_TIP");
		this.ICON     = GUIMediator.getImageResource(KEY.toLowerCase()+".gif");
	}

	public abstract void storeState(boolean state);
	
	public abstract JComponent getComponent();

	public String getTitle() {
		return TITLE;
	}

	public String getToolTip() {
		return TOOL_TIP;
	}

	public Icon getIcon() {
		return ICON;
	}

	public int getIndex() {
		return INDEX;
	}

	public String toString() {
		return KEY.toLowerCase()+" tab";
	}
}
