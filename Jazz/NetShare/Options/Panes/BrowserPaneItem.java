/*
 * ShutdownPaneItem.java
 *
 * Created on March 11, 2002
 */

package Jazz.NetShare.Options.Panes;

import java.io.*;
import java.awt.event.*;
import javax.swing.*;
import Jazz.NetShare.*;
import com.limegroup.gnutella.util.*;

/**
 * This class defines the panel in the options
 * window that allows the user to select the
 * default browser behavior.
 */
public class BrowserPaneItem extends AbstractPaneItem { 

	/**
	 * Constant for the key of the locale-specific <code>String</code> for the 
	 * label on the component that allows to user to change the setting for
	 * this <tt>PaneItem</tt>.
	 */
	private final String OPTION_LABEL = "OPTIONS_BROWSER_BOX_LABEL";
    
    /** 
     * Handle to the <tt>JTextField</tt> that displays the browser name
     */    
    private JTextField _browserField;
    
    /** Creates new BrowserOptionsPaneItem
     *
     * @param key the key for this <tt>AbstractPaneItem</tt> that 
     *      the superclass uses to generate locale-specific keys
     */
    public BrowserPaneItem(final String key) {
        super(key);
        _browserField = new SizedTextField();
        LabeledComponent comp = 
            new LabeledComponent( OPTION_LABEL, _browserField,
                                  LabeledComponent.TOP_LEFT);
		String[] labelKeys = {
			"OPTIONS_BROWSER_DEFAULT_BUTTON_LABEL",
		};

		String[] toolTipKeys = {
			"OPTIONS_BROWSER_DEFAULT_BUTTON_TIP",
		};
        
		ActionListener[] listeners = {
			new DefaultBrowserListener()
		};

		ButtonRow br = new ButtonRow(labelKeys, toolTipKeys, listeners, 
									 ButtonRow.X_AXIS, ButtonRow.LEFT_GLUE);

		add(comp.getComponent());
		add(getVerticalSeparator());		
		add(br);				
	}

	/**
	 * This class handles mouse clicks on the "Use Defaults" button
	 * of the browser panel, setting the current browser back
	 * to the default.
	 */
	private class DefaultBrowserListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			String defaultBrowser = SETTINGS.getDefaultBrowser();
			_browserField.setText(defaultBrowser);
		}
	}

    /**
     * Applies the options currently set in this <tt>PaneItem</tt>.
     *
     * @throws IOException if the options could not be fully applied
     */
    public void applyOptions() throws IOException {
        SettingsManager manager = SettingsManager.instance();
        
        manager.setBrowser( _browserField.getText());
    }
    
    /**
     * Sets the options for the fields in this <tt>PaneItem</tt> when the
     * window is shown.
     */
    public void initOptions() {
        SettingsManager manager = SettingsManager.instance();
        _browserField.setText( manager.getBrowser());
    }
    
}
