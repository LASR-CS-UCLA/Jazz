package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;

/**
 * This class defines the panel in the options window that allows the user
 * to change their connection speed.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class SpeedPaneItem extends AbstractPaneItem {

	/**
	 * Array of constant names for connection speeds used throughout the gui.
	 */
    private final String[] SPEED_MENU_ITEMS = 
	{GUIConstants.MODEM_SPEED,GUIConstants.CABLE_SPEED,
	 GUIConstants.T1_SPEED,GUIConstants.T3_SPEED};

	/**
	 * Constant for the key of the locale-specific <code>String</code> for the 
	 * label on the component that allows to user to change the setting for
	 * this <tt>PaneItem</tt>.
	 */
	private final String OPTION_LABEL = "OPTIONS_SPEED_BOX_LABEL";


	/**
	 * Handle to the <tt>JComboBox</tt> where the user selects the
	 * their connection speed.
	 */
	private final JComboBox SPEED_BOX =  
		new JComboBox(SPEED_MENU_ITEMS);

	/**
	 * Handle to the speed to allow rolling back changes.
	 */
    private String _speed;

	/**
	 * The constructor constructs all of the elements of this 
	 * <tt>AbstractPaneItem</tt>.
	 *
	 * @param key the key for this <tt>AbstractPaneItem</tt> that the
	 *            superclass uses to generate strings
	 */
	public SpeedPaneItem(final String key) {
		super(key);
		SPEED_BOX.setMaximumSize(new Dimension(10, 25));

		LabeledComponent comp = 
		    new LabeledComponent(OPTION_LABEL, 
								 SPEED_BOX, 
								 LabeledComponent.LEFT_GLUE);

		add(comp.getComponent());
	}

	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Sets the options for the fields in this <tt>PaneItem</tt> when the 
	 * window is shown.
	 */
	public void initOptions() {
        _speed = getSpeedString(SETTINGS.getConnectionSpeed());
        SPEED_BOX.setSelectedItem(_speed);
	}

	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Applies the options currently set in this window, displaying an
	 * error message to the user if a setting could not be applied.
	 *
	 * @throws IOException if the options could not be applied for some reason
	 */
	public void applyOptions() throws IOException {
        final String speed = (String)SPEED_BOX.getSelectedItem();
        if(!speed.equals(_speed)) {
            int speedInt = getSpeedInt(speed);
            SETTINGS.setConnectionSpeed(speedInt);
            _speed = speed;
        }
	}

    private String getSpeedString(int i) {
        String speed;
        if(i == NetShareConstants.MODEM_SPEED_INT) {
            speed = GUIConstants.MODEM_SPEED;
        } else if(i == NetShareConstants.CABLE_SPEED_INT) {
            speed = GUIConstants.CABLE_SPEED;
        } else if(i == NetShareConstants.T1_SPEED_INT) {
            speed = GUIConstants.T1_SPEED;
        } else if(i == NetShareConstants.T3_SPEED_INT) {
            speed = GUIConstants.T3_SPEED;
        } else {speed = GUIConstants.MODEM_SPEED;}

        return speed;
    }

    private int getSpeedInt(String s) {
        int i;
        if(s.equals(GUIConstants.MODEM_SPEED)) {
            i = NetShareConstants.MODEM_SPEED_INT;
        } else if(s.equals(GUIConstants.CABLE_SPEED)) {
            i = NetShareConstants.CABLE_SPEED_INT;
        } else if(s.equals(GUIConstants.T1_SPEED)) {
            i = NetShareConstants.T1_SPEED_INT;
        } else if(s.equals(GUIConstants.T3_SPEED)) {
            i = NetShareConstants.T3_SPEED_INT;
        } else {i = NetShareConstants.MODEM_SPEED_INT;}
        return i;
    }
}


