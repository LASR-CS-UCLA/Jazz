/*
 * ShutdownPaneItem.java
 *
 * Created on November 3, 2001, 8:42 AM
 */

package Jazz.NetShare.Options.Panes;

import java.io.*;
import javax.swing.*;
//import com.limegroup.gnutella.*;
import Jazz.NetShare.*;
import com.limegroup.gnutella.util.*;

/**
 * This class defines the panel in the options
 * window that allows the user to select the
 * default shutdown behavior.
 */
public class ShutdownPaneItem extends AbstractPaneItem { 
    
    /** RadioButton for selecting immediate shutdown
     */    
    private JRadioButton shutdownImmediately;
    
    /** RadioButton for selecting the shutdown after transfer
     * completion option.
     */    
    private JRadioButton shutdownAfterTransfers;
    
    /** RadioButton for selecting the minimize to tray option.  This
     * option is only displayed on systems that support the tray.
     */    
    private JRadioButton minimizeToTray;

    /** Creates new ShutdownOptionsPaneItem
     *
     * @param key the key for this <tt>AbstractPaneItem</tt> that 
     *      the superclass uses to generate locale-specific keys
     */
    public ShutdownPaneItem(final String key) {
        super(key);
        
        BoxPanel buttonPanel = new BoxPanel();
        
        String immediateLabel = "OPTIONS_SHUTDOWN_IMMEDIATELY_LABEL";
        String whenReadyLabel = "OPTIONS_SHUTDOWN_AFTER_TRANSFERS_LABEL";
        String minimizeLabel  = "OPTIONS_SHUTDOWN_TO_TRAY_LABEL";
        shutdownImmediately = new JRadioButton(MEDIATOR.getString(immediateLabel));
        shutdownAfterTransfers = new JRadioButton(MEDIATOR.getString(whenReadyLabel));
        minimizeToTray = new JRadioButton(MEDIATOR.getString(minimizeLabel));
        
        ButtonGroup bg = new ButtonGroup();
        buttonPanel.add(shutdownImmediately);
        buttonPanel.add(shutdownAfterTransfers);
        bg.add(shutdownImmediately);
        bg.add(shutdownAfterTransfers);
        if (CommonUtils.supportsTray()) {
            buttonPanel.add(minimizeToTray);
            bg.add(minimizeToTray);
        }
        
        BoxPanel mainPanel = new BoxPanel(BoxPanel.X_AXIS);
        mainPanel.add(Box.createHorizontalGlue());
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createHorizontalGlue());
        
        add(mainPanel);
    }

    /**
     * Applies the options currently set in this <tt>PaneItem</tt>.
     *
     * @throws IOException if the options could not be fully applied
     */
    public void applyOptions() throws IOException {
        SettingsManager manager = SettingsManager.instance();
        
        if (minimizeToTray.isSelected()) {
            manager.setMinimizeToTray(true);
            manager.setShutdownAfterTransfers(false);
        } else if (shutdownAfterTransfers.isSelected()) {
            manager.setMinimizeToTray(false);
            manager.setShutdownAfterTransfers(true);
        } else {
            manager.setMinimizeToTray(false);
            manager.setShutdownAfterTransfers(false);
        }
    }
    
    /**
     * Sets the options for the fields in this <tt>PaneItem</tt> when the
     * window is shown.
     */
    public void initOptions() {
        SettingsManager manager = SettingsManager.instance();
        
        if (manager.getMinimizeToTray())
            minimizeToTray.setSelected(true);
        else if (manager.getShutdownAfterTransfers())
             shutdownAfterTransfers.setSelected(true);
        else shutdownImmediately.setSelected(true);
    }
    
}
